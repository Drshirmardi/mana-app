package com.zarinpal.ewallets.purchase;

import android.content.Intent;
import android.net.Uri;

/* JADX INFO: loaded from: classes.dex */
public interface OnCallbackRequestPaymentListener {
    void onCallbackResultPaymentRequest(int i, String str, Uri uri, Intent intent);
}
