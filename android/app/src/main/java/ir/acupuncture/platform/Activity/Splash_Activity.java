package ir.acupuncture.platform.Activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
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
import com.bumptech.glide.load.Key;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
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
import ir.acupuncture.platform.util.SubscriptionAccess;
import ir.acupuncture.platform.database.DBHelper;
import ir.acupuncture.platform.service.APIClient_Server;
import ir.acupuncture.platform.util.Netconnection;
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
    private Disposable dataDisposable;
    Button try_again;
    TextView txt_splash;
    TextView txt_update;
    String TAG = getClass().getSimpleName();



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
        if (this.mainViewModel.Get_Access_Token().isEmpty()) {
            clearContentAndRequireLogin();
        } else if (Netconnection.isOnline(this)) {
            verifyAccessAndLoad();
        } else {
            continueWithCachedContent();
        }
    }

    private void verifyAccessAndLoad() {
        this.apiInterface.getAccessStatus().enqueue(new Callback<ir.acupuncture.platform.Model.Login.PlanAccess>() {
            @Override public void onResponse(Call<ir.acupuncture.platform.Model.Login.PlanAccess> call,
                    Response<ir.acupuncture.platform.Model.Login.PlanAccess> response) {
                if (!response.isSuccessful()) {
                    if (response.code() == 401 || response.code() == 403) {
                        clearContentAndRequireLogin();
                    } else {
                        continueWithCachedContent();
                    }
                    return;
                }
                if (response.body() == null || !"success".equals(response.body().getStatus())) {
                    continueWithCachedContent();
                    return;
                }
                mainViewModel.Clear_Legacy_Purchase_State(Splash_Activity.this);
                if (response.body().isActive()) {
                    SubscriptionAccess.save(Splash_Activity.this, response.body().getStartsAt(),
                            response.body().getExpiresAt(), response.body().getServerNow());
                    GetAllData();
                } else {
                    SubscriptionAccess.clear(Splash_Activity.this);
                    dbHelper.clear_All_Table();
                    SaveDate_Update("");
                    GoToMain();
                }
                GetPriceApp();
            }
            @Override public void onFailure(Call<ir.acupuncture.platform.Model.Login.PlanAccess> call, Throwable error) {
                continueWithCachedContent();
            }
        });
    }

    private void continueWithCachedContent() {
        Toast.makeText(this, R.string.no_internet, Toast.LENGTH_SHORT).show();
        GoToMain();
    }

    private void clearContentAndRequireLogin() {
        SubscriptionAccess.clear(this);
        dbHelper.clear_All_Table();
        SaveDate_Update("");
        mainViewModel.Clear_Legacy_Purchase_State(this);
        getSharedPreferences("prefs", 0).edit().remove("access_token").remove("phone_number").apply();
        startActivity(new Intent(this, ir.acupuncture.platform.Activity.UserLogin.SignUp_Activity.class));
        finish();
    }



    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        if (dataDisposable != null && !dataDisposable.isDisposed()) dataDisposable.dispose();
        super.onDestroy();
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
        if (dataDisposable != null && !dataDisposable.isDisposed()) dataDisposable.dispose();
        dataDisposable = this.apiInterface.GetAllData()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(responseModel -> new LongOperation().execute(responseModel),
                        error -> continueWithCachedContent());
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
            if (responseModelArr == null || responseModelArr.length == 0 || responseModelArr[0] == null
                    || responseModelArr[0].getMethods() == null || responseModelArr[0].getMethods().isEmpty()) {
                return "NoData";
            }
            this.method = responseModelArr[0];
            if (Splash_Activity.this.GetDate_Publish().equals(this.method.getMethods().get(0).getDate())
                    && Splash_Activity.this.dbHelper.isAvailableRow_CATEGORY()) {
                Splash_Activity.this.runOnUiThread(new Runnable() { // from class: ir.acupuncture.platform.Activity.Splash_Activity.LongOperation.1
                    @Override // java.lang.Runnable
                    public void run() {
                        Splash_Activity.this.txt_update.setVisibility(8);
                        Splash_Activity.this.GoToMain();
                    }
                });
                return "Cached";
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
            if ("Cached".equals(str)) {
                return;
            }
            if (this.method == null || this.method.getMethods() == null || this.method.getMethods().isEmpty()) {
                Splash_Activity.this.GoToMain();
                return;
            }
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
        startActivity(new Intent(this, (Class<?>) MainActivity.class));
        finish();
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

    }
