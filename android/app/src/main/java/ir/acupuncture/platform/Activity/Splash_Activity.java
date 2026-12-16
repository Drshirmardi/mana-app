package ir.acupuncture.platform.Activity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.lifecycle.ViewModelProviders;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import io.reactivex.android.schedulers.AndroidSchedulers;
import ir.acupuncture.platform.Interface.APIInterface_Server;
import ir.acupuncture.platform.MainActivity;
import ir.acupuncture.platform.Model.DataModel.Method;
import ir.acupuncture.platform.Model.DataModel.PsychotypeCat;
import ir.acupuncture.platform.Model.DataModel.PsychoPain;
import ir.acupuncture.platform.Model.DataModel.ResponseModel;
import ir.acupuncture.platform.Model.DataModel.TangCat;
import ir.acupuncture.platform.Model.DataModel.Diverjent.DiverjentPain;
import ir.acupuncture.platform.Model.DataModel.Shoutcut_Disharmoni.ShortcutExtraPain;
import ir.acupuncture.platform.Model.Login.PlanAccess;
import ir.acupuncture.platform.ViewModel.MainViewModel;
import ir.acupuncture.platform.database.DBHelper;
import ir.acupuncture.platform.service.APIClient_Server;
import ir.acupuncture.platform.util.Netconnection;
import ir.acupuncture.platform.util.ContentSync;
import ir.acupuncture.platform.util.OfflineImages;
import ir.acupuncture.platform.util.SubscriptionAccess;
import ir.persiscode.subscribebazaar.R;
import java.util.HashSet;
import java.util.Set;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Splash_Activity extends AppCompatActivity {
    private static final String CONTENT_OWNER = "offline_content_owner_v2";
    private static final String CONTENT_VERSION = "offline_content_version_v1";
    private DBHelper db;
    private SharedPreferences prefs;
    private APIInterface_Server api;
    private Disposable sync;
    private TextView message;
    private Button retry;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_splash);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        db = new DBHelper(this);
        prefs = getSharedPreferences("prefs", MODE_PRIVATE);
        api = APIClient_Server.getAPIService();
        message = findViewById(R.id.txt_update);
        retry = findViewById(R.id.try_again);
        retry.setText(R.string.try_again);
        retry.setOnClickListener(v -> load());
        TextView title = findViewById(R.id.txt_splash);
        MainViewModel model = ViewModelProviders.of(this).get(MainViewModel.class);
        if ("fa".equals(model.GetLanguage_Slcted())) model.Iransans_Regular(this, title);
        else model.Product_Regular(this, title);
        load();
    }

    private void load() {
        retry.setVisibility(View.GONE);
        message.setVisibility(View.GONE);
        // The database and preferences are separate stores. Recover the
        // committed version if the process stopped between their writes.
        if (SubscriptionAccess.isActive(this)) {
            String[] state = db.getCommittedContentState();
            String account = prefs.getString("phone_number", "");
            if (state != null && !account.isEmpty() && account.equals(state[0])) {
                prefs.edit().putString(CONTENT_OWNER, state[0]).putString(CONTENT_VERSION, state[1]).commit();
            }
        }
        if (prefs.getString("access_token", "").isEmpty()) {
            requireLogin();
            return;
        }
        if (SubscriptionAccess.isTokenExpired(this)) {
            requireLogin();
            return;
        }
        if (SubscriptionAccess.getRemainingDays(this) == 0) discardContent();
        if (hasOfflineContent(this) && !getIntent().getBooleanExtra("force_content_refresh", false)) {
            openHome();
            ContentSync.resume(getApplicationContext());
            return;
        }
        if (!Netconnection.isOnline(this)) {
            if (hasOfflineContent(this)) {
                openHome();
            } else if (requiresOnlineRevalidation(this) || SubscriptionAccess.isActive(this)) {
                showSyncError();
            } else {
                openHome();
            }
            return;
        }
        SubscriptionAccess.enqueueAccessStatus(this, api, new Callback<PlanAccess>() {
            @Override public void onResponse(Call<PlanAccess> call, Response<PlanAccess> response) {
                if (isFinishing() || call.isCanceled()) return;
                PlanAccess access = response.body();
                if (response.code() == 401) {
                    requireLogin();
                } else if (!response.isSuccessful() || access == null || !"success".equals(access.getStatus())) {
                    useSavedContent();
                } else if (access.isActive()) {
                    ViewModelProviders.of(Splash_Activity.this).get(MainViewModel.class)
                            .Clear_Legacy_Purchase_State(Splash_Activity.this);
                    SubscriptionAccess.save(Splash_Activity.this, access.getStartsAt(),
                            access.getExpiresAt(), access.getServerNow(), access.getTokenExpiresAt());
                    if (hasOfflineContent(Splash_Activity.this)) {
                        prefs.edit().putString("mana_requested_content_version", access.getContentVersion()).apply();
                        String serverVersion = access.getContentVersion();
                        String savedVersion = prefs.getString(CONTENT_VERSION, "");
                        if (serverVersion == null || serverVersion.isEmpty()
                                || (serverVersion.equals(savedVersion)
                                    && String.valueOf(access.getManifestVersion()).equals(ContentSync.manifestVersion(Splash_Activity.this)))) {
                            ContentSync.resume(Splash_Activity.this);
                            openHome();
                        } else {
                            download(true);
                        }
                    } else {
                        prefs.edit().putString("mana_requested_content_version", access.getContentVersion()).apply();
                        download(true);
                    }
                } else {
                    if (SubscriptionAccess.isActive(Splash_Activity.this)
                            || prefs.contains(CONTENT_OWNER)
                            || db.isAvailableRow_CATEGORY()) discardContent();
                    download(false);
                }
            }

            @Override public void onFailure(Call<PlanAccess> call, Throwable error) {
                if (!call.isCanceled() && !isFinishing()) useSavedContent();
            }
        });
    }

    private static final java.util.concurrent.ExecutorService IMPORT =
            java.util.concurrent.Executors.newSingleThreadExecutor();
    private static boolean refreshing;
    private static boolean refreshingPublic;

    public static synchronized void refreshPublicInBackground(Context context, Runnable completed) {
        if (refreshingPublic) return;
        Context app = context.getApplicationContext();
        SharedPreferences prefs = app.getSharedPreferences("prefs", MODE_PRIVATE);
        String token = prefs.getString("access_token", "");
        refreshingPublic = true;
        IMPORT.execute(() -> {
            boolean success = false;
            try {
                ResponseModel response = APIClient_Server.getAPIService().getPublicCatalog().blockingFirst();
                synchronized (ContentSync.class) {
                    if (token.isEmpty() || !token.equals(prefs.getString("access_token", ""))
                            || SubscriptionAccess.hasCachedEntitlement(app) || prefs.contains(CONTENT_OWNER)
                            || response == null || response.getMethods() == null || response.getMethods().isEmpty())
                        throw new IllegalStateException();
                    DBHelper database = new DBHelper(app);
                    database.replaceContent(() -> importRows(database, response, false));
                    prefs.edit().putBoolean("mana_public_catalog_v1", true).commit();
                    ContentSync.cachePublicIcons(app, response);
                    success = true;
                }
            } catch (Exception e) {
                Log.w("ManaContent", "Public catalog refresh interrupted");
            } finally {
                synchronized (Splash_Activity.class) { refreshingPublic = false; }
            }
            if (success && completed != null)
                new android.os.Handler(android.os.Looper.getMainLooper()).post(completed);
        });
    }

    /** Refresh independently of the visible screen and preserve the last committed catalog. */
    public static synchronized void refreshInBackground(Context context, String expected, Runnable completed) {
        if (refreshing) return;
        Context app = context.getApplicationContext();
        SharedPreferences prefs = app.getSharedPreferences("prefs", MODE_PRIVATE);
        String token = prefs.getString("access_token", "");
        String account = prefs.getString("phone_number", "");
        String cached = prefs.getString(CONTENT_VERSION, "");
        refreshing = true;
        ContentSync.fetch(app, expected, cached, (response, version, manifest, error) -> {
            if (error != null || response == null) {
                synchronized (Splash_Activity.class) { refreshing = false; }
                return;
            }
            IMPORT.execute(() -> {
                boolean success = false;
                try {
                    synchronized (ContentSync.class) {
                        if (!token.equals(prefs.getString("access_token", ""))
                                || !account.equals(prefs.getString("phone_number", ""))
                                || !SubscriptionAccess.isActive(app)) throw new IllegalStateException();
                        DBHelper database = new DBHelper(app);
                        if (!version.equals(cached)) database.replaceContent(() -> importRows(database, response, true), account, version);
                        ContentSync.accept(app, manifest);
                        prefs.edit().putString(CONTENT_OWNER, account).putString(CONTENT_VERSION, version).commit();
                        success = true;
                    }
                } catch (Exception e) {
                    Log.w("ManaContent", "Catalog import interrupted");
                } finally {
                    synchronized (Splash_Activity.class) { refreshing = false; }
                }
                if (success && completed != null)
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(completed);
            });
        });
    }

    private void download(boolean fullContent) {
        openHome();
    }

    private void importRows(ResponseModel response, boolean fullContent) {
        importRows(db, response, fullContent);
    }

    private static void importRows(DBHelper db, ResponseModel response, boolean fullContent) {
        if (!fullContent) for (Method method : response.getMethods()) method.setIsPremium("1");
        db.AddMethod(response.getMethods());
        if (!fullContent) return;
        Set<String> details = new HashSet<>();
        for (Method method : response.getMethods()) {
            if (method.getTangCats() != null) {
                db.AddCategory(method.getTangCats());
                for (TangCat category : method.getTangCats()) {
                    if (category.getTangPains() != null) db.AddPain(category.getTangPains());
                }
            }
            if (method.getPsychotypeCats() != null) {
                db.AddPsychoType(method.getPsychotypeCats());
                for (PsychotypeCat category : method.getPsychotypeCats()) {
                    if (category.getPsychoPains() == null) continue;
                    db.AddPsychoPains(category.getPsychoPains());
                    for (PsychoPain pain : category.getPsychoPains()) db.AddTreatment(pain.getTreatment());
                }
            }
            if (method.getDiverjentPains() != null) {
                db.AddDiverJentPains(method.getDiverjentPains());
                for (DiverjentPain pain : method.getDiverjentPains()) {
                    if (pain.getDiverjentDetails() != null && details.add("diver:" + pain.getDiverjentDetails().getId())) {
                        db.AddDiverjent(pain.getDiverjentDetails());
                    }
                }
            }
            if (method.getShortcutExtraPains() != null) {
                db.Add_ShortcutExtra_Pain(method.getShortcutExtraPains());
                for (ShortcutExtraPain pain : method.getShortcutExtraPains()) {
                    if (pain.getShortcutDetails() != null && details.add("shortcut:" + pain.getShortcutDetails().getId())) {
                        db.AddShortcutDetails(pain.getShortcutDetails());
                    }
                }
            }
            if (method.getDisharmonyPains() != null) db.AddDisharmony(method.getDisharmonyPains());
        }
    }

    public static boolean requiresOnlineRevalidation(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("prefs", MODE_PRIVATE);
        boolean hasPrivateCache = prefs.contains(CONTENT_OWNER);
        return !SubscriptionAccess.isActive(context)
                && (hasPrivateCache || SubscriptionAccess.hasCachedEntitlement(context));
    }

    public static boolean hasOfflineContent(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("prefs", MODE_PRIVATE);
        String account = prefs.getString("phone_number", "");
        return !prefs.getString("access_token", "").isEmpty()
                && !account.isEmpty() && account.equals(prefs.getString(CONTENT_OWNER, ""))
                && SubscriptionAccess.isActive(context);
    }

    private void useSavedContent() {
        if (hasOfflineContent(this)) {
            ContentSync.resume(this);
            openHome();
        } else if (requiresOnlineRevalidation(this) || SubscriptionAccess.isActive(this)) {
            showSyncError();
        } else {
            openHome();
        }
    }

    private void showSyncError() {
        message.setText(R.string.content_sync_error);
        message.setVisibility(View.VISIBLE);
        retry.setVisibility(View.VISIBLE);
    }

    private void discardContent() {
        SubscriptionAccess.clear(this);
        ContentSync.clear(this);
        db.clear_All_Table();
        prefs.edit().remove(CONTENT_VERSION).remove(CONTENT_OWNER).remove("mana_requested_content_version").apply();
    }

    private void requireLogin() {
        discardContent();
        ViewModelProviders.of(this).get(MainViewModel.class).Clear_Legacy_Purchase_State(this);
        prefs.edit().remove("access_token").remove("phone_number").apply();
        startActivity(new Intent(this, ir.acupuncture.platform.Activity.UserLogin.SignUp_Activity.class));
        finish();
    }

    private void openHome() {
        if (isFinishing()) return;
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    @Override protected void onDestroy() {
        if (sync != null) sync.dispose();
        super.onDestroy();
    }
}
