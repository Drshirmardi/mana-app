package ir.acupuncture.platform.service;

import com.google.gson.GsonBuilder;
import ir.acupuncture.platform.Interface.APIInterface_Server;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;

/* JADX INFO: loaded from: classes2.dex */
public class APIClient_Server {
    public static final String BASE_URL = "https://www.mana-app.ir/products/teb-soozani/";
    private static Retrofit retrofit;

    public static APIInterface_Server getAPIService() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder().baseUrl(BASE_URL).addConverterFactory(ScalarsConverterFactory.create()).addConverterFactory(GsonConverterFactory.create(new GsonBuilder().setLenient().create())).addCallAdapterFactory(RxJava2CallAdapterFactory.create()).build();
        }
        return (APIInterface_Server) retrofit.create(APIInterface_Server.class);
    }
}
