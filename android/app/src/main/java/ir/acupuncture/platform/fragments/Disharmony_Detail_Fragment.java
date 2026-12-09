package ir.acupuncture.platform.fragments;

import android.app.Activity;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.core.content.ContextCompat;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.core.view.GravityCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProviders;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import ir.acupuncture.platform.Adapter.Disharmony_Treatment_Adapter;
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
import ir.acupuncture.platform.Model.DataModel.Treatment;
import ir.acupuncture.platform.ViewModel.MainViewModel;
import ir.acupuncture.platform.database.DBHelper;
import ir.persiscode.subscribebazaar.R;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class Disharmony_Detail_Fragment extends Fragment implements MyOnClickListener {
    private static final String ARG_PARAM1_id = "param1";
    private static final String ARG_PARAM1_title_fa = "param2";
    Disharmony_Treatment_Adapter adapter_master;
    private ImageView back_detail;
    private ImageView bkmark_img;
    DBHelper dbHelper;
    private RecyclerView detail_recycler_disharmony;
    TextView discription1_item;
    TextView discription2_item;
    TextView discription3_item;
    TextView discription4_item;
    DisharmonyPain disharmonyPain;
    private LinearLayoutManager layoutManager;
    LinearLayout lin_long;
    private String mParam1;
    private MainViewModel mainViewModel;
    RelativeLayout rel_short;
    TextView title1_item;
    TextView title3_item;
    private String title_fa;
    TextView txt_title_after;
    TextView txt_title_after2;
    TextView txt_title_before;
    TextView txt_title_before2;
    private List<Treatment> list_data_treatment = new ArrayList();
    private boolean state_checked_d = false;
    String TAG = getClass().getSimpleName();
    private BroadcastReceiver _onProfileUpdate = new BroadcastReceiver() { // from class: ir.acupuncture.platform.fragments.Disharmony_Detail_Fragment.7
        private ArrayList<String> urlsArrayList;

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            intent.getExtras().getBoolean("list");
            Bundle extras = intent.getExtras();
            if (extras != null) {
                this.urlsArrayList = new ArrayList<>();
                this.urlsArrayList = extras.getStringArrayList("list");
                Disharmony_Detail_Fragment.this.openFragment(pictureBrowserFragment.newInstance(this.urlsArrayList, context, Disharmony_Detail_Fragment.this.txt_title_before2.getText().toString() + " " + Disharmony_Detail_Fragment.this.txt_title_after2.getText().toString(), extras.getString("title")));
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

    public static Disharmony_Detail_Fragment newInstance(String str, String str2) {
        Disharmony_Detail_Fragment disharmony_Detail_Fragment = new Disharmony_Detail_Fragment();
        Bundle bundle = new Bundle();
        bundle.putString(ARG_PARAM1_id, str2);
        bundle.putString(ARG_PARAM1_title_fa, str);
        disharmony_Detail_Fragment.setArguments(bundle);
        return disharmony_Detail_Fragment;
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (getArguments() != null) {
            this.mParam1 = getArguments().getString(ARG_PARAM1_id);
            this.title_fa = getArguments().getString(ARG_PARAM1_title_fa);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        return layoutInflater.inflate(R.layout.fragment_disharmony_detail, viewGroup, false);
    }

    @Override // androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle bundle) {
        super.onViewCreated(view, bundle);
        ((MainActivity) getActivity()).getNav().setVisibility(8);
        ((MainActivity) getActivity()).get_Fram().setVisibility(8);
        this.mainViewModel = (MainViewModel) ViewModelProviders.of(this).get(MainViewModel.class);
        this.dbHelper = new DBHelper(getActivity());
        App.getInstance().logEvent("DetailFragment onViewCreated", new String[0]);
        this.lin_long = (LinearLayout) view.findViewById(R.id.lin_long);
        this.rel_short = (RelativeLayout) view.findViewById(R.id.rel_short);
        this.title1_item = (TextView) view.findViewById(R.id.title1_item);
        this.title3_item = (TextView) view.findViewById(R.id.title3_item);
        this.discription1_item = (TextView) view.findViewById(R.id.discription1_item);
        this.discription3_item = (TextView) view.findViewById(R.id.discription3_item);
        this.detail_recycler_disharmony = (RecyclerView) view.findViewById(R.id.detail_recycler_disharmony);
        this.txt_title_before2 = (TextView) view.findViewById(R.id.txt_title_before2);
        this.txt_title_before = (TextView) view.findViewById(R.id.txt_title_before);
        this.txt_title_after2 = (TextView) view.findViewById(R.id.txt_title_after2);
        this.txt_title_after = (TextView) view.findViewById(R.id.txt_title_after);
        this.back_detail = (ImageView) view.findViewById(R.id.back_detail);
        this.bkmark_img = (ImageView) view.findViewById(R.id.bkmark_img);
        this.disharmonyPain = this.dbHelper.get_Disharmony_Pains_Id(this.mParam1);
        ArrayList arrayList = new ArrayList();
        this.list_data_treatment = arrayList;
        arrayList.addAll(this.disharmonyPain.getTreatment());
        if (this.dbHelper.searchIn_Pain(this.disharmonyPain.getNameFa()).size() != 0 || this.dbHelper.searchIn_ShortcutExtra_Pains(this.disharmonyPain.getNameFa()).size() != 0 || this.dbHelper.searchIn_DiverjentPains(this.disharmonyPain.getNameFa()).size() != 0) {
            ShowDialog_Another_TreatmentMethod(getActivity());
        }
        if (this.dbHelper.isBookmarked(this.mParam1, "Disharmony")) {
            this.bkmark_img.setImageDrawable(getResources().getDrawable(R.drawable.ic_bookmark_selected));
            this.state_checked_d = true;
        } else {
            this.bkmark_img.setImageDrawable(getResources().getDrawable(R.drawable.ic_bookmark));
            this.state_checked_d = false;
        }
        this.bkmark_img.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Disharmony_Detail_Fragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                Disharmony_Detail_Fragment.vibrate(Disharmony_Detail_Fragment.this.getActivity());
                if (Disharmony_Detail_Fragment.this.state_checked_d) {
                    Disharmony_Detail_Fragment.this.state_checked_d = false;
                    Disharmony_Detail_Fragment.this.bkmark_img.setImageDrawable(Disharmony_Detail_Fragment.this.getResources().getDrawable(R.drawable.ic_bookmark));
                    Disharmony_Detail_Fragment.this.dbHelper.setBkmark("0", Disharmony_Detail_Fragment.this.disharmonyPain.getNameFa(), Disharmony_Detail_Fragment.this.disharmonyPain.getNameEn(), Disharmony_Detail_Fragment.this.mParam1, "Disharmony");
                } else {
                    Disharmony_Detail_Fragment.this.state_checked_d = true;
                    Disharmony_Detail_Fragment.this.bkmark_img.setImageDrawable(Disharmony_Detail_Fragment.this.getResources().getDrawable(R.drawable.ic_bookmark_selected));
                    Disharmony_Detail_Fragment.this.dbHelper.setBkmark("1", Disharmony_Detail_Fragment.this.disharmonyPain.getNameFa(), Disharmony_Detail_Fragment.this.disharmonyPain.getNameEn(), Disharmony_Detail_Fragment.this.mParam1, "Disharmony");
                }
            }
        });
        String str = "";
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            this.mainViewModel.Iransans_Bold(getActivity(), this.title1_item);
            this.mainViewModel.Iransans_Bold(getActivity(), this.title3_item);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title_before);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title_before2);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title_after);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title_after2);
            this.mainViewModel.Iransans_Regular(getActivity(), this.discription1_item);
            this.mainViewModel.Iransans_Regular(getActivity(), this.discription3_item);
            if (Build.VERSION.SDK_INT >= 17) {
                this.title1_item.setTextDirection(4);
                this.title3_item.setTextDirection(4);
                this.discription1_item.setTextDirection(4);
                this.discription3_item.setTextDirection(4);
            }
            RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.bkmark_img.getLayoutParams();
            layoutParams.addRule(9);
            this.bkmark_img.setLayoutParams(layoutParams);
            RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) this.back_detail.getLayoutParams();
            layoutParams2.addRule(11);
            this.back_detail.setLayoutParams(layoutParams2);
            this.back_detail.setImageResource(R.drawable.ic_back_right);
            this.txt_title_after2.setGravity(GravityCompat.START);
            this.discription1_item.setGravity(GravityCompat.START);
            if (Build.VERSION.SDK_INT >= 17) {
                this.txt_title_after2.setTextDirection(4);
                this.txt_title_before2.setTextDirection(4);
            }
            this.txt_title_before2.setGravity(GravityCompat.START);
            this.discription3_item.setGravity(GravityCompat.START);
            this.txt_title_before.setGravity(GravityCompat.START);
            Iterator<String> it = this.disharmonyPain.getPublicSignsFa().iterator();
            String str2 = "";
            while (it.hasNext()) {
                str2 = str2 + it.next() + "\n";
            }
            this.discription1_item.setText(str2);
            StringBuilder sb = new StringBuilder();
            Iterator<String> it2 = this.disharmonyPain.getPublicSignsFa().iterator();
            while (it2.hasNext()) {
                sb.append(it2.next() + "\n");
            }
            Iterator<String> it3 = this.disharmonyPain.getSpecificSignsFa().iterator();
            while (it3.hasNext()) {
                str = str + it3.next() + "\n";
            }
            this.discription3_item.setText(str);
            this.lin_long.setVisibility(0);
            this.rel_short.setVisibility(8);
            this.txt_title_after2.setText(this.disharmonyPain.getNameFa());
            this.txt_title_before2.setText("دیس هارمونی/");
        } else {
            this.mainViewModel.Product_Regular(getActivity(), this.title1_item);
            this.mainViewModel.Product_Regular(getActivity(), this.title3_item);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title_before);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title_before2);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title_after);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title_after2);
            this.mainViewModel.Product_Regular(getActivity(), this.discription1_item);
            this.mainViewModel.Product_Regular(getActivity(), this.discription3_item);
            RelativeLayout.LayoutParams layoutParams3 = (RelativeLayout.LayoutParams) this.bkmark_img.getLayoutParams();
            layoutParams3.addRule(11);
            this.bkmark_img.setLayoutParams(layoutParams3);
            this.back_detail.setImageResource(R.drawable.ic_back_left);
            RelativeLayout.LayoutParams layoutParams4 = (RelativeLayout.LayoutParams) this.back_detail.getLayoutParams();
            layoutParams4.addRule(9);
            this.back_detail.setLayoutParams(layoutParams4);
            Iterator<String> it4 = this.disharmonyPain.getPublicSignsEn().iterator();
            String str3 = "";
            while (it4.hasNext()) {
                str3 = str3 + it4.next() + "\n";
            }
            this.discription1_item.setText(str3);
            Iterator<String> it5 = this.disharmonyPain.getSpecificSignsEn().iterator();
            while (it5.hasNext()) {
                str = str + it5.next() + "\n";
            }
            this.discription3_item.setText(str);
            this.lin_long.setVisibility(0);
            this.rel_short.setVisibility(8);
            this.txt_title_after2.setText(this.disharmonyPain.getNameFa());
            this.txt_title_before2.setText("Disharmony/");
            if (Build.VERSION.SDK_INT >= 17) {
                this.txt_title_after2.setTextDirection(3);
                this.txt_title_before2.setTextDirection(3);
            }
        }
        this.back_detail.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Disharmony_Detail_Fragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                Disharmony_Detail_Fragment.this.getActivity().getSupportFragmentManager().popBackStack();
            }
        });
        Load_Recycle();
    }

    public void ShowDialog_Another_TreatmentMethod(Activity activity) {
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(1);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_method_treatment);
        Button button = (Button) dialog.findViewById(R.id.tang_btn);
        Button button2 = (Button) dialog.findViewById(R.id.close_dialog);
        Button button3 = (Button) dialog.findViewById(R.id.psycho_btn);
        Button button4 = (Button) dialog.findViewById(R.id.diver_btn);
        Button button5 = (Button) dialog.findViewById(R.id.shortcut_btn);
        Button button6 = (Button) dialog.findViewById(R.id.disharmony_btn);
        Typeface.createFromAsset(getActivity().getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(getActivity().getAssets(), "fonts/IRANSansMobile.ttf");
        Typeface.createFromAsset(getActivity().getAssets(), "fonts/ProductSansBold.ttf");
        Typeface.createFromAsset(getActivity().getAssets(), "fonts/IRANSans_Bold.ttf");
        button.setTypeface(typefaceCreateFromAsset);
        button3.setTypeface(typefaceCreateFromAsset);
        button2.setTypeface(typefaceCreateFromAsset);
        button4.setTypeface(typefaceCreateFromAsset);
        button5.setTypeface(typefaceCreateFromAsset);
        button6.setTypeface(typefaceCreateFromAsset);
        button2.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Disharmony_Detail_Fragment.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        if (this.dbHelper.searchIn_Pain(this.disharmonyPain.getNameFa()).size() != 0) {
            button.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Disharmony_Detail_Fragment.4
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Disharmony_Detail_Fragment disharmony_Detail_Fragment = Disharmony_Detail_Fragment.this;
                    disharmony_Detail_Fragment.openFragment(DetailFragment.newInstance(disharmony_Detail_Fragment.dbHelper.getPain_data_Without_Catid(Disharmony_Detail_Fragment.this.dbHelper.searchIn_Pain(Disharmony_Detail_Fragment.this.disharmonyPain.getNameFa()).get(0).getTitleFa(), Disharmony_Detail_Fragment.this.dbHelper.searchIn_Pain(Disharmony_Detail_Fragment.this.disharmonyPain.getNameFa()).get(0).getId()).getCatId(), Disharmony_Detail_Fragment.this.dbHelper.searchIn_Pain(Disharmony_Detail_Fragment.this.disharmonyPain.getNameFa()).get(0).getId(), Disharmony_Detail_Fragment.this.dbHelper.searchIn_Pain(Disharmony_Detail_Fragment.this.disharmonyPain.getNameFa()).get(0).getTitleFa(), Disharmony_Detail_Fragment.this.dbHelper.searchIn_Pain(Disharmony_Detail_Fragment.this.disharmonyPain.getNameFa()).get(0).getTitleFa()));
                    dialog.dismiss();
                }
            });
        } else {
            button.setVisibility(8);
        }
        if (this.dbHelper.searchIn_DiverjentPains(this.disharmonyPain.getNameFa()).size() != 0) {
            button4.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Disharmony_Detail_Fragment.5
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Disharmony_Detail_Fragment disharmony_Detail_Fragment = Disharmony_Detail_Fragment.this;
                    disharmony_Detail_Fragment.openFragment(Diverjent_Detail_Fragment.newInstance(disharmony_Detail_Fragment.dbHelper.searchIn_DiverjentPains(Disharmony_Detail_Fragment.this.disharmonyPain.getNameFa()).get(0).getNameFa(), Disharmony_Detail_Fragment.this.dbHelper.searchIn_DiverjentPains(Disharmony_Detail_Fragment.this.disharmonyPain.getNameFa()).get(0).getNameEn(), Disharmony_Detail_Fragment.this.dbHelper.searchIn_DiverjentPains(Disharmony_Detail_Fragment.this.disharmonyPain.getNameFa()).get(0).getId(), Disharmony_Detail_Fragment.this.dbHelper.getDiverjentOfPain_diverId(Disharmony_Detail_Fragment.this.dbHelper.searchIn_DiverjentPains(Disharmony_Detail_Fragment.this.disharmonyPain.getNameFa()).get(0).getId())));
                    dialog.dismiss();
                }
            });
        } else {
            button4.setVisibility(8);
        }
        if (this.dbHelper.searchIn_ShortcutExtra_Pains(this.disharmonyPain.getNameFa()).size() != 0) {
            button5.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Disharmony_Detail_Fragment.6
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Disharmony_Detail_Fragment disharmony_Detail_Fragment = Disharmony_Detail_Fragment.this;
                    disharmony_Detail_Fragment.openFragment(Shortcut_Detail_Fragment.newInstance("شورت کات اکسترا/", disharmony_Detail_Fragment.dbHelper.searchIn_ShortcutExtra_Pains(Disharmony_Detail_Fragment.this.disharmonyPain.getNameFa()).get(0).getId()));
                    dialog.dismiss();
                }
            });
        } else {
            button5.setVisibility(8);
        }
        button6.setVisibility(8);
        dialog.show();
    }

    @Override // androidx.fragment.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
        ContextCompat.registerReceiver(getActivity(), this._onProfileUpdate, new IntentFilter("send_list"), ContextCompat.RECEIVER_NOT_EXPORTED);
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

    public void openFragment(Fragment fragment) {
        ((MainActivity) getActivity()).getNav().setVisibility(8);
        ((MainActivity) getActivity()).get_Fram().setVisibility(8);
        FragmentTransaction fragmentTransactionBeginTransaction = getActivity().getSupportFragmentManager().beginTransaction();
        fragmentTransactionBeginTransaction.replace(R.id.container, fragment);
        fragmentTransactionBeginTransaction.addToBackStack(fragment + "");
        fragmentTransactionBeginTransaction.commit();
    }

    private void Load_Recycle() {
        List<Treatment> list = this.list_data_treatment;
        if (list == null || list.size() == 0 || this.list_data_treatment.get(0).getTitle().isEmpty()) {
            return;
        }
        Disharmony_Treatment_Adapter disharmony_Treatment_Adapter = new Disharmony_Treatment_Adapter(this.list_data_treatment, getActivity(), this.mainViewModel.GetLanguage_Slcted());
        this.adapter_master = disharmony_Treatment_Adapter;
        disharmony_Treatment_Adapter.setMyOnClickListener(this);
        this.layoutManager = new LinearLayoutManager(getActivity());
        this.detail_recycler_disharmony.setLayoutManager(new LinearLayoutManager(getActivity(), 1, false));
        this.detail_recycler_disharmony.setAdapter(this.adapter_master);
        this.detail_recycler_disharmony.setNestedScrollingEnabled(true);
    }

    public static void vibrate(Activity activity) {
        try {
            Vibrator vibrator = (Vibrator) activity.getSystemService("vibrator");
            if (Build.VERSION.SDK_INT >= 26) {
                vibrator.vibrate(VibrationEffect.createOneShot(200L, -1));
            } else {
                vibrator.vibrate(200L);
            }
        } catch (Exception e) {
            FirebaseCrashlytics.getInstance().recordException(e);
        }
    }
}
