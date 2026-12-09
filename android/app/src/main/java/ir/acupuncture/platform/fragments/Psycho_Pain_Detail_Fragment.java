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
import ir.acupuncture.platform.Adapter.Psycho_Pain_Detail_Adapter;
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
public class Psycho_Pain_Detail_Fragment extends Fragment implements MyOnClickListener {
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private static final String ARG_PARAM_TLBR = "param3";
    private static final String ARG_title_en = "title_en";
    private static final String ARG_title_fa = "title_fa";
    TextView Symptoms_discription_item;
    TextView Symptoms_title_item;
    TextView Treatment_discription_item;
    TextView Treatment_title_item;
    private Psycho_Pain_Detail_Adapter adapter;
    private ImageView back_detail;
    private ImageView bkmark_img;
    DBHelper dbHelper;
    private RecyclerView detail_recycler;
    private LinearLayoutManager layoutManager;
    LinearLayout lin_long;
    private String mParam1;
    private String mParam2;
    private MainViewModel mainViewModel;
    PsychoPain psychoPain;
    RelativeLayout rel_short;
    private String title_bef_txt;
    private String title_en;
    private String title_fa;
    TextView txt_title_after;
    TextView txt_title_after2;
    TextView txt_title_before;
    TextView txt_title_before2;
    private List<Treatment> list_data = new ArrayList();
    private boolean state_checkedd = false;
    String TAG = getClass().getSimpleName();
    private BroadcastReceiver _onProfileUpdate = new BroadcastReceiver() { // from class: ir.acupuncture.platform.fragments.Psycho_Pain_Detail_Fragment.8
        private ArrayList<String> urlsArrayList;

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            intent.getExtras().getBoolean("list");
            Bundle extras = intent.getExtras();
            if (extras != null) {
                this.urlsArrayList = new ArrayList<>();
                this.urlsArrayList = extras.getStringArrayList("list");
                Psycho_Pain_Detail_Fragment.this.openFragment(pictureBrowserFragment.newInstance(this.urlsArrayList, context, Psycho_Pain_Detail_Fragment.this.title_bef_txt + "/" + Psycho_Pain_Detail_Fragment.this.dbHelper.getPsyChoPain(Psycho_Pain_Detail_Fragment.this.mParam2, Psycho_Pain_Detail_Fragment.this.mParam1).getTitleFa(), extras.getString("title")));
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

    public static Psycho_Pain_Detail_Fragment newInstance(String str, String str2, String str3, String str4, String str5) {
        Psycho_Pain_Detail_Fragment psycho_Pain_Detail_Fragment = new Psycho_Pain_Detail_Fragment();
        Bundle bundle = new Bundle();
        bundle.putString(ARG_PARAM_TLBR, str);
        bundle.putString(ARG_PARAM1, str2);
        bundle.putString(ARG_PARAM2, str3);
        bundle.putString(ARG_title_en, str4);
        bundle.putString(ARG_title_fa, str5);
        psycho_Pain_Detail_Fragment.setArguments(bundle);
        return psycho_Pain_Detail_Fragment;
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (getArguments() != null) {
            this.mParam1 = getArguments().getString(ARG_PARAM1);
            this.mParam2 = getArguments().getString(ARG_PARAM2);
            this.title_en = getArguments().getString(ARG_title_en);
            this.title_fa = getArguments().getString(ARG_title_fa);
            this.title_bef_txt = getArguments().getString(ARG_PARAM_TLBR);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        return layoutInflater.inflate(R.layout.fragment_psycho_pain_detail, viewGroup, false);
    }

    /* JADX WARN: Code duplicated, block: B:10:0x0128  */
    @Override // androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle bundle) {
        super.onViewCreated(view, bundle);
        this.mainViewModel = (MainViewModel) ViewModelProviders.of(this).get(MainViewModel.class);
        this.dbHelper = new DBHelper(getActivity());
        App.getInstance().logEvent("DetailFragment onViewCreated", new String[0]);
        this.lin_long = (LinearLayout) view.findViewById(R.id.lin_long);
        this.rel_short = (RelativeLayout) view.findViewById(R.id.rel_short);
        this.Treatment_title_item = (TextView) view.findViewById(R.id.Treatment_title_item);
        this.Treatment_discription_item = (TextView) view.findViewById(R.id.Treatment_discription_item);
        this.Symptoms_title_item = (TextView) view.findViewById(R.id.Symptoms_title_item);
        this.Symptoms_discription_item = (TextView) view.findViewById(R.id.Symptoms_discription_item);
        this.detail_recycler = (RecyclerView) view.findViewById(R.id.detail_recycler);
        this.txt_title_before2 = (TextView) view.findViewById(R.id.txt_title_before2);
        this.txt_title_before = (TextView) view.findViewById(R.id.txt_title_before);
        this.txt_title_after2 = (TextView) view.findViewById(R.id.txt_title_after2);
        this.txt_title_after = (TextView) view.findViewById(R.id.txt_title_after);
        this.back_detail = (ImageView) view.findViewById(R.id.back_detail);
        this.bkmark_img = (ImageView) view.findViewById(R.id.bkmark_img);
        this.psychoPain = this.dbHelper.getPsyChoPain(this.mParam2, this.mParam1);
        DBHelper dBHelper = this.dbHelper;
        if (dBHelper.searchIn_Pain(dBHelper.getPsyChoPain(this.mParam2, this.mParam1).getTitleFa()).size() == 0) {
            DBHelper dBHelper2 = this.dbHelper;
            if (dBHelper2.searchIn_Disharmony_Pains(dBHelper2.getPsyChoPain(this.mParam2, this.mParam1).getTitleFa()).size() == 0) {
                DBHelper dBHelper3 = this.dbHelper;
                if (dBHelper3.searchIn_ShortcutExtra_Pains(dBHelper3.getPsyChoPain(this.mParam2, this.mParam1).getTitleFa()).size() == 0) {
                    DBHelper dBHelper4 = this.dbHelper;
                    if (dBHelper4.searchIn_DiverjentPains(dBHelper4.getPsyChoPain(this.mParam2, this.mParam1).getTitleFa()).size() != 0) {
                        ShowDialog_Another_TreatmentMethod(getActivity());
                    }
                } else {
                    ShowDialog_Another_TreatmentMethod(getActivity());
                }
            } else {
                ShowDialog_Another_TreatmentMethod(getActivity());
            }
        } else {
            ShowDialog_Another_TreatmentMethod(getActivity());
        }
        if (this.dbHelper.isBookmarked(this.mParam2, "Psychotype")) {
            this.bkmark_img.setImageDrawable(getResources().getDrawable(R.drawable.ic_bookmark_selected));
            this.state_checkedd = true;
        } else {
            this.bkmark_img.setImageDrawable(getResources().getDrawable(R.drawable.ic_bookmark));
            this.state_checkedd = false;
        }
        this.list_data = this.psychoPain.getTreatment();
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            this.mainViewModel.Iransans_Bold(getActivity(), this.Symptoms_title_item);
            this.mainViewModel.Iransans_Bold(getActivity(), this.Treatment_title_item);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title_before);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title_before2);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title_after);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title_after2);
            this.mainViewModel.Iransans_Regular(getActivity(), this.Symptoms_discription_item);
            this.mainViewModel.Iransans_Regular(getActivity(), this.Treatment_discription_item);
            RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.bkmark_img.getLayoutParams();
            layoutParams.addRule(9);
            this.bkmark_img.setLayoutParams(layoutParams);
            RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) this.back_detail.getLayoutParams();
            layoutParams2.addRule(11);
            this.back_detail.setLayoutParams(layoutParams2);
            this.back_detail.setImageResource(R.drawable.ic_back_right);
            this.Symptoms_discription_item.setGravity(GravityCompat.START);
            this.Treatment_discription_item.setGravity(GravityCompat.START);
            this.Symptoms_title_item.setGravity(GravityCompat.START);
            this.Treatment_title_item.setGravity(GravityCompat.START);
            this.Symptoms_discription_item.setText(this.psychoPain.getTitleFa());
            StringBuilder sb = new StringBuilder();
            int i = 0;
            while (i < this.psychoPain.getSignsFa().size()) {
                int i2 = i + 1;
                if (i2 != this.psychoPain.getSignsFa().size()) {
                    sb.append(this.psychoPain.getSignsFa().get(i));
                    sb.append("\n");
                } else {
                    sb.append(this.psychoPain.getSignsFa().get(i));
                }
                i = i2;
            }
            this.Treatment_discription_item.setText(sb.toString());
            this.lin_long.setVisibility(0);
            this.rel_short.setVisibility(8);
            this.txt_title_after2.setText(this.dbHelper.getPsyChoPain(this.mParam2, this.mParam1).getTitleFa());
            this.txt_title_before2.setText(this.title_bef_txt);
            if (Build.VERSION.SDK_INT >= 17) {
                this.txt_title_after2.setTextDirection(4);
                this.txt_title_before2.setTextDirection(4);
            }
        } else {
            RelativeLayout.LayoutParams layoutParams3 = (RelativeLayout.LayoutParams) this.bkmark_img.getLayoutParams();
            layoutParams3.addRule(11);
            this.bkmark_img.setLayoutParams(layoutParams3);
            RelativeLayout.LayoutParams layoutParams4 = (RelativeLayout.LayoutParams) this.back_detail.getLayoutParams();
            layoutParams4.addRule(9);
            this.back_detail.setLayoutParams(layoutParams4);
            this.back_detail.setImageResource(R.drawable.ic_back_left);
            this.mainViewModel.Product_Bold(getActivity(), this.Symptoms_title_item);
            this.mainViewModel.Product_Bold(getActivity(), this.Treatment_title_item);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title_before);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title_before2);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title_after);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title_after2);
            this.mainViewModel.Product_Regular(getActivity(), this.Symptoms_discription_item);
            this.mainViewModel.Product_Regular(getActivity(), this.Treatment_discription_item);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title_before);
            StringBuilder sb2 = new StringBuilder();
            int i3 = 0;
            while (i3 < this.psychoPain.getSignsEn().size()) {
                int i4 = i3 + 1;
                if (i4 != this.psychoPain.getSignsEn().size()) {
                    sb2.append(this.psychoPain.getSignsEn().get(i3));
                    sb2.append("\n");
                } else {
                    sb2.append(this.psychoPain.getSignsEn().get(i3));
                }
                i3 = i4;
            }
            this.Treatment_discription_item.setText(sb2.toString());
            this.Symptoms_discription_item.setText(this.psychoPain.getTitleFa());
            this.lin_long.setVisibility(0);
            this.rel_short.setVisibility(8);
            this.txt_title_after2.setText(this.dbHelper.getPsyChoPain(this.mParam2, this.mParam1).getTitleEn());
            this.txt_title_before2.setText(this.title_bef_txt);
            if (Build.VERSION.SDK_INT >= 17) {
                this.txt_title_before2.setTextDirection(3);
                this.txt_title_after2.setTextDirection(3);
            }
        }
        this.back_detail.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Psycho_Pain_Detail_Fragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                Psycho_Pain_Detail_Fragment.this.getActivity().getSupportFragmentManager().popBackStack();
            }
        });
        this.bkmark_img.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Psycho_Pain_Detail_Fragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                Psycho_Pain_Detail_Fragment.vibrate(Psycho_Pain_Detail_Fragment.this.getActivity());
                if (Psycho_Pain_Detail_Fragment.this.state_checkedd) {
                    Psycho_Pain_Detail_Fragment.this.state_checkedd = false;
                    Psycho_Pain_Detail_Fragment.this.bkmark_img.setImageDrawable(Psycho_Pain_Detail_Fragment.this.getResources().getDrawable(R.drawable.ic_bookmark));
                    Psycho_Pain_Detail_Fragment.this.dbHelper.setBkmark("0", Psycho_Pain_Detail_Fragment.this.title_fa, Psycho_Pain_Detail_Fragment.this.title_en, Psycho_Pain_Detail_Fragment.this.mParam2, "Psychotype");
                } else {
                    Psycho_Pain_Detail_Fragment.this.state_checkedd = true;
                    Psycho_Pain_Detail_Fragment.this.bkmark_img.setImageDrawable(Psycho_Pain_Detail_Fragment.this.getResources().getDrawable(R.drawable.ic_bookmark_selected));
                    Psycho_Pain_Detail_Fragment.this.dbHelper.setBkmark("1", Psycho_Pain_Detail_Fragment.this.title_fa, Psycho_Pain_Detail_Fragment.this.title_en, Psycho_Pain_Detail_Fragment.this.mParam2, "Psychotype");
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
        Button button3 = (Button) dialog.findViewById(R.id.psycho_btn);
        Button button4 = (Button) dialog.findViewById(R.id.diver_btn);
        Button button5 = (Button) dialog.findViewById(R.id.shortcut_btn);
        Button button6 = (Button) dialog.findViewById(R.id.disharmony_btn);
        button2.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Psycho_Pain_Detail_Fragment.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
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
        DBHelper dBHelper = this.dbHelper;
        if (dBHelper.searchIn_Pain(dBHelper.getPsyChoPain(this.mParam2, this.mParam1).getTitleFa()).size() != 0) {
            button.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Psycho_Pain_Detail_Fragment.4
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Psycho_Pain_Detail_Fragment psycho_Pain_Detail_Fragment = Psycho_Pain_Detail_Fragment.this;
                    psycho_Pain_Detail_Fragment.openFragment(DetailFragment.newInstance(psycho_Pain_Detail_Fragment.dbHelper.getPain_data_Without_Catid(Psycho_Pain_Detail_Fragment.this.dbHelper.searchIn_Pain(Psycho_Pain_Detail_Fragment.this.dbHelper.getPsyChoPain(Psycho_Pain_Detail_Fragment.this.mParam2, Psycho_Pain_Detail_Fragment.this.mParam1).getTitleFa()).get(0).getTitleFa(), Psycho_Pain_Detail_Fragment.this.dbHelper.searchIn_Pain(Psycho_Pain_Detail_Fragment.this.dbHelper.getPsyChoPain(Psycho_Pain_Detail_Fragment.this.mParam2, Psycho_Pain_Detail_Fragment.this.mParam1).getTitleFa()).get(0).getId()).getCatId(), Psycho_Pain_Detail_Fragment.this.dbHelper.searchIn_Pain(Psycho_Pain_Detail_Fragment.this.dbHelper.getPsyChoPain(Psycho_Pain_Detail_Fragment.this.mParam2, Psycho_Pain_Detail_Fragment.this.mParam1).getTitleFa()).get(0).getId(), Psycho_Pain_Detail_Fragment.this.dbHelper.searchIn_Pain(Psycho_Pain_Detail_Fragment.this.dbHelper.getPsyChoPain(Psycho_Pain_Detail_Fragment.this.mParam2, Psycho_Pain_Detail_Fragment.this.mParam1).getTitleFa()).get(0).getTitleFa(), Psycho_Pain_Detail_Fragment.this.dbHelper.searchIn_Pain(Psycho_Pain_Detail_Fragment.this.dbHelper.getPsyChoPain(Psycho_Pain_Detail_Fragment.this.mParam2, Psycho_Pain_Detail_Fragment.this.mParam1).getTitleFa()).get(0).getTitleFa()));
                    dialog.dismiss();
                }
            });
        } else {
            button.setVisibility(8);
        }
        DBHelper dBHelper2 = this.dbHelper;
        if (dBHelper2.searchIn_DiverjentPains(dBHelper2.getPsyChoPain(this.mParam2, this.mParam1).getTitleFa()).size() != 0) {
            button4.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Psycho_Pain_Detail_Fragment.5
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Psycho_Pain_Detail_Fragment psycho_Pain_Detail_Fragment = Psycho_Pain_Detail_Fragment.this;
                    psycho_Pain_Detail_Fragment.openFragment(Diverjent_Detail_Fragment.newInstance(psycho_Pain_Detail_Fragment.dbHelper.searchIn_DiverjentPains(Psycho_Pain_Detail_Fragment.this.dbHelper.getPsyChoPain(Psycho_Pain_Detail_Fragment.this.mParam2, Psycho_Pain_Detail_Fragment.this.mParam1).getTitleFa()).get(0).getNameFa(), Psycho_Pain_Detail_Fragment.this.dbHelper.searchIn_DiverjentPains(Psycho_Pain_Detail_Fragment.this.dbHelper.getPsyChoPain(Psycho_Pain_Detail_Fragment.this.mParam2, Psycho_Pain_Detail_Fragment.this.mParam1).getTitleFa()).get(0).getNameEn(), Psycho_Pain_Detail_Fragment.this.dbHelper.searchIn_DiverjentPains(Psycho_Pain_Detail_Fragment.this.dbHelper.getPsyChoPain(Psycho_Pain_Detail_Fragment.this.mParam2, Psycho_Pain_Detail_Fragment.this.mParam1).getTitleFa()).get(0).getId(), Psycho_Pain_Detail_Fragment.this.dbHelper.getDiverjentOfPain_diverId(Psycho_Pain_Detail_Fragment.this.dbHelper.searchIn_DiverjentPains(Psycho_Pain_Detail_Fragment.this.dbHelper.getPsyChoPain(Psycho_Pain_Detail_Fragment.this.mParam2, Psycho_Pain_Detail_Fragment.this.mParam1).getTitleFa()).get(0).getId())));
                    dialog.dismiss();
                }
            });
        } else {
            button4.setVisibility(8);
        }
        DBHelper dBHelper3 = this.dbHelper;
        if (dBHelper3.searchIn_ShortcutExtra_Pains(dBHelper3.getPsyChoPain(this.mParam2, this.mParam1).getTitleFa()).size() != 0) {
            button5.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Psycho_Pain_Detail_Fragment.6
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (Psycho_Pain_Detail_Fragment.this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
                        Psycho_Pain_Detail_Fragment psycho_Pain_Detail_Fragment = Psycho_Pain_Detail_Fragment.this;
                        psycho_Pain_Detail_Fragment.openFragment(Shortcut_Detail_Fragment.newInstance("شورت کات اکسترا/", psycho_Pain_Detail_Fragment.dbHelper.searchIn_ShortcutExtra_Pains(Psycho_Pain_Detail_Fragment.this.dbHelper.getPsyChoPain(Psycho_Pain_Detail_Fragment.this.mParam2, Psycho_Pain_Detail_Fragment.this.mParam1).getTitleFa()).get(0).getId()));
                    } else {
                        Psycho_Pain_Detail_Fragment psycho_Pain_Detail_Fragment2 = Psycho_Pain_Detail_Fragment.this;
                        psycho_Pain_Detail_Fragment2.openFragment(Shortcut_Detail_Fragment.newInstance("ShortcutExtra", psycho_Pain_Detail_Fragment2.dbHelper.searchIn_ShortcutExtra_Pains(Psycho_Pain_Detail_Fragment.this.dbHelper.getPsyChoPain(Psycho_Pain_Detail_Fragment.this.mParam2, Psycho_Pain_Detail_Fragment.this.mParam1).getTitleFa()).get(0).getId()));
                    }
                    dialog.dismiss();
                }
            });
        } else {
            button5.setVisibility(8);
        }
        DBHelper dBHelper4 = this.dbHelper;
        if (dBHelper4.searchIn_Disharmony_Pains(dBHelper4.getPsyChoPain(this.mParam2, this.mParam1).getTitleFa()).size() != 0) {
            button6.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Psycho_Pain_Detail_Fragment.7
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (Psycho_Pain_Detail_Fragment.this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
                        Psycho_Pain_Detail_Fragment psycho_Pain_Detail_Fragment = Psycho_Pain_Detail_Fragment.this;
                        psycho_Pain_Detail_Fragment.openFragment(Disharmony_Detail_Fragment.newInstance("دیس هارمونی/", psycho_Pain_Detail_Fragment.dbHelper.searchIn_Disharmony_Pains(Psycho_Pain_Detail_Fragment.this.dbHelper.getPsyChoPain(Psycho_Pain_Detail_Fragment.this.mParam2, Psycho_Pain_Detail_Fragment.this.mParam1).getTitleFa()).get(0).getId()));
                    } else {
                        Psycho_Pain_Detail_Fragment psycho_Pain_Detail_Fragment2 = Psycho_Pain_Detail_Fragment.this;
                        psycho_Pain_Detail_Fragment2.openFragment(Disharmony_Detail_Fragment.newInstance("Disharmony/", psycho_Pain_Detail_Fragment2.dbHelper.searchIn_Disharmony_Pains(Psycho_Pain_Detail_Fragment.this.dbHelper.getPsyChoPain(Psycho_Pain_Detail_Fragment.this.mParam2, Psycho_Pain_Detail_Fragment.this.mParam1).getTitleFa()).get(0).getId()));
                    }
                    dialog.dismiss();
                }
            });
        } else {
            button6.setVisibility(8);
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
        if (list == null || list.size() == 0 || this.list_data.get(0).getTitle().isEmpty()) {
            return;
        }
        Psycho_Pain_Detail_Adapter psycho_Pain_Detail_Adapter = new Psycho_Pain_Detail_Adapter(this.list_data, getActivity(), this.mainViewModel.GetLanguage_Slcted());
        this.adapter = psycho_Pain_Detail_Adapter;
        psycho_Pain_Detail_Adapter.setMyOnClickListener(this);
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
