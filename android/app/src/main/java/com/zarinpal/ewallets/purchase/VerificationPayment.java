package com.zarinpal.ewallets.purchase;

import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
class VerificationPayment {
    private long amount;
    private String authority;
    private String merchantID;

    VerificationPayment() {
    }

    public long getAmount() {
        return this.amount;
    }

    public void setAmount(long j) {
        this.amount = j;
    }

    public String getAuthority() {
        return this.authority;
    }

    public void setAuthority(String str) {
        this.authority = str;
    }

    public String getMerchantID() {
        return this.merchantID;
    }

    public void setMerchantID(String str) {
        this.merchantID = str;
    }

    public JSONObject getVerificationPaymentAsJson() throws JSONException {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put(Payment.AUTHORITY_PARAMS, getAuthority());
        jSONObject.put(Payment.AMOUNT_PARAMS, getAmount());
        jSONObject.put(Payment.MERCHANT_ID_PARAMS, getMerchantID());
        return jSONObject;
    }
}
