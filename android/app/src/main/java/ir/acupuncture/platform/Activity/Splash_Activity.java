package ir.acupuncture.platform.Activity;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProviders;
import com.android.vending.billing.IInAppBillingService;
import com.bumptech.glide.load.Key;
import ir.acupuncture.platform.Interface.APIInterface_Server;
import ir.acupuncture.platform.MainActivity;
import ir.acupuncture.platform.Model.AllData;
import ir.acupuncture.platform.Model.AllPrice;
import ir.acupuncture.platform.Model.DataModel.Diverjent.DiverjentPain;
import ir.acupuncture.platform.Model.DataModel.PsychoPain;
import ir.acupuncture.platform.Model.DataModel.PsychotypeCat;
import ir.acupuncture.platform.Model.DataModel.ResponseModel;
import ir.acupuncture.platform.Model.DataModel.Shoutcut_Disharmoni.DisharmonyPain;
import ir.acupuncture.platform.Model.DataModel.Shoutcut_Disharmoni.ShortcutExtraPain;
import ir.acupuncture.platform.Model.DataModel.TangCat;
import ir.acupuncture.platform.ViewModel.MainViewModel;
import ir.acupuncture.platform.database.DBHelper;
import ir.acupuncture.platform.service.APIClient_Server;
import ir.acupuncture.platform.util.IabHelper;
import ir.acupuncture.platform.util.IabResult;
import ir.acupuncture.platform.util.Inventory;
import ir.acupuncture.platform.util.Netconnection;
import ir.acupuncture.platform.util.Purchase;
import ir.persiscode.subscribebazaar.R;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import org.json.JSONException;
import org.json.JSONObject;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/* JADX INFO: loaded from: classes2.dex */
public class Splash_Activity extends AppCompatActivity {
    private ArrayList<DisharmonyPain> DisharmonyPains;
    private ArrayList<PsychotypeCat> PsychotypeCats;
    private ArrayList<ShortcutExtraPain> ShortcutExtraPains;
    private ArrayList<TangCat> TangCats;
    private APIInterface_Server apiInterface;
    ArrayList<Integer> count_thread;
    DBHelper dbHelper;
    private ArrayList<DiverjentPain> diverPains;
    SharedPreferences.Editor editor;
    private APIInterface_Server mApiIterface;
    private MainViewModel mainViewModel;
    SharedPreferences pref;
    private ArrayList<PsychoPain> psycho_pains;
    Button try_again;
    TextView txt_splash;
    TextView txt_update;
    String TAG = getClass().getSimpleName();
    IabHelper mHelper = null;
    private ServiceConnection mServiceConn = null;
    IInAppBillingService mService = null;
    ArrayList<String> sku_list = new ArrayList<>();
    ArrayList<String> cat_id_list = new ArrayList<>();
    ArrayList<String> list_sku = new ArrayList<>();
    IabHelper.QueryInventoryFinishedListener mGotInventoryListener = new IabHelper.QueryInventoryFinishedListener() { // from class: ir.acupuncture.platform.Activity.Splash_Activity.7
        @Override // ir.acupuncture.platform.util.IabHelper.QueryInventoryFinishedListener
        public void onQueryInventoryFinished(IabResult iabResult, Inventory inventory) {
            Log.e(Splash_Activity.this.TAG, "Query inventory finished.");
            if (Splash_Activity.this.mHelper == null || iabResult.isFailure()) {
                return;
            }
            Log.e(Splash_Activity.this.TAG, "Query inventory was successful.");
            for (int i = 0; i < Splash_Activity.this.sku_list.size(); i++) {
                Purchase purchase = inventory.getPurchase(Splash_Activity.this.sku_list.get(i));
                if (purchase != null && Splash_Activity.this.verifyDeveloperPayload(purchase)) {
                    Log.e(Splash_Activity.this.TAG, "We have gas. Consuming it.");
                    MainViewModel mainViewModel = Splash_Activity.this.mainViewModel;
                    Splash_Activity splash_Activity = Splash_Activity.this;
                    mainViewModel.Save_Buyed_item_Sku(splash_Activity, splash_Activity.cat_id_list.get(i), "1");
                }
            }
        }
    };
    IabHelper.OnConsumeFinishedListener mConsumeFinishedListener = new IabHelper.OnConsumeFinishedListener() { // from class: ir.acupuncture.platform.Activity.Splash_Activity.8
        @Override // ir.acupuncture.platform.util.IabHelper.OnConsumeFinishedListener
        public void onConsumeFinished(Purchase purchase, IabResult iabResult) {
            if (Splash_Activity.this.mHelper == null) {
                return;
            }
            if (iabResult.isSuccess()) {
                Log.e(Splash_Activity.this.TAG, "Consumption successful. Provisioning.");
            }
            Log.e(Splash_Activity.this.TAG, "End consumption flow.");
        }
    };

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_splash);
        this.mainViewModel = (MainViewModel) ViewModelProviders.of(this).get(MainViewModel.class);
        this.dbHelper = new DBHelper(this);
        this.count_thread = new ArrayList<>();
        this.apiInterface = APIClient_Server.getAPIService();
        SharedPreferences sharedPreferences = getSharedPreferences("prefs", 0);
        this.pref = sharedPreferences;
        this.editor = sharedPreferences.edit();
        this.list_sku = new ArrayList<>();
        AppCompatDelegate.setDefaultNightMode(1);
        TextView textView = (TextView) findViewById(R.id.txt_update);
        this.txt_update = textView;
        textView.setVisibility(8);
        this.try_again = (Button) findViewById(R.id.try_again);
        this.txt_splash = (TextView) findViewById(R.id.txt_splash);
        if (!this.mainViewModel.GetLanguage_Slcted().isEmpty()) {
            if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
                this.mainViewModel.Iransans_Regular(this, this.txt_splash);
            } else {
                this.mainViewModel.Product_Regular(this, this.txt_splash);
            }
        }
        bazaar();
        if (Netconnection.isOnline(this)) {
            Log.e(this.TAG, "onCreate: 1 ");
            GetAllData();
            GetPriceApp();
        } else {
            if (this.mainViewModel.Get_FisrtRun().equals("0")) {
                Log.e(this.TAG, "onCreate: 2");
                this.try_again.setVisibility(0);
                this.try_again.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Activity.Splash_Activity.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        Log.e(Splash_Activity.this.TAG, "onCreate: 3");
                        if (Netconnection.isOnline(Splash_Activity.this)) {
                            Splash_Activity.this.GetAllData();
                            Splash_Activity.this.GetPriceApp();
                        } else {
                            Toast.makeText(Splash_Activity.this, R.string.no_internet, 0).show();
                        }
                    }
                });
                return;
            }
            new Handler().postDelayed(new Runnable() { // from class: ir.acupuncture.platform.Activity.Splash_Activity.2
                @Override // java.lang.Runnable
                public void run() {
                    Log.e(Splash_Activity.this.TAG, "onCreate: 4");
                    Splash_Activity.this.GoToMain();
                }
            }, 3000L);
        }
    }

    private void bazaar() {
        Log.e(this.TAG, "onCreate: 5");
        this.mainViewModel = (MainViewModel) ViewModelProviders.of(this).get(MainViewModel.class);
        this.dbHelper = new DBHelper(this);
        IabHelper iabHelper = new IabHelper(this, "MIHNMA0GCSqGSIb3DQEBAQUAA4G7ADCBtwKBrwDEdzDzDCQhC7b02w5jvvGU1xtEcW9F88oS4AD49ta7qodVIdHRZs67CKhhPhuzvGWwcfEWlcVqoblS+jsgvqi7pf+ilTFFa/xGjuD8VSlCk00rcjhFJYhsA4KT1vct/iL0i9pkKwpte1MKwYy9M6XT9iosEThMbA+ovWgSoV4DEi+o5BvjCD9LWTEoFGtkyVx5gwOZiyN+W+RLS7L2pqEXkZ/rP2ZhnFme+rIKwK8CAwEAAQ==");
        this.mHelper = iabHelper;
        iabHelper.startSetup(new IabHelper.OnIabSetupFinishedListener() { // from class: ir.acupuncture.platform.Activity.Splash_Activity.3
            @Override // ir.acupuncture.platform.util.IabHelper.OnIabSetupFinishedListener
            public void onIabSetupFinished(IabResult iabResult) {
                Log.e(Splash_Activity.this.TAG, "onCreate: 6");
                if (iabResult.isSuccess() && Splash_Activity.this.mHelper != null && iabResult.isSuccess()) {
                    Log.e(Splash_Activity.this.TAG, "onCreate: 7");
                }
            }
        });
        this.mServiceConn = new ServiceConnection() { // from class: ir.acupuncture.platform.Activity.Splash_Activity.4
            @Override // android.content.ServiceConnection
            public void onServiceDisconnected(ComponentName componentName) {
                Splash_Activity.this.mService = null;
            }

            @Override // android.content.ServiceConnection
            public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
                Splash_Activity.this.mService = IInAppBillingService.Stub.asInterface(iBinder);
                Log.e(Splash_Activity.this.TAG, "onCreate: 8");
            }
        };
        bindService(new Intent("com.android.vending.billing.InAppBillingService.BIND").setPackage("com.android.vending"), this.mServiceConn, 1);
        this.mHelper.enableDebugLogging(true);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        try {
            if (this.mService != null) {
                unbindService(this.mServiceConn);
            }
            Log.e(this.TAG, "Destroying helper.");
            IabHelper iabHelper = this.mHelper;
            if (iabHelper != null) {
                iabHelper.dispose();
                this.mHelper = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void GetPriceApp() {
        this.mainViewModel.Get_Price_App(this).observe(this, new Observer<AllPrice>() { // from class: ir.acupuncture.platform.Activity.Splash_Activity.5
            @Override // androidx.lifecycle.Observer
            public void onChanged(AllPrice allPrice) {
                Log.e(Splash_Activity.this.TAG, "onCreate: 9");
                Splash_Activity.this.mainViewModel.Save_Price_App(Splash_Activity.this, allPrice.getPrice());
                Splash_Activity.this.mainViewModel.Save_Sku_App(Splash_Activity.this, allPrice.getSku());
            }
        });
    }

    public void SaveDate_Update(String str) {
        SharedPreferences.Editor editorEdit = getSharedPreferences("date", 0).edit();
        editorEdit.putString("date_publish", str);
        editorEdit.apply();
    }

    public String GetDate_Publish() {
        return getSharedPreferences("date", 0).getString("date_publish", "");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void GetAllData() {
        this.mainViewModel.GetAll_Data_viewmodel(this).observe(this, new Observer<ResponseModel>() { // from class: ir.acupuncture.platform.Activity.Splash_Activity.6
            @Override // androidx.lifecycle.Observer
            public void onChanged(ResponseModel responseModel) {
                new LongOperation().execute(responseModel);
            }
        });
    }

    private class GetList_Purchase extends AsyncTask<String, Void, Integer> {
        private GetList_Purchase() {
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Integer doInBackground(String... strArr) {
            int size = Splash_Activity.this.list_sku.size();
            for (int i = 0; i < Splash_Activity.this.list_sku.size(); i++) {
                byte[] bytes = new byte[0];
                JSONObject jSONObject = new JSONObject();
                final String str = Splash_Activity.this.list_sku.get(i);
                try {
                    jSONObject.put("sku", str);
                    jSONObject.put("mobile", "0" + Splash_Activity.this.mainViewModel.Get_Phone_Number());
                    bytes = jSONObject.toString().getBytes(Key.STRING_CHARSET_NAME);
                } catch (UnsupportedEncodingException | JSONException e) {
                    e.printStackTrace();
                }
                Base64.encodeToString(bytes, 0);
                Log.e(Splash_Activity.this.TAG, "onResponse: object  " + jSONObject);
                Splash_Activity.this.apiInterface.checkZarinpalPay(str, "0" + Splash_Activity.this.mainViewModel.Get_Phone_Number()).enqueue(new Callback<String>() { // from class: ir.acupuncture.platform.Activity.Splash_Activity.GetList_Purchase.1
                    @Override // retrofit2.Callback
                    public void onFailure(Call<String> call, Throwable th) {
                    }

                    @Override // retrofit2.Callback
                    public void onResponse(Call<String> call, Response<String> response) {
                        Log.e(Splash_Activity.this.TAG, "onResponse:response  " + response.body());
                        if (response.body() == null || !response.body().equals("Purchased")) {
                            return;
                        }
                        Splash_Activity.this.dbHelper.setMethodFree_Sku(Splash_Activity.this.mainViewModel, str, "0");
                        Splash_Activity.this.editor.putBoolean(str + "_paid", true);
                    }
                });
            }
            return Integer.valueOf(size);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Integer num) {
            if (num.intValue() == Splash_Activity.this.list_sku.size()) {
                new Handler().postDelayed(new Runnable() { // from class: ir.acupuncture.platform.Activity.Splash_Activity.GetList_Purchase.2
                    @Override // java.lang.Runnable
                    public void run() {
                        Splash_Activity.this.startActivity(new Intent(Splash_Activity.this, (Class<?>) MainActivity.class));
                        Splash_Activity.this.finish();
                    }
                }, 6000L);
            }
        }
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onBackPressed() {
        moveTaskToBack(true);
        System.exit(1);
        finish();
    }

    private class LongOperation extends AsyncTask<ResponseModel, Void, String> {
        ResponseModel method;

        private LongOperation() {
            this.method = null;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public String doInBackground(ResponseModel... responseModelArr) {
            this.method = responseModelArr[0];
            if (Splash_Activity.this.GetDate_Publish().equals(this.method.getMethods().get(0).getDate())) {
                Splash_Activity.this.runOnUiThread(new Runnable() { // from class: ir.acupuncture.platform.Activity.Splash_Activity.LongOperation.1
                    @Override // java.lang.Runnable
                    public void run() {
                        Splash_Activity.this.txt_update.setVisibility(8);
                        Splash_Activity.this.GoToMain();
                    }
                });
                return "Executed";
            }
            Splash_Activity.this.runOnUiThread(new Runnable() { // from class: ir.acupuncture.platform.Activity.Splash_Activity.LongOperation.2
                @Override // java.lang.Runnable
                public void run() {
                    Splash_Activity.this.txt_update.setVisibility(0);
                }
            });
            Splash_Activity.this.dbHelper.clear_All_Table();
            if (this.method.getMethods() != null) {
                Splash_Activity.this.dbHelper.AddMethod(this.method.getMethods());
            }
            if (this.method.getMethods() == null) {
                return "Executed";
            }
            for (int i = 0; i < this.method.getMethods().size(); i++) {
                if (this.method.getMethods().get(i).getPsychotypeCats() != null) {
                    Splash_Activity.this.addpsychotype(i, this.method);
                }
            }
            for (int i2 = 0; i2 < this.method.getMethods().size(); i2++) {
                if (this.method.getMethods().get(i2).getTangCats() != null) {
                    Splash_Activity.this.Addtung(i2, this.method);
                }
            }
            for (int i3 = 0; i3 < this.method.getMethods().size(); i3++) {
                if (this.method.getMethods().get(i3).getDisharmonyPains() != null) {
                    Splash_Activity.this.AddDisharmonyPains(i3, this.method);
                }
            }
            for (int i4 = 0; i4 < this.method.getMethods().size(); i4++) {
                if (this.method.getMethods().get(i4).getDiverjentPains() != null) {
                    Splash_Activity.this.Add_diverjent(i4, this.method);
                }
            }
            for (int i5 = 0; i5 < this.method.getMethods().size(); i5++) {
                if (this.method.getMethods().get(i5).getPsychotypeCats() != null) {
                    Splash_Activity.this.add_psychotype(i5, this.method);
                }
            }
            for (int i6 = 0; i6 < this.method.getMethods().size(); i6++) {
                if (this.method.getMethods().get(i6).getShortcutExtraPains() != null) {
                    Splash_Activity.this.AddPsychocat(i6, this.method);
                }
            }
            return "Executed";
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(String str) {
            for (int i = 0; i < Splash_Activity.this.dbHelper.getAllMethod(Splash_Activity.this.mainViewModel).size(); i++) {
                Splash_Activity.this.list_sku.add(Splash_Activity.this.dbHelper.getAllMethod(Splash_Activity.this.mainViewModel).get(i).getSku());
            }
            Splash_Activity.this.list_sku.add("all");
            new Handler().postDelayed(new Runnable() { // from class: ir.acupuncture.platform.Activity.Splash_Activity.LongOperation.3
                @Override // java.lang.Runnable
                public void run() {
                    Splash_Activity.this.SaveDate_Update(LongOperation.this.method.getMethods().get(0).getDate());
                    Splash_Activity.this.GoToMain();
                }
            }, 1000L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void GoToMain() {
        new GetList_Purchase().execute(new String[0]);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addpsychotype(int i, ResponseModel responseModel) {
        if (responseModel.getMethods().get(i).getPsychotypeCats() != null) {
            this.dbHelper.AddPsychoType(responseModel.getMethods().get(i).getPsychotypeCats());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void AddDisharmonyPains(int i, ResponseModel responseModel) {
        this.DisharmonyPains = new ArrayList<>();
        if (responseModel.getMethods().get(i).getDisharmonyPains() != null) {
            this.DisharmonyPains.addAll(responseModel.getMethods().get(i).getDisharmonyPains());
            for (int i2 = 0; i2 < this.DisharmonyPains.size(); i2++) {
                if (responseModel.getMethods().get(i).getDisharmonyPains() != null) {
                    this.dbHelper.AddDisharmony(responseModel.getMethods().get(i).getDisharmonyPains());
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void Addtung(int i, ResponseModel responseModel) {
        this.TangCats = new ArrayList<>();
        if (responseModel.getMethods().get(i).getTangCats() != null) {
            this.TangCats.addAll(responseModel.getMethods().get(i).getTangCats());
            this.dbHelper.AddCategory(this.TangCats);
            for (int i2 = 0; i2 < this.TangCats.size(); i2++) {
                if (this.TangCats.get(i2).getTangPains() != null) {
                    this.dbHelper.AddPain(this.TangCats.get(i2).getTangPains());
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void AddPsychocat(int i, ResponseModel responseModel) {
        this.ShortcutExtraPains = new ArrayList<>();
        if (responseModel.getMethods().get(i).getShortcutExtraPains() != null) {
            this.ShortcutExtraPains.addAll(responseModel.getMethods().get(i).getShortcutExtraPains());
            for (int i2 = 0; i2 < this.ShortcutExtraPains.size(); i2++) {
                if (this.ShortcutExtraPains != null) {
                    Log.e(this.TAG, "onCreate: AddPsychocat ");
                    this.dbHelper.Add_ShortcutExtra_Pain(this.ShortcutExtraPains);
                    for (int i3 = 0; i3 < this.ShortcutExtraPains.size(); i3++) {
                        if (this.ShortcutExtraPains.get(i3).getShortcutDetails() != null) {
                            this.dbHelper.AddShortcutDetails(this.ShortcutExtraPains.get(i3).getShortcutDetails());
                        }
                    }
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void add_psychotype(int i, ResponseModel responseModel) {
        this.psycho_pains = new ArrayList<>();
        this.PsychotypeCats = new ArrayList<>();
        if (responseModel.getMethods().get(i).getPsychotypeCats() != null) {
            this.PsychotypeCats.addAll(responseModel.getMethods().get(i).getPsychotypeCats());
            for (int i2 = 0; i2 < this.PsychotypeCats.size(); i2++) {
                if (this.PsychotypeCats != null) {
                    Log.e(this.TAG, "onCreate: add_psychotype ");
                    if (this.PsychotypeCats.get(i2).getPsychoPains() != null) {
                        if (this.PsychotypeCats.get(i2).getPsychoPains() != null) {
                            this.psycho_pains.addAll(this.PsychotypeCats.get(i2).getPsychoPains());
                        }
                        for (int i3 = 0; i3 < this.psycho_pains.size(); i3++) {
                            if (this.psycho_pains.get(i3).getTreatment() != null) {
                                this.dbHelper.AddTreatment(this.psycho_pains.get(i3).getTreatment());
                            }
                        }
                    }
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void Add_diverjent(int i, ResponseModel responseModel) {
        this.diverPains = new ArrayList<>();
        if (responseModel.getMethods().get(i).getDiverjentPains() != null) {
            this.diverPains.addAll(responseModel.getMethods().get(i).getDiverjentPains());
            for (int i2 = 0; i2 < this.diverPains.size(); i2++) {
                if (this.diverPains != null) {
                    Log.e(this.TAG, "onCreate: Add_diverjent ");
                    this.dbHelper.AddDiverJentPains(this.diverPains);
                    if (this.diverPains != null) {
                        for (int i3 = 0; i3 < this.diverPains.size(); i3++) {
                            if (this.diverPains.get(i3).getDiverjentDetails() != null) {
                                this.dbHelper.AddDiverjent(this.diverPains.get(i3).getDiverjentDetails());
                            }
                        }
                    }
                }
            }
        }
    }

    private void Compare_To_Bazaar(AllData allData) {
        this.sku_list = new ArrayList<>();
        this.cat_id_list = new ArrayList<>();
        for (int i = 0; i < allData.getCategory().size(); i++) {
            this.sku_list.add(allData.getCategory().get(i).getSku());
        }
        for (int i2 = 0; i2 < allData.getCategory().size(); i2++) {
            this.cat_id_list.add(allData.getCategory().get(i2).getId());
        }
        if (!this.mHelper.isSetupDone() || this.mHelper.isAsyncInProgress()) {
            return;
        }
        this.mHelper.queryInventoryAsync(this.mGotInventoryListener);
    }

    boolean verifyDeveloperPayload(Purchase purchase) {
        purchase.getDeveloperPayload();
        return true;
    }
}
