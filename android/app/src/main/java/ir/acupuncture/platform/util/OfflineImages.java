package ir.acupuncture.platform.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import com.google.gson.Gson;
import ir.acupuncture.platform.Model.DataModel.ResponseModel;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public final class OfflineImages {
    private static final String PENDING = "offline_image_urls";
    private static final String UNAVAILABLE = "offline_image_unavailable_urls";
    private static final Pattern URL = Pattern.compile(
            "https://(?:www\\.)?mana-app\\.ir/products/teb-soozani/media/serve/([a-f0-9]{32})");
    private static final ExecutorService QUEUE_WORKER = Executors.newSingleThreadExecutor();
    private static final ExecutorService DOWNLOAD_WORKERS = Executors.newFixedThreadPool(2);
    private static final Map<String, InFlightDownload> IN_FLIGHT = new HashMap<>();
    private static final OkHttpClient HTTP = new OkHttpClient.Builder()
            .followRedirects(false).followSslRedirects(false)
            .connectTimeout(15, TimeUnit.SECONDS).readTimeout(20, TimeUnit.SECONDS).build();
    private static int generation;
    private static int runningGeneration = -1;

    private OfflineImages() {}

    public static boolean supportsUrl(String url) {
        return url != null && URL.matcher(url).matches();
    }

    public static synchronized void schedule(Context context, ResponseModel content) {
        Set<String> urls = new HashSet<>();
        Set<String> referencedIds = new HashSet<>();
        Matcher matcher = URL.matcher(new Gson().toJson(content));
        while (matcher.find()) {
            String url = matcher.group();
            Matcher idMatcher = URL.matcher(url);
            if (!idMatcher.matches()) continue;
            referencedIds.add(idMatcher.group(1));
            File cached = fileFor(context, url);
            if ((cached == null || !cached.isFile() || cached.length() == 0)
                    && !prefs(context).getStringSet(UNAVAILABLE, new HashSet<>()).contains(url)) urls.add(url);
        }
        generation++;
        File[] files = directory(context).listFiles();
        if (files != null) {
            for (File file : files) {
                String name = file.getName();
                if (name.endsWith(".part") || (name.matches("[a-f0-9]{32}") && !referencedIds.contains(name))) {
                    file.delete();
                }
            }
        }
        prefs(context).edit().putStringSet(PENDING, urls).remove(UNAVAILABLE).apply();
        resume(context);
    }

    public static synchronized void resume(Context context) {
        Context app = context.getApplicationContext();
        Set<String> pending = new HashSet<>(prefs(app).getStringSet(PENDING, new HashSet<>()));
        String token = prefs(app).getString("access_token", "");
        if (pending.isEmpty() || token.isEmpty() || !SubscriptionAccess.isActive(app)
                || runningGeneration == generation) return;
        int batch = generation;
        List<String> ordered = new ArrayList<>(pending);
        runningGeneration = batch;
        QUEUE_WORKER.execute(() -> {
            try {
                for (String url : ordered) {
                    if (!isCurrent(app, batch, token)) break;
                    DownloadResult result = sharedDownload(app, batch, token, url);
                    if (!result.complete) break;
                    markDownloaded(app, batch, url);
                }
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
            } catch (ExecutionException error) {
                Log.w("ManaContent", "Offline image download failed");
            } finally {
                synchronized (OfflineImages.class) {
                    if (runningGeneration == batch) runningGeneration = -1;
                }
            }
        });
    }

    public static File find(Context context, String url) {
        if (!SubscriptionAccess.isActive(context)) return null;
        File file = fileFor(context, url);
        return file != null && file.isFile() && file.length() > 0 ? file : null;
    }

    /** Shares the queue's in-flight transfer with Glide's visible image request. */
    public static File fetchForDisplay(Context context, String url) {
        if (!supportsUrl(url) || !SubscriptionAccess.isActive(context)) return null;
        Context app = context.getApplicationContext();
        File cached = find(app, url);
        if (cached != null) return cached;
        String token = prefs(app).getString("access_token", "");
        if (token.isEmpty()) return null;
        int batch;
        synchronized (OfflineImages.class) { batch = generation; }
        try {
            DownloadResult result = sharedDownload(app, batch, token, url);
            if (result.complete) markDownloaded(app, batch, url);
            return result.file != null && result.file.isFile() && result.file.length() > 0
                    ? result.file : null;
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            return null;
        } catch (ExecutionException error) {
            Log.w("ManaContent", "Visible image download failed");
            return null;
        }
    }

    public static synchronized void clear(Context context) {
        generation++;
        prefs(context).edit().remove(PENDING).remove(UNAVAILABLE)
                .remove("offline_content_owner_v2").remove("offline_access_recheck_required").apply();
        File[] files = directory(context).listFiles();
        if (files != null) for (File file : files) file.delete();
    }

    private static DownloadResult sharedDownload(
            Context context, int batch, String token, String url)
            throws InterruptedException, ExecutionException {
        String imageId = imageId(url);
        while (isCurrent(context, batch, token)) {
            FutureTask<DownloadResult> task;
            boolean waitingForStaleRequest = false;
            synchronized (OfflineImages.class) {
                InFlightDownload existing = IN_FLIGHT.get(imageId);
                if (existing != null && existing.batch == batch && existing.token.equals(token)) {
                    task = existing.task;
                } else if (existing != null && !existing.task.isDone()) {
                    task = existing.task;
                    waitingForStaleRequest = true;
                } else {
                    task = new FutureTask<>(() -> download(context, batch, token, url));
                    IN_FLIGHT.put(imageId, new InFlightDownload(batch, token, task));
                    final FutureTask<DownloadResult> scheduled = task;
                    DOWNLOAD_WORKERS.execute(() -> {
                        try {
                            scheduled.run();
                        } finally {
                            synchronized (OfflineImages.class) {
                                InFlightDownload current = IN_FLIGHT.get(imageId);
                                if (current != null && current.task == scheduled) IN_FLIGHT.remove(imageId);
                            }
                        }
                    });
                }
            }
            DownloadResult result = task.get();
            if (waitingForStaleRequest) continue;
            return result;
        }
        return new DownloadResult(false, null);
    }

    private static DownloadResult download(Context context, int batch, String token, String url) {
        File target = fileFor(context, url);
        if (target == null) return new DownloadResult(true, null);
        if (target.isFile() && target.length() > 0) return new DownloadResult(true, target);
        File folder = target.getParentFile();
        if (!folder.isDirectory() && !folder.mkdirs()) return new DownloadResult(false, null);
        File temporary = new File(folder, target.getName() + ".part");
        Request request = new Request.Builder().url(url).header("Authorization", "Bearer " + token).build();
        for (int attempt = 0; attempt < 3; attempt++) {
            if (!isCurrent(context, batch, token)) return new DownloadResult(false, null);
            try (Response response = HTTP.newCall(request).execute()) {
                int status = response.code();
                if (status == 404) {
                    markUnavailable(context, batch, url);
                    return new DownloadResult(true, null);
                }
                if (status == 401 || status == 403) {
                    prefs(context).edit().putBoolean("offline_access_recheck_required", true).apply();
                    return new DownloadResult(false, null);
                }
                if (status == 429 || status >= 500) {
                    if (attempt == 2 || !waitBeforeRetry(response.header("Retry-After"), attempt, context, batch, token)) {
                        return new DownloadResult(false, null);
                    }
                    continue;
                }
                if (!response.isSuccessful()) {
                    markUnavailable(context, batch, url);
                    return new DownloadResult(true, null);
                }
                String mime = response.header("Content-Type", "");
                if (response.body() == null || !mime.startsWith("image/")) {
                    markUnavailable(context, batch, url);
                    return new DownloadResult(true, null);
                }
                long bytes = 0;
                long expected = response.body().contentLength();
                try (InputStream input = response.body().byteStream();
                        FileOutputStream output = new FileOutputStream(temporary)) {
                    byte[] buffer = new byte[16384];
                    for (int count; (count = input.read(buffer)) != -1;) {
                        bytes += count;
                        if (bytes > 20L * 1024 * 1024 || !isCurrent(context, batch, token)) {
                            return new DownloadResult(false, null);
                        }
                        output.write(buffer, 0, count);
                    }
                }
                if (bytes == 0 || (expected >= 0 && bytes != expected)) {
                    markUnavailable(context, batch, url);
                    return new DownloadResult(true, null);
                }
                synchronized (OfflineImages.class) {
                    if (!isCurrent(context, batch, token) || !temporary.renameTo(target)) {
                        return new DownloadResult(false, null);
                    }
                }
                return new DownloadResult(true, target);
            } catch (IOException error) {
                if (attempt == 2 || !waitBeforeRetry(null, attempt, context, batch, token)) {
                    Log.w("ManaContent", "Offline image download interrupted");
                    return new DownloadResult(false, null);
                }
            } finally {
                temporary.delete();
            }
        }
        return new DownloadResult(false, null);
    }

    private static boolean waitBeforeRetry(String retryAfter, int attempt,
            Context context, int batch, String token) {
        long delay = 1000L << attempt;
        if (retryAfter != null) {
            try {
                long seconds = Long.parseLong(retryAfter.trim());
                delay = Math.min(30L, Math.max(1L, seconds)) * 1000L;
            } catch (NumberFormatException ignored) { }
        }
        try {
            Thread.sleep(delay);
            return isCurrent(context, batch, token);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private static synchronized boolean isCurrent(Context context, int batch, String token) {
        return generation == batch && token.equals(prefs(context).getString("access_token", ""))
                && SubscriptionAccess.isActive(context);
    }

    private static synchronized void markDownloaded(Context context, int batch, String url) {
        if (generation != batch) return;
        SharedPreferences prefs = prefs(context);
        Set<String> urls = new HashSet<>(prefs.getStringSet(PENDING, new HashSet<>()));
        if (urls.remove(url)) prefs.edit().putStringSet(PENDING, urls).apply();
    }

    private static synchronized void markUnavailable(Context context, int batch, String url) {
        if (generation != batch) return;
        SharedPreferences prefs = prefs(context);
        Set<String> unavailable = new HashSet<>(prefs.getStringSet(UNAVAILABLE, new HashSet<>()));
        unavailable.add(url);
        prefs.edit().putStringSet(UNAVAILABLE, unavailable).apply();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("prefs", Context.MODE_PRIVATE);
    }

    private static File directory(Context context) {
        return new File(context.getFilesDir(), "mana-offline-images");
    }

    private static String imageId(String url) {
        Matcher matcher = URL.matcher(url);
        return matcher.matches() ? matcher.group(1) : url;
    }

    private static File fileFor(Context context, String url) {
        Matcher matcher = URL.matcher(url);
        return matcher.matches() ? new File(directory(context), matcher.group(1)) : null;
    }

    private static final class InFlightDownload {
        final int batch;
        final String token;
        final FutureTask<DownloadResult> task;
        InFlightDownload(int batch, String token, FutureTask<DownloadResult> task) {
            this.batch = batch;
            this.token = token;
            this.task = task;
        }
    }

    private static final class DownloadResult {
        final boolean complete;
        final File file;
        DownloadResult(boolean complete, File file) {
            this.complete = complete;
            this.file = file;
        }
    }
}
