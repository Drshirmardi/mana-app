package ir.acupuncture.platform.fragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.view.GravityCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProviders;
import ir.acupuncture.platform.Activity.Splash_Activity;
import ir.acupuncture.platform.Activity.UserLogin.SignUp_Activity;
import ir.acupuncture.platform.App;
import ir.acupuncture.platform.MainActivity;
import ir.acupuncture.platform.ViewModel.MainViewModel;
import ir.acupuncture.platform.Interface.APIInterface_Server;
import ir.acupuncture.platform.Model.Login.response_login;
import ir.acupuncture.platform.service.APIClient_Server;
import ir.acupuncture.platform.database.DBHelper;
import ir.acupuncture.platform.util.Netconnection;
import ir.persiscode.subscribebazaar.R;
import java.util.ArrayList;
import java.util.Locale;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/* JADX INFO: loaded from: classes2.dex */
public class SettingFragment extends Fragment {
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    public static final String PERSIAN_STRING = "ا آ ب پ ت ث ج چ ح خ د ذ ر ز ژ س ش ص ض ط ظ ع غ ف ق ک گ ل م ن و ه ی";
    static boolean fail_perchase = false;
    static boolean success_perchase = false;
    TextView all_purchase;
    TextView all_purchase1;
    RelativeLayout btnEn;
    RelativeLayout btnFa;
    DBHelper dbHelper;
    SharedPreferences.Editor editor;
    Typeface fontEn;
    Typeface fontFa;
    private Intent intent;
    LinearLayout lin_getall;
    private LinearLayout lin_gmail;
    LinearLayout lin_more;
    LinearLayout lin_slct_lang;
    private LinearLayout lin_tlg;
    LinearLayout llIntro;
    private String mParam1;
    private String mParam2;
    private MainViewModel mainViewModel;
    SharedPreferences preferences;
    ProgressBar progressBar_GetAll;
    TextView txtEn;
    TextView txtFa;
    TextView txtIntro;
    TextView txt_about_click;
    TextView txt_appname;
    TextView txt_chenne;
    TextView txt_get_all;
    TextView txt_gmail;
    TextView txt_lang_click;
    TextView txt_more;
    TextView txt_rate;
    TextView txt_settinh_title;
    TextView txt_version;
    private String oldLang = "";
    String TAG = getClass().getSimpleName();



    @Override // androidx.fragment.app.Fragment
    public void onDestroy() {
        super.onDestroy();
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        if (!this.mainViewModel.Get_Phone_Number().isEmpty()) {
            this.all_purchase1.setText(getResources().getString(R.string.login_txt_setting_number) + " " + this.mainViewModel.Get_Phone_Number());
            this.txt_get_all.setText(getResources().getString(R.string.logout_txt));
            this.lin_getall.setBackgroundResource(R.drawable.bg_logout_setting);
            this.txt_get_all.setTextColor(Color.parseColor("#979797"));
            return;
        }
        this.all_purchase1.setText(getResources().getString(R.string.login_txt_setting1));
        this.txt_get_all.setText(getResources().getString(R.string.login_txt));
        this.lin_getall.setBackgroundResource(R.drawable.bg_login_setting);
        this.txt_get_all.setTextColor(Color.parseColor("#ffffff"));
    }

    @Override // androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle bundle) {
        super.onViewCreated(view, bundle);
        this.mainViewModel = (MainViewModel) ViewModelProviders.of(this).get(MainViewModel.class);
        ((MainActivity) getActivity()).getNav().setVisibility(0);
        ((MainActivity) getActivity()).get_Fram().setVisibility(0);
        App.getInstance().logEvent("SettingFragment onViewCreated", new String[0]);
        this.dbHelper = new DBHelper(getActivity());
        this.txt_get_all = (TextView) view.findViewById(R.id.txt_get_all);
        this.txt_more = (TextView) view.findViewById(R.id.txt_more);
        this.txt_about_click = (TextView) view.findViewById(R.id.txt_about_click);
        this.lin_more = (LinearLayout) view.findViewById(R.id.lin_more);
        this.lin_slct_lang = (LinearLayout) view.findViewById(R.id.lin_slct_lang);
        this.txt_lang_click = (TextView) view.findViewById(R.id.txt_lang_click);
        this.txt_rate = (TextView) view.findViewById(R.id.txt_rate);
        this.txt_chenne = (TextView) view.findViewById(R.id.txt_channel);
        this.txt_gmail = (TextView) view.findViewById(R.id.txt_gmail);
        this.progressBar_GetAll = (ProgressBar) view.findViewById(R.id.progressBar_GetAll);
        this.lin_getall = (LinearLayout) view.findViewById(R.id.lin_getall);
        this.btnFa = (RelativeLayout) view.findViewById(R.id.rlFa);
        this.btnEn = (RelativeLayout) view.findViewById(R.id.rlEn);
        this.txtEn = (TextView) view.findViewById(R.id.txtEn);
        this.txtFa = (TextView) view.findViewById(R.id.txtFa);
        this.lin_gmail = (LinearLayout) view.findViewById(R.id.lin_gmail);
        this.lin_tlg = (LinearLayout) view.findViewById(R.id.lin_tlg);
        this.txt_appname = (TextView) view.findViewById(R.id.txt_appname);
        this.txt_version = (TextView) view.findViewById(R.id.txt_version);
        this.all_purchase1 = (TextView) view.findViewById(R.id.all_purchase1);
        this.all_purchase = (TextView) view.findViewById(R.id.all_purchase);
        this.txt_settinh_title = (TextView) view.findViewById(R.id.txt_settinh_title);
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("prefs", 0);
        this.preferences = sharedPreferences;
        this.editor = sharedPreferences.edit();
        if (!this.mainViewModel.Get_Phone_Number().isEmpty()) {
            this.all_purchase1.setText(getResources().getString(R.string.login_txt_setting_number) + " " + this.mainViewModel.Get_Phone_Number());
            this.txt_get_all.setText(getResources().getString(R.string.logout_txt));
            this.lin_getall.setBackgroundResource(R.drawable.bg_logout_setting);
            this.txt_get_all.setTextColor(Color.parseColor("#979797"));
        } else {
            this.all_purchase1.setText(getResources().getString(R.string.login_txt_setting1));
            this.txt_get_all.setText(getResources().getString(R.string.login_txt));
            this.lin_getall.setBackgroundResource(R.drawable.bg_login_setting);
            this.txt_get_all.setTextColor(Color.parseColor("#ffffff"));
        }
        this.lin_getall.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.SettingFragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                if (!SettingFragment.this.mainViewModel.Get_Phone_Number().equals("") && !SettingFragment.this.mainViewModel.Get_Phone_Number().isEmpty()) {
                    String token = SettingFragment.this.mainViewModel.Get_Access_Token();
                    if (!token.isEmpty()) APIClient_Server.getAPIService().logout("Bearer " + token).enqueue(new Callback<response_login>() {
                        @Override public void onResponse(Call<response_login> call, Response<response_login> response) { }
                        @Override public void onFailure(Call<response_login> call, Throwable error) { }
                    });
                    SharedPreferences prefs = SettingFragment.this.getActivity().getSharedPreferences("prefs", 0);
                    SettingFragment.this.mainViewModel.Clear_Legacy_Purchase_State(SettingFragment.this.getActivity());
                    prefs.edit().remove("access_token").remove("phone_number").apply();
                    SettingFragment.this.dbHelper.clear_All_Table();
                    SettingFragment.this.startActivity(new Intent(SettingFragment.this.getActivity(), (Class<?>) SignUp_Activity.class));
                    SettingFragment.this.getActivity().finish();
                    return;
                }
                SettingFragment.this.startActivity(new Intent(SettingFragment.this.getActivity(), (Class<?>) SignUp_Activity.class));
            }
        });
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.lin_slct_lang.getLayoutParams();
            layoutParams.addRule(9);
            this.lin_slct_lang.setLayoutParams(layoutParams);
            RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) this.lin_more.getLayoutParams();
            layoutParams2.addRule(9);
            this.lin_more.setLayoutParams(layoutParams2);
            RelativeLayout.LayoutParams layoutParams3 = (RelativeLayout.LayoutParams) this.lin_getall.getLayoutParams();
            layoutParams3.addRule(9);
            this.lin_getall.setLayoutParams(layoutParams3);
            RelativeLayout.LayoutParams layoutParams4 = (RelativeLayout.LayoutParams) this.progressBar_GetAll.getLayoutParams();
            layoutParams4.addRule(9);
            this.progressBar_GetAll.setLayoutParams(layoutParams4);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_get_all);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_more);
            this.mainViewModel.Iransans_Regular(getActivity(), this.lin_getall);
            this.mainViewModel.Iransans_Regular(getActivity(), this.all_purchase);
            this.mainViewModel.Iransans_Regular(getActivity(), this.all_purchase1);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_settinh_title);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_appname);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_version);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_settinh_title);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_lang_click);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txtEn);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txtFa);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_rate);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_chenne);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_gmail);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_about_click);
            this.txt_about_click.setGravity(GravityCompat.START);
            this.txt_get_all.setGravity(GravityCompat.START);
            this.all_purchase.setGravity(GravityCompat.START);
            this.all_purchase1.setGravity(GravityCompat.START);
            this.txt_lang_click.setGravity(GravityCompat.START);
            this.txt_settinh_title.setGravity(GravityCompat.START);
        } else {
            RelativeLayout.LayoutParams layoutParams5 = (RelativeLayout.LayoutParams) this.lin_slct_lang.getLayoutParams();
            layoutParams5.addRule(11);
            this.lin_slct_lang.setLayoutParams(layoutParams5);
            RelativeLayout.LayoutParams layoutParams6 = (RelativeLayout.LayoutParams) this.lin_more.getLayoutParams();
            layoutParams6.addRule(11);
            this.lin_more.setLayoutParams(layoutParams6);
            RelativeLayout.LayoutParams layoutParams7 = (RelativeLayout.LayoutParams) this.progressBar_GetAll.getLayoutParams();
            layoutParams7.addRule(11);
            this.progressBar_GetAll.setLayoutParams(layoutParams7);
            RelativeLayout.LayoutParams layoutParams8 = (RelativeLayout.LayoutParams) this.lin_getall.getLayoutParams();
            layoutParams8.addRule(11);
            this.lin_getall.setLayoutParams(layoutParams8);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_more);
            this.mainViewModel.Product_Regular(getActivity(), this.lin_getall);
            this.mainViewModel.Product_Regular(getActivity(), this.all_purchase);
            this.mainViewModel.Product_Regular(getActivity(), this.all_purchase1);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_settinh_title);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_lang_click);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_get_all);
            this.mainViewModel.Product_Regular(getActivity(), this.txtEn);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_about_click);
            this.mainViewModel.Product_Regular(getActivity(), this.txtFa);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_settinh_title);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_rate);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_chenne);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_gmail);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_appname);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_version);
        }
        this.lin_more.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.SettingFragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                SettingFragment.this.openFragment(AboutFragment.newInstance("", ""));
            }
        });
        if (!this.mainViewModel.GetLanguage_Slcted().isEmpty()) {
            setSelectedLanguage();
        }
        this.txt_version.setText("version 1.5-independent  ( 6 )");
        this.btnEn.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.SettingFragment.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                App.getInstance().logEvent("SettingFragment btnEn", new String[0]);
                if (!SettingFragment.this.mainViewModel.GetLanguage_Slcted().equals("en-US")) {
                    SettingFragment.this.setLocale("en-US");
                    SettingFragment.this.startActivity(new Intent(SettingFragment.this.getActivity(), (Class<?>) Splash_Activity.class).putExtra("first", true));
                    SettingFragment.this.getActivity().finish();
                } else {
                    Toast.makeText(SettingFragment.this.getActivity(), "Language Your Application is English", 0).show();
                }
                SettingFragment.this.oldLang = "en-US";
            }
        });
        this.btnFa.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.SettingFragment.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                App.getInstance().logEvent("SettingFragment btnFa", new String[0]);
                if (!SettingFragment.this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
                    SettingFragment.this.setLocale("fa");
                    SettingFragment.this.startActivity(new Intent(SettingFragment.this.getActivity(), (Class<?>) Splash_Activity.class).putExtra("first", true));
                    SettingFragment.this.getActivity().finish();
                    SettingFragment.this.editor.putBoolean("languageSelected", true);
                    SettingFragment.this.editor.apply();
                } else {
                    Toast.makeText(SettingFragment.this.getActivity(), "زبان اپلیکیشن فارسی میباشد.", 0).show();
                }
                SettingFragment.this.oldLang = "fa";
            }
        });
        this.lin_gmail.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.SettingFragment.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                App.getInstance().logEvent("SettingFragment lin_gmail", new String[0]);
                SettingFragment.this.mainViewModel.SendEmail(SettingFragment.this.getActivity(), "");
            }
        });
        this.lin_tlg.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.SettingFragment.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                App.getInstance().logEvent("SettingFragment lin_tlg", new String[0]);
                Intent intent = new Intent("android.intent.action.VIEW");
                intent.setData(Uri.parse("https://t.me/televpn_official"));
                MainViewModel unused = SettingFragment.this.mainViewModel;
                if (MainViewModel.isAppAvailable(SettingFragment.this.getActivity().getApplicationContext(), "org.telegram.messenger")) {
                    intent.setPackage("org.telegram.messenger");
                }
                SettingFragment.this.getActivity().startActivity(intent);
            }
        });
    }

    public void openFragment(Fragment fragment) {
        ((MainActivity) getActivity()).getNav().setVisibility(8);
        ((MainActivity) getActivity()).get_Fram().setVisibility(8);
        FragmentTransaction fragmentTransactionBeginTransaction = getActivity().getSupportFragmentManager().beginTransaction();
        fragmentTransactionBeginTransaction.replace(R.id.container, fragment);
        fragmentTransactionBeginTransaction.addToBackStack(fragment + "");
        fragmentTransactionBeginTransaction.commit();
    }



    @Override // androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
    }

    @Override // androidx.fragment.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
    }

    public static SettingFragment newInstance(String str, String str2) {
        SettingFragment settingFragment = new SettingFragment();
        Bundle bundle = new Bundle();
        bundle.putString(ARG_PARAM1, str);
        bundle.putString(ARG_PARAM2, str2);
        settingFragment.setArguments(bundle);
        return settingFragment;
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        ((MainActivity) getActivity()).getNav().setVisibility(0);
        ((MainActivity) getActivity()).get_Fram().setVisibility(0);
        if (getArguments() != null) {
            this.mParam1 = getArguments().getString(ARG_PARAM1);
            this.mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        return layoutInflater.inflate(R.layout.fragment_setting, viewGroup, false);
    }

    private void setSelectedLanguage() {
        String string = this.preferences.getString("lang", "en-US");
        if (string.equalsIgnoreCase("en-US")) {
            this.btnEn.setActivated(true);
            this.txtEn.setTextColor(getResources().getColor(R.color.white));
            this.txtFa.setTextColor(getResources().getColor(R.color.txt_intro));
            this.btnFa.setActivated(false);
            return;
        }
        if (string.equalsIgnoreCase("fa")) {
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

    /* JADX INFO: Access modifiers changed from: private */
    public void setLocale(String str) {
        Locale locale = new Locale(str);
        Locale.setDefault(locale);
        Resources resources = getResources();
        Configuration configuration = resources.getConfiguration();
        DisplayMetrics displayMetrics = resources.getDisplayMetrics();
        configuration.locale = locale;
        resources.updateConfiguration(configuration, displayMetrics);
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("prefs", 0);
        this.preferences = sharedPreferences;
        SharedPreferences.Editor editorEdit = sharedPreferences.edit();
        this.editor = editorEdit;
        editorEdit.putString("lang", str);
        this.editor.apply();
        setSelectedLanguage();
    }


}
