package com.zarinpal.ewallets.purchase;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class ZarinPal {
    private static ZarinPal instance;
    private Context context;
    private PaymentRequest paymentRequest;

    public static ZarinPal getPurchase(Context context) {
        if (instance == null) {
            instance = new ZarinPal(context);
        }
        return instance;
    }

    public static PaymentRequest getPaymentRequest() {
        return new PaymentRequest();
    }

    public static SandboxPaymentRequest getSandboxPaymentRequest() {
        return new SandboxPaymentRequest();
    }

    private ZarinPal(Context context) {
        this.context = context;
    }

    public void verificationPayment(Uri uri, final OnCallbackVerificationPaymentListener onCallbackVerificationPaymentListener) {
        if (uri == null || this.paymentRequest == null || !uri.isHierarchical()) {
            return;
        }
        boolean zEquals = uri.getQueryParameter("Status").equals("OK");
        String queryParameter = uri.getQueryParameter(Payment.AUTHORITY_PARAMS);
        if (!queryParameter.equals(this.paymentRequest.getAuthority())) {
            onCallbackVerificationPaymentListener.onCallbackResultVerificationPayment(false, null, this.paymentRequest);
            return;
        }
        if (!zEquals) {
            onCallbackVerificationPaymentListener.onCallbackResultVerificationPayment(false, null, this.paymentRequest);
            return;
        }
        VerificationPayment verificationPayment = new VerificationPayment();
        verificationPayment.setAmount(this.paymentRequest.getAmount());
        verificationPayment.setMerchantID(this.paymentRequest.getMerchantID());
        verificationPayment.setAuthority(queryParameter);
        try {
            new HttpRequest(this.context, this.paymentRequest.getVerificationPaymentURL()).setJson(verificationPayment.getVerificationPaymentAsJson()).setRequestMethod(1).setRequestType((byte) 0).get(new HttpRequestListener() { // from class: com.zarinpal.ewallets.purchase.ZarinPal.1
                @Override // com.zarinpal.ewallets.purchase.HttpRequestListener
                public void onSuccessResponse(JSONObject jSONObject, String str) {
                    try {
                        onCallbackVerificationPaymentListener.onCallbackResultVerificationPayment(true, jSONObject.getString("RefID"), ZarinPal.this.paymentRequest);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }

                @Override // com.zarinpal.ewallets.purchase.HttpRequestListener
                public void onFailureResponse(int i, String str) {
                    onCallbackVerificationPaymentListener.onCallbackResultVerificationPayment(false, null, ZarinPal.this.paymentRequest);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void startPayment(final PaymentRequest paymentRequest, final OnCallbackRequestPaymentListener onCallbackRequestPaymentListener) {
        this.paymentRequest = paymentRequest;
        try {
            new HttpRequest(this.context, paymentRequest.getPaymentRequestURL()).setRequestType((byte) 0).setRequestMethod(1).setJson(paymentRequest.getPaymentRequestAsJson()).get(new HttpRequestListener() { // from class: com.zarinpal.ewallets.purchase.ZarinPal.2
                @Override // com.zarinpal.ewallets.purchase.HttpRequestListener
                public void onSuccessResponse(JSONObject jSONObject, String str) {
                    try {
                        int i = jSONObject.getInt("Status");
                        String string = jSONObject.getString(Payment.AUTHORITY_PARAMS);
                        paymentRequest.setAuthority(string);
                        Uri uri = Uri.parse(paymentRequest.getStartPaymentGatewayURL(string));
                        onCallbackRequestPaymentListener.onCallbackResultPaymentRequest(i, string, uri, new Intent("android.intent.action.VIEW", uri));
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }

                @Override // com.zarinpal.ewallets.purchase.HttpRequestListener
                public void onFailureResponse(int i, String str) {
                    try {
                        onCallbackRequestPaymentListener.onCallbackResultPaymentRequest(new JSONObject(str).getInt("Status"), null, null, null);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
