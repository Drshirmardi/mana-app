package ir.acupuncture.platform.Model.Login;

import com.google.gson.annotations.SerializedName;

public class PaymentStatusResponse {
    @SerializedName("status") private String status;
    @SerializedName("order_id") private String orderId;
    @SerializedName("payment_status") private String paymentStatus;
    @SerializedName("failure_reason") private String failureReason;
    @SerializedName("checkout_ready") private boolean checkoutReady;
    @SerializedName("cancellation_pending") private boolean cancellationPending;
    @SerializedName("active") private boolean active;
    @SerializedName("expires_at") private String expiresAt;
    @SerializedName("starts_at") private String startsAt;
    @SerializedName("server_now") private String serverNow;

    public String getStatus() { return status; }
    public String getOrderId() { return orderId; }
    public String getPaymentStatus() { return paymentStatus; }
    public String getFailureReason() { return failureReason; }
    public boolean isCheckoutReady() { return checkoutReady; }
    @SerializedName("retry_requires_confirmation") private boolean retryRequiresConfirmation;
    @SerializedName("checkout_intent_fulfilled") private boolean checkoutIntentFulfilled;
    @SerializedName("duplicate_payment_review") private boolean duplicatePaymentReview;
    public boolean isCheckoutIntentFulfilled() { return checkoutIntentFulfilled; }
    public boolean isDuplicatePaymentReview() { return duplicatePaymentReview; }
    public boolean isRetryRequiresConfirmation() { return retryRequiresConfirmation; }
    public boolean isCancellationPending() { return cancellationPending; }
    public boolean isActive() { return active; }
    public String getExpiresAt() { return expiresAt; }
    public String getStartsAt() { return startsAt; }
    public String getServerNow() { return serverNow; }
}
