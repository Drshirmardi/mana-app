package ir.acupuncture.platform.fragments;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.view.GravityCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProviders;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import ir.acupuncture.platform.Adapter.Diverjent_Pain_Recycler_Adapter;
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
public class DiverjentPains_Fragment extends Fragment implements MyOnClickListener {
    private static final String ARG_PARAM1 = "param1";
    private Diverjent_Pain_Recycler_Adapter adapter;
    private ImageView back_datalist;
    private RecyclerView datalist_recycler;
    DBHelper dbHelper;
    private ImageView guide_diver;
    private LinearLayoutManager layoutManager;
    private ArrayList<DiverjentPain> list_data = new ArrayList<>();
    private String mParam1;
    private MainViewModel mainViewModel;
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

    public static DiverjentPains_Fragment newInstance(String str) {
        DiverjentPains_Fragment diverjentPains_Fragment = new DiverjentPains_Fragment();
        Bundle bundle = new Bundle();
        bundle.putString(ARG_PARAM1, str);
        diverjentPains_Fragment.setArguments(bundle);
        return diverjentPains_Fragment;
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
        return layoutInflater.inflate(R.layout.fragment_diver_pains, viewGroup, false);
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
        ((MainActivity) getActivity()).getNav().setVisibility(8);
        ((MainActivity) getActivity()).get_Fram().setVisibility(8);
        this.mainViewModel = (MainViewModel) ViewModelProviders.of(this).get(MainViewModel.class);
        this.dbHelper = new DBHelper(getActivity());
        App.getInstance().logEvent("DataListFragment onViewCreated", new String[0]);
        this.back_datalist = (ImageView) view.findViewById(R.id.back_datalist);
        this.list_data = new ArrayList<>();
        this.list_data = this.dbHelper.getAll_DiverjentPains();
        this.datalist_recycler = (RecyclerView) view.findViewById(R.id.datalist_recycler);
        this.txt_title = (TextView) view.findViewById(R.id.txt_title_before);
        ImageView imageView = (ImageView) view.findViewById(R.id.guide_diver);
        this.guide_diver = imageView;
        imageView.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.DiverjentPains_Fragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                DiverjentPains_Fragment diverjentPains_Fragment = DiverjentPains_Fragment.this;
                diverjentPains_Fragment.ShowGuideDialog_Psycho(diverjentPains_Fragment.getActivity(), "دایورجنت");
            }
        });
        DBHelper dBHelper = new DBHelper(getActivity());
        this.dbHelper = dBHelper;
        final Method methodInfo = dBHelper.getMethodInfo("دایورجنت");
        AppCompatButton appCompatButton = (AppCompatButton) view.findViewById(R.id.btnMoreDetails);
        this.mainViewModel.Iransans_Regular(getActivity(), appCompatButton);
        if (!methodInfo.getMoreDetailsFa().equalsIgnoreCase("")) {
            appCompatButton.setVisibility(0);
        }
        appCompatButton.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.DiverjentPains_Fragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                DiverjentPains_Fragment.this.showMoreDetailsDialog(methodInfo);
            }
        });
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.back_datalist.getLayoutParams();
            layoutParams.addRule(11);
            this.back_datalist.setLayoutParams(layoutParams);
            RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) this.guide_diver.getLayoutParams();
            layoutParams2.addRule(9);
            this.guide_diver.setLayoutParams(layoutParams2);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title);
            this.back_datalist.setImageResource(R.drawable.ic_back_right);
            this.txt_title.setGravity(GravityCompat.START);
            this.txt_title.setText("دایورجنت");
        } else {
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title);
            RelativeLayout.LayoutParams layoutParams3 = (RelativeLayout.LayoutParams) this.back_datalist.getLayoutParams();
            layoutParams3.addRule(9);
            this.back_datalist.setLayoutParams(layoutParams3);
            RelativeLayout.LayoutParams layoutParams4 = (RelativeLayout.LayoutParams) this.guide_diver.getLayoutParams();
            layoutParams4.addRule(11);
            this.guide_diver.setLayoutParams(layoutParams4);
            this.txt_title.setText("Diverjent");
            this.back_datalist.setImageResource(R.drawable.ic_back_left);
        }
        this.back_datalist.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.DiverjentPains_Fragment.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                App.getInstance().logEvent("DataListFragment back_datalist", new String[0]);
                DiverjentPains_Fragment.this.getActivity().getSupportFragmentManager().popBackStack();
            }
        });
        Load_Recycle();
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
        button.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.DiverjentPains_Fragment.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        dialog.show();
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
        textView2.setText(R.string.divergent);
        Button button = (Button) dialog.findViewById(R.id.close_dialog_psycho);
        String string = getContext().getSharedPreferences("prefs", 0).getString("lang", "en-US");
        Log.e("TAG", "ShowGuideDialog_Psycho: " + string);
        if (string.equals("en-US")) {
            textView.setText(methodInfo.getGuideEn());
        } else {
            textView.setText(methodInfo.getGuideFa());
        }
        Typeface.createFromAsset(getActivity().getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(getActivity().getAssets(), "fonts/IRANSansMobile.ttf");
        Typeface.createFromAsset(getActivity().getAssets(), "fonts/ProductSansBold.ttf");
        Typeface.createFromAsset(getActivity().getAssets(), "fonts/IRANSans_Bold.ttf");
        textView2.setTypeface(typefaceCreateFromAsset);
        textView.setTypeface(typefaceCreateFromAsset);
        button.setTypeface(typefaceCreateFromAsset);
        button.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.DiverjentPains_Fragment.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    private void Load_Recycle() {
        Diverjent_Pain_Recycler_Adapter diverjent_Pain_Recycler_Adapter = new Diverjent_Pain_Recycler_Adapter(this.list_data, getActivity(), this.mainViewModel.GetLanguage_Slcted());
        this.adapter = diverjent_Pain_Recycler_Adapter;
        diverjent_Pain_Recycler_Adapter.setMyOnClickListener(this);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getActivity());
        this.layoutManager = linearLayoutManager;
        this.datalist_recycler.setLayoutManager(linearLayoutManager);
        this.datalist_recycler.setAdapter(this.adapter);
        this.datalist_recycler.setNestedScrollingEnabled(true);
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void Pain_Normal(Activity activity, int i, TangPain tangPain) {
        openFragment(DetailFragment.newInstance(this.mParam1, tangPain.getId(), tangPain.getTitleEn(), tangPain.getTitleFa()));
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void DiverlentPains_Normal(Activity activity, int i, DiverjentPain diverjentPain) {
        openFragment(Diverjent_Detail_Fragment.newInstance(diverjentPain.getNameFa(), diverjentPain.getNameEn(), diverjentPain.getId(), diverjentPain.getDiverjentId()));
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void DiverlentPains_Premium(Activity activity, int i, DiverjentPain diverjentPain) {
        openFragment(ZPurchaseDiverPainFragment.newInstance(diverjentPain.getId(), null, null));
    }
}
