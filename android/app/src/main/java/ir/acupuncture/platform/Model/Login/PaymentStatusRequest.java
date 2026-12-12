package ir.acupuncture.platform.Model.Login;

import com.google.gson.annotations.SerializedName;

public class PaymentStatusRequest {
    @SerializedName("order_id") private final String orderId;

    public PaymentStatusRequest(String orderId) {
        this.orderId = orderId;
    }
}
