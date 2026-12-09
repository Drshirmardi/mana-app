package ir.acupuncture.platform.Model;

import androidx.core.app.NotificationCompat;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

/* JADX INFO: loaded from: classes2.dex */
public class BuyModel {

    @SerializedName("consumptionState")
    @Expose
    private String consumptionState;

    @SerializedName("message")
    @Expose
    private String message;

    @SerializedName("purchaseState")
    @Expose
    private String purchaseState;

    @SerializedName("purchaseTime")
    @Expose
    private String purchaseTime;

    @SerializedName(NotificationCompat.CATEGORY_STATUS)
    @Expose
    private String status;

    public String getStatus() {
        return this.status;
    }

    public void setStatus(String str) {
        this.status = str;
    }

    public String getMessage() {
        return this.message;
    }

    public void setMessage(String str) {
        this.message = str;
    }

    public String getConsumptionState() {
        return this.consumptionState;
    }

    public void setConsumptionState(String str) {
        this.consumptionState = str;
    }

    public String getPurchaseState() {
        return this.purchaseState;
    }

    public void setPurchaseState(String str) {
        this.purchaseState = str;
    }

    public String getPurchaseTime() {
        return this.purchaseTime;
    }

    public void setPurchaseTime(String str) {
        this.purchaseTime = str;
    }
}
