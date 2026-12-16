package ir.acupuncture.platform.Interface;

import io.reactivex.Observable;
import ir.acupuncture.platform.Model.AllPrice;
import ir.acupuncture.platform.Model.Category;
import ir.acupuncture.platform.Model.DataModel.ResponseModel;
import ir.acupuncture.platform.Model.DataModel.TangPain;
import ir.acupuncture.platform.Model.Force.ForceUpdate;
import ir.acupuncture.platform.Model.Login.response_login;
import ir.acupuncture.platform.Model.Login.PlanAccess;
import ir.acupuncture.platform.Model.Login.PaymentCheckoutResponse;
import ir.acupuncture.platform.Model.Login.PaymentStatusRequest;
import ir.acupuncture.platform.Model.Login.PaymentStatusResponse;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;
import retrofit2.http.GET;
import retrofit2.http.Header;

/* JADX INFO: loaded from: classes2.dex */
public interface APIInterface_Server {
    @GET("billing/access")
    Call<PlanAccess> getAccessStatus();

    @POST("billing/checkout")
    Call<PaymentCheckoutResponse> createCheckout(@Header("Idempotency-Key") String idempotencyKey);

    @POST("billing/checkout")
    Call<PaymentCheckoutResponse> createRetryCheckout(@Header("Idempotency-Key") String idempotencyKey,
            @Header("X-Retry-Order-Id") String retryOrderId);

    @POST("billing/payment-status")
    Call<PaymentStatusResponse> getPaymentStatus(@retrofit2.http.Body PaymentStatusRequest request);

    @POST("auth/logout")
    Call<response_login> logout(@Header("Authorization") String authorization);
    @POST("forceUpdateAndroid.php")
    Call<ForceUpdate> Check_ForceUpdate();

    @GET("/v1/content/catalog")
    Observable<ResponseModel> getPublicCatalog();

    @POST("data/showAll")
    Observable<ResponseModel> GetAllData();

    @POST("data/showAll")
    Observable<ResponseModel> getCatalog(@retrofit2.http.Query("catalog") int catalog);

    @POST("category/showAll")
    Observable<List<Category>> Request_All_Category();

    @POST("pain/showPainsOfCategory")
    Observable<List<TangPain>> Request_All_Pain_In_Category();

    @FormUrlEncoded
    @POST("payamak/login.php")
    Call<response_login> getCode(@Field("number") String str);

    @POST("data/getConf")
    Observable<List<AllPrice>> getConf();

    @FormUrlEncoded
    @POST("payamak/validation.php")
    Call<response_login> register(@Field("phone") String str, @Field("code") String str2);

}
