package ir.acupuncture.platform.fragments;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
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
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.BaseRequestOptions;
import com.bumptech.glide.request.RequestOptions;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import ir.acupuncture.platform.App;
import ir.acupuncture.platform.Listener.MyOnClickListener;
import ir.acupuncture.platform.MainActivity;
import ir.acupuncture.platform.Model.Category;
import ir.acupuncture.platform.Model.DataModel.Diverjent.DiverjentPain;
import ir.acupuncture.platform.Model.DataModel.Method;
import ir.acupuncture.platform.Model.DataModel.PsychoPain;
import ir.acupuncture.platform.Model.DataModel.PsychotypeCat;
import ir.acupuncture.platform.Model.DataModel.Shoutcut_Disharmoni.DisharmonyPain;
import ir.acupuncture.platform.Model.DataModel.Shoutcut_Disharmoni.ShortcutExtraPain;
import ir.acupuncture.platform.Model.DataModel.TangPain;
import ir.acupuncture.platform.ViewModel.MainViewModel;
import ir.acupuncture.platform.database.DBHelper;
import ir.acupuncture.platform.util.IabHelper;
import ir.acupuncture.platform.util.IabResult;
import ir.acupuncture.platform.util.Inventory;
import ir.acupuncture.platform.util.Netconnection;
import ir.acupuncture.platform.util.Purchase;
import ir.persiscode.subscribebazaar.R;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class Purchase_PsychoPain_Fragment extends Fragment implements MyOnClickListener {
    private static final String ARG_PARAM_psychoCat = "param1";
    private static final String ARG_PARAM_psychoPain = "param1";
    static final int RC_REQUEST = 10001;
    static final String TAG = "PurchaseFragment";
    static final int TANK_MAX = 4;
    static String state_sku = "";
    ImageView back_purchase;
    Button btn_purchase_price;
    Button btn_purchase_price_all;
    DBHelper dbHelper;
    TextView des_txt;
    ImageView img_bk_home;
    private Intent intent;
    LinearLayout lin_gmail;
    FrameLayout linear_back_home;
    IabHelper mHelper;
    private String mParam_psychoCat;
    private String mParam_psychoPain;
    IInAppBillingService mService;
    private ServiceConnection mServiceConn;
    private MainViewModel mainViewModel;
    private TextView p_view;
    ImageView premium_img_item;
    TextView premium_title_item;
    ProgressBar progressBar_purchase;
    ProgressBar progressBar_purchase_all;
    private PsychotypeCat psycho_cat;
    RelativeLayout rel_purchase;
    RelativeLayout rel_purchase_all;
    TextView txt_all;
    TextView txt_bk_home;
    TextView txt_chest;
    TextView txt_contact;
    TextView txt_purchase_tlbar;
    TextView txt_state_purchase;
    String SKU_Buy = "buy_test";
    IabHelper.QueryInventoryFinishedListener mGotInventoryListener = new IabHelper.QueryInventoryFinishedListener() { // from class: ir.acupuncture.platform.fragments.Purchase_PsychoPain_Fragment.8
        @Override // ir.acupuncture.platform.util.IabHelper.QueryInventoryFinishedListener
        public void onQueryInventoryFinished(IabResult iabResult, Inventory inventory) {
            Purchase purchase;
            if (Purchase_PsychoPain_Fragment.this.mHelper == null || iabResult.isFailure() || (purchase = inventory.getPurchase(Purchase_PsychoPain_Fragment.this.SKU_Buy)) == null || !Purchase_PsychoPain_Fragment.this.verifyDeveloperPayload(purchase)) {
                return;
            }
            Purchase_PsychoPain_Fragment.this.mHelper.consumeAsync(inventory.getPurchase(Purchase_PsychoPain_Fragment.this.SKU_Buy), Purchase_PsychoPain_Fragment.this.mConsumeFinishedListener);
        }
    };
    IabHelper.OnIabPurchaseFinishedListener mPurchaseFinishedListener = new IabHelper.OnIabPurchaseFinishedListener() { // from class: ir.acupuncture.platform.fragments.Purchase_PsychoPain_Fragment.9
        @Override // ir.acupuncture.platform.util.IabHelper.OnIabPurchaseFinishedListener
        public void onIabPurchaseFinished(IabResult iabResult, Purchase purchase) {
            if (Purchase_PsychoPain_Fragment.this.mHelper == null || iabResult.isFailure() || !Purchase_PsychoPain_Fragment.this.verifyDeveloperPayload(purchase)) {
                return;
            }
            if (purchase.getSku().equals(Purchase_PsychoPain_Fragment.this.SKU_Buy)) {
                Purchase_PsychoPain_Fragment.this.mHelper.consumeAsync(purchase, Purchase_PsychoPain_Fragment.this.mConsumeFinishedListener);
            } else {
                Purchase_PsychoPain_Fragment.this.txt_state_purchase.setText(Purchase_PsychoPain_Fragment.this.getActivity().getResources().getString(R.string.un_purchase));
            }
        }
    };
    IabHelper.OnConsumeFinishedListener mConsumeFinishedListener = new IabHelper.OnConsumeFinishedListener() { // from class: ir.acupuncture.platform.fragments.Purchase_PsychoPain_Fragment.10
        @Override // ir.acupuncture.platform.util.IabHelper.OnConsumeFinishedListener
        public void onConsumeFinished(Purchase purchase, IabResult iabResult) {
            if (Purchase_PsychoPain_Fragment.this.mHelper == null) {
                return;
            }
            iabResult.isSuccess();
        }
    };

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void Category_Normal(Activity activity, int i, Category category) {
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void Category_Premium(Activity activity, int i, Category category) {
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void Disharmony_Normal(Activity activity, int i, DisharmonyPain disharmonyPain) {
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void Disharmony_Premium(Activity activity, int i, DisharmonyPain disharmonyPain) {
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void DiverlentPains_Normal(Activity activity, int i, DiverjentPain diverjentPain) {
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void DiverlentPains_Premium(Activity activity, int i, DiverjentPain diverjentPain) {
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void Image_click(Context context, int i, ArrayList<String> arrayList, String str) {
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void Image_click_item(Context context, int i, String str) {
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void Method_Normal(Activity activity, int i, Method method) {
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void Method_Premium(Activity activity, int i, Method method) {
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void Pain_Bkmark(Activity activity) {
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void PsyChoTypePain_Normal(Activity activity, int i, PsychoPain psychoPain) {
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void PsyChoTypePain_Premium(Activity activity, int i, PsychoPain psychoPain) {
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void PsyChoType_Normal(Activity activity, int i, PsychotypeCat psychotypeCat, String str) {
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void PsyChoType_Premium(Activity activity, int i, PsychotypeCat psychotypeCat, String str) {
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void ShortcutPain_Normal(Activity activity, int i, ShortcutExtraPain shortcutExtraPain) {
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void ShortcutPain_Premium(Activity activity, int i, ShortcutExtraPain shortcutExtraPain) {
    }

    public static Purchase_PsychoPain_Fragment newInstance(String str, String str2) {
        Purchase_PsychoPain_Fragment purchase_PsychoPain_Fragment = new Purchase_PsychoPain_Fragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable("param1", str);
        bundle.putSerializable("param1", str2);
        purchase_PsychoPain_Fragment.setArguments(bundle);
        return purchase_PsychoPain_Fragment;
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (getArguments() != null) {
            this.mParam_psychoPain = getArguments().getString("param1");
            this.mParam_psychoCat = getArguments().getString("param1");
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        return layoutInflater.inflate(R.layout.fragment_purchase, viewGroup, false);
    }

    @Override // androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle bundle) {
        super.onViewCreated(view, bundle);
        this.mServiceConn = new ServiceConnection() { // from class: ir.acupuncture.platform.fragments.Purchase_PsychoPain_Fragment.1
            @Override // android.content.ServiceConnection
            public void onServiceDisconnected(ComponentName componentName) {
                Purchase_PsychoPain_Fragment.this.mService = null;
            }

            @Override // android.content.ServiceConnection
            public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
                Purchase_PsychoPain_Fragment.this.mService = IInAppBillingService.Stub.asInterface(iBinder);
            }
        };
        this.intent = new Intent("com.android.vending.billing.InAppBillingService.BIND").setPackage("com.android.vending");
        getActivity().bindService(this.intent, this.mServiceConn, 1);
        this.mainViewModel = (MainViewModel) ViewModelProviders.of(this).get(MainViewModel.class);
        this.dbHelper = new DBHelper(getActivity());
        App.getInstance().logEvent("PurchaseFragment onViewCreated", new String[0]);
        IabHelper iabHelper = new IabHelper(getActivity(), "MIHNMA0GCSqGSIb3DQEBAQUAA4G7ADCBtwKBrwDEdzDzDCQhC7b02w5jvvGU1xtEcW9F88oS4AD49ta7qodVIdHRZs67CKhhPhuzvGWwcfEWlcVqoblS+jsgvqi7pf+ilTFFa/xGjuD8VSlCk00rcjhFJYhsA4KT1vct/iL0i9pkKwpte1MKwYy9M6XT9iosEThMbA+ovWgSoV4DEi+o5BvjCD9LWTEoFGtkyVx5gwOZiyN+W+RLS7L2pqEXkZ/rP2ZhnFme+rIKwK8CAwEAAQ==");
        this.mHelper = iabHelper;
        iabHelper.enableDebugLogging(true);
        if (!this.mParam_psychoPain.isEmpty()) {
            this.psycho_cat = this.dbHelper.getPsyChoType(this.mParam_psychoPain);
        } else {
            this.psycho_cat = this.dbHelper.getPsyChoType(this.mParam_psychoCat);
        }
        this.txt_chest = (TextView) view.findViewById(R.id.txt_chest);
        this.txt_all = (TextView) view.findViewById(R.id.txt_all);
        this.rel_purchase_all = (RelativeLayout) view.findViewById(R.id.rel_purchase_all);
        this.rel_purchase = (RelativeLayout) view.findViewById(R.id.rel_purchase);
        this.txt_contact = (TextView) view.findViewById(R.id.txt_contact);
        this.des_txt = (TextView) view.findViewById(R.id.des_txt);
        this.txt_purchase_tlbar = (TextView) view.findViewById(R.id.txt_purchase_tlbar);
        this.back_purchase = (ImageView) view.findViewById(R.id.back_purchase);
        this.img_bk_home = (ImageView) view.findViewById(R.id.img_bk_home);
        this.txt_bk_home = (TextView) view.findViewById(R.id.txt_bk_home);
        this.premium_img_item = (ImageView) view.findViewById(R.id.premium_img_item);
        this.premium_title_item = (TextView) view.findViewById(R.id.premium_title_item);
        this.btn_purchase_price_all = (Button) view.findViewById(R.id.btn_purchase_price_all);
        this.txt_state_purchase = (TextView) view.findViewById(R.id.txt_state_purchase);
        this.btn_purchase_price = (Button) view.findViewById(R.id.btn_purchase_price);
        this.lin_gmail = (LinearLayout) view.findViewById(R.id.lin_gmail);
        this.linear_back_home = (FrameLayout) view.findViewById(R.id.linear_back_home);
        this.btn_purchase_price.setVisibility(8);
        this.btn_purchase_price_all.setVisibility(8);
        this.btn_purchase_price.setVisibility(0);
        this.btn_purchase_price_all.setVisibility(0);
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            this.img_bk_home.setImageDrawable(getActivity().getResources().getDrawable(R.drawable.ic_circle_back_fa));
            RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.rel_purchase_all.getLayoutParams();
            layoutParams.addRule(9);
            this.rel_purchase_all.setLayoutParams(layoutParams);
            RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) this.rel_purchase.getLayoutParams();
            layoutParams2.addRule(9);
            this.rel_purchase.setLayoutParams(layoutParams2);
            RelativeLayout.LayoutParams layoutParams3 = (RelativeLayout.LayoutParams) this.back_purchase.getLayoutParams();
            layoutParams3.addRule(11);
            this.back_purchase.setLayoutParams(layoutParams3);
            this.back_purchase.setImageResource(R.drawable.ic_back_right);
            this.txt_purchase_tlbar.setGravity(GravityCompat.START);
            this.txt_chest.setGravity(GravityCompat.START);
            this.txt_all.setGravity(GravityCompat.START);
        } else {
            RelativeLayout.LayoutParams layoutParams4 = (RelativeLayout.LayoutParams) this.back_purchase.getLayoutParams();
            layoutParams4.addRule(9);
            this.back_purchase.setLayoutParams(layoutParams4);
            this.img_bk_home.setImageDrawable(getActivity().getResources().getDrawable(R.drawable.ic_circle_back_en));
            RelativeLayout.LayoutParams layoutParams5 = (RelativeLayout.LayoutParams) this.rel_purchase_all.getLayoutParams();
            layoutParams5.addRule(11);
            this.rel_purchase_all.setLayoutParams(layoutParams5);
            RelativeLayout.LayoutParams layoutParams6 = (RelativeLayout.LayoutParams) this.rel_purchase.getLayoutParams();
            layoutParams6.addRule(11);
            this.rel_purchase.setLayoutParams(layoutParams6);
        }
        if (this.mainViewModel.Get_Price_App().equals("")) {
            this.btn_purchase_price_all.setText("- - T");
        } else {
            this.btn_purchase_price_all.setText(this.mainViewModel.Get_Price_App() + " T");
        }
        this.img_bk_home.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Purchase_PsychoPain_Fragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                Purchase_PsychoPain_Fragment.this.getActivity().getSupportFragmentManager().popBackStack();
            }
        });
        this.btn_purchase_price.setText(this.psycho_cat.getPrice() + " T");
        this.mHelper.startSetup(new IabHelper.OnIabSetupFinishedListener() { // from class: ir.acupuncture.platform.fragments.Purchase_PsychoPain_Fragment.3
            @Override // ir.acupuncture.platform.util.IabHelper.OnIabSetupFinishedListener
            public void onIabSetupFinished(IabResult iabResult) {
                if (iabResult.isSuccess() && Purchase_PsychoPain_Fragment.this.mHelper != null && iabResult.isSuccess()) {
                    Purchase_PsychoPain_Fragment.this.mHelper.queryInventoryAsync(Purchase_PsychoPain_Fragment.this.mGotInventoryListener);
                }
            }
        });
        this.back_purchase.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Purchase_PsychoPain_Fragment.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                Purchase_PsychoPain_Fragment.this.getActivity().getSupportFragmentManager().popBackStack();
            }
        });
        setData_Item(this.psycho_cat);
        this.btn_purchase_price.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Purchase_PsychoPain_Fragment.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                if (Purchase_PsychoPain_Fragment.this.mainViewModel.isPackageInstalled("com.farsitel.bazaar", Purchase_PsychoPain_Fragment.this.getActivity().getPackageManager())) {
                    if (Netconnection.isOnline(Purchase_PsychoPain_Fragment.this.getActivity())) {
                        if (Purchase_PsychoPain_Fragment.this.mHelper != null) {
                            try {
                                Purchase_PsychoPain_Fragment.this.txt_state_purchase.setVisibility(0);
                                Purchase_PsychoPain_Fragment.this.btn_purchase_price.setBackground(Purchase_PsychoPain_Fragment.this.getActivity().getResources().getDrawable(R.drawable.all_buy_slct));
                                Purchase_PsychoPain_Fragment.this.txt_state_purchase.setText("Please wait…");
                                Purchase_PsychoPain_Fragment.state_sku = "one";
                                Purchase_PsychoPain_Fragment purchase_PsychoPain_Fragment = Purchase_PsychoPain_Fragment.this;
                                purchase_PsychoPain_Fragment.SKU_Buy = purchase_PsychoPain_Fragment.mainViewModel.Get_Sku_Catid(Purchase_PsychoPain_Fragment.this.psycho_cat.getNameEn());
                                Purchase_PsychoPain_Fragment.this.mHelper.launchPurchaseFlow(Purchase_PsychoPain_Fragment.this.getActivity(), Purchase_PsychoPain_Fragment.this.SKU_Buy, Purchase_PsychoPain_Fragment.RC_REQUEST, Purchase_PsychoPain_Fragment.this.mPurchaseFinishedListener, "buyed");
                                return;
                            } catch (IllegalStateException e) {
                                FirebaseCrashlytics.getInstance().recordException(e);
                                Purchase_PsychoPain_Fragment.this.txt_state_purchase.setVisibility(4);
                                Purchase_PsychoPain_Fragment.this.btn_purchase_price.setBackground(Purchase_PsychoPain_Fragment.this.getActivity().getResources().getDrawable(R.drawable.slctor_buy));
                                Toast.makeText(Purchase_PsychoPain_Fragment.this.getActivity(), Purchase_PsychoPain_Fragment.this.getActivity().getResources().getString(R.string.retry), 0).show();
                                Purchase_PsychoPain_Fragment.this.mHelper.flagEndAsync();
                                return;
                            }
                        }
                        return;
                    }
                    Toast.makeText(Purchase_PsychoPain_Fragment.this.getActivity(), Purchase_PsychoPain_Fragment.this.getActivity().getResources().getString(R.string.no_internet), 0).show();
                    return;
                }
                Toast.makeText(Purchase_PsychoPain_Fragment.this.getActivity(), "برنامه بازار نصب نمیباشد.", 0).show();
            }
        });
        this.btn_purchase_price_all.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Purchase_PsychoPain_Fragment.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                if (Purchase_PsychoPain_Fragment.this.mainViewModel.isPackageInstalled("com.farsitel.bazaar", Purchase_PsychoPain_Fragment.this.getActivity().getPackageManager())) {
                    if (Netconnection.isOnline(Purchase_PsychoPain_Fragment.this.getActivity())) {
                        if (Purchase_PsychoPain_Fragment.this.mHelper != null) {
                            try {
                                Purchase_PsychoPain_Fragment.this.txt_state_purchase.setVisibility(0);
                                Purchase_PsychoPain_Fragment.state_sku = "all";
                                Purchase_PsychoPain_Fragment.this.btn_purchase_price_all.setBackground(Purchase_PsychoPain_Fragment.this.getActivity().getResources().getDrawable(R.drawable.all_buy_slct));
                                Purchase_PsychoPain_Fragment.this.txt_state_purchase.setText("Please wait…");
                                Purchase_PsychoPain_Fragment purchase_PsychoPain_Fragment = Purchase_PsychoPain_Fragment.this;
                                purchase_PsychoPain_Fragment.SKU_Buy = purchase_PsychoPain_Fragment.mainViewModel.Get_Sku_App();
                                Purchase_PsychoPain_Fragment.this.mHelper.launchPurchaseFlow(Purchase_PsychoPain_Fragment.this.getActivity(), Purchase_PsychoPain_Fragment.this.SKU_Buy, Purchase_PsychoPain_Fragment.RC_REQUEST, Purchase_PsychoPain_Fragment.this.mPurchaseFinishedListener, "buyed_app");
                                return;
                            } catch (IllegalStateException e) {
                                FirebaseCrashlytics.getInstance().recordException(e);
                                Purchase_PsychoPain_Fragment.this.txt_state_purchase.setVisibility(4);
                                Purchase_PsychoPain_Fragment.this.btn_purchase_price_all.setBackground(Purchase_PsychoPain_Fragment.this.getActivity().getResources().getDrawable(R.drawable.slctor_buy_all_app));
                                Toast.makeText(Purchase_PsychoPain_Fragment.this.getActivity(), Purchase_PsychoPain_Fragment.this.getActivity().getResources().getString(R.string.retry), 0).show();
                                Purchase_PsychoPain_Fragment.this.mHelper.flagEndAsync();
                                return;
                            }
                        }
                        return;
                    }
                    Toast.makeText(Purchase_PsychoPain_Fragment.this.getActivity(), Purchase_PsychoPain_Fragment.this.getActivity().getResources().getString(R.string.no_internet), 0).show();
                    return;
                }
                Toast.makeText(Purchase_PsychoPain_Fragment.this.getActivity(), "پلیکیشن بازار نصب نمیباشد.", 0).show();
            }
        });
        this.lin_gmail.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Purchase_PsychoPain_Fragment.7
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                Purchase_PsychoPain_Fragment.this.mainViewModel.SendEmail(Purchase_PsychoPain_Fragment.this.getActivity(), "diamondappsdevs@gmail.com");
            }
        });
    }

    private void queryPurchasedItems() {
        if (!this.mHelper.isSetupDone() || this.mHelper.isAsyncInProgress()) {
            return;
        }
        this.mHelper.queryInventoryAsync(this.mGotInventoryListener);
    }

    @Override // androidx.fragment.app.Fragment
    public void onStart() {
        queryPurchasedItems();
        super.onStart();
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        queryPurchasedItems();
        super.onResume();
    }

    @Override // androidx.fragment.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
    }

    @Override // androidx.fragment.app.Fragment
    public void onDetach() {
        super.onDetach();
    }

    private void setData_Item(PsychotypeCat psychotypeCat) {
        if (!psychotypeCat.getIcon().isEmpty()) {
            Glide.with(getActivity()).load(psychotypeCat.getIcon()).placeholder(R.drawable.ic_skeleton).apply((BaseRequestOptions<?>) new RequestOptions().override(56, 56)).into(this.premium_img_item);
        }
        if (this.mainViewModel.GetLanguage_Slcted().equals("en-US")) {
            this.mainViewModel.Product_Regular(getActivity(), this.des_txt);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_state_purchase);
            this.mainViewModel.Product_Regular(getActivity(), this.premium_title_item);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_chest);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_contact);
            this.mainViewModel.Product_Regular(getActivity(), this.btn_purchase_price_all);
            this.mainViewModel.Product_Regular(getActivity(), this.btn_purchase_price);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_bk_home);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_purchase_tlbar);
            this.mainViewModel.Product_Bold(getActivity(), this.txt_all);
            this.premium_title_item.setText(psychotypeCat.getNameEn());
            return;
        }
        this.mainViewModel.Iransans_Regular(getActivity(), this.premium_title_item);
        this.mainViewModel.Iransans_Regular(getActivity(), this.btn_purchase_price_all);
        this.mainViewModel.Iransans_Regular(getActivity(), this.btn_purchase_price);
        this.mainViewModel.Iransans_Regular(getActivity(), this.txt_state_purchase);
        this.mainViewModel.Iransans_Regular(getActivity(), this.txt_chest);
        this.mainViewModel.Iransans_Regular(getActivity(), this.txt_contact);
        this.mainViewModel.Iransans_Regular(getActivity(), this.txt_bk_home);
        this.mainViewModel.Iransans_Regular(getActivity(), this.txt_purchase_tlbar);
        this.mainViewModel.Iransans_Regular(getActivity(), this.des_txt);
        this.mainViewModel.Iransans_Bold(getActivity(), this.txt_all);
        this.premium_title_item.setText(psychotypeCat.getNameFa());
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void Pain_Normal(Activity activity, int i, TangPain tangPain) {
        openFragment(DetailFragment.newInstance(tangPain.getCatId(), tangPain.getId(), tangPain.getTitleEn(), tangPain.getTitleFa()));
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
    public void onActivityResult(int i, int i2, Intent intent) {
        IabHelper iabHelper = this.mHelper;
        if (iabHelper == null || iabHelper.handleActivityResult(i, i2, intent)) {
            return;
        }
        super.onActivityResult(i, i2, intent);
    }

    boolean verifyDeveloperPayload(Purchase purchase) {
        purchase.getDeveloperPayload();
        return true;
    }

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
}
