package ir.acupuncture.platform;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProviders;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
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
import ir.acupuncture.platform.util.Netconnection;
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
        isForce = false;
        super.onResume();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: private */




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

}
