package ir.acupuncture.platform.fragments;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.core.content.ContextCompat;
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
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProviders;
import com.android.vending.billing.IInAppBillingService;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.Key;
import com.bumptech.glide.request.BaseRequestOptions;
import com.bumptech.glide.request.RequestOptions;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.zarinpal.ewallets.purchase.OnCallbackRequestPaymentListener;
import com.zarinpal.ewallets.purchase.PaymentRequest;
import com.zarinpal.ewallets.purchase.ZarinPal;
import ir.acupuncture.platform.Activity.UserLogin.SignUp_Activity;
import ir.acupuncture.platform.App;
import ir.acupuncture.platform.Interface.APIInterface_Server;
import ir.acupuncture.platform.Listener.MyOnClickListener;
import ir.acupuncture.platform.MainActivity;
import ir.acupuncture.platform.Model.BuyModel;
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
import ir.acupuncture.platform.service.APIClient_Server;
import ir.acupuncture.platform.util.Netconnection;
import ir.persiscode.subscribebazaar.R;
import java.io.UnsupportedEncodingException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import org.json.JSONException;
import org.json.JSONObject;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/* JADX INFO: loaded from: classes2.dex */
public class ZPurchaseTungFragment extends Fragment implements MyOnClickListener {
    private static final String ARG_PARAM1 = "param1";
    private static final String PAYMENT_STATUS = "paymentStatus";
    static final int RC_REQUEST = 10001;
    private static final String REF_ID = "refId";
    static final String TAG = "PurchaseZarinpal";
    static final int TANK_MAX = 4;
    static String state_sku = "";
    private APIInterface_Server apiService;
    ImageView back_purchase;
    Button btn_purchase_price;
    Button btn_purchase_price_all;
    private Method category_obj;
    DBHelper dbHelper;
    TextView des_txt;
    SharedPreferences.Editor editor;
    ImageView img_bk_home;
    LinearLayout lin_gmail;
    FrameLayout linear_back_home;
    private String mParam1;
    IInAppBillingService mService;
    private MainViewModel mainViewModel;
    private TextView p_view;
    private String paymentStatus;
    SharedPreferences pref;
    ImageView premium_img_item;
    TextView premium_title_item;
    ProgressBar progressBar_purchase;
    ProgressBar progressBar_purchase_all;
    private String refId;
    RelativeLayout rel_purchase;
    RelativeLayout rel_purchase_all;
    RelativeLayout rel_purchase_all1;
    TextView txt_all;
    TextView txt_bk_home;
    TextView txt_chest;
    TextView txt_contact;
    TextView txt_price_app;
    TextView txt_price_part;
    TextView txt_purchase;
    TextView txt_purchase_tlbar;
    TextView txt_state_purchase;
    boolean purchaseResult = false;
    String SKU_Buy = "buy_test";
    private BroadcastReceiver _onProfileUpdate = new BroadcastReceiver() { // from class: ir.acupuncture.platform.fragments.ZPurchaseTungFragment.8
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String string = intent.getExtras().getString("productId");
            String string2 = intent.getExtras().getString("purchaseToken");
            ZPurchaseTungFragment.this.txt_state_purchase.setText("Please wait…");
            if (string != null && !string.equals("-11")) {
                ZPurchaseTungFragment.this.mainViewModel.Send_Buy_Api(ZPurchaseTungFragment.this.getActivity(), string, string2).observe(ZPurchaseTungFragment.this.getActivity(), new Observer<BuyModel>() { // from class: ir.acupuncture.platform.fragments.ZPurchaseTungFragment.8.1
                    @Override // androidx.lifecycle.Observer
                    public void onChanged(BuyModel buyModel) {
                        if (buyModel.getStatus().equals("Error")) {
                            ZPurchaseTungFragment.this.mainViewModel.Save_Buyed_item_Sku(ZPurchaseTungFragment.this.getActivity(), ZPurchaseTungFragment.this.category_obj.getId(), "0");
                            ZPurchaseTungFragment.this.lin_gmail.setVisibility(0);
                            ZPurchaseTungFragment.this.txt_state_purchase.setText("Failed to parse purchase data.");
                            ZPurchaseTungFragment.this.linear_back_home.setVisibility(8);
                            ZPurchaseTungFragment.this.dbHelper.setTungCatfree(ZPurchaseTungFragment.this.category_obj.getId(), "1");
                            ZPurchaseTungFragment.this.dbHelper.setMethodFree(ZPurchaseTungFragment.this.category_obj.getId(), "1");
                            return;
                        }
                        ZPurchaseTungFragment.this.mainViewModel.Save_Buyed_item_Sku(ZPurchaseTungFragment.this.getActivity(), ZPurchaseTungFragment.this.category_obj.getId(), "1");
                        ZPurchaseTungFragment.this.txt_state_purchase.setText("Purchased, thanks.");
                        ZPurchaseTungFragment.this.lin_gmail.setVisibility(8);
                        ZPurchaseTungFragment.this.linear_back_home.setVisibility(0);
                        ZPurchaseTungFragment.this.dbHelper.setTungCatfree(ZPurchaseTungFragment.this.category_obj.getId(), "0");
                        ZPurchaseTungFragment.this.dbHelper.setMethodFree(ZPurchaseTungFragment.this.category_obj.getId(), "0");
                    }
                });
                return;
            }
            ZPurchaseTungFragment.this.txt_state_purchase.setText(ZPurchaseTungFragment.this.getActivity().getResources().getString(R.string.un_purchase));
            if (ZPurchaseTungFragment.state_sku.equals("one")) {
                ZPurchaseTungFragment.this.btn_purchase_price.setBackground(ZPurchaseTungFragment.this.getActivity().getResources().getDrawable(R.drawable.slctor_buy));
            } else {
                ZPurchaseTungFragment.this.btn_purchase_price_all.setBackground(ZPurchaseTungFragment.this.getActivity().getResources().getDrawable(R.drawable.slctor_buy_all_app));
            }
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

    public static ZPurchaseTungFragment newInstance(String str, String str2, String str3) {
        ZPurchaseTungFragment zPurchaseTungFragment = new ZPurchaseTungFragment();
        Bundle bundle = new Bundle();
        bundle.putString(ARG_PARAM1, str);
        bundle.putString(PAYMENT_STATUS, str2);
        bundle.putString(REF_ID, str3);
        zPurchaseTungFragment.setArguments(bundle);
        return zPurchaseTungFragment;
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (getArguments() != null) {
            this.mParam1 = getArguments().getString(ARG_PARAM1);
            this.paymentStatus = getArguments().getString(PAYMENT_STATUS);
            this.refId = getArguments().getString(REF_ID);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        return layoutInflater.inflate(R.layout.fragment_purchase_zarinpal, viewGroup, false);
    }

    @Override // androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle bundle) {
        super.onViewCreated(view, bundle);
        this.mainViewModel = (MainViewModel) ViewModelProviders.of(this).get(MainViewModel.class);
        this.dbHelper = new DBHelper(getActivity());
        App.getInstance().logEvent("PurchaseZarinpalFragment onViewCreated", new String[0]);
        this.category_obj = this.dbHelper.getMethodInfo_Id(this.mParam1);
        this.apiService = APIClient_Server.getAPIService();
        this.txt_price_app = (TextView) view.findViewById(R.id.txt_price_app);
        this.txt_price_part = (TextView) view.findViewById(R.id.txt_price_part);
        this.txt_chest = (TextView) view.findViewById(R.id.txt_chest);
        this.txt_all = (TextView) view.findViewById(R.id.txt_all);
        this.rel_purchase_all = (RelativeLayout) view.findViewById(R.id.rel_purchase_all);
        this.rel_purchase_all1 = (RelativeLayout) view.findViewById(R.id.rel_purchase_all1);
        this.rel_purchase = (RelativeLayout) view.findViewById(R.id.rel_purchase);
        this.txt_contact = (TextView) view.findViewById(R.id.txt_contact);
        this.des_txt = (TextView) view.findViewById(R.id.des_txt);
        this.txt_purchase_tlbar = (TextView) view.findViewById(R.id.txt_purchase_tlbar);
        this.txt_purchase = (TextView) view.findViewById(R.id.txt_purchase);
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
        new DecimalFormat("#,###,###");
        String str = String.format("%,d", Long.valueOf(Long.parseLong(String.valueOf(Integer.parseInt(this.category_obj.getPrice().toString())))));
        String str2 = String.format("%,d", Long.valueOf(Long.parseLong(String.valueOf(Integer.parseInt(this.mainViewModel.Get_Price_App().toString())))));
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            if (str2.equals("")) {
                this.txt_price_app.setText("- - \n تومان");
            } else {
                this.txt_price_app.setText(str2 + " \n تومان");
            }
            this.txt_price_part.setText(str + " تومان");
            this.img_bk_home.setImageDrawable(getActivity().getResources().getDrawable(R.drawable.ic_circle_back_fa));
            RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.rel_purchase_all.getLayoutParams();
            layoutParams.addRule(9);
            this.rel_purchase_all.setLayoutParams(layoutParams);
            RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) this.rel_purchase_all1.getLayoutParams();
            layoutParams2.addRule(9);
            this.rel_purchase_all1.setLayoutParams(layoutParams2);
            RelativeLayout.LayoutParams layoutParams3 = (RelativeLayout.LayoutParams) this.rel_purchase.getLayoutParams();
            layoutParams3.addRule(9);
            this.rel_purchase.setLayoutParams(layoutParams3);
            RelativeLayout.LayoutParams layoutParams4 = (RelativeLayout.LayoutParams) this.back_purchase.getLayoutParams();
            layoutParams4.addRule(11);
            this.back_purchase.setLayoutParams(layoutParams4);
            this.back_purchase.setImageResource(R.drawable.ic_back_right);
            this.txt_purchase_tlbar.setGravity(GravityCompat.START);
            this.txt_chest.setGravity(GravityCompat.START);
            this.des_txt.setGravity(GravityCompat.START);
            this.txt_all.setGravity(GravityCompat.START);
            this.txt_price_app.setGravity(17);
            RelativeLayout.LayoutParams layoutParams5 = (RelativeLayout.LayoutParams) this.txt_price_part.getLayoutParams();
            layoutParams5.addRule(1, R.id.rel_purchase);
            this.txt_price_part.setLayoutParams(layoutParams5);
        } else {
            if (str2.equals("")) {
                this.txt_price_app.setText("- - \n TOMAN");
            } else {
                this.txt_price_app.setText(str2 + " \n TOMAN");
            }
            this.txt_price_part.setText(str + " TOMAN");
            RelativeLayout.LayoutParams layoutParams6 = (RelativeLayout.LayoutParams) this.back_purchase.getLayoutParams();
            layoutParams6.addRule(9);
            this.back_purchase.setLayoutParams(layoutParams6);
            this.img_bk_home.setImageDrawable(getActivity().getResources().getDrawable(R.drawable.ic_circle_back_en));
            RelativeLayout.LayoutParams layoutParams7 = (RelativeLayout.LayoutParams) this.rel_purchase.getLayoutParams();
            layoutParams7.addRule(11);
            this.rel_purchase.setLayoutParams(layoutParams7);
            RelativeLayout.LayoutParams layoutParams8 = (RelativeLayout.LayoutParams) this.txt_price_part.getLayoutParams();
            layoutParams8.addRule(0, R.id.rel_purchase);
            this.txt_price_part.setLayoutParams(layoutParams8);
            RelativeLayout.LayoutParams layoutParams9 = (RelativeLayout.LayoutParams) this.rel_purchase_all.getLayoutParams();
            layoutParams9.addRule(11);
            this.rel_purchase_all.setLayoutParams(layoutParams9);
            RelativeLayout.LayoutParams layoutParams10 = (RelativeLayout.LayoutParams) this.rel_purchase_all1.getLayoutParams();
            layoutParams10.addRule(11);
            this.rel_purchase_all1.setLayoutParams(layoutParams10);
        }
        this.img_bk_home.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.ZPurchaseTungFragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                ZPurchaseTungFragment.this.getActivity().getSupportFragmentManager().popBackStack();
            }
        });
        this.back_purchase.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.ZPurchaseTungFragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                ZPurchaseTungFragment.this.getActivity().getSupportFragmentManager().popBackStack();
            }
        });
        setData_Item(this.category_obj);
        this.btn_purchase_price.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.ZPurchaseTungFragment.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                ZPurchaseTungFragment zPurchaseTungFragment = ZPurchaseTungFragment.this;
                zPurchaseTungFragment.pref = zPurchaseTungFragment.getContext().getSharedPreferences("prefs", 0);
                ZPurchaseTungFragment zPurchaseTungFragment2 = ZPurchaseTungFragment.this;
                zPurchaseTungFragment2.editor = zPurchaseTungFragment2.pref.edit();
                if (!ZPurchaseTungFragment.this.mainViewModel.Get_Phone_Number().isEmpty() && !ZPurchaseTungFragment.this.mainViewModel.Get_Phone_Number().equals("")) {
                    if (!ZPurchaseTungFragment.this.checkMobile()) {
                        Toast.makeText(ZPurchaseTungFragment.this.getActivity(), ZPurchaseTungFragment.this.getResources().getString(R.string.mobile_incorrect), 0).show();
                        return;
                    } else {
                        ZPurchaseTungFragment zPurchaseTungFragment3 = ZPurchaseTungFragment.this;
                        zPurchaseTungFragment3.checkPurchased(zPurchaseTungFragment3.category_obj.getSku(), "item");
                        return;
                    }
                }
                ZPurchaseTungFragment.this.startActivity(new Intent(ZPurchaseTungFragment.this.getActivity(), (Class<?>) SignUp_Activity.class));
            }
        });
        this.btn_purchase_price_all.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.ZPurchaseTungFragment.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                ZPurchaseTungFragment zPurchaseTungFragment = ZPurchaseTungFragment.this;
                zPurchaseTungFragment.pref = zPurchaseTungFragment.getContext().getSharedPreferences("prefs", 0);
                ZPurchaseTungFragment zPurchaseTungFragment2 = ZPurchaseTungFragment.this;
                zPurchaseTungFragment2.editor = zPurchaseTungFragment2.pref.edit();
                if (Netconnection.isOnline(ZPurchaseTungFragment.this.getActivity())) {
                    if (!ZPurchaseTungFragment.this.mainViewModel.Get_Phone_Number().isEmpty() && !ZPurchaseTungFragment.this.mainViewModel.Get_Phone_Number().equals("")) {
                        if (!ZPurchaseTungFragment.this.checkMobile()) {
                            Toast.makeText(ZPurchaseTungFragment.this.getActivity(), ZPurchaseTungFragment.this.getResources().getString(R.string.mobile_incorrect), 0).show();
                            return;
                        } else {
                            ZPurchaseTungFragment zPurchaseTungFragment3 = ZPurchaseTungFragment.this;
                            zPurchaseTungFragment3.checkPurchased(zPurchaseTungFragment3.mainViewModel.Get_Sku_App(), "all");
                            return;
                        }
                    }
                    ZPurchaseTungFragment.this.startActivity(new Intent(ZPurchaseTungFragment.this.getActivity(), (Class<?>) SignUp_Activity.class));
                }
            }
        });
        this.lin_gmail.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.ZPurchaseTungFragment.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                ZPurchaseTungFragment.this.mainViewModel.SendEmail(ZPurchaseTungFragment.this.getActivity(), "diamondappsdevs@gmail.com");
            }
        });
        StyleSpan styleSpan = new StyleSpan(1);
        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder(this.txt_price_app.getText().toString());
        spannableStringBuilder.setSpan(styleSpan, 0, str2.length() + 1, 18);
        spannableStringBuilder.setSpan(new ForegroundColorSpan(Color.parseColor("#484848")), str2.length() + 1, this.txt_price_app.length(), 33);
        spannableStringBuilder.setSpan(new RelativeSizeSpan(0.7f), str2.length() + 1, this.txt_price_app.length(), 33);
        this.txt_price_app.setText(spannableStringBuilder);
        SpannableStringBuilder spannableStringBuilder2 = new SpannableStringBuilder(this.txt_price_part.getText().toString());
        spannableStringBuilder2.setSpan(styleSpan, 0, str.length() + 1, 18);
        spannableStringBuilder2.setSpan(new RelativeSizeSpan(0.7f), str.length() + 1, this.txt_price_part.length(), 33);
        spannableStringBuilder2.setSpan(new ForegroundColorSpan(Color.parseColor("#484848")), str.length() + 1, this.txt_price_part.length(), 33);
        this.txt_price_part.setText(spannableStringBuilder2);
    }

    private void openPaymentGate() {
        Toast.makeText(getActivity(), "pay to get item", 0).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean checkPurchased(String str, final String str2) {
        byte[] bytes = new byte[0];
        JSONObject jSONObject = new JSONObject();
        try {
            jSONObject.put("sku", str);
            jSONObject.put("mobile", "0" + this.mainViewModel.Get_Phone_Number());
            bytes = jSONObject.toString().getBytes(Key.STRING_CHARSET_NAME);
        } catch (UnsupportedEncodingException | JSONException e) {
            e.printStackTrace();
        }
        Base64.encodeToString(bytes, 0);
        this.apiService.checkZarinpalPay(str, "0" + this.mainViewModel.Get_Phone_Number()).enqueue(new Callback<String>() { // from class: ir.acupuncture.platform.fragments.ZPurchaseTungFragment.6
            @Override // retrofit2.Callback
            public void onFailure(Call<String> call, Throwable th) {
            }

            @Override // retrofit2.Callback
            public void onResponse(Call<String> call, Response<String> response) {
                if (response.body() != null) {
                    if (!response.body().equalsIgnoreCase("Purchased")) {
                        ZPurchaseTungFragment.this.getGateInfo(str2);
                    } else {
                        ZPurchaseTungFragment.this.purchaseResult = true;
                        ZPurchaseTungFragment.this.showPaidContent(str2);
                    }
                }
            }
        });
        return this.purchaseResult;
    }

    private String Encode_String(String str) {
        byte[] bytes = new byte[0];
        try {
            bytes = str.getBytes(Key.STRING_CHARSET_NAME);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return Base64.encodeToString(bytes, 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getGateInfo(final String str) {
        PaymentRequest paymentRequest = ZarinPal.getPaymentRequest();
        paymentRequest.setMerchantID("a8f6e1a8-c6e1-11ea-9cd5-000c295eb8fc");
        if (str.equalsIgnoreCase("all")) {
            paymentRequest.setAmount(Long.valueOf(this.mainViewModel.Get_Price_App()).longValue());
        } else {
            paymentRequest.setAmount(Long.valueOf(this.category_obj.getPrice()).longValue());
        }
        if (this.pref.getString("lang", "en-US").equalsIgnoreCase("en-US")) {
            paymentRequest.setDescription("Buy item : " + this.category_obj.getNameEn());
        } else {
            paymentRequest.setDescription("خرید آیتم " + this.category_obj.getNameFa());
        }
        paymentRequest.setCallbackURL("return://acupuncture");
        ZarinPal.getPurchase(getActivity()).startPayment(paymentRequest, new OnCallbackRequestPaymentListener() { // from class: ir.acupuncture.platform.fragments.ZPurchaseTungFragment.7
            @Override // com.zarinpal.ewallets.purchase.OnCallbackRequestPaymentListener
            public void onCallbackResultPaymentRequest(int i, String str2, Uri uri, Intent intent) {
                if (i == 100) {
                    ZPurchaseTungFragment.this.editor.putString("category_object", ZPurchaseTungFragment.this.category_obj.getId());
                    ZPurchaseTungFragment.this.editor.putString("mobile_number", "0" + ZPurchaseTungFragment.this.mainViewModel.Get_Phone_Number());
                    if (str.equalsIgnoreCase("all")) {
                        ZPurchaseTungFragment.this.editor.putString(FirebaseAnalytics.Param.METHOD, "all");
                    } else {
                        ZPurchaseTungFragment.this.editor.putString(FirebaseAnalytics.Param.METHOD, "tung");
                    }
                    if (str.equalsIgnoreCase("all")) {
                        ZPurchaseTungFragment.this.editor.putString("sku", ZPurchaseTungFragment.this.mainViewModel.Get_Sku_App());
                    } else {
                        ZPurchaseTungFragment.this.editor.putString("sku", ZPurchaseTungFragment.this.category_obj.getSku());
                    }
                    ZPurchaseTungFragment.this.editor.apply();
                    ZPurchaseTungFragment.this.startActivity(intent);
                    return;
                }
                Toast.makeText(ZPurchaseTungFragment.this.getActivity(), ZPurchaseTungFragment.this.getResources().getString(R.string.error_gateway_request), 0).show();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showPaidContent(String str) {
        if (str.equalsIgnoreCase("all")) {
            this.editor.putBoolean(this.mainViewModel.Get_Sku_App() + "_paid", true);
            try {
                this.dbHelper.setMethodFree("-1", "0");
                this.dbHelper.setShortcutPainfree("-1", "0");
                this.dbHelper.setDiverPainfree("-1", "0");
                this.dbHelper.setDishramonyPainfree("-1", "0");
                this.dbHelper.setTungCatfree("-1", "0");
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            this.dbHelper.setTungCatfree(this.category_obj.getId(), "0");
            this.dbHelper.setMethodFree(this.category_obj.getId(), "0");
            this.category_obj.setIsPremium("0");
            this.editor.putBoolean(this.category_obj.getSku() + "_paid", true);
        }
        this.editor.apply();
        Toast.makeText(getActivity(), getResources().getString(R.string.purchased), 0).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean checkMobile() {
        String str = "0" + this.mainViewModel.Get_Phone_Number();
        boolean zStartsWith = str.startsWith("09");
        if (str.length() < 11) {
            return false;
        }
        return zStartsWith;
    }

    @Override // androidx.fragment.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
        ContextCompat.registerReceiver(getActivity(), this._onProfileUpdate, new IntentFilter("Send_api"), ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    @Override // androidx.fragment.app.Fragment
    public void onDetach() {
        super.onDetach();
        try {
            getActivity().unregisterReceiver(this._onProfileUpdate);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setData_Item(Method method) {
        if (method.getIcon() != null && !method.getIcon().isEmpty()) {
            Glide.with(getActivity()).load(method.getIcon()).placeholder(R.drawable.ic_skeleton).apply((BaseRequestOptions<?>) new RequestOptions().override(56, 56)).into(this.premium_img_item);
        }
        if (this.mainViewModel.GetLanguage_Slcted().equals("en-US")) {
            this.mainViewModel.Product_Regular(getActivity(), this.des_txt);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_state_purchase);
            this.mainViewModel.Product_Regular(getActivity(), this.premium_title_item);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_chest);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_contact);
            this.mainViewModel.Product_Regular(getActivity(), this.btn_purchase_price_all);
            this.mainViewModel.Product_Regular(getActivity(), this.btn_purchase_price);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_price_part);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_bk_home);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_purchase_tlbar);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_purchase);
            this.mainViewModel.Product_Bold(getActivity(), this.txt_all);
            this.premium_title_item.setText(method.getNameEn());
            return;
        }
        this.mainViewModel.Iransans_Regular(getActivity(), this.premium_title_item);
        this.mainViewModel.Iransans_Regular(getActivity(), this.btn_purchase_price_all);
        this.mainViewModel.Iransans_Regular(getActivity(), this.txt_price_part);
        this.mainViewModel.Iransans_Regular(getActivity(), this.btn_purchase_price);
        this.mainViewModel.Iransans_Regular(getActivity(), this.txt_state_purchase);
        this.mainViewModel.Iransans_Regular(getActivity(), this.txt_chest);
        this.mainViewModel.Iransans_Regular(getActivity(), this.txt_contact);
        this.mainViewModel.Iransans_Regular(getActivity(), this.txt_bk_home);
        this.mainViewModel.Iransans_Regular(getActivity(), this.txt_purchase_tlbar);
        this.mainViewModel.Iransans_Regular(getActivity(), this.txt_purchase);
        this.mainViewModel.Iransans_Regular(getActivity(), this.des_txt);
        this.mainViewModel.Iransans_Bold(getActivity(), this.txt_all);
        this.premium_title_item.setText(method.getNameFa());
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
    public void onDestroy() {
        super.onDestroy();
    }
}
