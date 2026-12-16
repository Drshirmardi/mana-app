package ir.acupuncture.platform.fragments;

import android.content.Context;
import android.content.ActivityNotFoundException;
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
import ir.acupuncture.platform.Activity.SubscriptionActivity;
import ir.acupuncture.platform.Activity.UserLogin.SignUp_Activity;
import ir.acupuncture.platform.MainActivity;
import ir.acupuncture.platform.ViewModel.MainViewModel;
import ir.acupuncture.platform.Interface.APIInterface_Server;
import ir.acupuncture.platform.Model.Login.response_login;
import ir.acupuncture.platform.service.APIClient_Server;
import ir.acupuncture.platform.database.DBHelper;
import ir.acupuncture.platform.util.Netconnection;
import ir.acupuncture.platform.util.SubscriptionAccess;
import ir.acupuncture.platform.util.ContentSync;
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
    TextView subscriptionEntryTitle;
    TextView subscriptionEntryDescription;
    private TextView syncStatus;
    private final android.os.Handler syncHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable syncStatusUpdate = new Runnable() {
        @Override public void run() {
            if (syncStatus == null || !isAdded()) return;
            boolean fa = "fa".equals(mainViewModel.GetLanguage_Slcted());
            int pending = ContentSync.pendingImages(requireContext());
            String text = ContentSync.hasCatalog(requireContext())
                    ? (fa ? "متن ذخیره شده" : "Text saved") : (fa ? "متن اختصاصی دریافت نشده" : "Private text not downloaded");
            text += "\n" + (fa ? "تصاویر باقی‌مانده" : "Images remaining") + " " + pending;
            syncStatus.setText(text);
            syncHandler.postDelayed(this, 2000);
        }
    };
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
        syncHandler.removeCallbacks(syncStatusUpdate);
        syncHandler.post(syncStatusUpdate);
        updateSubscriptionSummary();
        if (!this.mainViewModel.Get_Phone_Number().isEmpty()) {
            this.all_purchase.setText(R.string.setting_account_signed_in);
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

    @Override public void onPause() {
        syncHandler.removeCallbacks(syncStatusUpdate);
        super.onPause();
    }

    @Override public void onDestroyView() {
        syncHandler.removeCallbacks(syncStatusUpdate);
        syncStatus = null;
        super.onDestroyView();
    }

    @Override // androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle bundle) {
        super.onViewCreated(view, bundle);
        this.mainViewModel = (MainViewModel) ViewModelProviders.of(this).get(MainViewModel.class);
        boolean persianLayout = "fa".equals(this.mainViewModel.GetLanguage_Slcted());
        view.setLayoutDirection(persianLayout
                ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        TextView subscriptionArrow = view.findViewById(R.id.subscription_entry_arrow);
        subscriptionArrow.setText(persianLayout ? "‹" : "›");
        ((MainActivity) getActivity()).getNav().setVisibility(0);
        ((MainActivity) getActivity()).get_Fram().setVisibility(0);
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
        this.subscriptionEntryTitle = (TextView) view.findViewById(R.id.subscription_entry_title);
        this.subscriptionEntryDescription = (TextView) view.findViewById(R.id.subscription_entry_desc);
        View entry = view.findViewById(R.id.subscription_entry);
        if (entry.getParent() instanceof LinearLayout) {
            LinearLayout parent = (LinearLayout) entry.getParent();
            syncStatus = new TextView(requireContext());
            syncStatus.setTextColor(0xff666b7d);
            syncStatus.setTextSize(13);
            syncStatus.setPadding(12, 8, 12, 8);
            parent.addView(syncStatus, parent.indexOfChild(entry) + 1);
        }
        this.txt_settinh_title = (TextView) view.findViewById(R.id.txt_settinh_title);
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("prefs", 0);
        this.preferences = sharedPreferences;
        this.editor = sharedPreferences.edit();
        updateSubscriptionSummary();
        if (!this.mainViewModel.Get_Phone_Number().isEmpty()) {
            this.all_purchase.setText(R.string.setting_account_signed_in);
            this.all_purchase1.setText(getResources().getString(R.string.login_txt_setting_number) + " " + this.mainViewModel.Get_Phone_Number());
            this.txt_get_all.setText(getResources().getString(R.string.logout_txt));
            this.lin_getall.setBackgroundResource(R.drawable.bg_logout_setting);
            this.txt_get_all.setTextColor(Color.parseColor("#979797"));
        } else {
            this.all_purchase.setText(R.string.login_txt_setting);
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
                    SubscriptionAccess.clear(SettingFragment.this.getActivity());
                    prefs.edit().remove("access_token").remove("phone_number").apply();
                    SettingFragment.this.dbHelper.clear_All_Table();
                    SettingFragment.this.startActivity(new Intent(SettingFragment.this.getActivity(), (Class<?>) SignUp_Activity.class));
                    SettingFragment.this.getActivity().finish();
                    return;
                }
                SettingFragment.this.startActivity(new Intent(SettingFragment.this.getActivity(), (Class<?>) SignUp_Activity.class));
            }
        });
        view.findViewById(R.id.subscription_entry).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), SubscriptionActivity.class)));
        view.findViewById(R.id.update_check_row).setOnClickListener(v ->
                ((MainActivity) requireActivity()).checkVersion(true));
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_get_all);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_more);
            this.mainViewModel.Iransans_Regular(getActivity(), this.lin_getall);
            this.mainViewModel.Iransans_Regular(getActivity(), this.all_purchase);
            this.mainViewModel.Iransans_Regular(getActivity(), this.all_purchase1);
            this.mainViewModel.Iransans_Regular(getActivity(), this.subscriptionEntryTitle);
            this.mainViewModel.Iransans_Regular(getActivity(), this.subscriptionEntryDescription);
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
            this.mainViewModel.Product_Regular(getActivity(), this.txt_more);
            this.mainViewModel.Product_Regular(getActivity(), this.lin_getall);
            this.mainViewModel.Product_Regular(getActivity(), this.all_purchase);
            this.mainViewModel.Product_Regular(getActivity(), this.all_purchase1);
            this.mainViewModel.Product_Regular(getActivity(), this.subscriptionEntryTitle);
            this.mainViewModel.Product_Regular(getActivity(), this.subscriptionEntryDescription);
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
        view.findViewById(R.id.rel_about).setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.SettingFragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                SettingFragment.this.openFragment(AboutFragment.newInstance("", ""));
            }
        });
        if (!this.mainViewModel.GetLanguage_Slcted().isEmpty()) {
            setSelectedLanguage();
        }
        setVersionLabel();
        this.btnEn.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.SettingFragment.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                SettingFragment.this.selectLanguage("en-US");
            }
        });
        this.txtEn.setOnClickListener(v -> selectLanguage("en-US"));
        this.btnFa.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.SettingFragment.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                SettingFragment.this.selectLanguage("fa");
            }
        });
        this.txtFa.setOnClickListener(v -> selectLanguage("fa"));
        this.lin_gmail.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.SettingFragment.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                if (SettingFragment.this.getActivity() == null) return;
                try {
                    Intent doctorPage = new Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://www.instagram.com/dr_shirmardi/"));
                    SettingFragment.this.getActivity().startActivity(doctorPage);
                } catch (ActivityNotFoundException error) {
                    Toast.makeText(SettingFragment.this.getActivity(), R.string.setting_link_unavailable, Toast.LENGTH_SHORT).show();
                }
            }
        });
        this.lin_tlg.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.SettingFragment.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                if (SettingFragment.this.getActivity() == null) return;
                Intent intent = new Intent("android.intent.action.VIEW");
                intent.setData(Uri.parse("https://t.me/DrShirmardiMezaj"));
                MainViewModel unused = SettingFragment.this.mainViewModel;
                if (MainViewModel.isAppAvailable(SettingFragment.this.getActivity().getApplicationContext(), "org.telegram.messenger")) {
                    intent.setPackage("org.telegram.messenger");
                }
                try {
                    SettingFragment.this.getActivity().startActivity(intent);
                } catch (ActivityNotFoundException error) {
                    Toast.makeText(SettingFragment.this.getActivity(), R.string.setting_link_unavailable, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void setVersionLabel() {
        if (getActivity() == null || this.txt_version == null) return;
        String versionName;
        try {
            versionName = getActivity().getPackageManager()
                    .getPackageInfo(getActivity().getPackageName(), 0).versionName;
        } catch (Exception error) {
            versionName = "";
        }
        this.txt_version.setText(getString(R.string.setting_version_format, versionName == null ? "" : versionName));
    }

    private void selectLanguage(String language) {
        if (getActivity() == null) return;
        if (language.equals(this.mainViewModel.GetLanguage_Slcted()) && isLocaleApplied(language)) {
            Toast.makeText(getActivity(), "fa".equals(language)
                    ? "زبان اپلیکیشن فارسی میباشد."
                    : "Language Your Application is English", Toast.LENGTH_SHORT).show();
            return;
        }

        setLocale(language);
        ir.acupuncture.platform.App.updateLauncherLabel(requireContext(), language);
        if ("fa".equals(language)) {
            this.editor.putBoolean("languageSelected", true).apply();
        }

        FragmentTransaction transaction = getActivity().getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.container, newInstance("", ""));
        transaction.commit();
    }

    private boolean isLocaleApplied(String language) {
        Locale currentLocale = getResources().getConfiguration().locale;
        if (currentLocale == null) return false;
        String currentLanguage = currentLocale.getLanguage();
        return "fa".equals(language)
                ? "fa".equalsIgnoreCase(currentLanguage)
                : currentLanguage != null && currentLanguage.toLowerCase(Locale.US).startsWith("en");
    }

    private void updateSubscriptionSummary() {
        if (getActivity() == null || this.subscriptionEntryTitle == null
                || this.subscriptionEntryDescription == null) return;
        long remainingDays = SubscriptionAccess.getRemainingDays(getActivity());
        if (SubscriptionAccess.isActive(getActivity()) && remainingDays > 0) {
            this.subscriptionEntryTitle.setText(R.string.subscription_settings_active);
            this.subscriptionEntryDescription.setText(getResources().getQuantityString(
                    R.plurals.subscription_settings_days_left,
                    (int) Math.min(remainingDays, Integer.MAX_VALUE), remainingDays));
        } else {
            this.subscriptionEntryTitle.setText(R.string.subscription_settings_entry);
            this.subscriptionEntryDescription.setText(R.string.subscription_settings_entry_desc);
        }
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
