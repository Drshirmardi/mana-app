package ir.acupuncture.platform.fragments;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.view.GravityCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProviders;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import ir.acupuncture.platform.Adapter.Psycho_Pain_Recycler_Adapter;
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
public class PsychoType_Fragment extends Fragment implements MyOnClickListener {
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private Psycho_Pain_Recycler_Adapter adapter;
    ImageView back_psychotype;
    DBHelper dbHelper;
    ImageView guide_psychotype;
    private ArrayList<PsychotypeCat> list_data = new ArrayList<>();
    private String mParam1;
    private String mParam2;
    private MainViewModel mainViewModel;
    ProgressBar progressBar_home;
    RecyclerView psycho_recycler;
    TextView txt_title;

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
    public void ShortcutPain_Normal(Activity activity, int i, ShortcutExtraPain shortcutExtraPain) {
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void ShortcutPain_Premium(Activity activity, int i, ShortcutExtraPain shortcutExtraPain) {
    }

    public static PsychoType_Fragment newInstance(String str, String str2) {
        PsychoType_Fragment psychoType_Fragment = new PsychoType_Fragment();
        Bundle bundle = new Bundle();
        bundle.putString(ARG_PARAM1, str);
        bundle.putString(ARG_PARAM2, str2);
        psychoType_Fragment.setArguments(bundle);
        return psychoType_Fragment;
    }

    @Override // androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle bundle) {
        super.onViewCreated(view, bundle);
        ((MainActivity) getActivity()).getNav().setVisibility(8);
        ((MainActivity) getActivity()).get_Fram().setVisibility(8);
        this.mainViewModel = (MainViewModel) ViewModelProviders.of(this).get(MainViewModel.class);
        DBHelper dBHelper = new DBHelper(getActivity());
        this.dbHelper = dBHelper;
        this.list_data = dBHelper.getAllPsychoType();
        App.getInstance().logEvent("homefragment onViewCreated", new String[0]);
        this.guide_psychotype = (ImageView) view.findViewById(R.id.guide_psychotype);
        ImageView imageView = (ImageView) view.findViewById(R.id.back_psychotype);
        this.back_psychotype = imageView;
        imageView.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.PsychoType_Fragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                PsychoType_Fragment.this.getActivity().getSupportFragmentManager().popBackStack();
            }
        });
        ImageView imageView2 = (ImageView) view.findViewById(R.id.guide_psychotype);
        this.guide_psychotype = imageView2;
        imageView2.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.PsychoType_Fragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                PsychoType_Fragment psychoType_Fragment = PsychoType_Fragment.this;
                psychoType_Fragment.ShowGuideDialog_Psycho(psychoType_Fragment.getActivity(), "سایکوتایپ");
            }
        });
        this.txt_title = (TextView) view.findViewById(R.id.txt_title);
        DBHelper dBHelper2 = new DBHelper(getActivity());
        this.dbHelper = dBHelper2;
        final Method methodInfo = dBHelper2.getMethodInfo("سایکوتایپ");
        AppCompatButton appCompatButton = (AppCompatButton) view.findViewById(R.id.btnMoreDetails);
        this.mainViewModel.Iransans_Regular(getActivity(), appCompatButton);
        if (!methodInfo.getMoreDetailsFa().equalsIgnoreCase("")) {
            appCompatButton.setVisibility(0);
        }
        appCompatButton.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.PsychoType_Fragment.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                PsychoType_Fragment.this.showMoreDetailsDialog(methodInfo);
            }
        });
        this.progressBar_home = (ProgressBar) view.findViewById(R.id.progressBar_home);
        this.psycho_recycler = (RecyclerView) view.findViewById(R.id.psycho_recycler);
        this.progressBar_home.setVisibility(0);
        Load_Recycle();
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            this.back_psychotype.setImageResource(R.drawable.ic_back_right);
            this.txt_title.setText("سایکوتایپ");
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title);
            this.txt_title.setGravity(GravityCompat.START);
            RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.back_psychotype.getLayoutParams();
            layoutParams.addRule(11);
            this.back_psychotype.setLayoutParams(layoutParams);
            RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) this.guide_psychotype.getLayoutParams();
            layoutParams2.addRule(9);
            this.guide_psychotype.setLayoutParams(layoutParams2);
            return;
        }
        RelativeLayout.LayoutParams layoutParams3 = (RelativeLayout.LayoutParams) this.back_psychotype.getLayoutParams();
        layoutParams3.addRule(9);
        this.back_psychotype.setLayoutParams(layoutParams3);
        this.back_psychotype.setImageResource(R.drawable.ic_back_left);
        this.txt_title.setText("PsychoType");
        RelativeLayout.LayoutParams layoutParams4 = (RelativeLayout.LayoutParams) this.guide_psychotype.getLayoutParams();
        layoutParams4.addRule(11);
        this.guide_psychotype.setLayoutParams(layoutParams4);
        this.mainViewModel.Product_Regular(getActivity(), this.txt_title);
    }

    public void showMoreDetailsDialog(Method method) {
        final Dialog dialog = new Dialog(getActivity());
        dialog.requestWindowFeature(1);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_guide);
        TextView textView = (TextView) dialog.findViewById(R.id.txt_guide);
        TextView textView2 = (TextView) dialog.findViewById(R.id.txt_detail_item);
        textView2.setText(getResources().getString(R.string.moreDetails));
        Button button = (Button) dialog.findViewById(R.id.close_dialog_psycho);
        if (getContext().getSharedPreferences("prefs", 0).getString("lang", "en-US").equalsIgnoreCase("fa")) {
            textView.setText(method.getMoreDetailsFa());
        } else {
            textView.setText(method.getMoreDetailsEn());
        }
        Typeface.createFromAsset(getActivity().getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(getActivity().getAssets(), "fonts/IRANSansMobile.ttf");
        Typeface.createFromAsset(getActivity().getAssets(), "fonts/ProductSansBold.ttf");
        Typeface.createFromAsset(getActivity().getAssets(), "fonts/IRANSans_Bold.ttf");
        textView2.setTypeface(typefaceCreateFromAsset);
        textView.setTypeface(typefaceCreateFromAsset);
        button.setTypeface(typefaceCreateFromAsset);
        button.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.PsychoType_Fragment.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    private void Load_Recycle() {
        Psycho_Pain_Recycler_Adapter psycho_Pain_Recycler_Adapter = new Psycho_Pain_Recycler_Adapter(this.list_data, getActivity(), this.mainViewModel.GetLanguage_Slcted());
        this.adapter = psycho_Pain_Recycler_Adapter;
        psycho_Pain_Recycler_Adapter.setMyOnClickListener(this);
        this.psycho_recycler.setLayoutManager(new GridLayoutManager(getActivity(), 1));
        this.psycho_recycler.setAdapter(this.adapter);
        this.psycho_recycler.setNestedScrollingEnabled(true);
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
        return layoutInflater.inflate(R.layout.fragment_psycho_type, viewGroup, false);
    }

    public void ShowGuideDialog_Psycho(Activity activity, String str) {
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(1);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_guide);
        new Method();
        DBHelper dBHelper = new DBHelper(activity);
        this.dbHelper = dBHelper;
        Method methodInfo = dBHelper.getMethodInfo(str);
        TextView textView = (TextView) dialog.findViewById(R.id.txt_guide);
        TextView textView2 = (TextView) dialog.findViewById(R.id.txt_detail_item);
        textView2.setText("سایکوتایپ");
        Button button = (Button) dialog.findViewById(R.id.close_dialog_psycho);
        textView.setText(methodInfo.getGuideFa());
        Typeface.createFromAsset(getActivity().getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(getActivity().getAssets(), "fonts/IRANSansMobile.ttf");
        Typeface.createFromAsset(getActivity().getAssets(), "fonts/ProductSansBold.ttf");
        Typeface.createFromAsset(getActivity().getAssets(), "fonts/IRANSans_Bold.ttf");
        textView2.setTypeface(typefaceCreateFromAsset);
        textView.setTypeface(typefaceCreateFromAsset);
        button.setTypeface(typefaceCreateFromAsset);
        button.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.PsychoType_Fragment.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    public void ShowGuideDialog_Detail(Activity activity, String str) {
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(1);
        int i = 0;
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_detail);
        new PsychotypeCat();
        DBHelper dBHelper = new DBHelper(activity);
        this.dbHelper = dBHelper;
        PsychotypeCat psyChoType = dBHelper.getPsyChoType(str);
        TextView textView = (TextView) dialog.findViewById(R.id.txt_detail_item);
        TextView textView2 = (TextView) dialog.findViewById(R.id.txt_subjective);
        TextView textView3 = (TextView) dialog.findViewById(R.id.txt_objective);
        Button button = (Button) dialog.findViewById(R.id.close_dialog_psycho);
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            textView.setText(psyChoType.getNameFa());
        } else {
            textView.setText(psyChoType.getNameEn());
        }
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            StringBuilder sb = new StringBuilder();
            int i2 = 0;
            while (i2 < psyChoType.getObjectiveFa().size()) {
                int i3 = i2 + 1;
                if (i3 != psyChoType.getObjectiveFa().size()) {
                    sb.append(psyChoType.getObjectiveFa().get(i2));
                    sb.append("\n");
                } else {
                    sb.append(psyChoType.getObjectiveFa().get(i2));
                }
                i2 = i3;
            }
            textView3.setText(sb.toString());
        } else {
            StringBuilder sb2 = new StringBuilder();
            int i4 = 0;
            while (i4 < psyChoType.getObjectiveEn().size()) {
                int i5 = i4 + 1;
                if (i5 != psyChoType.getObjectiveEn().size()) {
                    sb2.append(psyChoType.getObjectiveEn().get(i4));
                    sb2.append("\n");
                } else {
                    sb2.append(psyChoType.getObjectiveEn().get(i4));
                }
                i4 = i5;
            }
            textView3.setText(sb2.toString());
        }
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            StringBuilder sb3 = new StringBuilder();
            while (i < psyChoType.getSubjectiveFa().size()) {
                int i6 = i + 1;
                if (i6 != psyChoType.getSubjectiveFa().size()) {
                    sb3.append(psyChoType.getSubjectiveFa().get(i));
                    sb3.append("\n");
                } else {
                    sb3.append(psyChoType.getSubjectiveFa().get(i));
                }
                i = i6;
            }
            textView2.setText(sb3.toString());
        } else {
            StringBuilder sb4 = new StringBuilder();
            while (i < psyChoType.getSubjectiveEn().size()) {
                int i7 = i + 1;
                if (i7 != psyChoType.getSubjectiveEn().size()) {
                    sb4.append(psyChoType.getSubjectiveEn().get(i));
                    sb4.append("\n");
                } else {
                    sb4.append(psyChoType.getSubjectiveEn().get(i));
                }
                i = i7;
            }
            textView2.setText(sb4.toString());
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.PsychoType_Fragment.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        Typeface.createFromAsset(activity.getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(activity.getAssets(), "fonts/IRANSansMobile.ttf");
        Typeface.createFromAsset(activity.getAssets(), "fonts/ProductSansBold.ttf");
        Typeface.createFromAsset(activity.getAssets(), "fonts/IRANSans_Bold.ttf");
        textView.setTypeface(typefaceCreateFromAsset);
        textView2.setTypeface(typefaceCreateFromAsset);
        textView3.setTypeface(typefaceCreateFromAsset);
        button.setTypeface(typefaceCreateFromAsset);
        dialog.show();
    }

    public void ShowGuideDialog_Descrip(Activity activity, String str) {
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(1);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_descrip);
        new PsychotypeCat();
        DBHelper dBHelper = new DBHelper(activity);
        this.dbHelper = dBHelper;
        PsychotypeCat psyChoType = dBHelper.getPsyChoType(str);
        TextView textView = (TextView) dialog.findViewById(R.id.txt_detail_item);
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            textView.setText(psyChoType.getNameFa());
        } else {
            textView.setText(psyChoType.getNameEn());
        }
        dialog.show();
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
    public void PsyChoType_Normal(Activity activity, int i, PsychotypeCat psychotypeCat, String str) {
        if (str.equals("")) {
            openFragment(Psycho_Pain_Fragment.newInstance(psychotypeCat.getId()));
        } else if (str.equals("descrip")) {
            ShowGuideDialog_Descrip(activity, psychotypeCat.getId());
        } else {
            ShowGuideDialog_Detail(activity, psychotypeCat.getId());
        }
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void PsyChoType_Premium(Activity activity, int i, PsychotypeCat psychotypeCat, String str) {
        openFragment(Purchase_PsychoPain_Fragment.newInstance("", psychotypeCat.getId()));
    }
}
