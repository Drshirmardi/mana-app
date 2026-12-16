package ir.acupuncture.platform.service;

import com.google.gson.GsonBuilder;
import ir.acupuncture.platform.Interface.APIInterface_Server;
import retrofit2.Retrofit;
import okhttp3.OkHttpClient;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;

/* JADX INFO: loaded from: classes2.dex */
public class APIClient_Server {
    public static final String BASE_URL = ir.persiscode.subscribebazaar.BuildConfig.MANA_API_ORIGIN + "/products/teb-soozani/";
    private static Retrofit retrofit;

    public static APIInterface_Server getAPIService() {
        if (retrofit == null) {
            OkHttpClient client = new OkHttpClient.Builder().addInterceptor(chain -> {
                String token = ir.acupuncture.platform.App.context.getSharedPreferences("prefs", 0)
                        .getString("access_token", "");
                okhttp3.Request.Builder request = chain.request().newBuilder();
                if (!token.isEmpty()) request.header("Authorization", "Bearer " + token);
                return chain.proceed(request.build());
            }).build();
            retrofit = new Retrofit.Builder().baseUrl(BASE_URL).client(client).addConverterFactory(ScalarsConverterFactory.create()).addConverterFactory(GsonConverterFactory.create(new GsonBuilder().setLenient().create())).addCallAdapterFactory(RxJava2CallAdapterFactory.create()).build();
        }
        return (APIInterface_Server) retrofit.create(APIInterface_Server.class);
    }
}
