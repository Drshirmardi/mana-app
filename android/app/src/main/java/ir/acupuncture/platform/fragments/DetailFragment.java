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
import ir.acupuncture.platform.Adapter.DetailRecycler_Adapter;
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
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class DetailFragment extends Fragment implements MyOnClickListener {
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private static final String ARG_title_en = "title_en";
    private static final String ARG_title_fa = "title_fa";
    TextView Description_title_item;
    TextView Symptoms_discription_item;
    TextView Symptoms_title_item;
    TextView Treatment_discription_item;
    TextView Treatment_title_item;
    private DetailRecycler_Adapter adapter;
    private ImageView back_detail;
    private ImageView bkmark_img;
    DBHelper dbHelper;
    private RecyclerView detail_recycler;
    TextView discription_item;
    private LinearLayoutManager layoutManager;
    LinearLayout lin_long;
    private String mParam1;
    private String mParam2;
    private MainViewModel mainViewModel;
    TangPain pain_model;
    RelativeLayout rel_short;
    private String title_en;
    private String title_fa;
    TextView txt_title_after;
    TextView txt_title_after2;
    TextView txt_title_before;
    TextView txt_title_before2;
    private List<Treatment> list_data = new ArrayList();
    private boolean state_checked = false;
    private String TAG = getClass().getSimpleName();
    private BroadcastReceiver _onProfileUpdate = new BroadcastReceiver() { // from class: ir.acupuncture.platform.fragments.DetailFragment.7
        private ArrayList<String> urlsArrayList;

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            intent.getExtras().getBoolean("list");
            Bundle extras = intent.getExtras();
            if (extras != null) {
                this.urlsArrayList = new ArrayList<>();
                this.urlsArrayList = extras.getStringArrayList("list");
                String string = extras.getString("title");
                if (DetailFragment.this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
                    DetailFragment.this.openFragment(pictureBrowserFragment.newInstance(this.urlsArrayList, context, "تانگ/" + DetailFragment.this.dbHelper.getcategory_data(DetailFragment.this.mParam1).getNameFa() + "/" + DetailFragment.this.dbHelper.getPain_data(DetailFragment.this.mParam1, DetailFragment.this.mParam2).getTitleFa(), string));
                } else {
                    DetailFragment.this.openFragment(pictureBrowserFragment.newInstance(this.urlsArrayList, context, "Tung/" + DetailFragment.this.dbHelper.getcategory_data(DetailFragment.this.mParam1).getNameEn() + "/" + DetailFragment.this.dbHelper.getPain_data(DetailFragment.this.mParam1, DetailFragment.this.mParam2).getTitleEn(), string));
                }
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

    public static DetailFragment newInstance(String str, String str2, String str3, String str4) {
        DetailFragment detailFragment = new DetailFragment();
        Bundle bundle = new Bundle();
        bundle.putString(ARG_PARAM1, str);
        bundle.putString(ARG_PARAM2, str2);
        bundle.putString(ARG_title_en, str3);
        bundle.putString(ARG_title_fa, str4);
        detailFragment.setArguments(bundle);
        return detailFragment;
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (getArguments() != null) {
            this.mParam1 = getArguments().getString(ARG_PARAM1);
            this.mParam2 = getArguments().getString(ARG_PARAM2);
            this.title_en = getArguments().getString(ARG_title_en);
            this.title_fa = getArguments().getString(ARG_title_fa);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        return layoutInflater.inflate(R.layout.fragment_detail, viewGroup, false);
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
        this.txt_title_before2 = (TextView) view.findViewById(R.id.txt_title_before2);
        this.txt_title_before = (TextView) view.findViewById(R.id.txt_title_before);
        this.txt_title_after2 = (TextView) view.findViewById(R.id.txt_title_after2);
        this.txt_title_after = (TextView) view.findViewById(R.id.txt_title_after);
        this.discription_item = (TextView) view.findViewById(R.id.discription_item);
        this.Description_title_item = (TextView) view.findViewById(R.id.Description_title_item);
        this.Treatment_title_item = (TextView) view.findViewById(R.id.Treatment_title_item);
        this.Treatment_discription_item = (TextView) view.findViewById(R.id.Treatment_discription_item);
        this.Symptoms_title_item = (TextView) view.findViewById(R.id.Symptoms_title_item);
        this.Symptoms_discription_item = (TextView) view.findViewById(R.id.Symptoms_discription_item);
        this.detail_recycler = (RecyclerView) view.findViewById(R.id.detail_recycler);
        this.txt_title_before = (TextView) view.findViewById(R.id.txt_title_before);
        this.back_detail = (ImageView) view.findViewById(R.id.back_detail);
        this.bkmark_img = (ImageView) view.findViewById(R.id.bkmark_img);
        TangPain pain_data = this.dbHelper.getPain_data(this.mParam1, this.mParam2);
        this.pain_model = pain_data;
        if (this.dbHelper.searchIn_DiverjentPains(pain_data.getTitleFa()).size() != 0 || this.dbHelper.searchIn_ShortcutExtra_Pains(this.pain_model.getTitleFa()).size() != 0 || this.dbHelper.searchIn_Disharmony_Pains(this.pain_model.getTitleFa()).size() != 0) {
            ShowDialog_Another_TreatmentMethod(getActivity());
        }
        this.list_data = this.pain_model.getTreatment();
        if (this.dbHelper.isBookmarked(this.mParam2, "Tung")) {
            this.bkmark_img.setImageDrawable(getResources().getDrawable(R.drawable.ic_bookmark_selected));
            this.state_checked = true;
        } else {
            this.bkmark_img.setImageDrawable(getResources().getDrawable(R.drawable.ic_bookmark));
            this.state_checked = false;
        }
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            this.mainViewModel.Iransans_Bold(getActivity(), this.Symptoms_title_item);
            this.mainViewModel.Iransans_Bold(getActivity(), this.Treatment_title_item);
            this.mainViewModel.Iransans_Bold(getActivity(), this.Description_title_item);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title_before2);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title_after);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title_before);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title_after2);
            this.mainViewModel.Iransans_Regular(getActivity(), this.Symptoms_discription_item);
            this.mainViewModel.Iransans_Regular(getActivity(), this.Treatment_discription_item);
            RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.bkmark_img.getLayoutParams();
            layoutParams.addRule(9);
            this.bkmark_img.setLayoutParams(layoutParams);
            if (Build.VERSION.SDK_INT >= 17) {
                this.Symptoms_title_item.setTextDirection(4);
                this.Description_title_item.setTextDirection(4);
                this.Treatment_title_item.setTextDirection(4);
                this.discription_item.setTextDirection(4);
                this.Symptoms_discription_item.setTextDirection(4);
                this.Treatment_discription_item.setTextDirection(4);
            }
            RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) this.back_detail.getLayoutParams();
            layoutParams2.addRule(11);
            this.back_detail.setLayoutParams(layoutParams2);
            this.back_detail.setImageResource(R.drawable.ic_back_right);
            this.Symptoms_discription_item.setGravity(GravityCompat.START);
            this.Treatment_discription_item.setGravity(GravityCompat.START);
            this.discription_item.setGravity(GravityCompat.START);
            this.txt_title_before2.setGravity(GravityCompat.START);
            this.txt_title_before.setGravity(GravityCompat.START);
            this.txt_title_after.setGravity(GravityCompat.START);
            this.txt_title_after2.setGravity(GravityCompat.START);
            this.Symptoms_title_item.setGravity(GravityCompat.START);
            this.Treatment_title_item.setGravity(GravityCompat.START);
            this.Description_title_item.setGravity(GravityCompat.START);
            this.Treatment_discription_item.setText(this.pain_model.getTreatmentFa());
            this.discription_item.setText(this.pain_model.getDescriptionFa());
            this.lin_long.setVisibility(0);
            this.rel_short.setVisibility(8);
            this.txt_title_after2.setText(this.dbHelper.getPain_data(this.mParam1, this.mParam2).getTitleFa());
            if (this.mParam1.equalsIgnoreCase("null")) {
                this.txt_title_before2.setText("تانگ/نشان شده ها");
            } else {
                this.txt_title_before2.setText("تانگ/" + this.dbHelper.getcategory_data(this.mParam1).getNameFa());
            }
            if (Build.VERSION.SDK_INT >= 17) {
                this.txt_title_after2.setTextDirection(4);
                this.txt_title_before2.setTextDirection(4);
            }
        } else {
            this.mainViewModel.Product_Bold(getActivity(), this.Symptoms_title_item);
            this.mainViewModel.Product_Bold(getActivity(), this.Treatment_title_item);
            this.mainViewModel.Product_Bold(getActivity(), this.Description_title_item);
            this.mainViewModel.Product_Regular(getActivity(), this.Symptoms_discription_item);
            this.mainViewModel.Product_Regular(getActivity(), this.Treatment_discription_item);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title_before);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title_after);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title_after2);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title_before2);
            RelativeLayout.LayoutParams layoutParams3 = (RelativeLayout.LayoutParams) this.bkmark_img.getLayoutParams();
            layoutParams3.addRule(11);
            this.bkmark_img.setLayoutParams(layoutParams3);
            this.back_detail.setImageResource(R.drawable.ic_back_left);
            RelativeLayout.LayoutParams layoutParams4 = (RelativeLayout.LayoutParams) this.back_detail.getLayoutParams();
            layoutParams4.addRule(9);
            this.back_detail.setLayoutParams(layoutParams4);
            this.Treatment_discription_item.setText(this.pain_model.getTreatmentEn());
            this.discription_item.setText(this.pain_model.getDescriptionEn());
            this.lin_long.setVisibility(0);
            this.rel_short.setVisibility(8);
            this.txt_title_after2.setText(this.dbHelper.getPain_data(this.mParam1, this.mParam2).getTitleEn());
            this.txt_title_before2.setText("Tung/" + this.dbHelper.getcategory_data(this.mParam1).getNameEn());
            if (Build.VERSION.SDK_INT >= 17) {
                this.txt_title_after2.setTextDirection(3);
                this.txt_title_before2.setTextDirection(3);
            }
        }
        this.back_detail.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.DetailFragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                DetailFragment.this.getActivity().getSupportFragmentManager().popBackStack();
            }
        });
        this.bkmark_img.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.DetailFragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                DetailFragment.vibrate(DetailFragment.this.getActivity());
                if (DetailFragment.this.state_checked) {
                    DetailFragment.this.state_checked = false;
                    DetailFragment.this.bkmark_img.setImageDrawable(DetailFragment.this.getResources().getDrawable(R.drawable.ic_bookmark));
                    DetailFragment.this.dbHelper.setBkmark("0", DetailFragment.this.title_fa, DetailFragment.this.title_en, DetailFragment.this.mParam2, "Tung");
                } else {
                    DetailFragment.this.state_checked = true;
                    DetailFragment.this.bkmark_img.setImageDrawable(DetailFragment.this.getResources().getDrawable(R.drawable.ic_bookmark_selected));
                    DetailFragment.this.dbHelper.setBkmark("1", DetailFragment.this.title_fa, DetailFragment.this.title_en, DetailFragment.this.mParam2, "Tung");
                }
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
        Button button3 = (Button) dialog.findViewById(R.id.diver_btn);
        Button button4 = (Button) dialog.findViewById(R.id.shortcut_btn);
        Button button5 = (Button) dialog.findViewById(R.id.disharmony_btn);
        button.setVisibility(8);
        Typeface.createFromAsset(getActivity().getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(getActivity().getAssets(), "fonts/IRANSansMobile.ttf");
        Typeface.createFromAsset(getActivity().getAssets(), "fonts/ProductSansBold.ttf");
        Typeface.createFromAsset(getActivity().getAssets(), "fonts/IRANSans_Bold.ttf");
        button.setTypeface(typefaceCreateFromAsset);
        button2.setTypeface(typefaceCreateFromAsset);
        button3.setTypeface(typefaceCreateFromAsset);
        button4.setTypeface(typefaceCreateFromAsset);
        button5.setTypeface(typefaceCreateFromAsset);
        button2.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.DetailFragment.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        button.setVisibility(8);
        if (this.dbHelper.searchIn_DiverjentPains(this.pain_model.getTitleFa()).size() != 0) {
            button3.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.DetailFragment.4
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    DetailFragment detailFragment = DetailFragment.this;
                    detailFragment.openFragment(Diverjent_Detail_Fragment.newInstance(detailFragment.dbHelper.searchIn_DiverjentPains(DetailFragment.this.pain_model.getTitleFa()).get(0).getNameFa(), DetailFragment.this.dbHelper.searchIn_DiverjentPains(DetailFragment.this.pain_model.getTitleFa()).get(0).getNameEn(), DetailFragment.this.dbHelper.searchIn_DiverjentPains(DetailFragment.this.pain_model.getTitleFa()).get(0).getId(), DetailFragment.this.dbHelper.getDiverjentOfPain_diverId(DetailFragment.this.dbHelper.searchIn_DiverjentPains(DetailFragment.this.pain_model.getTitleFa()).get(0).getId())));
                    dialog.dismiss();
                }
            });
        } else {
            button3.setVisibility(8);
        }
        if (this.dbHelper.searchIn_ShortcutExtra_Pains(this.pain_model.getTitleFa()).size() != 0) {
            button4.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.DetailFragment.5
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    DetailFragment detailFragment = DetailFragment.this;
                    detailFragment.openFragment(Shortcut_Detail_Fragment.newInstance("شورت کات اکسترا/", detailFragment.dbHelper.searchIn_ShortcutExtra_Pains(DetailFragment.this.pain_model.getTitleFa()).get(0).getId()));
                    dialog.dismiss();
                }
            });
        } else {
            button4.setVisibility(8);
        }
        if (this.dbHelper.searchIn_Disharmony_Pains(this.pain_model.getTitleFa()).size() != 0) {
            button5.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.DetailFragment.6
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    DetailFragment detailFragment = DetailFragment.this;
                    detailFragment.openFragment(Disharmony_Detail_Fragment.newInstance("دیس هارمونی/", detailFragment.dbHelper.searchIn_Disharmony_Pains(DetailFragment.this.pain_model.getTitleFa()).get(0).getId()));
                    dialog.dismiss();
                }
            });
        } else {
            button5.setVisibility(8);
        }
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
        List<Treatment> list = this.list_data;
        if (list == null || list.isEmpty() || this.list_data.get(0) == null || this.list_data.get(0).getTitle().isEmpty()) {
            return;
        }
        DetailRecycler_Adapter detailRecycler_Adapter = new DetailRecycler_Adapter(this.list_data, getActivity(), this.mainViewModel.GetLanguage_Slcted());
        this.adapter = detailRecycler_Adapter;
        detailRecycler_Adapter.setMyOnClickListener(this);
        this.layoutManager = new LinearLayoutManager(getActivity());
        this.detail_recycler.setLayoutManager(new LinearLayoutManager(getActivity(), 1, false));
        this.detail_recycler.setAdapter(this.adapter);
        this.detail_recycler.setNestedScrollingEnabled(true);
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
