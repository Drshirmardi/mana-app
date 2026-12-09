package ir.acupuncture.platform.Activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.lifecycle.ViewModelProviders;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import ir.acupuncture.platform.Activity.UserLogin.SkipLogin_Activity;
import ir.acupuncture.platform.ViewModel.MainViewModel;
import ir.persiscode.subscribebazaar.R;
import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public class IntroActivity extends AppCompatActivity implements View.OnClickListener {
    public static final String PERSIAN_STRING = "ا آ ب پ ت ث ج چ ح خ د ذ ر ز ژ س ش ص ض ط ظ ع غ ف ق ک گ ل م ن و ه ی";
    RelativeLayout btnEn;
    RelativeLayout btnFa;
    Button btnLetsGo;
    SharedPreferences.Editor editor;
    Typeface fontEn;
    Typeface fontFa;
    LinearLayout llIntro;
    private MainViewModel mainViewModel;
    private String oldLang = "fa";
    SharedPreferences preferences;
    TextView txtEn;
    TextView txtFa;
    TextView txtIntro;
    TextView txt_intro;

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        AppCompatDelegate.setDefaultNightMode(1);
        setContentView(R.layout.activity_intro);
        initViews();
        this.mainViewModel = (MainViewModel) ViewModelProviders.of(this).get(MainViewModel.class);
        loadLanguages();
        try {
            if (!this.preferences.getBoolean("languageSelected", false)) {
                loadLanguages();
            } else {
                if (this.mainViewModel.Get_Phone_Number().equals("") || this.mainViewModel.Get_Phone_Number().isEmpty()) {
                    startActivity(new Intent(this, (Class<?>) SkipLogin_Activity.class));
                } else {
                    finish();
                    Intent intent = new Intent(this, (Class<?>) Splash_Activity.class);
                    intent.addFlags(67108864);
                    startActivity(intent);
                }
                finish();
            }
        } catch (Exception e) {
            FirebaseCrashlytics.getInstance().recordException(e);
            if (!this.preferences.getBoolean("languageSelected", false)) {
                loadLanguages();
            } else {
                if (this.mainViewModel.Get_Phone_Number().equals("") || this.mainViewModel.Get_Phone_Number().isEmpty()) {
                    startActivity(new Intent(this, (Class<?>) SkipLogin_Activity.class));
                } else {
                    finish();
                    Intent intent2 = new Intent(this, (Class<?>) Splash_Activity.class);
                    intent2.addFlags(67108864);
                    startActivity(intent2);
                }
                finish();
            }
            e.printStackTrace();
        }
        this.fontEn = Typeface.createFromAsset(getAssets(), "fonts/ProductSansRegular.ttf");
        this.fontFa = Typeface.createFromAsset(getAssets(), "fonts/IRANSansMobile.ttf");
    }

    private void loadLanguages() {
        SharedPreferences sharedPreferences = getSharedPreferences("prefs", 0);
        this.preferences = sharedPreferences;
        String string = sharedPreferences.getString("lang", "en-US");
        this.oldLang = string;
        setLocale(string);
    }

    private void initViews() {
        this.btnFa = (RelativeLayout) findViewById(R.id.rlFa);
        this.btnEn = (RelativeLayout) findViewById(R.id.rlEn);
        this.txtEn = (TextView) findViewById(R.id.txtEn);
        this.txtFa = (TextView) findViewById(R.id.txtFa);
        this.txt_intro = (TextView) findViewById(R.id.txt_intro);
        this.btnLetsGo = (Button) findViewById(R.id.btnLetsGo);
        this.btnFa.setOnClickListener(this);
        this.btnEn.setOnClickListener(this);
        this.btnLetsGo.setOnClickListener(this);
        setTypeface(this.llIntro);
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

    private void setSelectedLanguage() {
        String string = this.preferences.getString("lang", "en-US");
        if (string.equalsIgnoreCase("en-US")) {
            this.mainViewModel.Product_Regular(this, this.txtEn);
            this.mainViewModel.Product_Regular(this, this.txtFa);
            this.mainViewModel.Product_Regular(this, this.btnEn);
            this.mainViewModel.Product_Regular(this, this.btnFa);
            this.mainViewModel.Product_Regular(this, this.btnLetsGo);
            this.mainViewModel.Product_Bold(this, this.txt_intro);
            this.btnEn.setActivated(true);
            this.txtEn.setTextColor(getResources().getColor(R.color.white));
            this.txtFa.setTextColor(getResources().getColor(R.color.txt_intro));
            this.btnFa.setActivated(false);
            return;
        }
        if (string.equalsIgnoreCase("fa")) {
            this.mainViewModel.Iransans_Regular(this, this.txtEn);
            this.mainViewModel.Iransans_Regular(this, this.txtFa);
            this.mainViewModel.Iransans_Regular(this, this.btnEn);
            this.mainViewModel.Iransans_Regular(this, this.btnFa);
            this.mainViewModel.Iransans_Regular(this, this.btnLetsGo);
            this.mainViewModel.Iransans_Bold(this, this.txt_intro);
            this.btnEn.setActivated(false);
            this.btnFa.setActivated(true);
            this.txtEn.setTextColor(getResources().getColor(R.color.txt_intro));
            this.txtFa.setTextColor(getResources().getColor(R.color.white));
            return;
        }
        this.txtEn.setTextColor(getResources().getColor(R.color.white));
        this.txtFa.setTextColor(getResources().getColor(R.color.white));
        this.btnEn.setActivated(false);
        this.btnFa.setActivated(false);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.btnLetsGo /* 2131296356 */:
                this.mainViewModel.Save_FisrtRun(this, "0");
                if (this.mainViewModel.Get_Phone_Number().equals("") || this.mainViewModel.Get_Phone_Number().isEmpty()) {
                    startActivity(new Intent(this, (Class<?>) SkipLogin_Activity.class));
                } else {
                    finish();
                    Intent intent = new Intent(this, (Class<?>) Splash_Activity.class);
                    intent.addFlags(67108864);
                    intent.putExtra("first", true);
                    startActivity(intent);
                }
                finish();
                this.editor.putBoolean("languageSelected", true);
                this.editor.apply();
                break;
            case R.id.rlEn /* 2131296651 */:
                if (!this.oldLang.equals("en-US")) {
                    setLocale("en-US");
                    recreate();
                }
                this.oldLang = "en-US";
                break;
            case R.id.rlFa /* 2131296652 */:
                if (!this.oldLang.equals("fa")) {
                    setLocale("fa");
                    recreate();
                }
                this.oldLang = "fa";
                break;
        }
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onBackPressed() {
        finish();
    }

    private void setLocale(String str) {
        Locale locale = new Locale(str);
        Locale.setDefault(locale);
        Resources resources = getResources();
        Configuration configuration = resources.getConfiguration();
        DisplayMetrics displayMetrics = resources.getDisplayMetrics();
        configuration.locale = locale;
        resources.updateConfiguration(configuration, displayMetrics);
        SharedPreferences sharedPreferences = getSharedPreferences("prefs", 0);
        this.preferences = sharedPreferences;
        SharedPreferences.Editor editorEdit = sharedPreferences.edit();
        this.editor = editorEdit;
        editorEdit.putString("lang", str);
        this.editor.apply();
        setSelectedLanguage();
    }
}
