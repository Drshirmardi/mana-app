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
import ir.acupuncture.platform.Adapter.DiverJent_Detail_Access_Adapter;
import ir.acupuncture.platform.Adapter.DiverJent_Detail_Focus_Adapter;
import ir.acupuncture.platform.Adapter.DiverJent_Detail_Return_Adapter;
import ir.acupuncture.platform.App;
import ir.acupuncture.platform.Listener.MyOnClickListener;
import ir.acupuncture.platform.MainActivity;
import ir.acupuncture.platform.Model.Category;
import ir.acupuncture.platform.Model.DataModel.Diverjent.AccessPoint;
import ir.acupuncture.platform.Model.DataModel.Diverjent.DiverjentDetails;
import ir.acupuncture.platform.Model.DataModel.Diverjent.DiverjentPain;
import ir.acupuncture.platform.Model.DataModel.Diverjent.FocusPoint;
import ir.acupuncture.platform.Model.DataModel.Diverjent.ReturnPoint;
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
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class Diverjent_Detail_Fragment extends Fragment implements MyOnClickListener {
    private static final String ARG_PARAM1_id = "param1";
    private static final String ARG_PARAM1_nameEn = "param_nameEn";
    private static final String ARG_PARAM1_nameFa = "param_nameFa";
    private static final String ARG_PARAM2_Id_dever = "param2";
    TextView Symptoms_discription_item;
    TextView Symptoms_title_item;
    TextView Treatment_discription_item;
    TextView Treatment_title_item;
    private DiverJent_Detail_Access_Adapter adapter_a;
    private DiverJent_Detail_Focus_Adapter adapter_f;
    private DiverJent_Detail_Return_Adapter adapter_r;
    private ImageView back_detail;
    private ImageView bkmark_img;
    DBHelper dbHelper;
    private RecyclerView detail_recycler_a;
    private RecyclerView detail_recycler_f;
    private RecyclerView detail_recycler_r;
    private DiverjentPain diver_object;
    DiverjentDetails diverjentDetails;
    private LinearLayoutManager layoutManager;
    LinearLayout lin_long;
    private String mParam1;
    private String mParam2;
    private MainViewModel mainViewModel;
    private String nameEn;
    private String nameFa;
    RelativeLayout rel_short;
    private String title_en;
    private String title_fa;
    TextView txt_title_after;
    TextView txt_title_after2;
    TextView txt_title_before;
    TextView txt_title_before2;
    private List<FocusPoint> list_data_focus = new ArrayList();
    private List<AccessPoint> list_data_access = new ArrayList();
    private List<ReturnPoint> list_data_return = new ArrayList();
    private boolean state_checked_d = false;
    String TAG = getClass().getSimpleName();
    private BroadcastReceiver _onProfileUpdate = new BroadcastReceiver() { // from class: ir.acupuncture.platform.fragments.Diverjent_Detail_Fragment.7
        private ArrayList<String> urlsArrayList;

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            intent.getExtras().getBoolean("list");
            Bundle extras = intent.getExtras();
            if (extras != null) {
                this.urlsArrayList = new ArrayList<>();
                this.urlsArrayList = extras.getStringArrayList("list");
                Diverjent_Detail_Fragment.this.openFragment(pictureBrowserFragment.newInstance(this.urlsArrayList, context, Diverjent_Detail_Fragment.this.txt_title_before2.getText().toString() + " " + Diverjent_Detail_Fragment.this.txt_title_after2.getText().toString(), extras.getString("title")));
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

    public static Diverjent_Detail_Fragment newInstance(String str, String str2, String str3, String str4) {
        Diverjent_Detail_Fragment diverjent_Detail_Fragment = new Diverjent_Detail_Fragment();
        Bundle bundle = new Bundle();
        bundle.putString(ARG_PARAM1_nameFa, str);
        bundle.putString(ARG_PARAM1_nameEn, str2);
        bundle.putString(ARG_PARAM1_id, str3);
        bundle.putString(ARG_PARAM2_Id_dever, str4);
        diverjent_Detail_Fragment.setArguments(bundle);
        return diverjent_Detail_Fragment;
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (getArguments() != null) {
            this.nameFa = getArguments().getString(ARG_PARAM1_nameFa);
            this.nameEn = getArguments().getString(ARG_PARAM1_nameEn);
            this.mParam1 = getArguments().getString(ARG_PARAM1_id);
            this.mParam2 = getArguments().getString(ARG_PARAM2_Id_dever);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        return layoutInflater.inflate(R.layout.fragment_detail_diver, viewGroup, false);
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
        this.Treatment_title_item = (TextView) view.findViewById(R.id.Treatment_title_item);
        this.Treatment_discription_item = (TextView) view.findViewById(R.id.Treatment_discription_item);
        this.Symptoms_title_item = (TextView) view.findViewById(R.id.Symptoms_title_item);
        this.Symptoms_discription_item = (TextView) view.findViewById(R.id.Symptoms_discription_item);
        this.detail_recycler_r = (RecyclerView) view.findViewById(R.id.detail_recycler_r);
        this.detail_recycler_f = (RecyclerView) view.findViewById(R.id.detail_recycler_f);
        this.detail_recycler_a = (RecyclerView) view.findViewById(R.id.detail_recycler_a);
        this.txt_title_before2 = (TextView) view.findViewById(R.id.txt_title_before2);
        this.txt_title_before = (TextView) view.findViewById(R.id.txt_title_before);
        this.txt_title_after2 = (TextView) view.findViewById(R.id.txt_title_after2);
        this.txt_title_after = (TextView) view.findViewById(R.id.txt_title_after);
        this.back_detail = (ImageView) view.findViewById(R.id.back_datalist);
        this.bkmark_img = (ImageView) view.findViewById(R.id.bkmark_img);
        if (this.mParam2.equalsIgnoreCase("null")) {
            this.mParam2 = this.dbHelper.getDiverjentOfPain(this.nameFa);
        }
        this.diverjentDetails = this.dbHelper.getDiverjent_Detail_Data(this.mParam2);
        this.diver_object = this.dbHelper.get_Diverjent_Data(this.mParam1);
        if (this.dbHelper.searchIn_Pain(this.nameFa).size() != 0 || this.dbHelper.searchIn_ShortcutExtra_Pains(this.nameFa).size() != 0 || this.dbHelper.searchIn_Disharmony_Pains(this.nameFa).size() != 0) {
            ShowDialog_Another_TreatmentMethod(getActivity());
        }
        this.list_data_focus = new ArrayList();
        this.list_data_access = new ArrayList();
        this.list_data_return = new ArrayList();
        this.list_data_focus = this.diver_object.getDiverjentDetails().getFocusPoint();
        this.list_data_return = this.diver_object.getDiverjentDetails().getReturnPoint();
        this.list_data_access = this.diver_object.getDiverjentDetails().getAccessPoint();
        if (this.dbHelper.isBookmarked(this.mParam1, "Diverjent")) {
            this.bkmark_img.setImageDrawable(getResources().getDrawable(R.drawable.ic_bookmark_selected));
            this.state_checked_d = true;
        } else {
            this.bkmark_img.setImageDrawable(getResources().getDrawable(R.drawable.ic_bookmark));
            this.state_checked_d = false;
        }
        this.bkmark_img.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Diverjent_Detail_Fragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                Diverjent_Detail_Fragment.vibrate(Diverjent_Detail_Fragment.this.getActivity());
                if (Diverjent_Detail_Fragment.this.state_checked_d) {
                    Diverjent_Detail_Fragment.this.state_checked_d = false;
                    Diverjent_Detail_Fragment.this.bkmark_img.setImageDrawable(Diverjent_Detail_Fragment.this.getResources().getDrawable(R.drawable.ic_bookmark));
                    Diverjent_Detail_Fragment.this.dbHelper.setBkmark("0", Diverjent_Detail_Fragment.this.nameFa, Diverjent_Detail_Fragment.this.nameEn, Diverjent_Detail_Fragment.this.mParam1, "Diverjent");
                } else {
                    Diverjent_Detail_Fragment.this.state_checked_d = true;
                    Diverjent_Detail_Fragment.this.bkmark_img.setImageDrawable(Diverjent_Detail_Fragment.this.getResources().getDrawable(R.drawable.ic_bookmark_selected));
                    Diverjent_Detail_Fragment.this.dbHelper.setBkmark("1", Diverjent_Detail_Fragment.this.nameFa, Diverjent_Detail_Fragment.this.nameEn, Diverjent_Detail_Fragment.this.mParam1, "Diverjent");
                }
            }
        });
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            this.mainViewModel.Iransans_Bold(getActivity(), this.Symptoms_title_item);
            this.mainViewModel.Iransans_Bold(getActivity(), this.Treatment_title_item);
            if (Build.VERSION.SDK_INT >= 17) {
                this.Symptoms_title_item.setTextDirection(4);
                this.Symptoms_discription_item.setTextDirection(4);
                this.Treatment_title_item.setTextDirection(4);
                this.Treatment_discription_item.setTextDirection(4);
            }
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title_before);
            this.mainViewModel.Iransans_Regular(getActivity(), this.Symptoms_discription_item);
            this.mainViewModel.Iransans_Regular(getActivity(), this.Treatment_discription_item);
            if (Build.VERSION.SDK_INT >= 17) {
                this.Symptoms_title_item.setTextDirection(4);
                this.Symptoms_discription_item.setTextDirection(4);
                this.Treatment_title_item.setTextDirection(4);
                this.Treatment_discription_item.setTextDirection(4);
            }
            RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.bkmark_img.getLayoutParams();
            layoutParams.addRule(9);
            this.bkmark_img.setLayoutParams(layoutParams);
            RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) this.back_detail.getLayoutParams();
            layoutParams2.addRule(11);
            this.back_detail.setLayoutParams(layoutParams2);
            this.back_detail.setImageResource(R.drawable.ic_back_right);
            this.Symptoms_discription_item.setGravity(GravityCompat.START);
            this.Treatment_discription_item.setGravity(GravityCompat.START);
            this.txt_title_before.setGravity(GravityCompat.START);
            this.txt_title_before2.setGravity(GravityCompat.START);
            this.txt_title_after.setGravity(GravityCompat.START);
            this.txt_title_after2.setGravity(GravityCompat.START);
            this.Symptoms_title_item.setGravity(GravityCompat.START);
            this.Treatment_title_item.setGravity(GravityCompat.START);
            this.Symptoms_discription_item.setText(this.diver_object.getDiverjentDetails().getName());
            this.Treatment_discription_item.setText(this.diver_object.getDiverjentDetails().getSourceFa());
            this.lin_long.setVisibility(0);
            this.rel_short.setVisibility(8);
            this.txt_title_after2.setText(this.nameFa);
            this.txt_title_before2.setText("دایورجنت/");
            if (Build.VERSION.SDK_INT >= 17) {
                this.txt_title_after2.setTextDirection(4);
                this.txt_title_before2.setTextDirection(4);
            }
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title_after);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title_before);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title_after2);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title_before2);
        } else {
            RelativeLayout.LayoutParams layoutParams3 = (RelativeLayout.LayoutParams) this.bkmark_img.getLayoutParams();
            layoutParams3.addRule(11);
            this.bkmark_img.setLayoutParams(layoutParams3);
            this.mainViewModel.Product_Bold(getActivity(), this.Symptoms_title_item);
            this.mainViewModel.Product_Bold(getActivity(), this.Treatment_title_item);
            this.mainViewModel.Product_Regular(getActivity(), this.Symptoms_discription_item);
            this.mainViewModel.Product_Regular(getActivity(), this.Treatment_discription_item);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title_before);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title_before2);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title_after);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title_after2);
            this.back_detail.setImageResource(R.drawable.ic_back_left);
            RelativeLayout.LayoutParams layoutParams4 = (RelativeLayout.LayoutParams) this.back_detail.getLayoutParams();
            layoutParams4.addRule(9);
            this.back_detail.setLayoutParams(layoutParams4);
            this.Symptoms_discription_item.setText(this.diver_object.getDiverjentDetails().getName());
            this.Treatment_discription_item.setText(this.diver_object.getDiverjentDetails().getSourceEn());
            if (Build.VERSION.SDK_INT >= 17) {
                this.Symptoms_title_item.setTextDirection(3);
                this.Symptoms_discription_item.setTextDirection(3);
                this.Treatment_title_item.setTextDirection(3);
                this.Treatment_discription_item.setTextDirection(3);
            }
            if (this.nameFa != null) {
                this.lin_long.setVisibility(0);
            }
            this.rel_short.setVisibility(8);
            this.txt_title_after2.setText(this.diver_object.getNameEn());
            this.txt_title_before2.setText("Diverjent/");
            if (Build.VERSION.SDK_INT >= 17) {
                this.txt_title_after2.setTextDirection(3);
                this.txt_title_before2.setTextDirection(3);
            }
        }
        this.back_detail.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Diverjent_Detail_Fragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                Diverjent_Detail_Fragment.this.getActivity().getSupportFragmentManager().popBackStack();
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
        button2.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Diverjent_Detail_Fragment.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        if (this.dbHelper.searchIn_Pain(this.nameFa).size() != 0) {
            button.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Diverjent_Detail_Fragment.4
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Diverjent_Detail_Fragment diverjent_Detail_Fragment = Diverjent_Detail_Fragment.this;
                    diverjent_Detail_Fragment.openFragment(DetailFragment.newInstance(diverjent_Detail_Fragment.dbHelper.getPain_data_Without_Catid(Diverjent_Detail_Fragment.this.dbHelper.searchIn_Pain(Diverjent_Detail_Fragment.this.nameFa).get(0).getTitleFa(), Diverjent_Detail_Fragment.this.dbHelper.searchIn_Pain(Diverjent_Detail_Fragment.this.nameFa).get(0).getId()).getCatId(), Diverjent_Detail_Fragment.this.dbHelper.searchIn_Pain(Diverjent_Detail_Fragment.this.nameFa).get(0).getId(), Diverjent_Detail_Fragment.this.dbHelper.searchIn_Pain(Diverjent_Detail_Fragment.this.nameFa).get(0).getTitleFa(), Diverjent_Detail_Fragment.this.dbHelper.searchIn_Pain(Diverjent_Detail_Fragment.this.nameFa).get(0).getTitleFa()));
                    dialog.dismiss();
                }
            });
        } else {
            button.setVisibility(8);
        }
        button4.setVisibility(8);
        if (this.dbHelper.searchIn_ShortcutExtra_Pains(this.nameFa).size() != 0) {
            button5.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Diverjent_Detail_Fragment.5
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Diverjent_Detail_Fragment diverjent_Detail_Fragment = Diverjent_Detail_Fragment.this;
                    diverjent_Detail_Fragment.openFragment(Shortcut_Detail_Fragment.newInstance("شورت کات اکسترا/", diverjent_Detail_Fragment.dbHelper.searchIn_ShortcutExtra_Pains(Diverjent_Detail_Fragment.this.nameFa).get(0).getId()));
                    dialog.dismiss();
                }
            });
        } else {
            button5.setVisibility(8);
        }
        if (this.dbHelper.searchIn_Disharmony_Pains(this.nameFa).size() != 0) {
            button6.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Diverjent_Detail_Fragment.6
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Diverjent_Detail_Fragment diverjent_Detail_Fragment = Diverjent_Detail_Fragment.this;
                    diverjent_Detail_Fragment.openFragment(Disharmony_Detail_Fragment.newInstance("دیس هارمونی/", diverjent_Detail_Fragment.dbHelper.searchIn_Disharmony_Pains(Diverjent_Detail_Fragment.this.nameFa).get(0).getId()));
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
        List<FocusPoint> list = this.list_data_focus;
        if (list != null && this.list_data_return != null && this.list_data_access != null && list != null && list.size() != 0 && !this.list_data_focus.get(0).getTitle().isEmpty()) {
            DiverJent_Detail_Focus_Adapter diverJent_Detail_Focus_Adapter = new DiverJent_Detail_Focus_Adapter(this.list_data_focus, getActivity(), this.mainViewModel.GetLanguage_Slcted());
            this.adapter_f = diverJent_Detail_Focus_Adapter;
            diverJent_Detail_Focus_Adapter.setMyOnClickListener(this);
            this.layoutManager = new LinearLayoutManager(getActivity());
            this.detail_recycler_f.setLayoutManager(new LinearLayoutManager(getActivity(), 1, false));
            this.detail_recycler_f.setAdapter(this.adapter_f);
            this.detail_recycler_f.setNestedScrollingEnabled(true);
        }
        List<ReturnPoint> list2 = this.list_data_return;
        if (list2 != null && list2.size() != 0 && !this.list_data_return.get(0).getTitle().isEmpty()) {
            DiverJent_Detail_Return_Adapter diverJent_Detail_Return_Adapter = new DiverJent_Detail_Return_Adapter(this.list_data_return, getActivity(), this.mainViewModel.GetLanguage_Slcted());
            this.adapter_r = diverJent_Detail_Return_Adapter;
            diverJent_Detail_Return_Adapter.setMyOnClickListener(this);
            this.layoutManager = new LinearLayoutManager(getActivity());
            this.detail_recycler_r.setLayoutManager(new LinearLayoutManager(getActivity(), 1, false));
            this.detail_recycler_r.setAdapter(this.adapter_r);
            this.detail_recycler_r.setNestedScrollingEnabled(true);
        }
        List<AccessPoint> list3 = this.list_data_access;
        if (list3 == null || list3.size() == 0 || this.list_data_access.get(0).getTitle().isEmpty()) {
            return;
        }
        DiverJent_Detail_Access_Adapter diverJent_Detail_Access_Adapter = new DiverJent_Detail_Access_Adapter(this.list_data_access, getActivity(), this.mainViewModel.GetLanguage_Slcted());
        this.adapter_a = diverJent_Detail_Access_Adapter;
        diverJent_Detail_Access_Adapter.setMyOnClickListener(this);
        this.layoutManager = new LinearLayoutManager(getActivity());
        this.detail_recycler_a.setLayoutManager(new LinearLayoutManager(getActivity(), 1, false));
        this.detail_recycler_a.setAdapter(this.adapter_a);
        this.detail_recycler_a.setNestedScrollingEnabled(true);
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
