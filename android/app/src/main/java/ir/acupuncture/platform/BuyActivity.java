package ir.acupuncture.platform;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.view.View;
import android.widget.TextView;
import com.android.vending.billing.IInAppBillingService;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import ir.acupuncture.platform.util.IabHelper;
import ir.acupuncture.platform.util.IabResult;
import ir.acupuncture.platform.util.Inventory;
import ir.acupuncture.platform.util.Purchase;
import java.util.ArrayList;
import java.util.Iterator;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes2.dex */
public class BuyActivity extends Activity {
    static final int RC_REQUEST = 10001;
    static final String SKU_GAS1 = "buy_test";
    static final String SKU_GAS2 = "Buy_01";
    static final String TAG = "BuyActivity";
    static final int TANK_MAX = 4;
    private Intent intent;
    IabHelper mHelper;
    IInAppBillingService mService;
    private ServiceConnection mServiceConn;
    private TextView p_view;
    boolean mIsPremium = false;
    IabHelper.QueryInventoryFinishedListener mGotInventoryListener = new IabHelper.QueryInventoryFinishedListener() { // from class: ir.acupuncture.platform.BuyActivity.3
        @Override // ir.acupuncture.platform.util.IabHelper.QueryInventoryFinishedListener
        public void onQueryInventoryFinished(IabResult iabResult, Inventory inventory) {
            if (BuyActivity.this.mHelper == null) {
                return;
            }
            if (iabResult.isFailure()) {
                BuyActivity.this.complain("Failed to query inventory: " + iabResult);
                return;
            }
            Purchase purchase = inventory.getPurchase(BuyActivity.SKU_GAS1);
            if (purchase != null && BuyActivity.this.verifyDeveloperPayload(purchase)) {
                BuyActivity.this.mHelper.consumeAsync(inventory.getPurchase(BuyActivity.SKU_GAS1), BuyActivity.this.mConsumeFinishedListener);
            } else {
                BuyActivity.this.updateUi();
                BuyActivity.this.setWaitScreen(false);
            }
        }
    };
    IabHelper.OnIabPurchaseFinishedListener mPurchaseFinishedListener = new IabHelper.OnIabPurchaseFinishedListener() { // from class: ir.acupuncture.platform.BuyActivity.4
        @Override // ir.acupuncture.platform.util.IabHelper.OnIabPurchaseFinishedListener
        public void onIabPurchaseFinished(IabResult iabResult, Purchase purchase) {
            if (BuyActivity.this.mHelper == null) {
                return;
            }
            if (iabResult.isFailure()) {
                BuyActivity.this.complain("Error purchasing: " + iabResult);
                BuyActivity.this.setWaitScreen(false);
            } else if (!BuyActivity.this.verifyDeveloperPayload(purchase)) {
                BuyActivity.this.complain("Error purchasing. Authenticity verification failed.");
                BuyActivity.this.setWaitScreen(false);
            } else if (purchase.getSku().equals(BuyActivity.SKU_GAS1)) {
                BuyActivity.this.mHelper.consumeAsync(purchase, BuyActivity.this.mConsumeFinishedListener);
            }
        }
    };
    IabHelper.OnConsumeFinishedListener mConsumeFinishedListener = new IabHelper.OnConsumeFinishedListener() { // from class: ir.acupuncture.platform.BuyActivity.5
        @Override // ir.acupuncture.platform.util.IabHelper.OnConsumeFinishedListener
        public void onConsumeFinished(Purchase purchase, IabResult iabResult) {
            if (BuyActivity.this.mHelper == null) {
                return;
            }
            if (iabResult.isSuccess()) {
                BuyActivity.this.saveData();
                BuyActivity.this.alert(" full!");
            } else {
                BuyActivity.this.complain("Error while consuming: " + iabResult);
            }
            BuyActivity.this.updateUi();
            BuyActivity.this.setWaitScreen(false);
        }
    };

    void saveData() {
    }

    public void updateUi() {
    }

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(ir.persiscode.subscribebazaar.R.layout.activity_buy);
        this.p_view = (TextView) findViewById(ir.persiscode.subscribebazaar.R.id.p_view);
        this.mServiceConn = new ServiceConnection() { // from class: ir.acupuncture.platform.BuyActivity.1
            @Override // android.content.ServiceConnection
            public void onServiceDisconnected(ComponentName componentName) {
                BuyActivity.this.mService = null;
            }

            @Override // android.content.ServiceConnection
            public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
                BuyActivity.this.mService = IInAppBillingService.Stub.asInterface(iBinder);
                BuyActivity buyActivity = BuyActivity.this;
                buyActivity.new GetItemList(buyActivity.getPackageName(), BuyActivity.this.p_view).execute(new Integer[0]);
            }
        };
        Intent intent = new Intent("com.android.vending.billing.InAppBillingService.BIND").setPackage("com.android.vending");
        this.intent = intent;
        bindService(intent, this.mServiceConn, 1);
        IabHelper iabHelper = new IabHelper(this, "MIHNMA0GCSqGSIb3DQEBAQUAA4G7ADCBtwKBrwDEdzDzDCQhC7b02w5jvvGU1xtEcW9F88oS4AD49ta7qodVIdHRZs67CKhhPhuzvGWwcfEWlcVqoblS+jsgvqi7pf+ilTFFa/xGjuD8VSlCk00rcjhFJYhsA4KT1vct/iL0i9pkKwpte1MKwYy9M6XT9iosEThMbA+ovWgSoV4DEi+o5BvjCD9LWTEoFGtkyVx5gwOZiyN+W+RLS7L2pqEXkZ/rP2ZhnFme+rIKwK8CAwEAAQ==");
        this.mHelper = iabHelper;
        iabHelper.enableDebugLogging(true);
        this.mHelper.startSetup(new IabHelper.OnIabSetupFinishedListener() { // from class: ir.acupuncture.platform.BuyActivity.2
            @Override // ir.acupuncture.platform.util.IabHelper.OnIabSetupFinishedListener
            public void onIabSetupFinished(IabResult iabResult) {
                if (!iabResult.isSuccess()) {
                    BuyActivity.this.complain("Problem setting up in-app billing: " + iabResult);
                } else {
                    if (BuyActivity.this.mHelper == null) {
                        return;
                    }
                    BuyActivity.this.mHelper.queryInventoryAsync(BuyActivity.this.mGotInventoryListener);
                }
            }
        });
    }

    public void onBuyGasButtonClicked(View view) {
        setWaitScreen(true);
        this.mHelper.launchPurchaseFlow(this, SKU_GAS1, RC_REQUEST, this.mPurchaseFinishedListener, "buyed");
    }

    @Override // android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        intent.getIntExtra(IabHelper.RESPONSE_CODE, 0);
        String stringExtra = intent.getStringExtra(IabHelper.RESPONSE_INAPP_PURCHASE_DATA);
        intent.getStringExtra(IabHelper.RESPONSE_INAPP_SIGNATURE);
        if (i2 == -1) {
            try {
                JSONObject jSONObject = new JSONObject(stringExtra);
                jSONObject.getString("orderId");
                jSONObject.getString("packageName");
                jSONObject.getString("productId");
                jSONObject.getString("purchaseTime");
                jSONObject.getString("purchaseState");
            } catch (JSONException e) {
                FirebaseCrashlytics.getInstance().recordException(e);
                alert("Failed to parse purchase data.");
                e.printStackTrace();
            }
        }
        IabHelper iabHelper = this.mHelper;
        if (iabHelper == null || iabHelper.handleActivityResult(i, i2, intent)) {
            return;
        }
        super.onActivityResult(i, i2, intent);
    }

    boolean verifyDeveloperPayload(Purchase purchase) {
        purchase.getDeveloperPayload();
        return true;
    }

    @Override // android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        try {
            if (this.mService != null) {
                unbindService(this.mServiceConn);
            }
            IabHelper iabHelper = this.mHelper;
            if (iabHelper != null) {
                iabHelper.dispose();
                this.mHelper = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void setWaitScreen(boolean z) {
        findViewById(ir.persiscode.subscribebazaar.R.id.screen_main).setVisibility(z ? 8 : 0);
        findViewById(ir.persiscode.subscribebazaar.R.id.screen_wait).setVisibility(z ? 0 : 8);
    }

    void complain(String str) {
        alert("Error: " + str);
    }

    void alert(String str) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(str);
        builder.setNeutralButton("OK", (DialogInterface.OnClickListener) null);
        builder.create().show();
    }

    class GetItemList extends AsyncTask<Integer, Integer, Long> {
        private String pName;
        private TextView pView;

        GetItemList(String str, TextView textView) {
            this.pName = str;
            this.pView = textView;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Long doInBackground(Integer... numArr) {
            JSONObject jSONObject;
            ArrayList<String> arrayList = new ArrayList<>();
            arrayList.add(BuyActivity.SKU_GAS1);
            arrayList.add(BuyActivity.SKU_GAS2);
            Bundle bundle = new Bundle();
            bundle.putStringArrayList(IabHelper.GET_SKU_DETAILS_ITEM_LIST, arrayList);
            try {
                try {
                    Bundle skuDetails = BuyActivity.this.mService.getSkuDetails(3, this.pName, IabHelper.ITEM_TYPE_INAPP, bundle);
                    if (skuDetails.getInt(IabHelper.RESPONSE_CODE) == 0) {
                        Iterator<String> it = skuDetails.getStringArrayList(IabHelper.RESPONSE_GET_SKU_DETAILS_LIST).iterator();
                        while (it.hasNext()) {
                            try {
                                jSONObject = new JSONObject(it.next());
                            } catch (JSONException e) {
                                FirebaseCrashlytics.getInstance().recordException(e);
                                e.printStackTrace();
                                jSONObject = null;
                            }
                            String string = jSONObject.getString("productId");
                            String string2 = jSONObject.getString(FirebaseAnalytics.Param.PRICE);
                            if (!string.equals(BuyActivity.SKU_GAS1)) {
                                string.equals(BuyActivity.SKU_GAS2);
                            }
                            this.pView.setText(string + ": " + string2);
                        }
                    }
                } catch (JSONException e2) {
                    FirebaseCrashlytics.getInstance().recordException(e2);
                    e2.printStackTrace();
                }
            } catch (RemoteException e3) {
                FirebaseCrashlytics.getInstance().recordException(e3);
                e3.printStackTrace();
            } catch (NullPointerException e4) {
                FirebaseCrashlytics.getInstance().recordException(e4);
                e4.printStackTrace();
            }
            return null;
        }
    }
}
