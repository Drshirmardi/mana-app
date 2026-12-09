package ir.acupuncture.platform.Listener;

import android.app.Activity;
import android.content.Context;
import ir.acupuncture.platform.Model.Category;
import ir.acupuncture.platform.Model.DataModel.Diverjent.DiverjentPain;
import ir.acupuncture.platform.Model.DataModel.Method;
import ir.acupuncture.platform.Model.DataModel.PsychoPain;
import ir.acupuncture.platform.Model.DataModel.PsychotypeCat;
import ir.acupuncture.platform.Model.DataModel.Shoutcut_Disharmoni.DisharmonyPain;
import ir.acupuncture.platform.Model.DataModel.Shoutcut_Disharmoni.ShortcutExtraPain;
import ir.acupuncture.platform.Model.DataModel.TangPain;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public interface MyOnClickListener {
    void Category_Normal(Activity activity, int i, Category category);

    void Category_Premium(Activity activity, int i, Category category);

    void Disharmony_Normal(Activity activity, int i, DisharmonyPain disharmonyPain);

    void Disharmony_Premium(Activity activity, int i, DisharmonyPain disharmonyPain);

    void DiverlentPains_Normal(Activity activity, int i, DiverjentPain diverjentPain);

    void DiverlentPains_Premium(Activity activity, int i, DiverjentPain diverjentPain);

    void Image_click(Context context, int i, ArrayList<String> arrayList, String str);

    void Image_click_item(Context context, int i, String str);

    void Method_Normal(Activity activity, int i, Method method);

    void Method_Premium(Activity activity, int i, Method method);

    void Pain_Bkmark(Activity activity);

    void Pain_Normal(Activity activity, int i, TangPain tangPain);

    void PsyChoTypePain_Normal(Activity activity, int i, PsychoPain psychoPain);

    void PsyChoTypePain_Premium(Activity activity, int i, PsychoPain psychoPain);

    void PsyChoType_Normal(Activity activity, int i, PsychotypeCat psychotypeCat, String str);

    void PsyChoType_Premium(Activity activity, int i, PsychotypeCat psychotypeCat, String str);

    void ShortcutPain_Normal(Activity activity, int i, ShortcutExtraPain shortcutExtraPain);

    void ShortcutPain_Premium(Activity activity, int i, ShortcutExtraPain shortcutExtraPain);
}
