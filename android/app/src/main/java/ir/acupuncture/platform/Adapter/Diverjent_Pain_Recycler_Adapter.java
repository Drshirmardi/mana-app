package ir.acupuncture.platform.Adapter;

import android.app.Activity;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;
import ir.acupuncture.platform.Listener.MyOnClickListener;
import ir.acupuncture.platform.Model.DataModel.Diverjent.DiverjentPain;
import ir.persiscode.subscribebazaar.R;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class Diverjent_Pain_Recycler_Adapter extends RecyclerView.Adapter {
    private static final int NOTMAL_ITEM_ShortcutExtra = 0;
    private static final int PREMIUM_ITEM_ShortcutExtra = 1;
    public String TAG = getClass().getSimpleName();
    String amount_charge;
    private List<DiverjentPain> diverPains;
    private final String lang;
    private MyOnClickListener myOnClickListener;
    Activity this_activity;

    public Diverjent_Pain_Recycler_Adapter(ArrayList<DiverjentPain> arrayList, Activity activity, String str) {
        this.diverPains = new ArrayList();
        this.this_activity = activity;
        this.diverPains = arrayList;
        this.lang = str;
    }

    public void setMyOnClickListener(MyOnClickListener myOnClickListener) {
        this.myOnClickListener = myOnClickListener;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemViewType(int i) {
        return this.diverPains.get(i).getIsPremium().equals("1") ? 1 : 0;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        LayoutInflater layoutInflaterFrom = LayoutInflater.from(viewGroup.getContext());
        if (i == 0) {
            return new ViewHolder_Normal(layoutInflaterFrom.inflate(R.layout.item_normal_first_recycle, viewGroup, false));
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
        if (this.lang.equals("en-US")) {
            viewHolder_Premium.premium_title_item.setText(this.diverPains.get(i).getNameEn());
            viewHolder_Premium.premium_title_item.setTypeface(typefaceCreateFromAsset);
        } else {
            viewHolder_Premium.premium_title_item.setTypeface(typefaceCreateFromAsset2);
            viewHolder_Premium.premium_title_item.setText(this.diverPains.get(i).getNameFa());
        }
    }

    void Normal_ViewHolder(int i, ViewHolder_Normal viewHolder_Normal) {
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface typefaceCreateFromAsset2 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSansMobile.ttf");
        if (this.lang.equals("en-US")) {
            viewHolder_Normal.normal_title_item.setText(this.diverPains.get(i).getNameEn());
            viewHolder_Normal.normal_title_item.setTypeface(typefaceCreateFromAsset);
        } else {
            viewHolder_Normal.normal_title_item.setTypeface(typefaceCreateFromAsset2);
            viewHolder_Normal.normal_title_item.setText(this.diverPains.get(i).getNameFa());
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.diverPains.size();
    }

    public class ViewHolder_Normal extends RecyclerView.ViewHolder {
        ImageView normal_img_item;
        private ConstraintLayout normal_main_item;
        TextView normal_title_item;

        public ViewHolder_Normal(View view) {
            super(view);
            this.normal_title_item = (TextView) view.findViewById(R.id.normal_title_item);
            this.normal_img_item = (ImageView) view.findViewById(R.id.normal_img_item);
            ConstraintLayout constraintLayout = (ConstraintLayout) view.findViewById(R.id.normal_main_item);
            this.normal_main_item = constraintLayout;
            constraintLayout.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Diverjent_Pain_Recycler_Adapter.ViewHolder_Normal.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    int adapterPosition;
                    if (Diverjent_Pain_Recycler_Adapter.this.myOnClickListener == null || (adapterPosition = ViewHolder_Normal.this.getAdapterPosition()) == -1) {
                        return;
                    }
                    Diverjent_Pain_Recycler_Adapter.this.myOnClickListener.DiverlentPains_Normal(Diverjent_Pain_Recycler_Adapter.this.this_activity, adapterPosition, (DiverjentPain) Diverjent_Pain_Recycler_Adapter.this.diverPains.get(adapterPosition));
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
            this.premium_main_item.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Diverjent_Pain_Recycler_Adapter.ViewHolder_Premium.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    int adapterPosition;
                    if (Diverjent_Pain_Recycler_Adapter.this.myOnClickListener == null || (adapterPosition = ViewHolder_Premium.this.getAdapterPosition()) == -1) {
                        return;
                    }
                    Diverjent_Pain_Recycler_Adapter.this.myOnClickListener.DiverlentPains_Premium(Diverjent_Pain_Recycler_Adapter.this.this_activity, adapterPosition, (DiverjentPain) Diverjent_Pain_Recycler_Adapter.this.diverPains.get(adapterPosition));
                }
            });
        }
    }
}
