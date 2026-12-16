package ir.acupuncture.platform.util;

import android.content.Context;
import com.bumptech.glide.Priority;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.data.DataFetcher;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.model.ModelLoader;
import com.bumptech.glide.load.model.ModelLoaderFactory;
import com.bumptech.glide.load.model.MultiModelLoaderFactory;
import com.bumptech.glide.signature.ObjectKey;
import com.bumptech.glide.request.RequestOptions;
import ir.acupuncture.platform.App;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

public final class ProtectedImage {
    private ProtectedImage() { }

    public static Object source(String value) {
        if (ContentSync.supports(value)) return ContentSync.find(App.context, value);
        if (value == null || !OfflineImages.supportsUrl(value)) return value;
        File local = OfflineImages.find(App.context, value);
        return local;
    }

    public static RequestOptions noCache() {
        return new RequestOptions().diskCacheStrategy(DiskCacheStrategy.NONE).skipMemoryCache(true);
    }

    public static final class Model {
        public final String url;
        public Model(String url) { this.url = url; }
        @Override public boolean equals(Object other) {
            return other instanceof Model && url.equals(((Model) other).url);
        }
        @Override public int hashCode() { return url.hashCode(); }
    }

    public static final class Factory implements ModelLoaderFactory<Model, InputStream> {
        private final Context context;
        public Factory(Context context) { this.context = context.getApplicationContext(); }
        @Override public ModelLoader<Model, InputStream> build(MultiModelLoaderFactory ignored) {
            return new Loader(context);
        }
        @Override public void teardown() { }
    }

    private static final class Loader implements ModelLoader<Model, InputStream> {
        private final Context context;
        Loader(Context context) { this.context = context; }
        @Override public boolean handles(Model model) { return OfflineImages.supportsUrl(model.url); }
        @Override public LoadData<InputStream> buildLoadData(
                Model model, int width, int height, com.bumptech.glide.load.Options options) {
            return new LoadData<>(new ObjectKey(model.url), new Fetcher(context, model.url));
        }
    }

    private static final class Fetcher implements DataFetcher<InputStream> {
        private final Context context;
        private final String url;
        private volatile boolean cancelled;
        private InputStream input;
        Fetcher(Context context, String url) { this.context = context; this.url = url; }
        @Override public void loadData(Priority priority, DataCallback<? super InputStream> callback) {
            if (cancelled) return;
            File file = OfflineImages.fetchForDisplay(context, url);
            if (cancelled) return;
            if (file == null) {
                callback.onLoadFailed(new IOException("Protected image unavailable"));
                return;
            }
            try {
                input = new FileInputStream(file);
                callback.onDataReady(input);
            } catch (IOException error) {
                callback.onLoadFailed(error);
            }
        }
        @Override public void cleanup() {
            if (input != null) {
                try { input.close(); } catch (IOException ignored) { }
                input = null;
            }
        }
        @Override public void cancel() { cancelled = true; }
        @Override public Class<InputStream> getDataClass() { return InputStream.class; }
        @Override public DataSource getDataSource() { return DataSource.LOCAL; }
    }
}
