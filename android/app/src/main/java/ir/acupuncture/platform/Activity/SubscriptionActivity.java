package ir.acupuncture.platform.Activity;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import ir.acupuncture.platform.Interface.APIInterface_Server;
import ir.acupuncture.platform.Model.Login.PaymentCheckoutResponse;
import ir.acupuncture.platform.Model.Login.PaymentStatusRequest;
import ir.acupuncture.platform.Model.Login.PaymentStatusResponse;
import ir.acupuncture.platform.Model.Login.PlanAccess;
import ir.acupuncture.platform.database.DBHelper;
import ir.acupuncture.platform.service.APIClient_Server;
import ir.acupuncture.platform.util.SubscriptionAccess;
import ir.persiscode.subscribebazaar.R;
import java.util.UUID;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SubscriptionActivity extends AppCompatActivity {
    private static final String PREF_ORDER_ID = "payment_order_id";
    private static final String PREF_REQUEST_KEY = "payment_request_key";
    private static final String PREF_ACCOUNT = "payment_account_phone";
    private static final String PREF_RETRY_ORDER = "payment_retry_order_id";
    private static final long STATUS_CHECK_COOLDOWN_MS = 5000;

    private APIInterface_Server api;
    private SharedPreferences prefs;
    private TextView planPrice;
    private TextView planDuration;
    private TextView accessState;
    private TextView paymentState;
    private Button primaryButton;
    private Button checkButton;
    private ProgressBar progress;
    private boolean checkoutWasOpened;
    private boolean busy;
    private boolean checkoutEnabled;
    private boolean returnLinkPending;
    private boolean activeSubscription;
    private boolean checkoutReady;
    private boolean retryRequiresConfirmation;
    private int automaticChecksRemaining;
    private final Runnable automaticStatusCheck = this::checkPaymentStatus;
    private long nextManualStatusCheck;
    private AlertDialog paymentDialog;
    private final Runnable enableStatusCheck = this::updateButtons;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_subscription);
        api = APIClient_Server.getAPIService();
        prefs = getSharedPreferences("prefs", MODE_PRIVATE);
        boolean persian = "fa".equals(prefs.getString("lang", "en-US"));
        findViewById(android.R.id.content).setLayoutDirection(
                persian ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        TextView backButton = findViewById(R.id.subscription_back);
        backButton.setText(persian ? "›" : "‹");
        planPrice = findViewById(R.id.subscription_price);
        planDuration = findViewById(R.id.subscription_duration);
        accessState = findViewById(R.id.subscription_access_state);
        accessState.setText(R.string.subscription_loading);
        paymentState = findViewById(R.id.subscription_payment_state);
        primaryButton = findViewById(R.id.subscription_primary_button);
        checkButton = findViewById(R.id.subscription_check_button);
        progress = findViewById(R.id.subscription_progress);

        findViewById(R.id.subscription_back).setOnClickListener(v -> finish());
        primaryButton.setOnClickListener(v -> startOrResumeCheckout());
        checkButton.setOnClickListener(v -> {
            if (SystemClock.elapsedRealtime() >= nextManualStatusCheck) checkPaymentStatus();
        });
        loadPendingForCurrentAccount();
        returnLinkPending = isReturnLink(getIntent()) || getPendingOrderId() != null;
        loadPlan();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (isReturnLink(intent)) {
            checkoutWasOpened = false;
            returnLinkPending = true;
            checkReturnOrder();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (checkoutWasOpened) {
            checkoutWasOpened = false;
            returnLinkPending = true;
            checkReturnOrder();
        }
    }

    @Override
    protected void onDestroy() {
        checkButton.removeCallbacks(enableStatusCheck);
        checkButton.removeCallbacks(automaticStatusCheck);
        if (paymentDialog != null) paymentDialog.dismiss();
        super.onDestroy();
    }

    private void loadPlan() {
        setBusy(true);
        SubscriptionAccess.enqueueAccessStatus(this, api, new Callback<PlanAccess>() {
            @Override
            public void onResponse(Call<PlanAccess> call, Response<PlanAccess> response) {
                setBusy(false);
                PlanAccess access = response.body();
                if (!response.isSuccessful() || access == null || !"success".equals(access.getStatus())) {
                    paymentState.setText(R.string.subscription_load_error);
                    checkReturnOrder();
                    return;
                }
                activeSubscription = access.isActive();
                if (activeSubscription) {
                    SubscriptionAccess.save(SubscriptionActivity.this, access.getStartsAt(),
                            access.getExpiresAt(), access.getServerNow(), access.getTokenExpiresAt());
                    if (!Splash_Activity.hasOfflineContent(SubscriptionActivity.this)) {
                        restartToLoadSubscribedContent();
                        return;
                    }
                } else {
                    DBHelper content = new DBHelper(SubscriptionActivity.this);
                    if (Splash_Activity.hasOfflineContent(SubscriptionActivity.this)
                            || content.isAvailableRow_CATEGORY()) {
                        content.clear_All_Table();
                    }
                    SubscriptionAccess.clear(SubscriptionActivity.this);
                }
                if (activeSubscription) {
                    accessState.setBackgroundResource(R.drawable.bg_subscription_active);
                    accessState.setTextColor(0xff176b36);
                    accessState.setPadding(dp(12), dp(12), dp(12), dp(12));
                } else {
                    accessState.setText(R.string.subscription_inactive);
                    accessState.setBackgroundResource(R.drawable.bg_subscription_inactive);
                    accessState.setTextColor(0xff404040);
                    accessState.setPadding(dp(12), dp(12), dp(12), dp(12));
                }
                updatePlanVisibility();
                PlanAccess.Plan plan = access.getPlan();
                if (plan == null) {
                    checkoutEnabled = false;
                    planPrice.setText(R.string.subscription_price_unavailable);
                    planDuration.setText("");
                    primaryButton.setEnabled(false);
                    checkReturnOrder();
                    return;
                }
                String unit = "TOMAN".equalsIgnoreCase(plan.getPriceUnit())
                        ? getString(R.string.toman)
                        : ("IRR".equalsIgnoreCase(plan.getPriceUnit())
                            ? getString(R.string.subscription_rial) : null);
                if (unit == null || plan.getPriceIrr() == null || plan.getPriceIrr() <= 0) {
                    planPrice.setText(R.string.subscription_price_unavailable);
                } else {
                    planPrice.setText(getString(R.string.subscription_price_format, safe(plan.getPrice()), unit));
                }
                planDuration.setText(getString(R.string.subscription_duration_format, plan.getDurationDays()));
                checkoutEnabled = plan.isCheckoutEnabled();
                updateCheckoutLabel(false);
                if (!plan.isCheckoutEnabled()) paymentState.setText(R.string.subscription_unavailable);
                else if (getPendingOrderId() != null) paymentState.setText(R.string.subscription_pending);
                checkReturnOrder();
            }

            @Override
            public void onFailure(Call<PlanAccess> call, Throwable error) {
                setBusy(false);
                paymentState.setText(R.string.subscription_network_error);
                checkReturnOrder();
            }
        });
    }

    private void startOrResumeCheckout() {
        if (busy || !checkoutEnabled) return;
        String orderId = getPendingOrderId();
        String retryOrder = prefs.getString(PREF_RETRY_ORDER, null);
        if (orderId != null && orderId.equals(retryOrder)) {
            submitCheckout(retryOrder);
            return;
        }
        if (orderId != null && retryRequiresConfirmation) {
            new AlertDialog.Builder(this)
                    .setMessage(R.string.subscription_retry_confirmation)
                    .setNegativeButton(android.R.string.cancel, null)
                    .setPositiveButton(R.string.subscription_retry_confirm, (dialog, which) -> {
                        if (busy || !checkoutEnabled || !retryRequiresConfirmation || !orderId.equals(getPendingOrderId())) return;
                        prefs.edit().putString(PREF_REQUEST_KEY, UUID.randomUUID().toString())
                                .putString(PREF_RETRY_ORDER, orderId)
                                .putString(PREF_ACCOUNT, currentAccount()).apply();
                        submitCheckout(orderId);
                    }).show();
            return;
        }
        if (orderId != null && !checkoutReady) return;
        submitCheckout(null);
    }

    private void submitCheckout(String retryOrder) {
        checkButton.removeCallbacks(automaticStatusCheck);
        automaticChecksRemaining = 0;
        String requestKey = prefs.getString(PREF_REQUEST_KEY, null);
        if (requestKey == null || requestKey.isEmpty()) {
            requestKey = UUID.randomUUID().toString();
            prefs.edit().putString(PREF_REQUEST_KEY, requestKey)
                    .putString(PREF_ACCOUNT, currentAccount()).apply();
        }
        final String checkoutKey = requestKey;
        setBusy(true);
        Call<PaymentCheckoutResponse> checkoutCall = retryOrder == null
                ? api.createCheckout(checkoutKey) : api.createRetryCheckout(checkoutKey, retryOrder);
        checkoutCall.enqueue(new Callback<PaymentCheckoutResponse>() {
            @Override
            public void onResponse(Call<PaymentCheckoutResponse> call,
                                   Response<PaymentCheckoutResponse> response) {
                setBusy(false);
                PaymentCheckoutResponse body = response.body();
                if (!response.isSuccessful() || body == null || !"success".equals(body.getStatus())
                        || !isOrderId(body.getOrderId())) {
                    paymentState.setText(response.code() == 503
                            ? R.string.subscription_unavailable : R.string.subscription_checkout_error);
                    return;
                }
                savePending(body.getOrderId(), checkoutKey);
                if (body.isCheckoutIntentFulfilled()) {
                    showPaymentResult(null, true);
                    loadPlan();
                    return;
                }
                if ("PAID".equals(body.getPaymentStatus())) {
                    checkPaymentStatus();
                    return;
                }
                if ("FAILED".equals(body.getPaymentStatus())) {
                    showPaymentResult(body.getFailureReason(), false);
                    return;
                }
                if (isTrustedCheckoutUrl(body.getCheckoutUrl())) {
                    updateCheckoutLabel(true);
                    openCheckout(body.getCheckoutUrl());
                } else {
                    showPendingStatus(body.getPaymentStatus(), false, body.isCancellationPending(), body.isRetryRequiresConfirmation());
                }
            }

            @Override
            public void onFailure(Call<PaymentCheckoutResponse> call, Throwable error) {
                setBusy(false);
                paymentState.setText(R.string.subscription_network_error);
            }
        });
    }

    private void checkPaymentStatus() {
        checkButton.removeCallbacks(automaticStatusCheck);
        if (busy) return;
        String orderId = getPendingOrderId();
        if (!isOrderId(orderId)) {
            paymentState.setText(R.string.subscription_no_pending_order);
            return;
        }
        nextManualStatusCheck = SystemClock.elapsedRealtime() + STATUS_CHECK_COOLDOWN_MS;
        checkButton.removeCallbacks(enableStatusCheck);
        checkButton.postDelayed(enableStatusCheck, STATUS_CHECK_COOLDOWN_MS);
        setBusy(true);
        api.getPaymentStatus(new PaymentStatusRequest(orderId)).enqueue(new Callback<PaymentStatusResponse>() {
            @Override
            public void onResponse(Call<PaymentStatusResponse> call,
                                   Response<PaymentStatusResponse> response) {
                setBusy(false);
                PaymentStatusResponse body = response.body();
                if (!response.isSuccessful() || body == null || !"success".equals(body.getStatus())
                        || !orderId.equals(body.getOrderId())) {
                    paymentState.setText(response.code() == 401
                            ? R.string.subscription_session_error : R.string.subscription_status_error);
                    checkReturnOrder();
                    return;
                }
                String status = body.getPaymentStatus();
                if (body.isCheckoutIntentFulfilled() || "PAID".equals(status)) {
                    activeSubscription = body.isActive();
                    if (activeSubscription) {
                        SubscriptionAccess.save(SubscriptionActivity.this, body.getStartsAt(),
                                body.getExpiresAt(), body.getServerNow());
                    }
                    showPaymentResult(null, true, body.isDuplicatePaymentReview());
                    loadPlan();
                } else if ("FAILED".equals(status)) {
                    showPaymentResult(body.getFailureReason(), false);
                } else {
                    showPendingStatus(status, body.isCheckoutReady(), body.isCancellationPending(), body.isRetryRequiresConfirmation());
                    checkReturnOrder();
                }
            }

            @Override
            public void onFailure(Call<PaymentStatusResponse> call, Throwable error) {
                setBusy(false);
                paymentState.setText(R.string.subscription_network_error);
                checkButton.setVisibility(View.VISIBLE);
                checkReturnOrder();
            }
        });
    }

    private void showPendingStatus(String status, boolean canResume, boolean cancellationPending, boolean canRetry) {
        updateCheckoutLabel(canResume && !cancellationPending, canRetry);
        checkButton.setVisibility(View.VISIBLE);
        if (canRetry) {
            paymentState.setText(R.string.subscription_retry_available);
        } else if (cancellationPending) {
            paymentState.setText(R.string.subscription_cancellation_pending);
        } else {
            paymentState.setText("REQUIRES_RECONCILIATION".equals(status)
                    ? R.string.subscription_review_required : R.string.subscription_pending);
        }
        if (!canRetry && !canResume && automaticChecksRemaining > 0) {
            automaticChecksRemaining--;
            checkButton.postDelayed(automaticStatusCheck, STATUS_CHECK_COOLDOWN_MS);
        }
    }

    private void showPaymentResult(String reason, boolean paid) {
        showPaymentResult(reason, paid, false);
    }

    private void showPaymentResult(String reason, boolean paid, boolean duplicateReview) {
        boolean showDialog = getPendingOrderId() != null;
        clearPending();
        returnLinkPending = false;
        checkoutWasOpened = false;
        updateCheckoutLabel(false);
        int message = duplicateReview ? R.string.subscription_duplicate_review
                : paid ? R.string.subscription_confirmed
                : "USER_CANCELLED".equals(reason) ? R.string.subscription_cancelled
                : "PAYMENT_EXPIRED".equals(reason) ? R.string.subscription_expired
                : R.string.subscription_failed;
        paymentState.setText(message);
        updatePlanVisibility();
        if (showDialog) showPaymentDialog(message);
    }

    private void showPaymentDialog(int message) {
        if (isFinishing() || (Build.VERSION.SDK_INT >= 17 && isDestroyed())) return;
        if (paymentDialog != null) paymentDialog.dismiss();
        paymentDialog = new AlertDialog.Builder(this).setMessage(message)
                .setPositiveButton(android.R.string.ok, null).create();
        paymentDialog.show();

        Window window = paymentDialog.getWindow();
        if (window == null) return;
        int contentWidth = findViewById(android.R.id.content).getWidth();
        if (contentWidth == 0) contentWidth = getResources().getDisplayMetrics().widthPixels;
        float density = getResources().getDisplayMetrics().density;
        int width = Math.min(Math.round(400 * density), contentWidth - Math.round(32 * density));
        window.setGravity(Gravity.CENTER);
        window.setLayout(Math.max(1, width), WindowManager.LayoutParams.WRAP_CONTENT);
    }

    private void updateCheckoutLabel(boolean canResume) {
        updateCheckoutLabel(canResume, false);
    }

    private void updateCheckoutLabel(boolean canResume, boolean canRetry) {
        checkoutReady = canResume;
        retryRequiresConfirmation = canRetry;
        boolean retryInProgress = getPendingOrderId() != null
                && getPendingOrderId().equals(prefs.getString(PREF_RETRY_ORDER, null));
        primaryButton.setText((canRetry || retryInProgress) ? R.string.subscription_retry
                : canResume ? R.string.subscription_resume
                : getPendingOrderId() != null ? R.string.subscription_waiting
                : activeSubscription ? R.string.subscription_renew : R.string.subscription_buy);
        updateButtons();
    }

    private void updatePlanVisibility() {
        int visibility = activeSubscription ? View.GONE : View.VISIBLE;
        planPrice.setVisibility(visibility);
        planDuration.setVisibility(visibility);
        primaryButton.setVisibility(visibility);
        checkButton.setVisibility(activeSubscription || getPendingOrderId() == null ? View.GONE : View.VISIBLE);
        paymentState.setVisibility(activeSubscription ? View.GONE : View.VISIBLE);
        if (activeSubscription) {
            long daysRemaining = SubscriptionAccess.getRemainingDays(this);
            accessState.setText(daysRemaining > 0
                    ? getResources().getQuantityString(R.plurals.subscription_days_remaining,
                            (int) Math.min(daysRemaining, Integer.MAX_VALUE), daysRemaining)
                    : getString(R.string.subscription_active_unknown_days));
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void restartToLoadSubscribedContent() {
        Intent intent = new Intent(this, Splash_Activity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void openCheckout(String checkoutUrl) {
        try {
            checkoutWasOpened = true;
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(checkoutUrl)));
        } catch (ActivityNotFoundException error) {
            checkoutWasOpened = false;
            paymentState.setText(R.string.subscription_browser_unavailable);
        }
    }

    private boolean isTrustedCheckoutUrl(String raw) {
        if (raw == null) return false;
        Uri uri = Uri.parse(raw);
        return "https".equalsIgnoreCase(uri.getScheme())
                && "drshirmardi.com".equalsIgnoreCase(uri.getHost())
                && (uri.getPort() == -1 || uri.getPort() == 443)
                && uri.getUserInfo() == null && uri.getQuery() == null && uri.getFragment() == null
                && uri.getPath() != null && uri.getPath().matches("/pay/checkout/[a-fA-F0-9]{64}");
    }

    private boolean isReturnLink(Intent intent) {
        if (intent == null || !Intent.ACTION_VIEW.equals(intent.getAction()) || intent.getData() == null) return false;
        Uri uri = intent.getData();
        if ("mana-acupuncture".equals(uri.getScheme()) && "payment".equals(uri.getHost())
                && "/return".equals(uri.getPath())) return true;
        return "https".equalsIgnoreCase(uri.getScheme())
                && "www.mana-app.ir".equalsIgnoreCase(uri.getHost())
                && "/products/teb-soozani/billing/return".equals(uri.getPath());
    }

    private void checkReturnOrder() {
        if (!returnLinkPending || busy) return;
        returnLinkPending = false;
        if (getPendingOrderId() != null) {
            automaticChecksRemaining = 3;
            updateCheckoutLabel(false);
            checkPaymentStatus();
        }
    }

    private void loadPendingForCurrentAccount() {
        String savedAccount = prefs.getString(PREF_ACCOUNT, "");
        if (!savedAccount.equals(currentAccount())) clearPending();
        checkButton.setVisibility(getPendingOrderId() == null ? View.GONE : View.VISIBLE);
    }

    private void savePending(String orderId, String requestKey) {
        prefs.edit().putString(PREF_ORDER_ID, orderId)
                .remove(PREF_RETRY_ORDER)
                .putString(PREF_REQUEST_KEY, requestKey)
                .putString(PREF_ACCOUNT, currentAccount()).apply();
        checkButton.setVisibility(View.VISIBLE);
    }

    private String currentAccount() {
        return prefs.getString("phone_number", "");
    }

    private String getPendingOrderId() {
        String id = prefs.getString(PREF_ORDER_ID, null);
        return isOrderId(id) ? id : null;
    }

    private boolean isOrderId(String id) {
        return id != null && id.matches("[a-fA-F0-9]{32}");
    }

    private void clearPending() {
        prefs.edit().remove(PREF_ORDER_ID).remove(PREF_REQUEST_KEY).remove(PREF_ACCOUNT).remove(PREF_RETRY_ORDER).apply();
        checkButton.removeCallbacks(automaticStatusCheck);
        automaticChecksRemaining = 0;
        checkButton.setVisibility(View.GONE);
        retryRequiresConfirmation = false;
    }

    private String safe(String value) {
        return value == null || value.isEmpty() ? getString(R.string.subscription_unknown) : value;
    }

    private void setBusy(boolean value) {
        busy = value;
        progress.setVisibility(value ? View.VISIBLE : View.GONE);
        updateButtons();
    }

    private void updateButtons() {
        String pendingOrder = getPendingOrderId();
        boolean retryInProgress = pendingOrder != null && pendingOrder.equals(prefs.getString(PREF_RETRY_ORDER, null));
        boolean canCheckout = checkoutEnabled && (pendingOrder == null || checkoutReady || retryRequiresConfirmation || retryInProgress);
        primaryButton.setEnabled(!busy && canCheckout);
        primaryButton.setAlpha(canCheckout ? 1f : 0.5f);
        checkButton.setEnabled(!busy && SystemClock.elapsedRealtime() >= nextManualStatusCheck);
    }
}
