package ir.acupuncture.platform.fragments;

import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProviders;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import ir.acupuncture.platform.Adapter.Psycho_Pain_Adapter;
import ir.acupuncture.platform.App;
import ir.acupuncture.platform.Listener.MyOnClickListener;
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
public class Psycho_Pain_Fragment extends Fragment implements MyOnClickListener {
    private static final String ARG_PARAM1 = "param1";
    private Psycho_Pain_Adapter adapter;
    private ImageView back_datalist;
    private RecyclerView datalist_recycler;
    DBHelper dbHelper;
    private LinearLayoutManager layoutManager;
    LinearLayout lin_long;
    private ArrayList<PsychoPain> list_data = new ArrayList<>();
    private String mParam1;
    private MainViewModel mainViewModel;
    private FrameLayout.LayoutParams parameter;
    RelativeLayout rel_short;
    TextView txt_title_after;
    TextView txt_title_after2;
    TextView txt_title_before;
    TextView txt_title_before2;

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
    public void Pain_Normal(Activity activity, int i, TangPain tangPain) {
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

    public static Psycho_Pain_Fragment newInstance(String str) {
        Psycho_Pain_Fragment psycho_Pain_Fragment = new Psycho_Pain_Fragment();
        Bundle bundle = new Bundle();
        bundle.putString(ARG_PARAM1, str);
        psycho_Pain_Fragment.setArguments(bundle);
        return psycho_Pain_Fragment;
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (getArguments() != null) {
            this.mParam1 = getArguments().getString(ARG_PARAM1);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        return layoutInflater.inflate(R.layout.fragment_datalist, viewGroup, false);
    }

    public void openFragment(Fragment fragment) {
        FragmentTransaction fragmentTransactionBeginTransaction = getActivity().getSupportFragmentManager().beginTransaction();
        fragmentTransactionBeginTransaction.replace(R.id.container, fragment);
        fragmentTransactionBeginTransaction.addToBackStack(fragment + "");
        fragmentTransactionBeginTransaction.commit();
    }

    @Override // androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle bundle) {
        super.onViewCreated(view, bundle);
        this.mainViewModel = (MainViewModel) ViewModelProviders.of(this).get(MainViewModel.class);
        this.dbHelper = new DBHelper(getActivity());
        App.getInstance().logEvent("DataListFragment onViewCreated", new String[0]);
        this.back_datalist = (ImageView) view.findViewById(R.id.back_datalist);
        this.list_data = this.dbHelper.getPsyChoType_Pain(this.mParam1);
        this.datalist_recycler = (RecyclerView) view.findViewById(R.id.datalist_recycler);
        this.txt_title_before = (TextView) view.findViewById(R.id.txt_title_before);
        this.lin_long = (LinearLayout) view.findViewById(R.id.lin_long);
        this.rel_short = (RelativeLayout) view.findViewById(R.id.rel_short);
        this.txt_title_before2 = (TextView) view.findViewById(R.id.txt_title_before2);
        this.txt_title_before = (TextView) view.findViewById(R.id.txt_title_before);
        this.txt_title_after2 = (TextView) view.findViewById(R.id.txt_title_after2);
        this.txt_title_after = (TextView) view.findViewById(R.id.txt_title_after);
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.back_datalist.getLayoutParams();
            layoutParams.addRule(11);
            this.back_datalist.setLayoutParams(layoutParams);
            this.back_datalist.setImageResource(R.drawable.ic_back_right);
            if (this.dbHelper.getPsyChoType(this.mParam1).getNameFa().length() > 15) {
                this.lin_long.setVisibility(0);
                this.rel_short.setVisibility(8);
                this.txt_title_after2.setText(this.dbHelper.getPsyChoType(this.mParam1).getNameFa());
                this.txt_title_before2.setText("سایکوتایپ/");
                if (Build.VERSION.SDK_INT >= 17) {
                    this.txt_title_after2.setTextDirection(4);
                    this.txt_title_before2.setTextDirection(4);
                }
            } else {
                this.lin_long.setVisibility(8);
                this.rel_short.setVisibility(0);
                this.txt_title_after.setText(this.dbHelper.getPsyChoType(this.mParam1).getNameFa());
                this.txt_title_before.setText("سایکوتایپ/");
                if (Build.VERSION.SDK_INT >= 17) {
                    this.txt_title_after.setTextDirection(4);
                    this.txt_title_before.setTextDirection(4);
                }
            }
        } else {
            RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) this.back_datalist.getLayoutParams();
            layoutParams2.addRule(9);
            this.back_datalist.setLayoutParams(layoutParams2);
            this.back_datalist.setImageResource(R.drawable.ic_back_left);
            if (this.dbHelper.getPsyChoType(this.mParam1).getNameEn().length() >= 15) {
                this.lin_long.setVisibility(0);
                this.rel_short.setVisibility(8);
                this.txt_title_after2.setText(this.dbHelper.getPsyChoType(this.mParam1).getNameEn());
                this.txt_title_before2.setText("Psychotype/");
                if (Build.VERSION.SDK_INT >= 17) {
                    this.txt_title_after2.setTextDirection(3);
                    this.txt_title_before2.setTextDirection(3);
                }
            } else {
                this.lin_long.setVisibility(8);
                this.rel_short.setVisibility(0);
                this.txt_title_after.setText(this.dbHelper.getPsyChoType(this.mParam1).getNameEn());
                this.txt_title_before.setText("PsychoType/");
                if (Build.VERSION.SDK_INT >= 17) {
                    this.txt_title_after.setTextDirection(3);
                    this.txt_title_before.setTextDirection(3);
                }
            }
        }
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title_after);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title_before);
        } else {
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title_before);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title_after);
        }
        this.back_datalist.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Psycho_Pain_Fragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                App.getInstance().logEvent("DataListFragment back_datalist", new String[0]);
                Psycho_Pain_Fragment.this.getActivity().getSupportFragmentManager().popBackStack();
            }
        });
        Load_Recycle();
    }

    private void Load_Recycle() {
        Psycho_Pain_Adapter psycho_Pain_Adapter = new Psycho_Pain_Adapter(this.list_data, getActivity(), this.mainViewModel.GetLanguage_Slcted());
        this.adapter = psycho_Pain_Adapter;
        psycho_Pain_Adapter.setMyOnClickListener(this);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getActivity());
        this.layoutManager = linearLayoutManager;
        this.datalist_recycler.setLayoutManager(linearLayoutManager);
        this.datalist_recycler.setAdapter(this.adapter);
        this.datalist_recycler.setNestedScrollingEnabled(true);
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void PsyChoTypePain_Normal(Activity activity, int i, PsychoPain psychoPain) {
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            openFragment(Psycho_Pain_Detail_Fragment.newInstance("سایکوتایپ/" + this.dbHelper.getPsyChoType(this.mParam1).getNameFa(), this.mParam1, psychoPain.getId(), psychoPain.getTitleEn(), psychoPain.getTitleFa()));
        } else {
            openFragment(Psycho_Pain_Detail_Fragment.newInstance("PsychoType\\" + this.dbHelper.getPsyChoType(this.mParam1).getNameEn() + "\\", this.mParam1, psychoPain.getId(), psychoPain.getTitleEn(), psychoPain.getTitleFa()));
        }
    }
}
