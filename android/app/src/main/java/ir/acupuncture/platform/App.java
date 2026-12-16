package ir.acupuncture.platform;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.BroadcastReceiver;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ComponentName;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Build;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkRequest;
import android.view.LayoutInflater;
import android.view.WindowManager;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.multidex.MultiDex;
import androidx.multidex.MultiDexApplication;
import com.google.firebase.analytics.FirebaseAnalytics;
import ir.acupuncture.platform.util.OfflineImages;
import ir.acupuncture.platform.util.ContentSync;
import ir.acupuncture.platform.util.SubscriptionAccess;
import android.os.Handler;
import android.os.Looper;
import ir.acupuncture.platform.util.ProtectedImage;
import com.bumptech.glide.Glide;
import java.io.InputStream;

/* JADX INFO: loaded from: classes.dex */
public class App extends MultiDexApplication {
    private final Handler expiryHandler = new Handler(Looper.getMainLooper());
    private Runnable expiryCheck;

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
        Glide.get(this).getRegistry().append(ProtectedImage.Model.class, InputStream.class,
                new ProtectedImage.Factory(this));
        registerOfflineDownloadResume();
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
            @Override public void onActivityResumed(Activity activity) {
                currentActivity = activity;
                expiryHandler.removeCallbacksAndMessages(null);
                if (activity instanceof ir.acupuncture.platform.Activity.Splash_Activity) return;
                SharedPreferences prefs = getSharedPreferences("prefs", MODE_PRIVATE);
                if (!prefs.contains("offline_content_owner_v2")) return;
                expiryCheck = () -> {
                    if (activity.isFinishing()) return;
                    if (SubscriptionAccess.isActive(App.this)) {
                        expiryHandler.postDelayed(expiryCheck, SubscriptionAccess.remainingMillis(App.this) + 100);
                        return;
                    }
                    if (!SubscriptionAccess.hasTrustedClock(App.this)) {
                        Intent intent = new Intent(activity, ir.acupuncture.platform.Activity.Splash_Activity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        activity.startActivity(intent);
                        return;
                    }
                    boolean tokenExpired = SubscriptionAccess.isTokenExpired(App.this);
                    SubscriptionAccess.clear(App.this);
                    if (tokenExpired) prefs.edit().remove("access_token").remove("phone_number").commit();
                    new ir.acupuncture.platform.database.DBHelper(App.this).clear_All_Table();
                    prefs.edit().remove("offline_content_owner_v2").remove("offline_content_version_v1")
                            .remove("mana_requested_content_version").commit();
                    Intent intent = new Intent(activity, ir.acupuncture.platform.Activity.Splash_Activity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    activity.startActivity(intent);
                };
                expiryHandler.post(expiryCheck);
                ContentSync.resume(App.this);
            }
            @Override public void onActivityPaused(Activity activity) {
                if (currentActivity == activity) currentActivity = null;
                expiryHandler.removeCallbacksAndMessages(null);
            }
            @Override public void onActivityStopped(Activity activity) { }
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) { }
            @Override public void onActivityDestroyed(Activity activity) { }
        });
        inflater = (LayoutInflater) getSystemService("layout_inflater");
        this.firebaseAnalytics = FirebaseAnalytics.getInstance(getApplicationContext());
    }

    private void registerOfflineDownloadResume() {
        ConnectivityManager manager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (manager == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            manager.registerNetworkCallback(new NetworkRequest.Builder().build(),
                    new ConnectivityManager.NetworkCallback() {
                        @Override public void onAvailable(Network network) {
                            ContentSync.resume(getApplicationContext());
                            OfflineImages.resume(getApplicationContext());
                            notifyOnlineActivity();
                        }
                    });
        } else {
            registerReceiver(new BroadcastReceiver() {
                @Override public void onReceive(Context context, Intent intent) {
                    if (intent != null && ConnectivityManager.CONNECTIVITY_ACTION.equals(intent.getAction())) {
                        ContentSync.resume(getApplicationContext());
                            OfflineImages.resume(getApplicationContext());
                        notifyOnlineActivity();
                    }
                }
            }, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
        }
    }

    private void notifyOnlineActivity() {
        expiryHandler.post(() -> {
            Activity activity = currentActivity;
            if (activity instanceof MainActivity && !activity.isFinishing())
                ((MainActivity) activity).refreshCachedContentVersion();
        });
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
