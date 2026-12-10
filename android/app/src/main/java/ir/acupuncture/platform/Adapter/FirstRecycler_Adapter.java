package ir.acupuncture.platform.Adapter;
import ir.acupuncture.platform.util.ProtectedImage;

import android.app.Activity;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.BaseRequestOptions;
import com.bumptech.glide.request.RequestOptions;
import ir.acupuncture.platform.Listener.MyOnClickListener;
import ir.acupuncture.platform.Model.DataModel.Method;
import ir.persiscode.subscribebazaar.R;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class FirstRecycler_Adapter extends RecyclerView.Adapter {
    private static final int NOTMAL_ITEM_REWARD = 0;
    private static final int PREMIUM_ITEM_REWARD = 1;
    public String TAG = getClass().getSimpleName();
    String amount_charge;
    private final String lang;
    private List<Method> methodList;
    private MyOnClickListener myOnClickListener;
    Activity this_activity;

    public FirstRecycler_Adapter(Activity activity, List<Method> list, String str) {
        this.methodList = new ArrayList();
        this.this_activity = activity;
        this.methodList = list;
        this.lang = str;
    }

    public void setMyOnClickListener(MyOnClickListener myOnClickListener) {
        this.myOnClickListener = myOnClickListener;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemViewType(int i) {
        return this.methodList.get(i).getIsPremium().equals("1") ? 1 : 0;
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
            viewHolder_Premium.premium_title_item.setText(this.methodList.get(i).getNameEn());
            viewHolder_Premium.premium_title_item.setTypeface(typefaceCreateFromAsset);
        } else {
            viewHolder_Premium.premium_title_item.setTypeface(typefaceCreateFromAsset2);
            viewHolder_Premium.premium_title_item.setText(this.methodList.get(i).getNameFa());
        }
        if (this.methodList.get(i).getIcon().isEmpty()) {
            return;
        }
        Glide.with(this.this_activity).load(ProtectedImage.source(this.methodList.get(i).getIcon())).apply(ProtectedImage.noCache()).placeholder(R.drawable.ic_skeleton).apply((BaseRequestOptions<?>) new RequestOptions().override(72, 72)).into(viewHolder_Premium.premium_img_item);
    }

    void Normal_ViewHolder(int i, ViewHolder_Normal viewHolder_Normal) {
        if (!this.methodList.get(i).getIcon().isEmpty()) {
            Glide.with(this.this_activity).load(ProtectedImage.source(this.methodList.get(i).getIcon())).apply(ProtectedImage.noCache()).placeholder(R.drawable.ic_skeleton).apply((BaseRequestOptions<?>) new RequestOptions().override(72, 72)).into(viewHolder_Normal.normal_img);
        }
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface typefaceCreateFromAsset2 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSansMobile.ttf");
        if (this.lang.equals("en-US")) {
            viewHolder_Normal.normal_title_item.setText(this.methodList.get(i).getNameEn());
            viewHolder_Normal.normal_title_item.setTypeface(typefaceCreateFromAsset);
        } else {
            viewHolder_Normal.normal_title_item.setTypeface(typefaceCreateFromAsset2);
            viewHolder_Normal.normal_title_item.setText(this.methodList.get(i).getNameFa());
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.methodList.size();
    }

    public class ViewHolder_Normal extends RecyclerView.ViewHolder {
        ImageView normal_img;
        ImageView normal_img_item;
        private ConstraintLayout normal_main_item;
        TextView normal_title_item;

        public ViewHolder_Normal(View view) {
            super(view);
            this.normal_img = (ImageView) view.findViewById(R.id.normal_img);
            this.normal_title_item = (TextView) view.findViewById(R.id.normal_title_item);
            this.normal_img_item = (ImageView) view.findViewById(R.id.normal_img_item);
            ConstraintLayout constraintLayout = (ConstraintLayout) view.findViewById(R.id.normal_main_item);
            this.normal_main_item = constraintLayout;
            constraintLayout.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.FirstRecycler_Adapter.ViewHolder_Normal.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    int adapterPosition;
                    if (FirstRecycler_Adapter.this.myOnClickListener == null || (adapterPosition = ViewHolder_Normal.this.getAdapterPosition()) == -1) {
                        return;
                    }
                    FirstRecycler_Adapter.this.myOnClickListener.Method_Normal(FirstRecycler_Adapter.this.this_activity, adapterPosition, (Method) FirstRecycler_Adapter.this.methodList.get(adapterPosition));
                }
            });
        }
    }

    public class ViewHolder_Premium extends RecyclerView.ViewHolder {
        ImageView premium_img_item;
        private ConstraintLayout premium_main_item;
        TextView premium_title_item;

        public ViewHolder_Premium(View view) {
            super(view);
            this.premium_main_item = (ConstraintLayout) view.findViewById(R.id.premium_main_item);
            this.premium_title_item = (TextView) view.findViewById(R.id.premium_title_item);
            this.premium_img_item = (ImageView) view.findViewById(R.id.premium_img_item);
            this.premium_main_item.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.FirstRecycler_Adapter.ViewHolder_Premium.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    int adapterPosition;
                    if (FirstRecycler_Adapter.this.myOnClickListener == null || (adapterPosition = ViewHolder_Premium.this.getAdapterPosition()) == -1) {
                        return;
                    }
                    FirstRecycler_Adapter.this.myOnClickListener.Method_Premium(FirstRecycler_Adapter.this.this_activity, adapterPosition, (Method) FirstRecycler_Adapter.this.methodList.get(adapterPosition));
                }
            });
        }
    }
}
