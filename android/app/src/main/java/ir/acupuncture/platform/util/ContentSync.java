package ir.acupuncture.platform.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import com.google.gson.Gson;
import ir.acupuncture.platform.Model.DataModel.ResponseModel;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.zip.GZIPInputStream;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Versioned catalog and resumable, checksum-addressed media stored in app-private storage. */
public final class ContentSync {
    private static final String ORIGIN = ir.persiscode.subscribebazaar.BuildConfig.MANA_API_ORIGIN;
    private static final String MAP = "mana_media_hashes_v1";
    private static final String PUBLIC = "mana_public_icons_v1";
    private static final String PREVIOUS = "mana_media_previous_v1";
    private static final String QUEUE = "mana_media_queue_v1";
    private static final String META = "mana_media_metadata_v1";
    private static final String MANIFEST = "mana_manifest_version_v1";
    private static final ExecutorService MEDIA = Executors.newSingleThreadExecutor();
    private static final ExecutorService CATALOG = Executors.newSingleThreadExecutor();
    private static final Gson JSON = new Gson();
    private static boolean downloading;
    private static boolean verified;

    private ContentSync() {}

    public interface Result {
        void finished(ResponseModel content, String version, String manifestVersion, Exception error);
    }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("prefs", Context.MODE_PRIVATE);
    }

    private static File dir(Context c) {
        File d = new File(c.getFilesDir(), "mana-media-v1");
        if (!d.isDirectory()) d.mkdirs();
        return d;
    }

    private static boolean tokenMatches(Context c, String token) {
        return !token.isEmpty() && token.equals(prefs(c).getString("access_token", ""));
    }

    private static HttpURLConnection connect(String path, String token) throws IOException {
        if (!path.startsWith("/v1/") || path.startsWith("//")) throw new IOException("Invalid path");
        HttpURLConnection conn = (HttpURLConnection) new URL(ORIGIN + path).openConnection();
        conn.setInstanceFollowRedirects(false);
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(30000);
        conn.setRequestProperty("Authorization", "Bearer " + token);
        conn.setRequestProperty("Accept-Encoding", "identity");
        return conn;
    }

    private static byte[] read(InputStream in, int limit) throws IOException {
        try (InputStream input = in; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[16384];
            for (int n; (n = input.read(buf)) != -1;) {
                if (out.size() + n > limit) throw new IOException("Response too large");
                out.write(buf, 0, n);
            }
            return out.toByteArray();
        }
    }

    private static String hash(byte[] bytes) throws Exception {
        return hex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }

    private static String hex(byte[] bytes) {
        StringBuilder s = new StringBuilder();
        for (byte b : bytes) s.append(String.format(java.util.Locale.US, "%02x", b & 255));
        return s.toString();
    }

    private static String fileHash(File file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream in = new FileInputStream(file)) {
            byte[] buf = new byte[16384];
            for (int n; (n = in.read(buf)) != -1;) digest.update(buf, 0, n);
        }
        return hex(digest.digest());
    }

    private static JSONObject object(String text) {
        try { return new JSONObject(text); } catch (Exception ignored) { return new JSONObject(); }
    }

    public static String manifestVersion(Context c) { return prefs(c).getString(MANIFEST, ""); }

    public static boolean hasCatalog(Context c) {
        return !prefs(c).getString("offline_content_version_v1", "").isEmpty();
    }

    public static int pendingImages(Context c) {
        return object(prefs(c).getString(QUEUE, "{}")).length();
    }

    /** Fetches text as one verified snapshot. The caller commits it to SQLite before accepting it. */
    public static void fetch(Context context, String expectedVersion, String cachedVersion, Result callback) {
        Context c = context.getApplicationContext();
        String token = prefs(c).getString("access_token", "");
        CATALOG.execute(() -> {
            ResponseModel content = null;
            String version = "", manifestVersion = "";
            Exception failure = null;
            try {
                JSONObject known = object(prefs(c).getString(MAP, "{}"));
                // Only advertise files that still exist.
                Iterator<String> keys = known.keys();
                while (keys.hasNext()) {
                    String id = keys.next();
                    String sha = known.optString(id);
                    if (!sha.matches("[a-f0-9]{64}") || !new File(dir(c), sha).isFile()) keys.remove();
                }
                // A full catalog can contain hundreds of images. Sending the
                // local hash map in a URL exceeds common HTTP header limits.
                // Compare the full manifest locally instead.
                HttpURLConnection manifest = connect("/v1/content/manifest", token);
                JSONObject data;
                try {
                    if (manifest.getResponseCode() != 200) throw new IOException("Manifest unavailable");
                    data = new JSONObject(new String(read(manifest.getInputStream(), 4 * 1024 * 1024), "UTF-8"));
                } finally { manifest.disconnect(); }
                JSONObject info = data.getJSONObject("content");
                version = info.getString("version");
                manifestVersion = data.getString("version");
                if (expectedVersion != null && !expectedVersion.isEmpty() && !expectedVersion.equals(version))
                    throw new IOException("Content changed");
                if (version.equals(cachedVersion)) {
                    // A media-only publication can reuse the committed SQLite snapshot.
                    content = new ResponseModel();
                } else {
                HttpURLConnection download = connect(info.getString("url"), token);
                byte[] compressed;
                try {
                    if (download.getResponseCode() != 200) throw new IOException("Content unavailable");
                    compressed = read(download.getInputStream(), 32 * 1024 * 1024);
                } finally { download.disconnect(); }
                if (compressed.length != info.getLong("size") || !hash(compressed).equals(info.getString("sha256")))
                    throw new IOException("Invalid content checksum");
                byte[] plain = read(new GZIPInputStream(new java.io.ByteArrayInputStream(compressed)), 64 * 1024 * 1024);
                JSONObject catalog = new JSONObject(new String(plain, "UTF-8"));
                unlockForEntitledUser(catalog);
                content = JSON.fromJson(catalog.toString(), ResponseModel.class);
                if (content == null || content.getMethods() == null || content.getMethods().isEmpty()
                        || !tokenMatches(c, token)) throw new IOException("Invalid content");
                }
                if (!tokenMatches(c, token)) throw new IOException("Account changed");
                // Keep the new manifest pending until the SQLite transaction succeeds.
                JSONObject pending = new JSONObject();
                JSONArray allImages = data.getJSONArray("images");
                JSONArray changed = new JSONArray(), removed = new JSONArray();
                JSONObject present = new JSONObject();
                for (int i = 0; i < allImages.length(); i++) {
                    JSONObject image = allImages.getJSONObject(i);
                    String id = image.getString("id"), sha = image.getString("sha256");
                    if (!id.matches("[a-f0-9]{32}") || !sha.matches("[a-f0-9]{64}"))
                        throw new IOException("Invalid media");
                    present.put(id, true);
                    if (!sha.equals(known.optString(id))) changed.put(image);
                }
                Iterator<String> localIds = known.keys();
                while (localIds.hasNext()) {
                    String id = localIds.next();
                    if (!present.has(id)) removed.put(id);
                }
                pending.put("known", known);
                pending.put("images", changed);
                pending.put("removed", removed);
                pending.put("version", manifestVersion);
                pending.put("token", token);
                prefs(c).edit().putString("mana_pending_manifest_v1", pending.toString()).commit();
            } catch (Exception e) { failure = e; }
            final ResponseModel result = content;
            final String v = version, m = manifestVersion;
            final Exception error = failure;
            new Handler(Looper.getMainLooper()).post(() -> callback.finished(result, v, m, error));
        });
    }

    // Existing screens use the premium flag to show purchase prompts. Only an
    // entitled snapshot enters the private database and it is cleared on expiry.
    private static void unlockForEntitledUser(Object node) throws JSONException {
        if (node instanceof JSONObject) {
            JSONObject obj = (JSONObject) node;
            if (obj.has("isPremium")) obj.put("isPremium", 0);
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) unlockForEntitledUser(obj.opt(keys.next()));
        } else if (node instanceof JSONArray) {
            JSONArray array = (JSONArray) node;
            for (int i = 0; i < array.length(); i++) unlockForEntitledUser(array.opt(i));
        }
    }

    /** Call only after the catalog transaction commits. */
    public static synchronized void accept(Context c, String version) throws Exception {
        JSONObject pending = object(prefs(c).getString("mana_pending_manifest_v1", "{}"));
        if (!version.equals(pending.optString("version")) || !tokenMatches(c, pending.optString("token")))
            throw new IOException("Account changed");
        JSONObject known = pending.getJSONObject("known");
        JSONArray removed = pending.getJSONArray("removed");
        for (int i = 0; i < removed.length(); i++) known.remove(removed.getString(i));
        JSONArray images = pending.getJSONArray("images");
        JSONObject queue = new JSONObject();
        JSONObject metadata = object(prefs(c).getString(META, "{}"));
        for (int i = 0; i < removed.length(); i++) metadata.remove(removed.getString(i));
        for (int i = 0; i < images.length(); i++) {
            JSONObject image = images.getJSONObject(i);
            String id = image.getString("id"), sha = image.getString("sha256");
            if (!id.matches("[a-f0-9]{32}") || !sha.matches("[a-f0-9]{64}")) throw new IOException("Invalid media");
            known.put(id, sha);
            queue.put(id, image);
            metadata.put(id, image);
        }
        JSONObject previous = object(prefs(c).getString(PREVIOUS, "{}"));
        JSONObject old = object(prefs(c).getString(MAP, "{}"));
        for (int i = 0; i < images.length(); i++) {
            String id = images.getJSONObject(i).getString("id");
            String oldHash = old.optString(id);
            // A previous manifest may already point at an unfinished download.
            // Keep the last complete file as the fallback until its replacement
            // is available, even when the same manifest is accepted again.
            if (oldHash.matches("[a-f0-9]{64}")) {
                File oldFile = new File(dir(c), oldHash);
                if (oldFile.isFile() && oldFile.length() > 0) previous.put(id, oldHash);
            }
        }
        for (int i = 0; i < removed.length(); i++) previous.remove(removed.getString(i));
        prefs(c).edit().putString(META, metadata.toString()).putString(PREVIOUS, previous.toString()).putString(MAP, known.toString()).putString(QUEUE, queue.toString())
                .putString(MANIFEST, version).remove("mana_pending_manifest_v1").commit();
        resume(c);
    }

    public static synchronized File find(Context c, String url) {
        String id = mediaId(url);
        if (id == null) return null;
        if (!SubscriptionAccess.isActive(c)) {
            String publicHash = object(prefs(c).getString(PUBLIC, "{}")).optString(id);
            if (!publicHash.matches("[a-f0-9]{64}")) return null;
            File icon = new File(dir(c), publicHash);
            return icon.isFile() ? icon : null;
        }
        String sha = object(prefs(c).getString(MAP, "{}")).optString(id);
        if (!sha.matches("[a-f0-9]{64}")) return null;
        File f = new File(dir(c), sha);
        if (f.isFile() && f.length() > 0) return f;
        String old = object(prefs(c).getString(PREVIOUS, "{}")).optString(id);
        if (!old.matches("[a-f0-9]{64}")) return null;
        File previous = new File(dir(c), old);
        return previous.isFile() && previous.length() > 0 ? previous : null;
    }

    /** Public method icons can be cached even without an active subscription. */
    public static void cachePublicIcons(Context context, ResponseModel catalog) {
        Context c = context.getApplicationContext();
        String token = prefs(c).getString("access_token", "");
        MEDIA.execute(() -> {
            try {
                for (ir.acupuncture.platform.Model.DataModel.Method method : catalog.getMethods()) {
                    String url = method.getIcon();
                    if (!supports(url) || !tokenMatches(c, token)) continue;
                    String id = url.substring(url.lastIndexOf('/') + 1);
                    HttpURLConnection conn = connect("/v1/media/" + id, token);
                    try {
                        if (conn.getResponseCode() != 200) continue;
                        String etag = conn.getHeaderField("ETag");
                        if (etag == null || !etag.matches("\"[a-f0-9]{64}\"")) continue;
                        String sha = etag.substring(1, 65);
                        File target = new File(dir(c), sha);
                        if (!target.isFile()) {
                            byte[] bytes = read(conn.getInputStream(), 20 * 1024 * 1024);
                            if (!sha.equals(hash(bytes))) continue;
                            File temp = new File(dir(c), sha + ".public.part");
                            try (FileOutputStream out = new FileOutputStream(temp)) { out.write(bytes); }
                            if (!temp.renameTo(target)) temp.delete();
                        }
                        synchronized (ContentSync.class) {
                            if (!tokenMatches(c, token)) return;
                            JSONObject icons = object(prefs(c).getString(PUBLIC, "{}"));
                            icons.put(id, sha);
                            prefs(c).edit().putString(PUBLIC, icons.toString()).commit();
                        }
                    } finally { conn.disconnect(); }
                }
            } catch (Exception e) { Log.w("ManaContent", "Public icon download interrupted"); }
        });
    }

    public static boolean supports(String url) {
        return mediaId(url) != null;
    }

    private static String mediaId(String value) {
        if (value == null) return null;
        try {
            URI uri = URI.create(value);
            if (!("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                    || uri.getHost() == null || uri.getRawQuery() != null || uri.getRawFragment() != null) return null;
            String path = uri.getPath();
            String prefix = "/v1/media/";
            if (path == null || !path.startsWith(prefix)) return null;
            String id = path.substring(prefix.length());
            return id.matches("[a-f0-9]{32}") ? id : null;
        } catch (IllegalArgumentException error) {
            return null;
        }
    }

    public static synchronized void resume(Context context) {
        Context c = context.getApplicationContext();
        String token = prefs(c).getString("access_token", "");
        if (downloading || !tokenMatches(c, token) || !SubscriptionAccess.isActive(c)) return;
        String batchVersion = manifestVersion(c);
        downloading = true;
        MEDIA.execute(() -> {
            try {
                verifyCachedImages(c, token);
                JSONObject queue = object(prefs(c).getString(QUEUE, "{}"));
                Iterator<String> ids = queue.keys();
                while (ids.hasNext()) {
                    String id = ids.next();
                    if (!tokenMatches(c, token) || !SubscriptionAccess.isActive(c)) break;
                    JSONObject image = queue.getJSONObject(id);
                    if (!downloadImage(c, token, id, image)) break;
                    synchronized (ContentSync.class) {
                        JSONObject latest = object(prefs(c).getString(QUEUE, "{}"));
                        JSONObject current = latest.optJSONObject(id);
                        if (current != null && current.optString("sha256").equals(image.optString("sha256"))) {
                            latest.remove(id);
                            prefs(c).edit().putString(QUEUE, latest.toString()).commit();
                        }
                    }
                }
                pruneImages(c, token);
            } catch (Exception e) {
                Log.w("ManaContent", "Media download interrupted");
            } finally {
                synchronized (ContentSync.class) {
                    downloading = false;
                    if (!batchVersion.equals(manifestVersion(c))) resume(c);
                }
            }
        });
    }

    private static void verifyCachedImages(Context c, String token) throws Exception {
        if (verified) return;
        JSONObject metadata = object(prefs(c).getString(META, "{}"));
        Iterator<String> ids = metadata.keys();
        while (ids.hasNext()) {
            String id = ids.next();
            JSONObject image = metadata.getJSONObject(id);
            String sha = image.getString("sha256");
            if (!sha.matches("[a-f0-9]{64}")) continue;
            File file = new File(dir(c), sha);
            if (file.isFile() && file.length() == image.getLong("size") && sha.equals(fileHash(file))) continue;
            synchronized (ContentSync.class) {
                if (!tokenMatches(c, token) || !SubscriptionAccess.isActive(c)) return;
                if (file.isFile()) file.delete();
                JSONObject queue = object(prefs(c).getString(QUEUE, "{}"));
                queue.put(id, image);
                prefs(c).edit().putString(QUEUE, queue.toString()).commit();
            }
        }
        verified = true;
    }

    private static synchronized void pruneImages(Context c, String token) {
        if (!tokenMatches(c, token) || !SubscriptionAccess.isActive(c) || pendingImages(c) != 0) return;
        JSONObject hashes = object(prefs(c).getString(MAP, "{}"));
        JSONObject publicHashes = object(prefs(c).getString(PUBLIC, "{}"));
        java.util.Set<String> retained = new java.util.HashSet<>();
        for (JSONObject map : new JSONObject[]{hashes, publicHashes}) {
            Iterator<String> keys = map.keys();
            while (keys.hasNext()) retained.add(map.optString(keys.next()));
        }
        File[] files = dir(c).listFiles();
        if (files != null) for (File file : files) {
            String name = file.getName();
            if (name.matches("[a-f0-9]{64}") && !retained.contains(name)) file.delete();
            if (name.matches("[a-f0-9]{64}\\.part")) file.delete();
        }
        prefs(c).edit().remove(PREVIOUS).commit();
    }

    private static boolean downloadImage(Context c, String token, String id, JSONObject image) throws Exception {
        String sha = image.getString("sha256");
        long size = image.getLong("size");
        if (!id.matches("[a-f0-9]{32}") || !sha.matches("[a-f0-9]{64}") || size <= 0 || size > 20L * 1024 * 1024)
            throw new IOException("Invalid media metadata");
        File target = new File(dir(c), sha), part = new File(dir(c), sha + ".part");
        if (target.isFile() && target.length() == size && sha.equals(fileHash(target))) return true;
        long offset = part.isFile() ? part.length() : 0;
        if (offset >= size) {
            if (offset == size && sha.equals(fileHash(part))) {
                synchronized (ContentSync.class) {
                    return tokenMatches(c, token) && SubscriptionAccess.isActive(c) && part.renameTo(target);
                }
            }
            if (!part.delete()) throw new IOException("Cannot reset download");
            offset = 0;
        }
        HttpURLConnection conn = connect("/v1/media/" + id, token);
        if (offset > 0) {
            conn.setRequestProperty("Range", "bytes=" + offset + "-");
            conn.setRequestProperty("If-Range", "\"" + sha + "\"");
        }
        try {
            int status = conn.getResponseCode();
            if (status == 200) offset = 0;
            else if (status != 206 || conn.getHeaderField("Content-Range") == null
                    || !conn.getHeaderField("Content-Range").startsWith("bytes " + offset + "-"))
                return false;
            try (InputStream in = conn.getInputStream(); FileOutputStream out = new FileOutputStream(part, offset > 0)) {
                byte[] buf = new byte[16384];
                long total = offset;
                for (int n; (n = in.read(buf)) != -1;) {
                    if (!tokenMatches(c, token) || !SubscriptionAccess.isActive(c)) return false;
                    total += n;
                    if (total > size) throw new IOException("Media too large");
                    out.write(buf, 0, n);
                }
            }
            if (part.length() != size) return false;
            if (!sha.equals(fileHash(part))) { part.delete(); return false; }
            synchronized (ContentSync.class) {
                if (!tokenMatches(c, token) || !SubscriptionAccess.isActive(c)) return false;
                return part.renameTo(target);
            }
        } finally { conn.disconnect(); }
    }

    public static synchronized void clear(Context c) {
        verified = false;
        prefs(c).edit().remove(MAP).remove(PUBLIC).remove(PREVIOUS).remove(QUEUE).remove(META).remove(MANIFEST).remove("mana_pending_manifest_v1").commit();
        File[] files = dir(c).listFiles();
        if (files != null) for (File file : files) file.delete();
    }
}
