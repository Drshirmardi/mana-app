package ir.acupuncture.platform;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ComponentName;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.WindowManager;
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
        SharedPreferences languagePreferences = getSharedPreferences("prefs", MODE_PRIVATE);
        updateLauncherLabel(this, languagePreferences.getString("lang", "en-US"));
        registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                activity.getWindow().setFlags(
                        WindowManager.LayoutParams.FLAG_SECURE,
                        WindowManager.LayoutParams.FLAG_SECURE);
            }

            @Override public void onActivityStarted(Activity activity) { }
            @Override public void onActivityResumed(Activity activity) { }
            @Override public void onActivityPaused(Activity activity) { }
            @Override public void onActivityStopped(Activity activity) { }
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) { }
            @Override public void onActivityDestroyed(Activity activity) { }
        });
        inflater = (LayoutInflater) getSystemService("layout_inflater");
        this.firebaseAnalytics = FirebaseAnalytics.getInstance(getApplicationContext());
    }

    public static void updateLauncherLabel(Context context, String language) {
        PackageManager packageManager = context.getPackageManager();
        ComponentName persianLauncher = new ComponentName(context, "ir.acupuncture.platform.LauncherFa");
        ComponentName englishLauncher = new ComponentName(context, "ir.acupuncture.platform.LauncherEn");
        boolean usePersian = language != null && language.toLowerCase(java.util.Locale.ROOT).startsWith("fa");
        packageManager.setComponentEnabledSetting(persianLauncher,
                usePersian ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED : PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP);
        packageManager.setComponentEnabledSetting(englishLauncher,
                usePersian ? PackageManager.COMPONENT_ENABLED_STATE_DISABLED : PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP);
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
