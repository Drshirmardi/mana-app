package ir.acupuncture.platform.Activity.UserLogin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import ir.persiscode.subscribebazaar.R;

/* JADX INFO: loaded from: classes2.dex */
public class SkipLogin_Activity extends AppCompatActivity {
    Button bg_load_login;

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_skip_login);
        AppCompatDelegate.setDefaultNightMode(1);
        Button button = (Button) findViewById(R.id.bg_load_login);
        this.bg_load_login = button;
        button.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Activity.UserLogin.SkipLogin_Activity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SkipLogin_Activity.this.finish();
                Intent intent = new Intent(SkipLogin_Activity.this, (Class<?>) SignUp_Activity.class);
                intent.addFlags(67108864);
                SkipLogin_Activity.this.startActivity(intent);
            }
        });
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onBackPressed() {
        moveTaskToBack(true);
        System.exit(1);
        finish();
    }
}
