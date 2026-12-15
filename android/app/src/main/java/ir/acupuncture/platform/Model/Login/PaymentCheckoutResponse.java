package ir.acupuncture.platform.Model.Login;

import com.google.gson.annotations.SerializedName;

public class PaymentCheckoutResponse {
    @SerializedName("status") private String status;
    @SerializedName("order_id") private String orderId;
    @SerializedName("payment_status") private String paymentStatus;
    @SerializedName("checkout_url") private String checkoutUrl;
    @SerializedName("failure_reason") private String failureReason;
    @SerializedName("cancellation_pending") private boolean cancellationPending;

    public String getStatus() { return status; }
    public String getOrderId() { return orderId; }
    public String getPaymentStatus() { return paymentStatus; }
    public String getCheckoutUrl() { return checkoutUrl; }
    public String getFailureReason() { return failureReason; }
    @SerializedName("retry_requires_confirmation") private boolean retryRequiresConfirmation;
    @SerializedName("checkout_intent_fulfilled") private boolean checkoutIntentFulfilled;
    @SerializedName("duplicate_payment_review") private boolean duplicatePaymentReview;
    public boolean isCheckoutIntentFulfilled() { return checkoutIntentFulfilled; }
    public boolean isDuplicatePaymentReview() { return duplicatePaymentReview; }
    public boolean isRetryRequiresConfirmation() { return retryRequiresConfirmation; }
    public boolean isCancellationPending() { return cancellationPending; }
}
