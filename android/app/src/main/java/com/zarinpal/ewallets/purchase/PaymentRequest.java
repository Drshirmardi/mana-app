package com.zarinpal.ewallets.purchase;

import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class PaymentRequest {
    protected static final String PAYMENT_GATEWAY_URL = "https://www.%szarinpal.com/pg/StartPay/%s/%s";
    protected static final String PAYMENT_REQUEST_URL = "https://www.%szarinpal.com/pg/rest/WebGate/PaymentRequest.json";
    protected static final String VERIFICATION_PAYMENT_URL = "https://www.%szarinpal.com/pg/rest/WebGate/PaymentVerification.json";
    private long amount;
    private String authority;
    private String callBackURL;
    private String description;
    private String email;
    private boolean isZarinGateEnable;
    private String merchantID;
    private String mobile;

    public boolean isZarinGateEnable() {
        return this.isZarinGateEnable;
    }

    public void isZarinGateEnable(boolean z) {
        this.isZarinGateEnable = z;
    }

    public void setMerchantID(String str) {
        this.merchantID = str;
    }

    public void setCallbackURL(String str) {
        this.callBackURL = str;
    }

    public void setAmount(long j) {
        this.amount = j;
    }

    public void setDescription(String str) {
        this.description = str;
    }

    public void setMobile(String str) {
        this.mobile = str;
    }

    public void setEmail(String str) {
        this.email = str;
    }

    public String getCallBackURL() {
        return this.callBackURL;
    }

    public void setAuthority(String str) {
        this.authority = str;
    }

    public long getAmount() {
        return this.amount;
    }

    public String getDescription() {
        return this.description;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getMerchantID() {
        return this.merchantID;
    }

    public String getEmail() {
        return this.email;
    }

    public String getAuthority() {
        return this.authority;
    }

    public JSONObject getPaymentRequestAsJson() throws JSONException {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put(Payment.MERCHANT_ID_PARAMS, getMerchantID());
        jSONObject.put(Payment.AMOUNT_PARAMS, getAmount());
        jSONObject.put(Payment.DESCRIPTION_PARAMS, getDescription());
        jSONObject.put(Payment.CALLBACK_URL_PARAMS, getCallBackURL());
        jSONObject.put(Payment.MOBILE_PARAMS, getMobile());
        jSONObject.put(Payment.EMAIL_PARAMS, getEmail());
        return jSONObject;
    }

    public String getStartPaymentGatewayURL(String str) {
        Object[] objArr = new Object[3];
        objArr[0] = "";
        objArr[1] = str;
        objArr[2] = this.isZarinGateEnable ? "ZarinGate" : "";
        return String.format(PAYMENT_GATEWAY_URL, objArr);
    }

    public String getPaymentRequestURL() {
        return String.format(PAYMENT_REQUEST_URL, "");
    }

    public String getVerificationPaymentURL() {
        return String.format(VERIFICATION_PAYMENT_URL, "");
    }
}
