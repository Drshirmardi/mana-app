package ir.acupuncture.platform.Adapter;
import ir.acupuncture.platform.util.ProtectedImage;

import android.app.Activity;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.android.gms.analytics.ecommerce.ProductAction;
import ir.acupuncture.platform.Listener.MyOnClickListener;
import ir.acupuncture.platform.Model.DataModel.PsychotypeCat;
import ir.persiscode.subscribebazaar.R;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class Psycho_Pain_Recycler_Adapter extends RecyclerView.Adapter {
    private static final int NOTMAL_ITEM_ShortcutExtra = 0;
    private static final int PREMIUM_ITEM_ShortcutExtra = 1;
    public String TAG = getClass().getSimpleName();
    String amount_charge;
    private final String lang;
    private MyOnClickListener myOnClickListener;
    private List<PsychotypeCat> psychotypeCats;
    Activity this_activity;

    public Psycho_Pain_Recycler_Adapter(ArrayList<PsychotypeCat> arrayList, Activity activity, String str) {
        this.psychotypeCats = new ArrayList();
        this.this_activity = activity;
        this.psychotypeCats = arrayList;
        this.lang = str;
    }

    public void setMyOnClickListener(MyOnClickListener myOnClickListener) {
        this.myOnClickListener = myOnClickListener;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemViewType(int i) {
        return this.psychotypeCats.get(i).getIsPremium().equals("1") ? 1 : 0;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        LayoutInflater layoutInflaterFrom = LayoutInflater.from(viewGroup.getContext());
        if (i == 0) {
            return new ViewHolder_Normal(layoutInflaterFrom.inflate(R.layout.item_psychotype_recycle, viewGroup, false));
        }
        if (i != 1) {
            return null;
        }
        return new ViewHolder_Premium(layoutInflaterFrom.inflate(R.layout.item_premium_first_recycle, viewGroup, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int i) {
        if (getItemViewType(i) == 1) {
            Premium_ViewHolder(i, (ViewHolder_Premium) viewHolder);
        } else {
            Normal_ViewHolder(i, (ViewHolder_Normal) viewHolder);
        }
    }

    void Premium_ViewHolder(int i, ViewHolder_Premium viewHolder_Premium) {
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface typefaceCreateFromAsset2 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSansMobile.ttf");
        if (this.lang.equals("fa")) {
            viewHolder_Premium.premium_title_item.setText(this.psychotypeCats.get(i).getNameFa());
            viewHolder_Premium.premium_title_item.setTypeface(typefaceCreateFromAsset);
        } else {
            viewHolder_Premium.premium_title_item.setTypeface(typefaceCreateFromAsset2);
            viewHolder_Premium.premium_title_item.setText(this.psychotypeCats.get(i).getNameEn());
        }
    }

    void Normal_ViewHolder(int i, ViewHolder_Normal viewHolder_Normal) {
        if (!this.psychotypeCats.get(i).getIcon().isEmpty()) {
            Glide.with(this.this_activity).load(ProtectedImage.source(this.psychotypeCats.get(i).getIcon())).apply(ProtectedImage.noCache()).placeholder(R.drawable.ic_skeleton).into(viewHolder_Normal.psycho_img);
        }
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface typefaceCreateFromAsset2 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSansMobile.ttf");
        if (this.lang.equals("fa")) {
            viewHolder_Normal.normal_title_item.setText(this.psychotypeCats.get(i).getNameFa());
            viewHolder_Normal.normal_title_item.setTypeface(typefaceCreateFromAsset);
        } else {
            viewHolder_Normal.normal_title_item.setTypeface(typefaceCreateFromAsset2);
            viewHolder_Normal.normal_title_item.setText(this.psychotypeCats.get(i).getNameEn());
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.psychotypeCats.size();
    }

    public class ViewHolder_Normal extends RecyclerView.ViewHolder {
        private RelativeLayout normal_main_item;
        TextView normal_title_item;
        ImageView psycho_img;
        private RelativeLayout rel_descrip;
        private RelativeLayout rel_detail;

        public ViewHolder_Normal(View view) {
            super(view);
            this.normal_title_item = (TextView) view.findViewById(R.id.normal_title_item);
            this.psycho_img = (ImageView) view.findViewById(R.id.psycho_img);
            this.normal_main_item = (RelativeLayout) view.findViewById(R.id.rel_psycho_item);
            this.rel_detail = (RelativeLayout) view.findViewById(R.id.rel_detail);
            this.rel_descrip = (RelativeLayout) view.findViewById(R.id.rel_descrip);
            this.rel_detail.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Psycho_Pain_Recycler_Adapter.ViewHolder_Normal.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    int adapterPosition;
                    if (Psycho_Pain_Recycler_Adapter.this.myOnClickListener == null || (adapterPosition = ViewHolder_Normal.this.getAdapterPosition()) == -1) {
                        return;
                    }
                    Psycho_Pain_Recycler_Adapter.this.myOnClickListener.PsyChoType_Normal(Psycho_Pain_Recycler_Adapter.this.this_activity, adapterPosition, (PsychotypeCat) Psycho_Pain_Recycler_Adapter.this.psychotypeCats.get(adapterPosition), ProductAction.ACTION_DETAIL);
                }
            });
            this.rel_descrip.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Psycho_Pain_Recycler_Adapter.ViewHolder_Normal.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    int adapterPosition;
                    if (Psycho_Pain_Recycler_Adapter.this.myOnClickListener == null || (adapterPosition = ViewHolder_Normal.this.getAdapterPosition()) == -1) {
                        return;
                    }
                    Psycho_Pain_Recycler_Adapter.this.myOnClickListener.PsyChoType_Normal(Psycho_Pain_Recycler_Adapter.this.this_activity, adapterPosition, (PsychotypeCat) Psycho_Pain_Recycler_Adapter.this.psychotypeCats.get(adapterPosition), "descrip");
                }
            });
            this.normal_main_item.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Psycho_Pain_Recycler_Adapter.ViewHolder_Normal.3
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    int adapterPosition;
                    if (Psycho_Pain_Recycler_Adapter.this.myOnClickListener == null || (adapterPosition = ViewHolder_Normal.this.getAdapterPosition()) == -1) {
                        return;
                    }
                    Psycho_Pain_Recycler_Adapter.this.myOnClickListener.PsyChoType_Normal(Psycho_Pain_Recycler_Adapter.this.this_activity, adapterPosition, (PsychotypeCat) Psycho_Pain_Recycler_Adapter.this.psychotypeCats.get(adapterPosition), "");
                }
            });
        }
    }

    public class ViewHolder_Premium extends RecyclerView.ViewHolder {
        ImageView premium_img_item;
        private RelativeLayout premium_main_item;
        TextView premium_title_item;

        public ViewHolder_Premium(View view) {
            super(view);
            this.premium_main_item = (RelativeLayout) view.findViewById(R.id.premium_main_item);
            this.premium_title_item = (TextView) view.findViewById(R.id.premium_title_item);
            this.premium_img_item = (ImageView) view.findViewById(R.id.premium_img_item);
            this.premium_main_item.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Psycho_Pain_Recycler_Adapter.ViewHolder_Premium.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    int adapterPosition;
                    if (Psycho_Pain_Recycler_Adapter.this.myOnClickListener == null || (adapterPosition = ViewHolder_Premium.this.getAdapterPosition()) == -1) {
                        return;
                    }
                    Psycho_Pain_Recycler_Adapter.this.myOnClickListener.PsyChoType_Premium(Psycho_Pain_Recycler_Adapter.this.this_activity, adapterPosition, (PsychotypeCat) Psycho_Pain_Recycler_Adapter.this.psychotypeCats.get(adapterPosition), "");
                }
            });
        }
    }
}
