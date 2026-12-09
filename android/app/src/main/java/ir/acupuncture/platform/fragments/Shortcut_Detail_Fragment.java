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
import android.util.Log;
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
import ir.acupuncture.platform.Adapter.Shortcut_Detail_Activing_Adapter;
import ir.acupuncture.platform.Adapter.Shortcut_Detail_Attachment_Adapter;
import ir.acupuncture.platform.Adapter.Shortcut_Detail_CoppolePoint_Adapter;
import ir.acupuncture.platform.Adapter.Shortcut_Detail_masterPoint_Adapter;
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
public class Shortcut_Detail_Fragment extends Fragment implements MyOnClickListener {
    private static final String ARG_PARAM1_id = "param1";
    private static final String ARG_PARAM1_title_fa = "param2";
    TextView Symptoms_discription_item;
    TextView Symptoms_title_item;
    private Shortcut_Detail_Activing_Adapter adapter_acctiving;
    private Shortcut_Detail_Attachment_Adapter adapter_attachment;
    private Shortcut_Detail_CoppolePoint_Adapter adapter_coppole;
    private Shortcut_Detail_masterPoint_Adapter adapter_master;
    private ImageView back_detail;
    private ImageView bkmark_img;
    DBHelper dbHelper;
    private RecyclerView detail_recycler_activing;
    private RecyclerView detail_recycler_attachmentPoint;
    private RecyclerView detail_recycler_copplePoint;
    private RecyclerView detail_recycler_masterPoint;
    private LinearLayoutManager layoutManager;
    LinearLayout lin_long;
    private String mParam1;
    private MainViewModel mainViewModel;
    RelativeLayout rel_short;
    ShortcutExtraPain shortcutDetails;
    private String title_fa;
    TextView txt_title_after;
    TextView txt_title_after2;
    TextView txt_title_before;
    TextView txt_title_before2;
    private List<Treatment> list_data_masterPoint = new ArrayList();
    private List<Treatment> list_data_copplePoint = new ArrayList();
    private List<Treatment> list_data_activing = new ArrayList();
    private List<Treatment> list_data_attachmentPoint = new ArrayList();
    private boolean state_checked_d = false;
    String TAG = getClass().getSimpleName();
    private BroadcastReceiver _onProfileUpdate = new BroadcastReceiver() { // from class: ir.acupuncture.platform.fragments.Shortcut_Detail_Fragment.3
        private ArrayList<String> urlsArrayList;

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            intent.getExtras().getBoolean("list");
            Bundle extras = intent.getExtras();
            if (extras != null) {
                this.urlsArrayList = new ArrayList<>();
                this.urlsArrayList = extras.getStringArrayList("list");
                Shortcut_Detail_Fragment.this.openFragment(pictureBrowserFragment.newInstance(this.urlsArrayList, context, Shortcut_Detail_Fragment.this.txt_title_before2.getText().toString() + " " + Shortcut_Detail_Fragment.this.txt_title_after2.getText().toString(), extras.getString("title")));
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

    public static Shortcut_Detail_Fragment newInstance(String str, String str2) {
        Shortcut_Detail_Fragment shortcut_Detail_Fragment = new Shortcut_Detail_Fragment();
        Bundle bundle = new Bundle();
        bundle.putString(ARG_PARAM1_id, str2);
        bundle.putString(ARG_PARAM1_title_fa, str);
        shortcut_Detail_Fragment.setArguments(bundle);
        return shortcut_Detail_Fragment;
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
        return layoutInflater.inflate(R.layout.fragment_detail_shortcut_detail, viewGroup, false);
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
        this.Symptoms_title_item = (TextView) view.findViewById(R.id.Symptoms_title_item);
        this.Symptoms_discription_item = (TextView) view.findViewById(R.id.Symptoms_discription_item);
        this.detail_recycler_masterPoint = (RecyclerView) view.findViewById(R.id.detail_recycler_masterPoint);
        this.detail_recycler_copplePoint = (RecyclerView) view.findViewById(R.id.detail_recycler_copplePoint);
        this.detail_recycler_activing = (RecyclerView) view.findViewById(R.id.detail_recycler_activing);
        this.detail_recycler_attachmentPoint = (RecyclerView) view.findViewById(R.id.detail_recycler_attachmentPoint);
        this.txt_title_before2 = (TextView) view.findViewById(R.id.txt_title_before2);
        this.txt_title_before = (TextView) view.findViewById(R.id.txt_title_before);
        this.txt_title_after2 = (TextView) view.findViewById(R.id.txt_title_after2);
        this.txt_title_after = (TextView) view.findViewById(R.id.txt_title_after);
        this.back_detail = (ImageView) view.findViewById(R.id.back_datalist);
        this.bkmark_img = (ImageView) view.findViewById(R.id.bkmark_img);
        this.shortcutDetails = this.dbHelper.getShortcutPain_Data(this.mParam1);
        Log.e(this.TAG, "onViewCreated: " + this.shortcutDetails.getNameEn() + "   " + this.shortcutDetails.getNameFa() + "   " + this.shortcutDetails.getShortcutDetails().getNameEn() + "   " + this.shortcutDetails.getShortcutDetails().getNameFa());
        if (this.dbHelper.searchIn_Pain(this.shortcutDetails.getNameFa()).size() != 0 || this.dbHelper.searchIn_Disharmony_Pains(this.shortcutDetails.getNameFa()).size() != 0 || this.dbHelper.searchIn_DiverjentPains(this.shortcutDetails.getNameFa()).size() != 0) {
            ShowDialog_Another_TreatmentMethod(getActivity());
        }
        this.list_data_masterPoint = new ArrayList();
        this.list_data_copplePoint = new ArrayList();
        this.list_data_activing = new ArrayList();
        this.list_data_attachmentPoint = new ArrayList();
        this.list_data_masterPoint.add(this.shortcutDetails.getShortcutDetails().getMasterPoint());
        this.list_data_copplePoint.add(this.shortcutDetails.getShortcutDetails().getCopplePoint());
        this.list_data_activing.add(this.shortcutDetails.getShortcutDetails().getActiving());
        this.list_data_attachmentPoint = this.shortcutDetails.getShortcutDetails().getAttachmentPoint();
        if (this.dbHelper.isBookmarked(this.mParam1, "Shortcut")) {
            this.bkmark_img.setImageDrawable(getResources().getDrawable(R.drawable.ic_bookmark_selected));
            this.state_checked_d = true;
        } else {
            this.bkmark_img.setImageDrawable(getResources().getDrawable(R.drawable.ic_bookmark));
            this.state_checked_d = false;
        }
        this.bkmark_img.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Shortcut_Detail_Fragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                Shortcut_Detail_Fragment.vibrate(Shortcut_Detail_Fragment.this.getActivity());
                if (Shortcut_Detail_Fragment.this.state_checked_d) {
                    Shortcut_Detail_Fragment.this.state_checked_d = false;
                    Shortcut_Detail_Fragment.this.bkmark_img.setImageDrawable(Shortcut_Detail_Fragment.this.getResources().getDrawable(R.drawable.ic_bookmark));
                    Shortcut_Detail_Fragment.this.dbHelper.setBkmark("0", Shortcut_Detail_Fragment.this.shortcutDetails.getNameFa(), Shortcut_Detail_Fragment.this.shortcutDetails.getNameEn(), Shortcut_Detail_Fragment.this.mParam1, "Shortcut");
                } else {
                    Shortcut_Detail_Fragment.this.state_checked_d = true;
                    Shortcut_Detail_Fragment.this.bkmark_img.setImageDrawable(Shortcut_Detail_Fragment.this.getResources().getDrawable(R.drawable.ic_bookmark_selected));
                    Shortcut_Detail_Fragment.this.dbHelper.setBkmark("1", Shortcut_Detail_Fragment.this.shortcutDetails.getNameFa(), Shortcut_Detail_Fragment.this.shortcutDetails.getNameEn(), Shortcut_Detail_Fragment.this.mParam1, "Shortcut");
                }
            }
        });
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            this.mainViewModel.Iransans_Bold(getActivity(), this.Symptoms_title_item);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title_after);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title_before);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title_after2);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title_before2);
            this.mainViewModel.Iransans_Regular(getActivity(), this.Symptoms_discription_item);
            if (Build.VERSION.SDK_INT >= 17) {
                this.Symptoms_title_item.setTextDirection(4);
                this.Symptoms_discription_item.setTextDirection(4);
            }
            RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.bkmark_img.getLayoutParams();
            layoutParams.addRule(9);
            this.bkmark_img.setLayoutParams(layoutParams);
            RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) this.back_detail.getLayoutParams();
            layoutParams2.addRule(11);
            this.back_detail.setLayoutParams(layoutParams2);
            this.back_detail.setImageResource(R.drawable.ic_back_right);
            this.Symptoms_discription_item.setGravity(GravityCompat.START);
            this.txt_title_before.setGravity(GravityCompat.START);
            this.Symptoms_title_item.setGravity(GravityCompat.START);
            this.Symptoms_discription_item.setText(this.shortcutDetails.getShortcutDetails().getNameFa());
            this.lin_long.setVisibility(0);
            this.rel_short.setVisibility(8);
            this.txt_title_after2.setText(this.shortcutDetails.getNameFa());
            this.txt_title_before2.setText("شورت کات اکسترا/");
        } else {
            RelativeLayout.LayoutParams layoutParams3 = (RelativeLayout.LayoutParams) this.bkmark_img.getLayoutParams();
            layoutParams3.addRule(11);
            this.bkmark_img.setLayoutParams(layoutParams3);
            this.back_detail.setImageResource(R.drawable.ic_back_left);
            this.mainViewModel.Product_Bold(getActivity(), this.Symptoms_title_item);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title_after);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title_before);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title_after2);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title_before2);
            this.mainViewModel.Product_Regular(getActivity(), this.Symptoms_discription_item);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title_before);
            this.back_detail.setImageResource(R.drawable.ic_back_left);
            RelativeLayout.LayoutParams layoutParams4 = (RelativeLayout.LayoutParams) this.back_detail.getLayoutParams();
            layoutParams4.addRule(9);
            this.back_detail.setLayoutParams(layoutParams4);
            this.Symptoms_discription_item.setText(this.shortcutDetails.getShortcutDetails().getNameEn());
            this.lin_long.setVisibility(0);
            this.rel_short.setVisibility(8);
            this.txt_title_after2.setText(this.shortcutDetails.getNameEn());
            this.txt_title_before2.setText("ShortcutExtra");
        }
        this.back_detail.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Shortcut_Detail_Fragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                Shortcut_Detail_Fragment.this.getActivity().getSupportFragmentManager().popBackStack();
            }
        });
        Load_Recycle();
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
        Typeface.createFromAsset(getActivity().getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(getActivity().getAssets(), "fonts/IRANSansMobile.ttf");
        Typeface.createFromAsset(getActivity().getAssets(), "fonts/ProductSansBold.ttf");
        Typeface.createFromAsset(getActivity().getAssets(), "fonts/IRANSans_Bold.ttf");
        button.setTypeface(typefaceCreateFromAsset);
        button2.setTypeface(typefaceCreateFromAsset);
        button3.setTypeface(typefaceCreateFromAsset);
        button4.setTypeface(typefaceCreateFromAsset);
        button5.setTypeface(typefaceCreateFromAsset);
        button2.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Shortcut_Detail_Fragment.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        if (this.dbHelper.searchIn_Pain(this.shortcutDetails.getNameFa()).size() != 0) {
            button.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Shortcut_Detail_Fragment.5
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Shortcut_Detail_Fragment shortcut_Detail_Fragment = Shortcut_Detail_Fragment.this;
                    shortcut_Detail_Fragment.openFragment(DetailFragment.newInstance(shortcut_Detail_Fragment.dbHelper.getPain_data_Without_Catid(Shortcut_Detail_Fragment.this.dbHelper.searchIn_Pain(Shortcut_Detail_Fragment.this.shortcutDetails.getNameFa()).get(0).getTitleFa(), Shortcut_Detail_Fragment.this.dbHelper.searchIn_Pain(Shortcut_Detail_Fragment.this.shortcutDetails.getNameFa()).get(0).getId()).getCatId(), Shortcut_Detail_Fragment.this.dbHelper.searchIn_Pain(Shortcut_Detail_Fragment.this.shortcutDetails.getNameFa()).get(0).getId(), Shortcut_Detail_Fragment.this.dbHelper.searchIn_Pain(Shortcut_Detail_Fragment.this.shortcutDetails.getNameFa()).get(0).getTitleFa(), Shortcut_Detail_Fragment.this.dbHelper.searchIn_Pain(Shortcut_Detail_Fragment.this.shortcutDetails.getNameFa()).get(0).getTitleFa()));
                    dialog.dismiss();
                }
            });
        } else {
            button.setVisibility(8);
        }
        if (this.dbHelper.searchIn_DiverjentPains(this.shortcutDetails.getNameFa()).size() != 0) {
            button3.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Shortcut_Detail_Fragment.6
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Shortcut_Detail_Fragment shortcut_Detail_Fragment = Shortcut_Detail_Fragment.this;
                    shortcut_Detail_Fragment.openFragment(Diverjent_Detail_Fragment.newInstance(shortcut_Detail_Fragment.dbHelper.searchIn_DiverjentPains(Shortcut_Detail_Fragment.this.shortcutDetails.getNameFa()).get(0).getNameFa(), Shortcut_Detail_Fragment.this.dbHelper.searchIn_DiverjentPains(Shortcut_Detail_Fragment.this.shortcutDetails.getNameFa()).get(0).getNameEn(), Shortcut_Detail_Fragment.this.dbHelper.searchIn_DiverjentPains(Shortcut_Detail_Fragment.this.shortcutDetails.getNameFa()).get(0).getId(), Shortcut_Detail_Fragment.this.dbHelper.getDiverjentOfPain_diverId(Shortcut_Detail_Fragment.this.dbHelper.searchIn_DiverjentPains(Shortcut_Detail_Fragment.this.shortcutDetails.getNameFa()).get(0).getId())));
                    dialog.dismiss();
                }
            });
        } else {
            button3.setVisibility(8);
        }
        button4.setVisibility(8);
        if (this.dbHelper.searchIn_Disharmony_Pains(this.shortcutDetails.getNameFa()).size() != 0) {
            button5.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.Shortcut_Detail_Fragment.7
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Shortcut_Detail_Fragment shortcut_Detail_Fragment = Shortcut_Detail_Fragment.this;
                    shortcut_Detail_Fragment.openFragment(Disharmony_Detail_Fragment.newInstance("دیس هارمونی/", shortcut_Detail_Fragment.dbHelper.searchIn_Disharmony_Pains(Shortcut_Detail_Fragment.this.shortcutDetails.getNameFa()).get(0).getId()));
                    dialog.dismiss();
                }
            });
        } else {
            button5.setVisibility(8);
        }
        dialog.show();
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
        List<Treatment> list = this.list_data_masterPoint;
        if (list != null && list.size() != 0 && !this.list_data_masterPoint.get(0).getTitle().isEmpty()) {
            Shortcut_Detail_masterPoint_Adapter shortcut_Detail_masterPoint_Adapter = new Shortcut_Detail_masterPoint_Adapter(this.list_data_masterPoint, getActivity(), this.mainViewModel.GetLanguage_Slcted());
            this.adapter_master = shortcut_Detail_masterPoint_Adapter;
            shortcut_Detail_masterPoint_Adapter.setMyOnClickListener(this);
            this.layoutManager = new LinearLayoutManager(getActivity());
            this.detail_recycler_masterPoint.setLayoutManager(new LinearLayoutManager(getActivity(), 1, false));
            this.detail_recycler_masterPoint.setAdapter(this.adapter_master);
            this.detail_recycler_masterPoint.setNestedScrollingEnabled(true);
        }
        List<Treatment> list2 = this.list_data_copplePoint;
        if (list2 != null && list2.size() != 0 && !this.list_data_copplePoint.get(0).getTitle().isEmpty()) {
            Shortcut_Detail_CoppolePoint_Adapter shortcut_Detail_CoppolePoint_Adapter = new Shortcut_Detail_CoppolePoint_Adapter(this.list_data_copplePoint, getActivity(), this.mainViewModel.GetLanguage_Slcted());
            this.adapter_coppole = shortcut_Detail_CoppolePoint_Adapter;
            shortcut_Detail_CoppolePoint_Adapter.setMyOnClickListener(this);
            this.layoutManager = new LinearLayoutManager(getActivity());
            this.detail_recycler_copplePoint.setLayoutManager(new LinearLayoutManager(getActivity(), 1, false));
            this.detail_recycler_copplePoint.setAdapter(this.adapter_coppole);
            this.detail_recycler_copplePoint.setNestedScrollingEnabled(true);
        }
        List<Treatment> list3 = this.list_data_activing;
        if (list3 != null && list3.size() != 0 && !this.list_data_activing.get(0).getTitle().isEmpty()) {
            Shortcut_Detail_Activing_Adapter shortcut_Detail_Activing_Adapter = new Shortcut_Detail_Activing_Adapter(this.list_data_activing, getActivity(), this.mainViewModel.GetLanguage_Slcted());
            this.adapter_acctiving = shortcut_Detail_Activing_Adapter;
            shortcut_Detail_Activing_Adapter.setMyOnClickListener(this);
            this.layoutManager = new LinearLayoutManager(getActivity());
            this.detail_recycler_activing.setLayoutManager(new LinearLayoutManager(getActivity(), 1, false));
            this.detail_recycler_activing.setAdapter(this.adapter_acctiving);
            this.detail_recycler_activing.setNestedScrollingEnabled(true);
        }
        List<Treatment> list4 = this.list_data_attachmentPoint;
        if (list4 == null || list4.size() == 0 || this.list_data_attachmentPoint.get(0).getTitle().isEmpty()) {
            return;
        }
        Shortcut_Detail_Attachment_Adapter shortcut_Detail_Attachment_Adapter = new Shortcut_Detail_Attachment_Adapter(this.list_data_attachmentPoint, getActivity(), this.mainViewModel.GetLanguage_Slcted());
        this.adapter_attachment = shortcut_Detail_Attachment_Adapter;
        shortcut_Detail_Attachment_Adapter.setMyOnClickListener(this);
        this.layoutManager = new LinearLayoutManager(getActivity());
        this.detail_recycler_attachmentPoint.setLayoutManager(new LinearLayoutManager(getActivity(), 1, false));
        this.detail_recycler_attachmentPoint.setAdapter(this.adapter_attachment);
        this.detail_recycler_attachmentPoint.setNestedScrollingEnabled(true);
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
