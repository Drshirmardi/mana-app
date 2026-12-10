package ir.acupuncture.platform.Activity.UserLogin;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import ir.acupuncture.platform.Interface.APIInterface_Server;
import ir.acupuncture.platform.Model.Login.response_login;
import ir.acupuncture.platform.service.APIClient_Server;
import ir.acupuncture.platform.util.Netconnection;
import ir.persiscode.subscribebazaar.R;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/* JADX INFO: loaded from: classes2.dex */
public class SignUp_Activity extends AppCompatActivity {
    static int isShowDeviceId = 1;
    APIInterface_Server apiInterface;
    private ImageView back_img;
    EditText et_phone;
    ProgressBar loading;
    RelativeLayout rl_next;

    private void actionOnline() {
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_signup);
        AppCompatDelegate.setDefaultNightMode(1);
        this.apiInterface = APIClient_Server.getAPIService();
        this.back_img = (ImageView) findViewById(R.id.back_img);
        this.rl_next = (RelativeLayout) findViewById(R.id.rl_next);
        this.back_img.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Activity.UserLogin.SignUp_Activity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SignUp_Activity.this.onBackPressed();
            }
        });
        this.loading = (ProgressBar) findViewById(R.id.loading);
        this.et_phone = (EditText) findViewById(R.id.et_phone);
        this.loading.setVisibility(8);
        this.rl_next.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Activity.UserLogin.SignUp_Activity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (!Netconnection.isOnline(SignUp_Activity.this)) {
                    SignUp_Activity.this.actionOffline();
                    return;
                }
                if (SignUp_Activity.this.et_phone.getText().toString().isEmpty() || SignUp_Activity.this.et_phone.getText().toString().equals("")) {
                    Toast.makeText(SignUp_Activity.this, R.string.please_enter_phone, 0).show();
                    return;
                }
                if (!SignUp_Activity.this.et_phone.getText().toString().matches("[0-9]+")) {
                    Toast.makeText(SignUp_Activity.this, R.string.wrong_phone, 0).show();
                    return;
                }
                if (SignUp_Activity.this.et_phone.getText().toString().length() < 10 && SignUp_Activity.this.et_phone.getText().toString().length() > 10) {
                    Toast.makeText(SignUp_Activity.this, R.string.wrong_phone, 0).show();
                } else {
                    if (!SignUp_Activity.this.et_phone.getText().toString().startsWith("9")) {
                        Toast.makeText(SignUp_Activity.this, R.string.wrong_phone, 0).show();
                        return;
                    }
                    SignUp_Activity.this.loading.setVisibility(0);
                    SignUp_Activity signUp_Activity = SignUp_Activity.this;
                    signUp_Activity.loadData_SignUp(signUp_Activity.et_phone.getText().toString());
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void actionOffline() {
        this.loading.setVisibility(8);
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onBackPressed() {
        super.onBackPressed();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadData_SignUp(final String str) {
        this.apiInterface.getCode(str.trim()).enqueue(new Callback<response_login>() { // from class: ir.acupuncture.platform.Activity.UserLogin.SignUp_Activity.3
            @Override // retrofit2.Callback
            public void onResponse(Call<response_login> call, Response<response_login> response) {
                SignUp_Activity.this.loading.setVisibility(8);
                if (response.isSuccessful() && response.body() != null) {
                    if ("success".equals(response.body().getStatus())) {
                        SignUp_Activity.this.startActivity(new Intent(SignUp_Activity.this, (Class<?>) Validation_Activity.class).putExtra("phone", str));
                    } else {
                        Toast.makeText(SignUp_Activity.this, response.body().getMessage() == null ? getString(R.string.problem_internet) : response.body().getMessage(), 0).show();
                    }
                } else {
                    Toast.makeText(SignUp_Activity.this, R.string.problem_internet, 0).show();
                }
            }

            @Override // retrofit2.Callback
            public void onFailure(Call<response_login> call, Throwable th) {
                Toast.makeText(SignUp_Activity.this, R.string.problem_internet, 0).show();
                SignUp_Activity.this.loading.setVisibility(8);
            }
        });
    }
}
