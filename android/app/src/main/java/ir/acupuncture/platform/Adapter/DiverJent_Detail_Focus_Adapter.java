package ir.acupuncture.platform.Adapter;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import ir.acupuncture.platform.Listener.MyOnClickListener;
import ir.acupuncture.platform.Model.Category;
import ir.acupuncture.platform.Model.DataModel.Diverjent.DiverjentPain;
import ir.acupuncture.platform.Model.DataModel.Diverjent.FocusPoint;
import ir.acupuncture.platform.Model.DataModel.Method;
import ir.acupuncture.platform.Model.DataModel.PsychoPain;
import ir.acupuncture.platform.Model.DataModel.PsychotypeCat;
import ir.acupuncture.platform.Model.DataModel.Shoutcut_Disharmoni.DisharmonyPain;
import ir.acupuncture.platform.Model.DataModel.Shoutcut_Disharmoni.ShortcutExtraPain;
import ir.acupuncture.platform.Model.DataModel.TangPain;
import ir.persiscode.subscribebazaar.R;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class DiverJent_Detail_Focus_Adapter extends RecyclerView.Adapter<DiverJent_Detail_Focus_Adapter.NormalViewHolder> implements MyOnClickListener {
    private static final String TAG = "MovieAdapter";
    private final Activity activity;
    private final String lang;
    List<FocusPoint> list_data;
    private MyOnClickListener myOnClickListener;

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

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemViewType(int i) {
        return i;
    }

    public DiverJent_Detail_Focus_Adapter(List<FocusPoint> list, Activity activity, String str) {
        this.list_data = list;
        this.activity = activity;
        this.lang = str;
    }

    public void setMyOnClickListener(MyOnClickListener myOnClickListener) {
        this.myOnClickListener = myOnClickListener;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public NormalViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new NormalViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_detail_recycle_focus, viewGroup, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(NormalViewHolder normalViewHolder, int i) {
        normalViewHolder.child_textView.setText(this.list_data.get(i).getTitle());
        normalViewHolder.child_textView_type.setText("Focus Point");
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(this.activity.getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface typefaceCreateFromAsset2 = Typeface.createFromAsset(this.activity.getAssets(), "fonts/IRANSansMobile.ttf");
        if (this.lang.equals("fa")) {
            normalViewHolder.child_textView.setTypeface(typefaceCreateFromAsset2);
        } else {
            normalViewHolder.child_textView.setTypeface(typefaceCreateFromAsset);
        }
        boolean zIsExpanded = this.list_data.get(i).isExpanded();
        if (zIsExpanded) {
            normalViewHolder.click_expand.setImageResource(R.drawable.chevrona);
        } else {
            normalViewHolder.click_expand.setImageResource(R.drawable.chevronaa);
        }
        initRecyclerView(normalViewHolder.rv_child, i);
        normalViewHolder.expandableLayout.setVisibility(zIsExpanded ? 0 : 8);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.list_data.size();
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void Image_click(Context context, int i, ArrayList<String> arrayList, String str) {
        Intent intent = new Intent("send_list");
        intent.putStringArrayListExtra("list", arrayList);
        intent.putExtra("title", str);
        context.sendBroadcast(intent);
    }

    public void openFragment(Activity activity, Fragment fragment) {
        FragmentTransaction fragmentTransactionBeginTransaction = ((AppCompatActivity) activity).getSupportFragmentManager().beginTransaction();
        fragmentTransactionBeginTransaction.replace(R.id.container, fragment);
        fragmentTransactionBeginTransaction.addToBackStack(fragment + "");
        fragmentTransactionBeginTransaction.commit();
    }

    public class NormalViewHolder extends RecyclerView.ViewHolder {
        private String TAG;
        public TextView child_textView;
        public TextView child_textView_type;
        ImageView click_expand;
        public RelativeLayout expandableLayout;
        public RelativeLayout rel_a;
        public RecyclerView rv_child;

        public NormalViewHolder(View view) {
            super(view);
            this.TAG = getClass().getSimpleName();
            this.click_expand = (ImageView) view.findViewById(R.id.click_expand);
            this.child_textView_type = (TextView) view.findViewById(R.id.child_textView_type);
            this.rel_a = (RelativeLayout) view.findViewById(R.id.rel_a);
            this.expandableLayout = (RelativeLayout) view.findViewById(R.id.expandableLayout);
            this.rv_child = (RecyclerView) view.findViewById(R.id.rv_child);
            this.child_textView = (TextView) view.findViewById(R.id.child_textView);
            this.rel_a.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.DiverJent_Detail_Focus_Adapter.NormalViewHolder.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    FocusPoint focusPoint = DiverJent_Detail_Focus_Adapter.this.list_data.get(NormalViewHolder.this.getAdapterPosition());
                    focusPoint.setExpanded(!focusPoint.isExpanded());
                    DiverJent_Detail_Focus_Adapter.this.notifyItemChanged(NormalViewHolder.this.getAdapterPosition());
                }
            });
        }
    }

    private void initRecyclerView(RecyclerView recyclerView, int i) {
        SectionListDataAdapter sectionListDataAdapter = new SectionListDataAdapter(this.activity, this.list_data.get(i).getImageUrls(), this.list_data.get(i).getTitle());
        recyclerView.setHasFixedSize(true);
        sectionListDataAdapter.setMyOnClickListener(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this.activity, 0, false));
        recyclerView.setAdapter(sectionListDataAdapter);
        recyclerView.setNestedScrollingEnabled(false);
    }
}
