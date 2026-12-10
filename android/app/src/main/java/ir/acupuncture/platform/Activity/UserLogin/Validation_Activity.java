package ir.acupuncture.platform.Activity.UserLogin;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.lifecycle.ViewModelProviders;
import ir.acupuncture.platform.Activity.Splash_Activity;
import ir.acupuncture.platform.Interface.APIInterface_Server;
import ir.acupuncture.platform.Model.Login.response_login;
import ir.acupuncture.platform.ViewModel.MainViewModel;
import ir.acupuncture.platform.database.DBHelper;
import ir.acupuncture.platform.service.APIClient_Server;
import ir.acupuncture.platform.util.Netconnection;
import ir.persiscode.subscribebazaar.R;
import java.util.ArrayList;
import java.util.Locale;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/* JADX INFO: loaded from: classes2.dex */
public class Validation_Activity extends AppCompatActivity {
    private TextView Again_sendCode_Btn;
    private APIInterface_Server apiInterface;
    private DBHelper dbHelper;
    SharedPreferences.Editor editor;
    private EditText et_code;
    CardView get_card;
    ProgressBar loading;
    CountDownTimer mCountDownTimer;
    private MainViewModel mainViewModel;
    SharedPreferences pref;
    RelativeLayout rl_enter;
    private TextView time_remain;
    private TextView txt_mobile;
    ArrayList<String> list_sku = new ArrayList<>();
    String TAG = getClass().getSimpleName();

    private void actionOnline() {
        this.loading.setVisibility(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void actionOffline() {
        this.loading.setVisibility(8);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_login);
        this.dbHelper = new DBHelper(getApplicationContext());
        this.mainViewModel = (MainViewModel) ViewModelProviders.of(this).get(MainViewModel.class);
        this.Again_sendCode_Btn = (TextView) findViewById(R.id.Again_sendCode_Btn);
        this.txt_mobile = (TextView) findViewById(R.id.txt_mobile);
        SharedPreferences sharedPreferences = getSharedPreferences("prefs", 0);
        this.pref = sharedPreferences;
        this.editor = sharedPreferences.edit();
        this.list_sku = new ArrayList<>();
        AppCompatDelegate.setDefaultNightMode(1);
        for (int i = 0; i < this.dbHelper.getAllMethod(this.mainViewModel).size(); i++) {
            this.list_sku.add(this.dbHelper.getAllMethod(this.mainViewModel).get(i).getSku());
        }
        this.time_remain = (TextView) findViewById(R.id.time_remain);
        this.loading = (ProgressBar) findViewById(R.id.loading);
        this.apiInterface = APIClient_Server.getAPIService();
        this.et_code = (EditText) findViewById(R.id.et_code);
        this.txt_mobile.setText(getResources().getString(R.string.txt_send_code_info) + "  0" + getIntent().getStringExtra("phone"));
        this.loading.setVisibility(8);
        this.rl_enter = (RelativeLayout) findViewById(R.id.rl_enter);
        this.Again_sendCode_Btn.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Activity.UserLogin.Validation_Activity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Validation_Activity.this.onBackPressed();
            }
        });
        this.time_remain.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Activity.UserLogin.Validation_Activity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (Validation_Activity.this.time_remain.getText().toString().equals("Resend Now") || Validation_Activity.this.time_remain.getText().toString().equals("ارسال مجدد")) {
                    Validation_Activity.this.loading.setVisibility(0);
                    Validation_Activity validation_Activity = Validation_Activity.this;
                    validation_Activity.loadData_sendAgainCode(validation_Activity.getIntent().getStringExtra("phone"));
                    Validation_Activity.this.Set_TimeCounter();
                }
            }
        });
        this.rl_enter.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Activity.UserLogin.Validation_Activity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (Netconnection.isOnline(Validation_Activity.this)) {
                    if (Validation_Activity.this.et_code.getText().toString().isEmpty() || Validation_Activity.this.et_code.getText().toString().equals("")) {
                        Toast.makeText(Validation_Activity.this, R.string.please_enter_code, 0).show();
                        return;
                    }
                    Validation_Activity.this.loading.setVisibility(0);
                    Validation_Activity validation_Activity = Validation_Activity.this;
                    validation_Activity.loadData_Login(validation_Activity.et_code.getText().toString().trim());
                    return;
                }
                Validation_Activity.this.actionOffline();
            }
        });
        Set_TimeCounter();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Type inference failed for: r6v0, types: [ir.acupuncture.platform.Activity.UserLogin.Validation_Activity$4] */
    public void Set_TimeCounter() {
        this.mCountDownTimer = new CountDownTimer(120000L, 1000L) { // from class: ir.acupuncture.platform.Activity.UserLogin.Validation_Activity.4
            @Override // android.os.CountDownTimer
            public void onTick(long j) {
                int i = (int) (j / 1000);
                String str = String.format(Locale.getDefault(), "%02d:%02d", Integer.valueOf(i / 60), Integer.valueOf(i % 60));
                Validation_Activity.this.time_remain.setTextColor(Color.parseColor("#484848"));
                Validation_Activity.this.time_remain.setText(Validation_Activity.this.getResources().getString(R.string.resend_code) + " " + str);
            }

            @Override // android.os.CountDownTimer
            public void onFinish() {
                Validation_Activity.this.time_remain.setTextColor(Color.parseColor("#4b54d1"));
                Validation_Activity.this.time_remain.setText(Validation_Activity.this.getResources().getString(R.string.resend_now));
            }
        }.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadData_sendAgainCode(String str) {
        this.apiInterface.getCode(str.trim()).enqueue(new Callback<response_login>() { // from class: ir.acupuncture.platform.Activity.UserLogin.Validation_Activity.5
            @Override // retrofit2.Callback
            public void onResponse(Call<response_login> call, Response<response_login> response) {
                Validation_Activity.this.loading.setVisibility(8);
                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    return;
                }
                Toast.makeText(Validation_Activity.this, response.body() == null || response.body().getMessage() == null ? Validation_Activity.this.getString(R.string.problem_internet) : response.body().getMessage(), 0).show();
            }

            @Override // retrofit2.Callback
            public void onFailure(Call<response_login> call, Throwable th) {
                Validation_Activity.this.loading.setVisibility(8);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadData_Login(String str) {
        this.apiInterface.register(getIntent().getStringExtra("phone"), str).enqueue(new Callback<response_login>() { // from class: ir.acupuncture.platform.Activity.UserLogin.Validation_Activity.6
            @Override // retrofit2.Callback
            public void onResponse(Call<response_login> call, Response<response_login> response) {
                Validation_Activity.this.loading.setVisibility(8);
                if (response.isSuccessful() && response.body() != null) {
                    if ("success".equals(response.body().getStatus())) {
                        if (response.body().getAccessToken() == null || response.body().getAccessToken().isEmpty()) {
                            Validation_Activity.this.loading.setVisibility(8);
                            Toast.makeText(Validation_Activity.this, R.string.auth_server_update_required, 1).show();
                            return;
                        }
                        Validation_Activity.this.mainViewModel.Save_Access_Token(Validation_Activity.this, response.body().getAccessToken());
                        MainViewModel mainViewModel = Validation_Activity.this.mainViewModel;
                        Validation_Activity validation_Activity = Validation_Activity.this;
                        mainViewModel.Save_Login_Number(validation_Activity, validation_Activity.getIntent().getStringExtra("phone"));
                        ActivityCompat.finishAffinity(Validation_Activity.this);
                        Intent intent = new Intent(Validation_Activity.this, (Class<?>) Splash_Activity.class);
                        intent.addFlags(67108864);
                        Validation_Activity.this.startActivity(intent);
                        return;
                    }
                    Validation_Activity.this.loading.setVisibility(8);
                    if ("wrong".equals(response.body().getMessage())) {
                        Toast.makeText(Validation_Activity.this, R.string.wrong_code, 0).show();
                    } else {
                        Toast.makeText(Validation_Activity.this, R.string.expire_code, 0).show();
                    }
                } else {
                    Toast.makeText(Validation_Activity.this, R.string.problem_internet, 0).show();
                }
            }

            @Override // retrofit2.Callback
            public void onFailure(Call<response_login> call, Throwable th) {
                Validation_Activity.this.loading.setVisibility(8);
            }
        });
    }
}
