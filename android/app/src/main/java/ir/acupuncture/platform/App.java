package ir.acupuncture.platform;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.multidex.MultiDex;
import androidx.multidex.MultiDexApplication;
import com.google.firebase.analytics.FirebaseAnalytics;

/* JADX INFO: loaded from: classes.dex */
public class App extends MultiDexApplication {
    private static final String PROPERTY_ID = "UA-89622148-1";
    private static final String PROPERTY_ID_PRO = "UA-89641705-1";
    public static volatile Context context;
    public static Activity currentActivity;
    public static LayoutInflater inflater;
    private static App instance;
    private String TAG = App.class.getSimpleName() + "LOG";
    SharedPreferences.Editor editor;
    FirebaseAnalytics firebaseAnalytics;
    SharedPreferences preferences;
    String zone_id;

    public static App getInstance() {
        if (instance == null) {
            synchronized (App.class) {
                if (instance == null) {
                    instance = new App();
                }
            }
        }
        return instance;
    }

    @Override // android.app.Application
    public void onCreate() {
        super.onCreate();
        instance = this;
        AppCompatDelegate.setDefaultNightMode(1);
        context = getApplicationContext();
        inflater = (LayoutInflater) getSystemService("layout_inflater");
        this.firebaseAnalytics = FirebaseAnalytics.getInstance(getApplicationContext());
    }

    @Override // androidx.multidex.MultiDexApplication, android.content.ContextWrapper
    protected void attachBaseContext(Context context2) {
        super.attachBaseContext(context2);
        MultiDex.install(this);
    }

    public void logEvent(String str, String[]... strArr) {
        Bundle bundle = new Bundle();
        int i = 1;
        int i2 = 0;
        for (String[] strArr2 : strArr) {
            try {
                bundle.putString(strArr2[i2], strArr2[i]);
                i2 += 2;
                i += 2;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        this.firebaseAnalytics.logEvent(str, bundle);
    }

    public static String getResourceString(int i) {
        return instance.getString(i);
    }
}
