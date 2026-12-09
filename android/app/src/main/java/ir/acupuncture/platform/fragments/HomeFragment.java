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
import ir.acupuncture.platform.Adapter.HomeRecycler_Adapter;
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
public class HomeFragment extends Fragment implements MyOnClickListener {
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private HomeRecycler_Adapter adapter;
    private ImageView back_img;
    DBHelper dbHelper;
    private ImageView guide_tang;
    RecyclerView home_recycler;
    private ArrayList<Category> list_data = new ArrayList<>();
    private String mParam1;
    private String mParam2;
    private MainViewModel mainViewModel;
    ProgressBar progressBar_home;
    private TextView txt_appname;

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

    public static HomeFragment newInstance(String str, String str2) {
        HomeFragment homeFragment = new HomeFragment();
        Bundle bundle = new Bundle();
        bundle.putString(ARG_PARAM1, str);
        bundle.putString(ARG_PARAM2, str2);
        homeFragment.setArguments(bundle);
        return homeFragment;
    }

    public void ShowGuideDialog_guide_tang(Activity activity, String str) {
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
        Button button = (Button) dialog.findViewById(R.id.close_dialog_psycho);
        if (getContext().getSharedPreferences("prefs", 0).getString("lang", "en-US").equals("en-US")) {
            textView2.setText("Tung");
            textView.setText(methodInfo.getGuideEn());
        } else {
            textView2.setText("تانگ");
            textView.setText(methodInfo.getGuideFa());
        }
        Typeface.createFromAsset(getActivity().getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(getActivity().getAssets(), "fonts/IRANSansMobile.ttf");
        Typeface.createFromAsset(getActivity().getAssets(), "fonts/ProductSansBold.ttf");
        Typeface.createFromAsset(getActivity().getAssets(), "fonts/IRANSans_Bold.ttf");
        textView2.setTypeface(typefaceCreateFromAsset);
        textView.setTypeface(typefaceCreateFromAsset);
        button.setTypeface(typefaceCreateFromAsset);
        button.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.HomeFragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        dialog.show();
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
        button.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.HomeFragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        Load_Recycle();
    }

    @Override // androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle bundle) {
        super.onViewCreated(view, bundle);
        ((MainActivity) getActivity()).getNav().setVisibility(8);
        ((MainActivity) getActivity()).get_Fram().setVisibility(8);
        this.mainViewModel = (MainViewModel) ViewModelProviders.of(this).get(MainViewModel.class);
        DBHelper dBHelper = new DBHelper(getActivity());
        this.dbHelper = dBHelper;
        this.list_data = dBHelper.getAllCategory();
        App.getInstance().logEvent("homefragment onViewCreated", new String[0]);
        this.txt_appname = (TextView) view.findViewById(R.id.txt_appname);
        this.progressBar_home = (ProgressBar) view.findViewById(R.id.progressBar_home);
        ImageView imageView = (ImageView) view.findViewById(R.id.guide_tang);
        this.guide_tang = imageView;
        imageView.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.HomeFragment.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                HomeFragment homeFragment = HomeFragment.this;
                homeFragment.ShowGuideDialog_guide_tang(homeFragment.getActivity(), "تانگ");
            }
        });
        DBHelper dBHelper2 = new DBHelper(getActivity());
        this.dbHelper = dBHelper2;
        final Method methodInfo = dBHelper2.getMethodInfo("تانگ");
        AppCompatButton appCompatButton = (AppCompatButton) view.findViewById(R.id.btnMoreDetails);
        this.mainViewModel.Iransans_Regular(getActivity(), appCompatButton);
        if (!methodInfo.getMoreDetailsFa().equalsIgnoreCase("")) {
            appCompatButton.setVisibility(0);
        }
        appCompatButton.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.HomeFragment.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                HomeFragment.this.showMoreDetailsDialog(methodInfo);
            }
        });
        this.home_recycler = (RecyclerView) view.findViewById(R.id.home_recycler);
        this.back_img = (ImageView) view.findViewById(R.id.back_img);
        this.progressBar_home.setVisibility(0);
        Load_Recycle();
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_appname);
            this.txt_appname.setGravity(GravityCompat.START);
            RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.back_img.getLayoutParams();
            layoutParams.addRule(11);
            this.back_img.setLayoutParams(layoutParams);
            RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) this.guide_tang.getLayoutParams();
            layoutParams2.addRule(9);
            this.guide_tang.setLayoutParams(layoutParams2);
            this.back_img.setImageResource(R.drawable.ic_back_right);
        } else {
            RelativeLayout.LayoutParams layoutParams3 = (RelativeLayout.LayoutParams) this.back_img.getLayoutParams();
            layoutParams3.addRule(9);
            this.back_img.setLayoutParams(layoutParams3);
            this.txt_appname.setGravity(GravityCompat.START);
            this.txt_appname.setText("  Tung");
            this.back_img.setImageResource(R.drawable.ic_back_left);
            RelativeLayout.LayoutParams layoutParams4 = (RelativeLayout.LayoutParams) this.guide_tang.getLayoutParams();
            layoutParams4.addRule(11);
            this.guide_tang.setLayoutParams(layoutParams4);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_appname);
        }
        this.back_img.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.HomeFragment.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                App.getInstance().logEvent("HomeFragment back_img", new String[0]);
                HomeFragment.this.getActivity().getSupportFragmentManager().popBackStack();
            }
        });
    }

    private void Load_Recycle() {
        new ArrayList();
        for (int i = 0; i < this.list_data.size(); i++) {
            if (this.list_data.get(i).getIsPremium().equals("1")) {
                if (this.mainViewModel.Get_Buyed_item_Sku(this.list_data.get(i).getId()).equals("1")) {
                    this.dbHelper.setTungCatfree(this.list_data.get(i).getId(), "0");
                } else {
                    this.dbHelper.setTungCatfree(this.list_data.get(i).getId(), "1");
                }
            }
        }
        HomeRecycler_Adapter homeRecycler_Adapter = new HomeRecycler_Adapter(getActivity(), this.dbHelper.getAllCategory(), this.mainViewModel.GetLanguage_Slcted());
        this.adapter = homeRecycler_Adapter;
        homeRecycler_Adapter.setMyOnClickListener(this);
        this.home_recycler.setLayoutManager(new GridLayoutManager(getActivity(), 3));
        this.home_recycler.setAdapter(this.adapter);
        this.home_recycler.setNestedScrollingEnabled(true);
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
        return layoutInflater.inflate(R.layout.fragment_home, viewGroup, false);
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
    public void Category_Normal(Activity activity, int i, Category category) {
        openFragment(DataListFragment.newInstance(category.getId()));
    }
}
