package ir.acupuncture.platform.CustomView;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatEditText;

/* JADX INFO: loaded from: classes2.dex */
public class ProductSansRegular_Edittext extends AppCompatEditText {
    public ProductSansRegular_Edittext(Context context) {
        super(context);
        setTypeface(Typeface.createFromAsset(context.getAssets(), "fonts/ProductSansRegular.ttf"));
    }

    public ProductSansRegular_Edittext(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        setTypeface(Typeface.createFromAsset(context.getAssets(), "fonts/ProductSansRegular.ttf"));
    }

    public ProductSansRegular_Edittext(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        setTypeface(Typeface.createFromAsset(context.getAssets(), "fonts/ProductSansRegular.ttf"));
    }
}
