package ir.acupuncture.platform.util;

import android.content.Context;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.model.LazyHeaders;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import ir.acupuncture.platform.App;
import java.net.URI;

public final class ProtectedImage {
    private ProtectedImage() { }

    public static Object source(String value) {
        if (value == null) return null;
        try {
            URI uri = URI.create(value);
            String host = uri.getHost();
            if (!"https".equalsIgnoreCase(uri.getScheme())
                    || (!"mana-app.ir".equalsIgnoreCase(host) && !"www.mana-app.ir".equalsIgnoreCase(host))
                    || uri.getPath() == null || !uri.getPath().contains("/media/serve/")) return value;
            String token = App.context.getSharedPreferences("prefs", Context.MODE_PRIVATE).getString("access_token", "");
            if (token.isEmpty()) return value;
            return new GlideUrl(value, new LazyHeaders.Builder().addHeader("Authorization", "Bearer " + token).build());
        } catch (IllegalArgumentException error) {
            return value;
        }
    }

    public static RequestOptions noCache() {
        return new RequestOptions().diskCacheStrategy(DiskCacheStrategy.NONE).skipMemoryCache(true);
    }
}
