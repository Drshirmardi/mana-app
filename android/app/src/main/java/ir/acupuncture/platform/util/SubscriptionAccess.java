package ir.acupuncture.platform.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import ir.acupuncture.platform.Interface.APIInterface_Server;
import ir.acupuncture.platform.Model.Login.PlanAccess;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.TimeZone;

/** UI cache of the server entitlement, used to unlock already-downloaded records. */
public final class SubscriptionAccess {
    private static final long MILLIS_PER_DAY = 24L * 60L * 60L * 1000L;
    private static final String PREFS = "prefs";
    private static final String STARTS_AT = "subscription_starts_at_ms";
    private static final String EXPIRES_AT = "subscription_expires_at_ms";
    private static final String SERVER_TIME = "subscription_server_time_ms";
    private static final String BOOT = "subscription_boot_count";
    private static final String WALL = "subscription_wall_at";
    private static final String TOKEN_OWNER = "subscription_token_owner";
    private static final String TOKEN_EXPIRY = "subscription_token_expiry_ms";
    private static final String ELAPSED_AT = "subscription_elapsed_at_ms";
    private static final Object ACCESS_LOCK = new Object();
    private static final List<Callback<PlanAccess>> ACCESS_LISTENERS = new ArrayList<>();
    private static Call<PlanAccess> accessCall;
    private static String accessToken;

    private SubscriptionAccess() { }

    public static void save(Context context, String startsAt, String expiresAt, String serverNow) {
        save(context, startsAt, expiresAt, serverNow, null);
    }

    public static void save(Context context, String startsAt, String expiresAt, String serverNow, String tokenExpiresAt) {
        long start = parseUtc(startsAt);
        long expiry = parseUtc(expiresAt);
        long server = parseUtc(serverNow);
        if (start <= 0 || expiry <= start || server <= 0) {
            return;
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString(TOKEN_OWNER, context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("access_token", ""))
                .putLong(STARTS_AT, start)
                .putLong(EXPIRES_AT, expiry)
                .putLong(SERVER_TIME, server)
                .putLong(ELAPSED_AT, SystemClock.elapsedRealtime())
                .putInt(BOOT, bootCount(context))
                .putLong(WALL, System.currentTimeMillis())
                .putLong(TOKEN_EXPIRY, tokenExpiresAt == null
                        ? context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong(TOKEN_EXPIRY, 0) : parseUtc(tokenExpiresAt))
                .apply();
    }

    public static void clear(Context context) {
        cancelAccessStatus();
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .remove(STARTS_AT).remove(EXPIRES_AT).remove(SERVER_TIME).remove(ELAPSED_AT).remove(TOKEN_EXPIRY).remove(TOKEN_OWNER).remove(BOOT).remove(WALL).apply();
        ContentSync.clear(context);
        OfflineImages.clear(context);
    }

    public static void enqueueAccessStatus(
            Context context, APIInterface_Server api, Callback<PlanAccess> listener) {
        Context app = context.getApplicationContext();
        String token = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString("access_token", "");
        Call<PlanAccess> call;
        synchronized (ACCESS_LOCK) {
            if (accessCall != null && token.equals(accessToken)) {
                ACCESS_LISTENERS.add(listener);
                return;
            }
            if (accessCall != null) accessCall.cancel();
            ACCESS_LISTENERS.clear();
            accessToken = token;
            accessCall = api.getAccessStatus();
            call = accessCall;
            ACCESS_LISTENERS.add(listener);
        }
        call.enqueue(new Callback<PlanAccess>() {
            @Override public void onResponse(Call<PlanAccess> completed, Response<PlanAccess> response) {
                List<Callback<PlanAccess>> listeners = takeListeners(completed);
                if (listeners == null || !token.equals(app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                        .getString("access_token", ""))) return;
                for (Callback<PlanAccess> callback : listeners) callback.onResponse(completed, response);
            }

            @Override public void onFailure(Call<PlanAccess> completed, Throwable error) {
                List<Callback<PlanAccess>> listeners = takeListeners(completed);
                if (listeners == null || !token.equals(app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                        .getString("access_token", ""))) return;
                for (Callback<PlanAccess> callback : listeners) callback.onFailure(completed, error);
            }
        });
    }

    private static List<Callback<PlanAccess>> takeListeners(Call<PlanAccess> completed) {
        synchronized (ACCESS_LOCK) {
            if (accessCall != completed) return null;
            List<Callback<PlanAccess>> listeners = new ArrayList<>(ACCESS_LISTENERS);
            ACCESS_LISTENERS.clear();
            accessCall = null;
            accessToken = null;
            return listeners;
        }
    }

    private static void cancelAccessStatus() {
        synchronized (ACCESS_LOCK) {
            if (accessCall != null) accessCall.cancel();
            accessCall = null;
            accessToken = null;
            ACCESS_LISTENERS.clear();
        }
    }

    /** True when a previously confirmed entitlement exists, even if its elapsed clock is untrusted. */
    public static boolean hasCachedEntitlement(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long start = prefs.getLong(STARTS_AT, 0);
        long expiry = prefs.getLong(EXPIRES_AT, 0);
        return start > 0 && expiry > start;
    }

    public static boolean isActive(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long start = prefs.getLong(STARTS_AT, 0);
        long expiry = prefs.getLong(EXPIRES_AT, 0);
        long serverTime = prefs.getLong(SERVER_TIME, 0);
        long elapsedAt = prefs.getLong(ELAPSED_AT, 0);
        if (start <= 0 || expiry <= start || serverTime <= 0 || elapsedAt <= 0) return false;

        long trustedNow = trustedNow(context, serverTime, elapsedAt);
        String token = prefs.getString("access_token", "");
        if (token.isEmpty() || !token.equals(prefs.getString(TOKEN_OWNER, ""))) return false;
        long tokenExpiry = prefs.getLong(TOKEN_EXPIRY, 0);
        return tokenExpiry > 0 && trustedNow >= start && trustedNow < Math.min(expiry, tokenExpiry);
    }

    /** Returns -1 if no trusted expiry is cached, 0 if expired, otherwise rounded-up days remaining. */
    public static long getRemainingDays(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long start = prefs.getLong(STARTS_AT, 0);
        long expiry = prefs.getLong(EXPIRES_AT, 0);
        long serverTime = prefs.getLong(SERVER_TIME, 0);
        long elapsedAt = prefs.getLong(ELAPSED_AT, 0);
        if (start <= 0 || expiry <= start || serverTime <= 0 || elapsedAt <= 0) return -1;

        long trustedNow = trustedNow(context, serverTime, elapsedAt);
        if (trustedNow < 0) return -1;
        long tokenExpiry = prefs.getLong(TOKEN_EXPIRY, 0);
        if (tokenExpiry <= 0) return -1;
        long remaining = Math.min(expiry, tokenExpiry) - trustedNow;
        if (remaining <= 0) return 0;
        return (remaining / MILLIS_PER_DAY) + (remaining % MILLIS_PER_DAY == 0 ? 0 : 1);
    }

    public static boolean isTokenExpired(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String token = prefs.getString("access_token", "");
        long expiry = prefs.getLong(TOKEN_EXPIRY, 0);
        if (token.isEmpty() || !token.equals(prefs.getString(TOKEN_OWNER, "")) || expiry <= 0) return false;
        long now = trustedNow(context, prefs.getLong(SERVER_TIME, 0), prefs.getLong(ELAPSED_AT, 0));
        return now >= expiry;
    }

    /** Milliseconds until the earlier of the token and subscription expiries. */
    public static long remainingMillis(Context context) {
        if (!isActive(context)) return 0;
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long now = trustedNow(context, prefs.getLong(SERVER_TIME, 0), prefs.getLong(ELAPSED_AT, 0));
        return Math.max(0, Math.min(prefs.getLong(EXPIRES_AT, 0), prefs.getLong(TOKEN_EXPIRY, 0)) - now);
    }

    private static int bootCount(Context context) {
        if (android.os.Build.VERSION.SDK_INT < 24) return -1;
        try {
            return android.provider.Settings.Global.getInt(context.getContentResolver(), "boot_count", -1);
        } catch (RuntimeException ignored) { return -1; }
    }

    private static long trustedNow(Context context, long serverTime, long elapsedAt) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        int boot = prefs.getInt(BOOT, -1), currentBoot = bootCount(context);
        long elapsedNow = SystemClock.elapsedRealtime();
        boolean rebooted = boot >= 0 && currentBoot >= 0 && boot != currentBoot;
        if (elapsedNow < elapsedAt) rebooted = true;
        if (rebooted) return -1;
        long now = serverTime + elapsedNow - elapsedAt;
        if (boot < 0 || currentBoot < 0) {
            // Older devices lack a boot counter. Reject clock rollback and
            // conservatively account for time spent powered off.
            long wallAt = prefs.getLong(WALL, 0), wallNow = System.currentTimeMillis();
            if (wallAt <= 0 || wallNow < wallAt) return -1;
            now = Math.max(now, serverTime + wallNow - wallAt);
        }
        return now;
    }

    public static boolean hasTrustedClock(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long server = prefs.getLong(SERVER_TIME, 0), elapsed = prefs.getLong(ELAPSED_AT, 0);
        return server > 0 && elapsed > 0 && trustedNow(context, server, elapsed) >= 0;
    }

    private static long parseUtc(String value) {
        if (value == null || value.isEmpty()) return 0;
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        try {
            return format.parse(value).getTime();
        } catch (ParseException error) {
            return 0;
        }
    }
}
