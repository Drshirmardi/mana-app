package ir.acupuncture.platform.ViewModel;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.bumptech.glide.load.Key;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import ir.acupuncture.platform.Activity.Splash_Activity;
import ir.acupuncture.platform.Listener.localeListener;
import ir.acupuncture.platform.Model.AllPrice;
import ir.acupuncture.platform.Model.BuyModel;
import ir.acupuncture.platform.Model.Category;
import ir.acupuncture.platform.Model.DataModel.ResponseModel;
import ir.acupuncture.platform.Model.DataModel.TangPain;
import ir.acupuncture.platform.Repository.Repository;
import ir.acupuncture.platform.database.DBHelper;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Locale;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes2.dex */
public class MainViewModel extends AndroidViewModel implements localeListener {
    public static final String PERSIAN_STRING = "ا آ ب پ ت ث ج چ ح خ د ذ ر ز ژ س ش ص ض ط ظ ع غ ف ق ک گ ل م ن و ه ی";
    Activity activity;
    private final Application application;
    DBHelper dbHelper;
    private SharedPreferences.Editor editor;
    FirebaseAnalytics firebaseAnalytics;
    Typeface fontEn;
    Typeface fontFa;
    private Context myContext;
    private SharedPreferences preferences;
    Repository repository;
    boolean show_interstacial_ad;
    boolean state;

    public MainViewModel(Application application) {
        super(application);
        this.show_interstacial_ad = false;
        SharedPreferences sharedPreferences = application.getSharedPreferences("prefs", 0);
        this.preferences = sharedPreferences;
        this.editor = sharedPreferences.edit();
        this.fontEn = Typeface.createFromAsset(application.getAssets(), "fonts/ProductSansRegular.ttf");
        this.fontFa = Typeface.createFromAsset(application.getAssets(), "fonts/IRANSansMobile.ttf");
        this.repository = new Repository(application);
        this.application = application;
        this.dbHelper = new DBHelper(application);
        this.firebaseAnalytics = FirebaseAnalytics.getInstance(application);
    }

    public void loadLanguages(Activity activity) {
        this.activity = activity;
        SharedPreferences sharedPreferences = activity.getSharedPreferences("prefs", 0);
        this.preferences = sharedPreferences;
        setLocale(sharedPreferences.getString("lang", "en-US"), activity);
    }

    public void setLocale(String str, Activity activity) {
        this.myContext = activity;
        Locale locale = new Locale(str);
        Locale.setDefault(locale);
        Resources resources = activity.getResources();
        Configuration configuration = resources.getConfiguration();
        DisplayMetrics displayMetrics = resources.getDisplayMetrics();
        if (Build.VERSION.SDK_INT >= 17) {
            configuration.setLocale(locale);
            this.myContext = activity.createConfigurationContext(configuration);
        } else {
            configuration.locale = locale;
            resources.updateConfiguration(configuration, resources.getDisplayMetrics());
        }
        resources.updateConfiguration(configuration, displayMetrics);
        SharedPreferences sharedPreferences = activity.getSharedPreferences("prefs", 0);
        this.preferences = sharedPreferences;
        SharedPreferences.Editor editorEdit = sharedPreferences.edit();
        this.editor = editorEdit;
        editorEdit.putString("lang", str);
        this.editor.apply();
    }

    @Override // ir.acupuncture.platform.Listener.localeListener
    public void onSetLocale(String str) {
        loadLanguages(this.activity);
    }

    public String GetLanguage_Slcted() {
        return this.preferences.getString("lang", "en-US");
    }

    public void PhoneCall(Activity activity, String str) {
        Intent intent = new Intent("android.intent.action.DIAL");
        intent.setData(Uri.parse("tel:" + str));
        activity.startActivity(intent);
    }

    private void setTypeface(View view) {
        try {
            if (view instanceof ViewGroup) {
                ViewGroup viewGroup = (ViewGroup) view;
                for (int i = 0; i < viewGroup.getChildCount(); i++) {
                    setTypeface(viewGroup.getChildAt(i));
                }
                return;
            }
            if (view instanceof TextView) {
                if ("ا آ ب پ ت ث ج چ ح خ د ذ ر ز ژ س ش ص ض ط ظ ع غ ف ق ک گ ل م ن و ه ی".contains(((TextView) view).getText().toString().toLowerCase().substring(0, 1))) {
                    ((TextView) view).setTypeface(this.fontFa);
                } else {
                    ((TextView) view).setTypeface(this.fontEn);
                }
            }
        } catch (Exception e) {
            FirebaseCrashlytics.getInstance().recordException(e);
            e.printStackTrace();
        }
    }

    public LiveData<ArrayList<Category>> GetAll_Category_viewmodel(Activity activity) {
        return this.repository.GetAll_Category_Repository(activity);
    }

    public LiveData<ArrayList<TangPain>> GetAll_Pain_In_Category_viewmodel(Activity activity) {
        return this.repository.GetAll_Pain_In_Category_Repository(activity);
    }

    public LiveData<ResponseModel> GetAll_Data_viewmodel(Activity activity) {
        return this.repository.GetAll_Data_Repository(activity);
    }

    public LiveData<AllPrice> Get_Price_App(Activity activity) {
        return this.repository.Get_PriceApp_Repository(activity);
    }

    public String SetData_Json_Catid(Activity activity, String str, String str2) {
        JSONObject jSONObject = new JSONObject();
        try {
            jSONObject.put("packageName", activity.getPackageName());
            jSONObject.put("productId", str);
            jSONObject.put("tokenId", str2);
            byte[] bytes = new byte[0];
            try {
                bytes = jSONObject.toString().getBytes(Key.STRING_CHARSET_NAME);
            } catch (UnsupportedEncodingException e) {
                FirebaseCrashlytics.getInstance().recordException(e);
                e.printStackTrace();
            }
            return Base64.encodeToString(bytes, 0);
        } catch (JSONException e2) {
            FirebaseCrashlytics.getInstance().recordException(e2);
            e2.printStackTrace();
            return "";
        }
    }

    public void Iransans_Regular(Activity activity, View view) {
        if ((view instanceof TextView) || (view instanceof Button)) {
            ((TextView) view).setTypeface(Typeface.createFromAsset(activity.getAssets(), "fonts/IRANSansMobile.ttf"));
        }
    }

    public void Iransans_Medium(Activity activity, View view) {
        if ((view instanceof TextView) || (view instanceof Button)) {
            ((TextView) view).setTypeface(Typeface.createFromAsset(activity.getAssets(), "fonts/IRANSans_Medium.ttf"));
        }
    }

    public void Iransans_Bold(Activity activity, View view) {
        if ((view instanceof TextView) || (view instanceof Button)) {
            ((TextView) view).setTypeface(Typeface.createFromAsset(activity.getAssets(), "fonts/IRANSans_Bold.ttf"));
        }
    }

    public void Product_Bold(Activity activity, View view) {
        if ((view instanceof TextView) || (view instanceof Button)) {
            ((TextView) view).setTypeface(Typeface.createFromAsset(activity.getAssets(), "fonts/ProductSansBold.ttf"));
        }
    }

    public void Product_Regular(Activity activity, View view) {
        if ((view instanceof TextView) || (view instanceof Button)) {
            ((TextView) view).setTypeface(Typeface.createFromAsset(activity.getAssets(), "fonts/ProductSansRegular.ttf"));
        }
    }

    public void Product_Medium(Activity activity, View view) {
        if ((view instanceof TextView) || (view instanceof Button)) {
            ((TextView) view).setTypeface(Typeface.createFromAsset(activity.getAssets(), "fonts/ProductSans_Medium.ttf"));
        }
    }

    public boolean isPackageInstalled(String str, PackageManager packageManager) {
        try {
            packageManager.getPackageInfo(str, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            FirebaseCrashlytics.getInstance().recordException(e);
            return false;
        }
    }

    public void SendEmail(Activity activity, String str) {
        Intent intent = new Intent("android.intent.action.SEND");
        intent.putExtra("android.intent.extra.EMAIL", new String[]{str});
        intent.putExtra("android.intent.extra.SUBJECT", "Contact");
        intent.setType("text/html");
        intent.setPackage("com.google.android.gm");
        activity.startActivity(Intent.createChooser(intent, "Send mail"));
    }

    public void Save_Buyed_item_Sku(Activity activity, String str, String str2) {
        try {
            SharedPreferences sharedPreferences = activity.getSharedPreferences("prefs", 0);
            this.preferences = sharedPreferences;
            SharedPreferences.Editor editorEdit = sharedPreferences.edit();
            this.editor = editorEdit;
            editorEdit.putString(str, str2);
            this.editor.apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void Save_Sku_Catid(Activity activity, String str, String str2) {
        SharedPreferences.Editor editorEdit = activity.getSharedPreferences("prefs", 0).edit();
        editorEdit.putString(str, str2);
        editorEdit.apply();
    }

    public String Get_Buyed_item_Sku(String str) {
        return this.preferences.getString(str, "-1");
    }

    public String Get_Sku_Catid(String str) {
        return this.preferences.getString(str, "");
    }

    public static boolean isAppAvailable(Context context, String str) {
        try {
            context.getPackageManager().getPackageInfo(str, 1);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            FirebaseCrashlytics.getInstance().recordException(e);
            return false;
        }
    }

    public LiveData<BuyModel> Send_Buy_Api(Activity activity, String str, String str2) {
        return this.repository.Send_Buy_Api_Repository(activity, SetData_Json_Catid(activity, str, str2));
    }

    public void Save_Price_App(Splash_Activity splash_Activity, String str) {
        SharedPreferences sharedPreferences = splash_Activity.getSharedPreferences("prefs", 0);
        this.preferences = sharedPreferences;
        SharedPreferences.Editor editorEdit = sharedPreferences.edit();
        this.editor = editorEdit;
        editorEdit.putString("price_app", str);
        this.editor.apply();
    }

    public void Save_Sku_App(Splash_Activity splash_Activity, String str) {
        SharedPreferences sharedPreferences = splash_Activity.getSharedPreferences("prefs", 0);
        this.preferences = sharedPreferences;
        SharedPreferences.Editor editorEdit = sharedPreferences.edit();
        this.editor = editorEdit;
        editorEdit.putString("sku_app", str);
        this.editor.apply();
    }

    public void Save_Login_Number(Activity activity, String str) {
        Log.e("TAG", "Save_Login_Number: " + str);
        SharedPreferences sharedPreferences = activity.getSharedPreferences("prefs", 0);
        this.preferences = sharedPreferences;
        SharedPreferences.Editor editorEdit = sharedPreferences.edit();
        this.editor = editorEdit;
        editorEdit.putString("phone_number", str);
        this.editor.apply();
    }

    public String Get_Price_App() {
        return this.preferences.getString("price_app", "");
    }

    public String Get_Sku_App() {
        return this.preferences.getString("sku_app", "");
    }

    public String Get_Phone_Number() {
        return this.preferences.getString("phone_number", "");
    }

    public void Save_FisrtRun(Activity activity, String str) {
        SharedPreferences sharedPreferences = activity.getSharedPreferences("prefs", 0);
        this.preferences = sharedPreferences;
        SharedPreferences.Editor editorEdit = sharedPreferences.edit();
        this.editor = editorEdit;
        editorEdit.putString("first_run", str);
        this.editor.apply();
    }

    public String Get_FisrtRun() {
        return this.preferences.getString("first_run", "");
    }

    public void logEvent(String str, String[]... strArr) {
        Bundle bundle = new Bundle();
        int i = 1;
        int i2 = 0;
        for (String[] strArr2 : strArr) {
            try {
                bundle.putString(strArr2[i2], strArr2[i]);
                i2 += 2;
                i += 2;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        this.firebaseAnalytics.logEvent(str, bundle);
    }
}
