package ir.acupuncture.platform.fragments;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProviders;
import ir.acupuncture.platform.App;
import ir.acupuncture.platform.ViewModel.MainViewModel;
import ir.persiscode.subscribebazaar.R;

/* JADX INFO: loaded from: classes2.dex */
public class AboutFragment extends Fragment {
    ImageView back_about;
    CardView card_item1;
    CardView card_item10;
    CardView card_item2;
    CardView card_item3;
    CardView card_item4;
    CardView card_item5;
    CardView card_item6;
    CardView card_item7;
    CardView card_item8;
    CardView card_item9;
    private MainViewModel mainViewModel;
    TextView txtPhone_1_shirmardi;
    TextView txtPhone_2_shirmardi;
    TextView txtPhone_3_shirmardi;
    TextView txtPhone_4_shirmardi;
    TextView txt_dr_azizpour;
    TextView txt_dr_shirmardi;
    TextView txt_gmail_aziz;
    TextView txt_gmail_shirmardi;
    TextView txt_insta_aziz;
    TextView txt_insta_shirmardi;
    TextView txt_manufacturers;
    TextView txt_persis;
    TextView txt_phone_aziz;
    TextView txt_purchase_tlbar;
    TextView txt_tlg_shirmardi;

    public static AboutFragment newInstance(String str, String str2) {
        return new AboutFragment();
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        return layoutInflater.inflate(R.layout.about_fragment, viewGroup, false);
    }

    @Override // androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle bundle) {
        super.onViewCreated(view, bundle);
        this.mainViewModel = (MainViewModel) ViewModelProviders.of(this).get(MainViewModel.class);
        this.txt_dr_shirmardi = (TextView) view.findViewById(R.id.txt_dr_shirmardi);
        this.txt_manufacturers = (TextView) view.findViewById(R.id.txt_manufacturers);
        this.txt_persis = (TextView) view.findViewById(R.id.txt_persis);
        this.txt_phone_aziz = (TextView) view.findViewById(R.id.txt_phone_aziz);
        this.txt_insta_aziz = (TextView) view.findViewById(R.id.txt_insta_aziz);
        this.txt_purchase_tlbar = (TextView) view.findViewById(R.id.txt_purchase_tlbar);
        this.txt_gmail_aziz = (TextView) view.findViewById(R.id.txt_gmail_aziz);
        this.txt_dr_azizpour = (TextView) view.findViewById(R.id.txt_dr_azizpour);
        this.txt_insta_shirmardi = (TextView) view.findViewById(R.id.txt_insta_shirmardi);
        this.txt_tlg_shirmardi = (TextView) view.findViewById(R.id.txt_tlg_shirmardi);
        this.txt_gmail_shirmardi = (TextView) view.findViewById(R.id.txt_gmail_shirmardi);
        this.txtPhone_1_shirmardi = (TextView) view.findViewById(R.id.txtPhone_1_shirmardi);
        this.txtPhone_2_shirmardi = (TextView) view.findViewById(R.id.txtPhone_2_shirmardi);
        this.txtPhone_3_shirmardi = (TextView) view.findViewById(R.id.txtPhone_3_shirmardi);
        this.txtPhone_4_shirmardi = (TextView) view.findViewById(R.id.txtPhone_4_shirmardi);
        this.back_about = (ImageView) view.findViewById(R.id.back_about);
        this.card_item1 = (CardView) view.findViewById(R.id.card_item1);
        this.card_item2 = (CardView) view.findViewById(R.id.card_item2);
        this.card_item3 = (CardView) view.findViewById(R.id.card_item3);
        this.card_item4 = (CardView) view.findViewById(R.id.card_item4);
        this.card_item5 = (CardView) view.findViewById(R.id.card_item5);
        this.card_item6 = (CardView) view.findViewById(R.id.card_item6);
        this.card_item7 = (CardView) view.findViewById(R.id.card_item7);
        this.card_item8 = (CardView) view.findViewById(R.id.card_item8);
        this.card_item9 = (CardView) view.findViewById(R.id.card_item9);
        this.card_item10 = (CardView) view.findViewById(R.id.card_item10);
        this.card_item4.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.AboutFragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                Intent intent = new Intent("android.intent.action.VIEW", Uri.parse("http://instagram.com/_u/" + AboutFragment.this.txt_insta_shirmardi.getText().toString().split("@")[1]));
                intent.setPackage("com.instagram.android");
                try {
                    AboutFragment.this.startActivity(intent);
                } catch (ActivityNotFoundException unused) {
                    AboutFragment.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse("http://instagram.com/" + AboutFragment.this.txt_insta_shirmardi.getText().toString().split("@")[1])));
                }
            }
        });
        this.card_item9.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.AboutFragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                Intent intent = new Intent("android.intent.action.VIEW", Uri.parse("http://instagram.com/_u/" + AboutFragment.this.txt_insta_aziz.getText().toString().split("@")[1]));
                intent.setPackage("com.instagram.android");
                try {
                    AboutFragment.this.startActivity(intent);
                } catch (ActivityNotFoundException unused) {
                    AboutFragment.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse("http://instagram.com/" + AboutFragment.this.txt_insta_aziz.getText().toString().split("@")[1])));
                }
            }
        });
        this.card_item1.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.AboutFragment.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                AboutFragment.this.mainViewModel.PhoneCall(AboutFragment.this.getActivity(), AboutFragment.this.txtPhone_1_shirmardi.getText().toString().trim());
            }
        });
        this.card_item3.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.AboutFragment.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                AboutFragment.this.mainViewModel.PhoneCall(AboutFragment.this.getActivity(), AboutFragment.this.txtPhone_2_shirmardi.getText().toString().trim());
            }
        });
        this.card_item5.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.AboutFragment.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                AboutFragment.this.mainViewModel.PhoneCall(AboutFragment.this.getActivity(), AboutFragment.this.txtPhone_3_shirmardi.getText().toString().trim());
            }
        });
        this.card_item7.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.AboutFragment.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                AboutFragment.this.mainViewModel.PhoneCall(AboutFragment.this.getActivity(), AboutFragment.this.txtPhone_4_shirmardi.getText().toString().trim());
            }
        });
        this.card_item8.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.AboutFragment.7
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                AboutFragment.this.mainViewModel.PhoneCall(AboutFragment.this.getActivity(), AboutFragment.this.txt_phone_aziz.getText().toString().trim());
            }
        });
        this.card_item6.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.AboutFragment.8
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                App.getInstance().logEvent("SettingFragment lin_gmail", new String[0]);
                AboutFragment.this.mainViewModel.SendEmail(AboutFragment.this.getActivity(), AboutFragment.this.txt_gmail_shirmardi.getText().toString());
            }
        });
        this.card_item10.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.AboutFragment.9
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                App.getInstance().logEvent("SettingFragment lin_gmail", new String[0]);
                AboutFragment.this.mainViewModel.SendEmail(AboutFragment.this.getActivity(), AboutFragment.this.txt_gmail_aziz.getText().toString());
            }
        });
        this.card_item2.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.AboutFragment.10
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                App.getInstance().logEvent("SettingFragment lin_tlg", new String[0]);
                Intent intent = new Intent("android.intent.action.VIEW");
                intent.setData(Uri.parse("https://t.me/" + AboutFragment.this.txt_tlg_shirmardi.getText().toString().split("@")[1]));
                MainViewModel unused = AboutFragment.this.mainViewModel;
                if (MainViewModel.isAppAvailable(AboutFragment.this.getActivity().getApplicationContext(), "org.telegram.messenger")) {
                    intent.setPackage("org.telegram.messenger");
                }
                AboutFragment.this.getActivity().startActivity(intent);
            }
        });
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.back_about.getLayoutParams();
            layoutParams.addRule(11);
            this.back_about.setLayoutParams(layoutParams);
            this.back_about.setImageResource(R.drawable.ic_back_right);
            this.mainViewModel.Iransans_Medium(getActivity(), this.txt_manufacturers);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_persis);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_dr_shirmardi);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_gmail_aziz);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_purchase_tlbar);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_insta_aziz);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_phone_aziz);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_dr_azizpour);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txtPhone_1_shirmardi);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txtPhone_2_shirmardi);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txtPhone_3_shirmardi);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txtPhone_4_shirmardi);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_gmail_shirmardi);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_insta_shirmardi);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_tlg_shirmardi);
        } else {
            RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) this.back_about.getLayoutParams();
            layoutParams2.addRule(9);
            this.back_about.setLayoutParams(layoutParams2);
            this.back_about.setImageResource(R.drawable.ic_back_left);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_gmail_shirmardi);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_insta_shirmardi);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_purchase_tlbar);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_tlg_shirmardi);
            this.mainViewModel.Product_Regular(getActivity(), this.txtPhone_1_shirmardi);
            this.mainViewModel.Product_Regular(getActivity(), this.txtPhone_2_shirmardi);
            this.mainViewModel.Product_Regular(getActivity(), this.txtPhone_3_shirmardi);
            this.mainViewModel.Product_Regular(getActivity(), this.txtPhone_4_shirmardi);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_persis);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_dr_azizpour);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_dr_shirmardi);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_gmail_aziz);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_phone_aziz);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_insta_aziz);
            this.mainViewModel.Product_Medium(getActivity(), this.txt_manufacturers);
        }
        this.back_about.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.AboutFragment.11
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                AboutFragment.this.getActivity().getSupportFragmentManager().popBackStack();
            }
        });
        TextView textView = this.txt_persis;
        textView.setPaintFlags(textView.getPaintFlags() | 8);
        this.txt_persis.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.AboutFragment.12
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                AboutFragment.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse("https://persisteam.ir/")));
            }
        });
    }
}
