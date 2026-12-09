package ir.acupuncture.platform;

import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.text.Html;
import android.util.Base64;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.internal.view.SupportMenu;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProviders;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import com.bumptech.glide.load.Key;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.zarinpal.ewallets.purchase.OnCallbackVerificationPaymentListener;
import com.zarinpal.ewallets.purchase.PaymentRequest;
import com.zarinpal.ewallets.purchase.ZarinPal;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import ir.acupuncture.platform.Interface.APIInterface_Server;
import ir.acupuncture.platform.Model.Force.ForceUpdate;
import ir.acupuncture.platform.ViewModel.MainViewModel;
import ir.acupuncture.platform.database.DBHelper;
import ir.acupuncture.platform.fragments.BookmarkFragment;
import ir.acupuncture.platform.fragments.DetailFragment;
import ir.acupuncture.platform.fragments.Disharmony_Detail_Fragment;
import ir.acupuncture.platform.fragments.Diverjent_Detail_Fragment;
import ir.acupuncture.platform.fragments.FirstFragment;
import ir.acupuncture.platform.fragments.SearchFragment;
import ir.acupuncture.platform.fragments.SettingFragment;
import ir.acupuncture.platform.fragments.Shortcut_Detail_Fragment;
import ir.acupuncture.platform.service.APIClient_Server;
import ir.acupuncture.platform.util.FullscreenDialog;
import ir.acupuncture.platform.util.IabHelper;
import ir.acupuncture.platform.util.Netconnection;
import java.io.UnsupportedEncodingException;
import org.json.JSONException;
import org.json.JSONObject;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/* JADX INFO: loaded from: classes2.dex */
public class MainActivity extends AppCompatActivity {
    static boolean isForce = false;
    public static boolean isbkmark = false;
    private APIInterface_Server apiInterface;
    BottomNavigationView bottomNavigation;
    FrameLayout contentFrame;
    private DBHelper dbHelper;
    private MainViewModel mainViewModel;
    private int exit = 0;
    private String TAG = getClass().getSimpleName();
    private BroadcastReceiver mMessageReceiver = new BroadcastReceiver() { // from class: ir.acupuncture.platform.MainActivity.3
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            try {
                MainActivity.this.dbHelper.setMethodFree("-1", "0");
                MainActivity.this.dbHelper.setShortcutPainfree("-1", "0");
                MainActivity.this.dbHelper.setDiverPainfree("-1", "0");
                MainActivity.this.dbHelper.setDishramonyPainfree("-1", "0");
                MainActivity.this.dbHelper.setTungCatfree("-1", "0");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };
    BottomNavigationView.OnNavigationItemSelectedListener navigationItemSelectedListener = new BottomNavigationView.OnNavigationItemSelectedListener() { // from class: ir.acupuncture.platform.MainActivity.8
        @Override // com.google.android.material.bottomnavigation.BottomNavigationView.OnNavigationItemSelectedListener
        public boolean onNavigationItemSelected(MenuItem menuItem) {
            MainActivity.this.bottomNavigation.getMenu().getItem(0).setIcon(ir.persiscode.subscribebazaar.R.drawable.ic_home_bottomnav);
            MainActivity.this.bottomNavigation.getMenu().getItem(1).setIcon(ir.persiscode.subscribebazaar.R.drawable.ic_search_btm_nav);
            MainActivity.this.bottomNavigation.getMenu().getItem(2).setIcon(ir.persiscode.subscribebazaar.R.drawable.ic_bkmark_btm_nav);
            MainActivity.this.bottomNavigation.getMenu().getItem(3).setIcon(ir.persiscode.subscribebazaar.R.drawable.ic_setting_btm_nav);
            switch (menuItem.getItemId()) {
                case ir.persiscode.subscribebazaar.R.id.navigation_bkmark /* 2131296581 */:
                    menuItem.setIcon(ir.persiscode.subscribebazaar.R.drawable.bkmark_slct);
                    MainActivity.this.openFragment(BookmarkFragment.newInstance("", ""));
                    return true;
                case ir.persiscode.subscribebazaar.R.id.navigation_header_container /* 2131296582 */:
                default:
                    return false;
                case ir.persiscode.subscribebazaar.R.id.navigation_home /* 2131296583 */:
                    menuItem.setIcon(ir.persiscode.subscribebazaar.R.drawable.home_slct);
                    MainActivity.this.openFragment(FirstFragment.newInstance("", ""));
                    return true;
                case ir.persiscode.subscribebazaar.R.id.navigation_search /* 2131296584 */:
                    menuItem.setIcon(ir.persiscode.subscribebazaar.R.drawable.search_slct);
                    MainActivity.this.openFragment(SearchFragment.newInstance("", ""));
                    return true;
                case ir.persiscode.subscribebazaar.R.id.navigation_setting /* 2131296585 */:
                    menuItem.setIcon(ir.persiscode.subscribebazaar.R.drawable.setting_slct);
                    MainActivity.this.openFragment(SettingFragment.newInstance("", ""));
                    return true;
            }
        }
    };

    static /* synthetic */ int access$310(MainActivity mainActivity) {
        int i = mainActivity.exit;
        mainActivity.exit = i - 1;
        return i;
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(ir.persiscode.subscribebazaar.R.layout.activity_main);
        AppCompatDelegate.setDefaultNightMode(1);
        this.mainViewModel = (MainViewModel) ViewModelProviders.of(this).get(MainViewModel.class);
        this.apiInterface = APIClient_Server.getAPIService();
        this.contentFrame = (FrameLayout) findViewById(ir.persiscode.subscribebazaar.R.id.contentFrame);
        BottomNavigationView bottomNavigationView = (BottomNavigationView) findViewById(ir.persiscode.subscribebazaar.R.id.bottom_navigation);
        this.bottomNavigation = bottomNavigationView;
        bottomNavigationView.setOnNavigationItemSelectedListener(this.navigationItemSelectedListener);
        this.bottomNavigation.setItemIconTintList(null);
        getNav().setVisibility(0);
        get_Fram().setVisibility(0);
        this.mainViewModel.Save_FisrtRun(this, "1");
        checkVersion();
        openFragment(FirstFragment.newInstance("", ""));
    }

    public void checkVersion() {
        PackageInfo packageInfo;
        try {
            packageInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            packageInfo = null;
        }
        final int i = packageInfo.versionCode;
        Netconnection.isOnline(this);
        isForce = false;
        this.apiInterface.Check_ForceUpdate().enqueue(new Callback<ForceUpdate>() { // from class: ir.acupuncture.platform.MainActivity.1
            @Override // retrofit2.Callback
            public void onFailure(Call<ForceUpdate> call, Throwable th) {
            }

            @Override // retrofit2.Callback
            public void onResponse(Call<ForceUpdate> call, Response<ForceUpdate> response) {
                if (response.body().getLastVC().longValue() > i) {
                    MainActivity.isForce = response.body().getForceEnable().booleanValue();
                    FullscreenDialog fullscreenDialogNewInstance = FullscreenDialog.newInstance(response.body());
                    fullscreenDialogNewInstance.setCancelable(false);
                    fullscreenDialogNewInstance.show(MainActivity.this.getSupportFragmentManager(), "tag");
                    return;
                }
                MainActivity.isForce = false;
            }
        });
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        Uri data = getIntent().getData();
        isForce = false;
        if (getIntent().getData() != null) {
            ZarinPal.getPurchase(this).verificationPayment(data, new OnCallbackVerificationPaymentListener() { // from class: ir.acupuncture.platform.MainActivity.2
                /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
                @Override // com.zarinpal.ewallets.purchase.OnCallbackVerificationPaymentListener
                public void onCallbackResultVerificationPayment(boolean z, String str, PaymentRequest paymentRequest) {
                    SharedPreferences sharedPreferences = MainActivity.this.getSharedPreferences("prefs", 0);
                    SharedPreferences.Editor editorEdit = sharedPreferences.edit();
                    String string = sharedPreferences.getString("category_object", "");
                    String string2 = sharedPreferences.getString("mobile_number", "");
                    String string3 = sharedPreferences.getString("sku", "");
                    if (z) {
                        try {
                            MainActivity.this.dbHelper = new DBHelper(MainActivity.this.getApplicationContext());
                            MainActivity.this.mainViewModel.Save_Buyed_item_Sku(MainActivity.this, string, "0");
                            String string4 = sharedPreferences.getString(FirebaseAnalytics.Param.METHOD, "");
                            byte b = -1;
                            switch (string4.hashCode()) {
                                case -1694081758:
                                    if (string4.equals("divergent")) {
                                        b = 2;
                                    }
                                    break;
                                case -282360982:
                                    if (string4.equals("shortcutExtra")) {
                                        b = 3;
                                    }
                                    break;
                                case 96673:
                                    if (string4.equals("all")) {
                                        b = 4;
                                    }
                                    break;
                                case 3571706:
                                    if (string4.equals("tung")) {
                                        b = 0;
                                    }
                                    break;
                                case 275822776:
                                    if (string4.equals("disharmony")) {
                                        b = 1;
                                    }
                                    break;
                            }
                            if (b == 0) {
                                MainActivity.this.dbHelper.setMethodFree(string, "0");
                                editorEdit.putBoolean(MainActivity.this.dbHelper.getcategory_data(string).getSku() + "_paid", true);
                            } else if (b == 1) {
                                MainActivity.this.dbHelper.setMethodFree(string, "0");
                                MainActivity.this.dbHelper.setDishramonyPainfree(string, "0");
                                editorEdit.putBoolean(MainActivity.this.dbHelper.getDisharmony_data(string).getSku() + "_paid", true);
                            } else if (b == 2) {
                                MainActivity.this.dbHelper.setMethodFree(string, "0");
                                MainActivity.this.dbHelper.setDiverPainfree(string, "0");
                                editorEdit.putBoolean(MainActivity.this.dbHelper.get_Diverjent_Data(string).getSku() + "_paid", true);
                            } else if (b == 3) {
                                MainActivity.this.dbHelper.setMethodFree(string, "0");
                                MainActivity.this.dbHelper.setShortcutPainfree(string, "0");
                                editorEdit.putBoolean(MainActivity.this.dbHelper.getShortcutPain_Data(string).getSku() + "_paid", true);
                            } else if (b == 4) {
                                MainActivity.this.dbHelper.setMethodFree(string, "0");
                                MainActivity.this.dbHelper.setShortcutPainfree(string, "0");
                                MainActivity.this.dbHelper.setDiverPainfree(string, "0");
                                MainActivity.this.dbHelper.setDishramonyPainfree(string, "0");
                                MainActivity.this.dbHelper.setTungCatfree(string, "0");
                                for (int i = 0; i < MainActivity.this.dbHelper.getAllMethod(MainActivity.this.mainViewModel).size(); i++) {
                                    MainViewModel mainViewModel = MainActivity.this.mainViewModel;
                                    MainActivity mainActivity = MainActivity.this;
                                    mainViewModel.Save_Buyed_item_Sku(mainActivity, mainActivity.dbHelper.getAllMethod(MainActivity.this.mainViewModel).get(i).getId(), "0");
                                }
                                editorEdit.putBoolean(MainActivity.this.mainViewModel.Get_Sku_App() + "_paid", true);
                            }
                            editorEdit.apply();
                        } catch (Exception unused) {
                        }
                        MainActivity.this.savePurchaseInfo(string3, string2, paymentRequest.getAmount(), str, z);
                    }
                    MainActivity.this.showPayResultDialog(z, str, paymentRequest);
                    LocalBroadcastManager.getInstance(MainActivity.this).sendBroadcast(new Intent("update_list"));
                }
            });
        }
        LocalBroadcastManager.getInstance(this).registerReceiver(this.mMessageReceiver, new IntentFilter("all_purchase"));
        super.onResume();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(this.mMessageReceiver);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void savePurchaseInfo(String str, String str2, long j, String str3, boolean z) {
        APIInterface_Server aPIService = APIClient_Server.getAPIService();
        JSONObject jSONObject = new JSONObject();
        try {
            jSONObject.put("sku", str);
            jSONObject.put("mobile", str2);
            jSONObject.put(FirebaseAnalytics.Param.PRICE, j);
            jSONObject.put("refId", str3);
            jSONObject.put("purchaseState", z);
            Base64.encodeToString(jSONObject.toString().getBytes(Key.STRING_CHARSET_NAME), 0);
        } catch (UnsupportedEncodingException | JSONException e) {
            e.printStackTrace();
        }
        aPIService.savePurchaseInfo(str, str2, j + "", str3, z + "").observeOn(AndroidSchedulers.mainThread()).subscribeOn(Schedulers.io()).unsubscribeOn(Schedulers.io()).subscribe(new Observer<String>() { // from class: ir.acupuncture.platform.MainActivity.4
            @Override // io.reactivex.Observer
            public void onComplete() {
            }

            @Override // io.reactivex.Observer
            public void onError(Throwable th) {
            }

            @Override // io.reactivex.Observer
            public void onNext(String str4) {
            }

            @Override // io.reactivex.Observer
            public void onSubscribe(Disposable disposable) {
            }
        });
    }

    public void showPayResultDialog(boolean z, String str, PaymentRequest paymentRequest) {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(1);
        dialog.setCancelable(false);
        dialog.setContentView(ir.persiscode.subscribebazaar.R.layout.dialog_purchase_result);
        TextView textView = (TextView) dialog.findViewById(ir.persiscode.subscribebazaar.R.id.txt_purchase_title);
        TextView textView2 = (TextView) dialog.findViewById(ir.persiscode.subscribebazaar.R.id.txt_purchase_desc);
        ((Button) dialog.findViewById(ir.persiscode.subscribebazaar.R.id.btn_close_dialog)).setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.MainActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        if (z) {
            textView.setText(getResources().getString(ir.persiscode.subscribebazaar.R.string.purchase_success));
            textView.setTextColor(Color.parseColor("#3b46ea"));
            textView2.setText(Html.fromHtml(((((getResources().getString(ir.persiscode.subscribebazaar.R.string.pay_amount) + "<p style=\"color: blue\">" + paymentRequest.getAmount()) + getResources().getString(ir.persiscode.subscribebazaar.R.string.toman) + "</p>") + getResources().getString(ir.persiscode.subscribebazaar.R.string.success) + "<br>") + getResources().getString(ir.persiscode.subscribebazaar.R.string.refId) + " : <br>") + "<p style=\"color: blue\">" + str + "</p>"));
        } else {
            textView.setText(getResources().getString(ir.persiscode.subscribebazaar.R.string.purchase_failed));
            textView.setTextColor(SupportMenu.CATEGORY_MASK);
            textView2.setText(getResources().getString(ir.persiscode.subscribebazaar.R.string.purchase_failed_desc));
        }
        dialog.show();
    }

    public BottomNavigationView getNav() {
        return this.bottomNavigation;
    }

    public FrameLayout get_Fram() {
        return this.contentFrame;
    }

    public void openFragment(Fragment fragment) {
        get_Fram().setVisibility(0);
        getNav().setVisibility(0);
        FragmentTransaction fragmentTransactionBeginTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransactionBeginTransaction.replace(ir.persiscode.subscribebazaar.R.id.container, fragment);
        fragmentTransactionBeginTransaction.addToBackStack(String.valueOf(fragment));
        fragmentTransactionBeginTransaction.commit();
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onBackPressed() {
        try {
            getSupportFragmentManager().getBackStackEntryCount();
            Fragment fragmentFindFragmentById = getSupportFragmentManager().findFragmentById(ir.persiscode.subscribebazaar.R.id.container);
            Log.e(this.TAG, "onBackPressed: " + fragmentFindFragmentById);
            if ((fragmentFindFragmentById instanceof FirstFragment) || (fragmentFindFragmentById instanceof SettingFragment) || (fragmentFindFragmentById instanceof BookmarkFragment) || (fragmentFindFragmentById instanceof SearchFragment)) {
                Log.e(this.TAG, "onBackPressed: iff");
                final Toast toastMakeText = Toast.makeText(this, getResources().getString(ir.persiscode.subscribebazaar.R.string.press_again_exit), 0);
                if (this.exit == 0) {
                    toastMakeText.show();
                    new Handler().postDelayed(new Runnable() { // from class: ir.acupuncture.platform.MainActivity.6
                        @Override // java.lang.Runnable
                        public void run() {
                            toastMakeText.cancel();
                        }
                    }, 1000L);
                }
                this.exit++;
                new Thread(new Runnable() { // from class: ir.acupuncture.platform.MainActivity.7
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            Thread.sleep(2000L);
                            MainActivity.access$310(MainActivity.this);
                        } catch (InterruptedException e) {
                            FirebaseCrashlytics.getInstance().recordException(e);
                            e.printStackTrace();
                        }
                    }
                }).start();
                if (this.exit > 1) {
                    finishAffinity();
                    moveTaskToBack(true);
                    System.exit(1);
                    finish();
                }
            } else if (isForce) {
                finishAffinity();
                moveTaskToBack(true);
                System.exit(1);
                finish();
            } else {
                getSupportFragmentManager().popBackStack();
                if ((fragmentFindFragmentById instanceof DetailFragment) || (fragmentFindFragmentById instanceof Disharmony_Detail_Fragment) || (fragmentFindFragmentById instanceof Diverjent_Detail_Fragment) || (fragmentFindFragmentById instanceof Shortcut_Detail_Fragment)) {
                    Log.e(this.TAG, "onBackPressed: isbkmark   " + isbkmark);
                    isbkmark = true;
                    getNav().setVisibility(0);
                    get_Fram().setVisibility(0);
                    isbkmark = false;
                }
            }
            App.getInstance().logEvent("MainActivity onback", new String[0]);
        } catch (Exception e) {
            FirebaseCrashlytics.getInstance().recordException(e);
            e.printStackTrace();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (intent == null) {
            Intent intent2 = new Intent("Send_api");
            intent2.putExtra("productId", "-11");
            intent2.putExtra("purchaseToken", "");
            LocalBroadcastManager.getInstance(this).sendBroadcast(intent2);
            return;
        }
        intent.getIntExtra(IabHelper.RESPONSE_CODE, 0);
        String stringExtra = intent.getStringExtra(IabHelper.RESPONSE_INAPP_PURCHASE_DATA);
        intent.getStringExtra(IabHelper.RESPONSE_INAPP_SIGNATURE);
        if (i2 == -1) {
            try {
                JSONObject jSONObject = new JSONObject(stringExtra);
                jSONObject.getString("orderId");
                String string = jSONObject.getString("purchaseToken");
                jSONObject.getString("packageName");
                String string2 = jSONObject.getString("productId");
                jSONObject.getString("purchaseTime");
                jSONObject.getString("purchaseState");
                Intent intent3 = new Intent("Send_api");
                intent3.putExtra("productId", string2);
                intent3.putExtra("purchaseToken", string);
                LocalBroadcastManager.getInstance(this).sendBroadcast(intent3);
                App.getInstance().logEvent("MainActivity onActivityResult", new String[0]);
            } catch (JSONException e) {
                FirebaseCrashlytics.getInstance().recordException(e);
                e.printStackTrace();
            }
        }
    }
}
