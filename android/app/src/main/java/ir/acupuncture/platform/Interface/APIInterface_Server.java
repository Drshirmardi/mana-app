package ir.acupuncture.platform.Interface;

import com.google.firebase.analytics.FirebaseAnalytics;
import io.reactivex.Observable;
import ir.acupuncture.platform.Model.AllPrice;
import ir.acupuncture.platform.Model.BuyModel;
import ir.acupuncture.platform.Model.Category;
import ir.acupuncture.platform.Model.DataModel.ResponseModel;
import ir.acupuncture.platform.Model.DataModel.TangPain;
import ir.acupuncture.platform.Model.Force.ForceUpdate;
import ir.acupuncture.platform.Model.Login.response_login;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

/* JADX INFO: loaded from: classes2.dex */
public interface APIInterface_Server {
    @FormUrlEncoded
    @POST("bazaar-pay/check")
    Observable<BuyModel> Buy_Request(@Field("data") String str);

    @POST("forceUpdateAndroid.php")
    Call<ForceUpdate> Check_ForceUpdate();

    @POST("data/showAll")
    Observable<ResponseModel> GetAllData();

    @POST("category/showAll")
    Observable<List<Category>> Request_All_Category();

    @POST("pain/showPainsOfCategory")
    Observable<List<TangPain>> Request_All_Pain_In_Category();

    @FormUrlEncoded
    @POST("zarinpalPay/check")
    Call<String> checkZarinpalPay(@Field("sku") String str, @Field("mobile") String str2);

    @FormUrlEncoded
    @POST("payamak/login.php")
    Call<response_login> getCode(@Field("number") String str);

    @POST("data/getConf")
    Observable<List<AllPrice>> getConf();

    @FormUrlEncoded
    @POST("payamak/validation.php")
    Call<response_login> register(@Field("phone") String str, @Field("code") String str2);

    @FormUrlEncoded
    @POST("zarinpalPay/addNewPay")
    Observable<String> savePurchaseInfo(@Field("sku") String str, @Field("mobile") String str2, @Field(FirebaseAnalytics.Param.PRICE) String str3, @Field("refId") String str4, @Field("purchaseState") String str5);
}
