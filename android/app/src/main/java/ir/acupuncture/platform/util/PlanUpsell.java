package ir.acupuncture.platform.util;

import android.app.Activity;
import android.widget.Toast;

public final class PlanUpsell {
    private PlanUpsell() { }
    public static void show(Activity activity) {
        Toast.makeText(activity, "برای دسترسی کامل، اشتراک یک‌سالهٔ کل برنامه لازم است. خرید آنلاین فعلاً فعال نیست.", Toast.LENGTH_LONG).show();
    }
}
