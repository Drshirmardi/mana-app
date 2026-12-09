package ir.acupuncture.platform.fragments;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.core.view.GravityCompat;
import androidx.exifinterface.media.ExifInterface;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProviders;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import ir.acupuncture.platform.Adapter.FirstRecycler_Adapter;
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
import ir.persiscode.subscribebazaar.R;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class FirstFragment extends Fragment implements MyOnClickListener {
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    RecyclerView Methods_recycler;
    private FirstRecycler_Adapter adapter;
    DBHelper dbHelper;
    private ArrayList<Method> list_data = new ArrayList<>();
    private BroadcastReceiver mMessageReceiver = new BroadcastReceiver() { // from class: ir.acupuncture.platform.fragments.FirstFragment.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            FirstFragment.this.list_data = new ArrayList();
            FirstFragment firstFragment = FirstFragment.this;
            firstFragment.list_data = firstFragment.dbHelper.getAllMethod(FirstFragment.this.mainViewModel);
            FirstFragment.this.Load_Recycle();
        }
    };
    private String mParam1;
    private String mParam2;
    private MainViewModel mainViewModel;
    ProgressBar progressBar_home;
    private TextView slct_txt_method;
    private TextView txt_appname;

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
    public void Pain_Bkmark(Activity activity) {
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void Pain_Normal(Activity activity, int i, TangPain tangPain) {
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

    public static FirstFragment newInstance(String str, String str2) {
        FirstFragment firstFragment = new FirstFragment();
        Bundle bundle = new Bundle();
        bundle.putString(ARG_PARAM1, str);
        bundle.putString(ARG_PARAM2, str2);
        firstFragment.setArguments(bundle);
        return firstFragment;
    }

    @Override // androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle bundle) {
        super.onViewCreated(view, bundle);
        ((MainActivity) getActivity()).getNav().setVisibility(0);
        ((MainActivity) getActivity()).get_Fram().setVisibility(0);
        this.mainViewModel = (MainViewModel) ViewModelProviders.of(this).get(MainViewModel.class);
        DBHelper dBHelper = new DBHelper(getActivity());
        this.dbHelper = dBHelper;
        this.list_data = dBHelper.getAllMethod(this.mainViewModel);
        App.getInstance().logEvent("homefragment onViewCreated", new String[0]);
        this.txt_appname = (TextView) view.findViewById(R.id.txt_appname);
        this.slct_txt_method = (TextView) view.findViewById(R.id.txt_slct);
        this.progressBar_home = (ProgressBar) view.findViewById(R.id.progressBar_home);
        this.Methods_recycler = (RecyclerView) view.findViewById(R.id.Methods_recycler);
        this.progressBar_home.setVisibility(0);
        Load_Recycle();
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_appname);
            this.mainViewModel.Iransans_Regular(getActivity(), this.slct_txt_method);
            this.txt_appname.setGravity(GravityCompat.START);
            this.slct_txt_method.setGravity(GravityCompat.START);
            return;
        }
        this.mainViewModel.Product_Regular(getActivity(), this.slct_txt_method);
        this.mainViewModel.Product_Regular(getActivity(), this.txt_appname);
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        Load_Recycle();
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(this.mMessageReceiver, new IntentFilter("update_list"));
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(this.mMessageReceiver);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void Load_Recycle() {
        for (int i = 0; i < this.list_data.size(); i++) {
            if (this.list_data.get(i).getIsPremium().equals("1")) {
                if (!this.mainViewModel.Get_Buyed_item_Sku(this.list_data.get(i).getId()).equals("-1")) {
                    this.dbHelper.setMethodFree(this.list_data.get(i).getId(), "0");
                } else {
                    this.dbHelper.setMethodFree(this.list_data.get(i).getId(), "1");
                }
            }
        }
        FirstRecycler_Adapter firstRecycler_Adapter = new FirstRecycler_Adapter(getActivity(), this.dbHelper.getAllMethod(this.mainViewModel), this.mainViewModel.GetLanguage_Slcted());
        this.adapter = firstRecycler_Adapter;
        firstRecycler_Adapter.setMyOnClickListener(this);
        this.Methods_recycler.setLayoutManager(new LinearLayoutManager(getActivity(), 1, false));
        this.Methods_recycler.setAdapter(this.adapter);
        this.progressBar_home.setVisibility(4);
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (getArguments() != null) {
            this.mParam1 = getArguments().getString(ARG_PARAM1);
            this.mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        return layoutInflater.inflate(R.layout.fragment_first, viewGroup, false);
    }

    public void openFragment(Fragment fragment) {
        ((MainActivity) getActivity()).getNav().setVisibility(8);
        ((MainActivity) getActivity()).get_Fram().setVisibility(8);
        FragmentTransaction fragmentTransactionBeginTransaction = getActivity().getSupportFragmentManager().beginTransaction();
        fragmentTransactionBeginTransaction.replace(R.id.container, fragment);
        fragmentTransactionBeginTransaction.addToBackStack(String.valueOf(fragment));
        fragmentTransactionBeginTransaction.commit();
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void Method_Normal(Activity activity, int i, Method method) {
        if (method.getId().equals(ExifInterface.GPS_MEASUREMENT_2D)) {
            openFragment(PsychoType_Fragment.newInstance(method.getId(), ""));
            return;
        }
        if (method.getId().equals(ExifInterface.GPS_MEASUREMENT_3D)) {
            openFragment(DiverjentPains_Fragment.newInstance(method.getId()));
            return;
        }
        if (method.getId().equals("4")) {
            openFragment(ShortCutExtra_Pains_Fragment.newInstance(method.getId()));
        } else if (method.getId().equals("5")) {
            openFragment(Disharmony_Pains_Fragment.newInstance(method.getId()));
        } else {
            openFragment(HomeFragment.newInstance("", ""));
        }
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void Method_Premium(Activity activity, int i, Method method) {
        if (method.getNameEn().equals("Tung")) {
            openFragment(ZPurchaseTungFragment.newInstance(method.getId(), null, null));
            return;
        }
        if (method.getNameEn().equals("Divergent")) {
            openFragment(ZPurchaseDiverPainFragment.newInstance(method.getId(), null, null));
        } else if (method.getNameEn().contains("Shortcut")) {
            openFragment(ZPurchaseShortcutFragment.newInstance(method.getId(), null, null));
        } else if (method.getNameEn().equals("Disharmony")) {
            openFragment(ZPurchaseDisharmonyFragment.newInstance(method.getId(), null, null));
        }
    }
}
