package ir.acupuncture.platform.fragments;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.os.IBinder;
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
import com.android.vending.billing.IInAppBillingService;
import ir.acupuncture.platform.Activity.Splash_Activity;
import ir.acupuncture.platform.Activity.UserLogin.SignUp_Activity;
import ir.acupuncture.platform.App;
import ir.acupuncture.platform.MainActivity;
import ir.acupuncture.platform.Model.Category;
import ir.acupuncture.platform.ViewModel.MainViewModel;
import ir.acupuncture.platform.database.DBHelper;
import ir.acupuncture.platform.util.IabHelper;
import ir.acupuncture.platform.util.IabResult;
import ir.acupuncture.platform.util.Inventory;
import ir.acupuncture.platform.util.Netconnection;
import ir.acupuncture.platform.util.Purchase;
import ir.persiscode.subscribebazaar.R;
import java.util.ArrayList;
import java.util.Locale;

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
    ArrayList<String> catId_list;
    ArrayList<Category> categoryArrayList;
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
    private ArrayList<String> list_sku;
    LinearLayout llIntro;
    IabHelper mHelper;
    private String mParam1;
    private String mParam2;
    IInAppBillingService mService;
    private ServiceConnection mServiceConn;
    private MainViewModel mainViewModel;
    SharedPreferences preferences;
    ProgressBar progressBar_GetAll;
    ArrayList<String> sku_list;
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
    IabHelper.QueryInventoryFinishedListener mGotInventoryListener = new IabHelper.QueryInventoryFinishedListener() { // from class: ir.acupuncture.platform.fragments.SettingFragment.9
        @Override // ir.acupuncture.platform.util.IabHelper.QueryInventoryFinishedListener
        public void onQueryInventoryFinished(IabResult iabResult, Inventory inventory) {
            if (SettingFragment.this.mHelper == null) {
                return;
            }
            if (iabResult.isFailure()) {
                SettingFragment.this.progressBar_GetAll.setVisibility(8);
                SettingFragment.this.lin_getall.setVisibility(0);
                Toast.makeText(SettingFragment.this.getActivity(), R.string.get_list_bazaar, 0).show();
                return;
            }
            for (int i = 0; i < SettingFragment.this.sku_list.size(); i++) {
                Purchase purchase = inventory.getPurchase(SettingFragment.this.sku_list.get(i));
                if (purchase != null && SettingFragment.this.verifyDeveloperPayload(purchase)) {
                    SettingFragment.this.mainViewModel.Save_Buyed_item_Sku(SettingFragment.this.getActivity(), SettingFragment.this.catId_list.get(i), "1");
                    SettingFragment.success_perchase = true;
                } else {
                    SettingFragment.fail_perchase = true;
                }
            }
            if (SettingFragment.success_perchase) {
                Toast.makeText(SettingFragment.this.getActivity(), SettingFragment.this.getActivity().getResources().getString(R.string.recoverd), 0).show();
            } else {
                Toast.makeText(SettingFragment.this.getActivity(), SettingFragment.this.getActivity().getResources().getString(R.string.fail_recoverd), 0).show();
            }
            SettingFragment.this.progressBar_GetAll.setVisibility(8);
            SettingFragment.this.lin_getall.setVisibility(0);
        }
    };
    IabHelper.OnConsumeFinishedListener mConsumeFinishedListener = new IabHelper.OnConsumeFinishedListener() { // from class: ir.acupuncture.platform.fragments.SettingFragment.10
        @Override // ir.acupuncture.platform.util.IabHelper.OnConsumeFinishedListener
        public void onConsumeFinished(Purchase purchase, IabResult iabResult) {
            if (SettingFragment.this.mHelper == null) {
                return;
            }
            iabResult.isSuccess();
        }
    };

    @Override // androidx.fragment.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        try {
            if (this.mService != null) {
                getActivity().unbindService(this.mServiceConn);
            }
            IabHelper iabHelper = this.mHelper;
            if (iabHelper != null) {
                iabHelper.dispose();
                this.mHelper = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onDetach() {
        super.onDetach();
        try {
            if (this.mService != null) {
                getActivity().unbindService(this.mServiceConn);
            }
            IabHelper iabHelper = this.mHelper;
            if (iabHelper != null) {
                iabHelper.dispose();
                this.mHelper = null;
            }
        } catch (Exception e) {
            App.getInstance().logEvent("setting ondestroy" + e.getMessage(), new String[0]);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        if (!this.mainViewModel.Get_Phone_Number().equals("") || !this.mainViewModel.Get_Phone_Number().isEmpty()) {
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
        this.list_sku = new ArrayList<>();
        for (int i = 0; i < this.dbHelper.getAllMethod(this.mainViewModel).size(); i++) {
            this.list_sku.add(this.dbHelper.getAllMethod(this.mainViewModel).get(i).getSku());
        }
        this.list_sku.add("all");
        App.getInstance().logEvent("SettingFragment onViewCreated", new String[0]);
        this.dbHelper = new DBHelper(getActivity());
        if (Netconnection.isOnline(getActivity())) {
            bazaar();
        }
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
        if (!this.mainViewModel.Get_Phone_Number().equals("") || !this.mainViewModel.Get_Phone_Number().isEmpty()) {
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
                    for (int i2 = 0; i2 < SettingFragment.this.list_sku.size(); i2++) {
                        SettingFragment.this.dbHelper.setMethodFree_Sku(SettingFragment.this.mainViewModel, (String) SettingFragment.this.list_sku.get(i2), "1");
                        SettingFragment.this.editor.putBoolean(((String) SettingFragment.this.list_sku.get(i2)) + "_paid", false);
                    }
                    SettingFragment.this.mainViewModel.Save_Login_Number(SettingFragment.this.getActivity(), "");
                    SettingFragment.this.all_purchase1.setText(SettingFragment.this.getResources().getString(R.string.login_txt_setting1));
                    SettingFragment.this.txt_get_all.setText(SettingFragment.this.getResources().getString(R.string.login_txt));
                    SettingFragment.this.lin_getall.setBackgroundResource(R.drawable.bg_login_setting);
                    SettingFragment.this.txt_get_all.setTextColor(Color.parseColor("#ffffff"));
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
        this.categoryArrayList = new ArrayList<>();
        this.catId_list = new ArrayList<>();
        this.sku_list = new ArrayList<>();
        this.categoryArrayList = this.dbHelper.getAllCategory();
        for (int i2 = 0; i2 < this.categoryArrayList.size(); i2++) {
            this.catId_list.add(this.categoryArrayList.get(i2).getId());
            this.sku_list.add(this.mainViewModel.Get_Sku_Catid(this.categoryArrayList.get(i2).getNameEn()));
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

    private void bazaar() {
        try {
            this.mainViewModel = (MainViewModel) ViewModelProviders.of(this).get(MainViewModel.class);
            this.dbHelper = new DBHelper(getActivity());
            this.mServiceConn = new ServiceConnection() { // from class: ir.acupuncture.platform.fragments.SettingFragment.7
                @Override // android.content.ServiceConnection
                public void onServiceDisconnected(ComponentName componentName) {
                    SettingFragment.this.mService = null;
                }

                @Override // android.content.ServiceConnection
                public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
                    SettingFragment.this.mService = IInAppBillingService.Stub.asInterface(iBinder);
                }
            };
            try {
                this.intent = new Intent("com.android.vending.billing.InAppBillingService.BIND").setPackage("com.android.vending");
                getActivity().bindService(this.intent, this.mServiceConn, 1);
            } catch (Exception e) {
                e.printStackTrace();
            }
            IabHelper iabHelper = new IabHelper(getActivity(), "MIHNMA0GCSqGSIb3DQEBAQUAA4G7ADCBtwKBrwDEdzDzDCQhC7b02w5jvvGU1xtEcW9F88oS4AD49ta7qodVIdHRZs67CKhhPhuzvGWwcfEWlcVqoblS+jsgvqi7pf+ilTFFa/xGjuD8VSlCk00rcjhFJYhsA4KT1vct/iL0i9pkKwpte1MKwYy9M6XT9iosEThMbA+ovWgSoV4DEi+o5BvjCD9LWTEoFGtkyVx5gwOZiyN+W+RLS7L2pqEXkZ/rP2ZhnFme+rIKwK8CAwEAAQ==");
            this.mHelper = iabHelper;
            iabHelper.startSetup(new IabHelper.OnIabSetupFinishedListener() { // from class: ir.acupuncture.platform.fragments.SettingFragment.8
                @Override // ir.acupuncture.platform.util.IabHelper.OnIabSetupFinishedListener
                public void onIabSetupFinished(IabResult iabResult) {
                    if (iabResult.isSuccess() && SettingFragment.this.mHelper != null) {
                        iabResult.isSuccess();
                    }
                }
            });
        } catch (Exception e2) {
            App.getInstance().logEvent("bazaar setting " + e2.getMessage(), new String[0]);
            e2.printStackTrace();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onStop() {
        try {
            getActivity().unbindService(this.mServiceConn);
        } catch (Exception e) {
            e.printStackTrace();
        }
        super.onStop();
    }

    @Override // androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        bazaar();
    }

    @Override // androidx.fragment.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
        bazaar();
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

    boolean verifyDeveloperPayload(Purchase purchase) {
        purchase.getDeveloperPayload();
        return true;
    }
}
