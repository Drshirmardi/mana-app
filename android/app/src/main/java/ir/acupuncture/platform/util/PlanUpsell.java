package ir.acupuncture.platform.util;

import android.app.Activity;
import android.content.Intent;
import ir.acupuncture.platform.Activity.SubscriptionActivity;

public final class PlanUpsell {
    private PlanUpsell() { }
    public static void show(Activity activity) {
        activity.startActivity(new Intent(activity, SubscriptionActivity.class));
    }
}
