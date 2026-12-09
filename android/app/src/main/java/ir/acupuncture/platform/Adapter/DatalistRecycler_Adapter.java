package ir.acupuncture.platform.Adapter;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.core.view.GravityCompat;
import androidx.recyclerview.widget.RecyclerView;
import ir.acupuncture.platform.Listener.MyOnClickListener;
import ir.acupuncture.platform.Model.DataModel.TangPain;
import ir.persiscode.subscribebazaar.R;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class DatalistRecycler_Adapter extends RecyclerView.Adapter {
    private final Activity activity;
    private final String lang;
    ArrayList<TangPain> list_data;
    private MyOnClickListener myOnClickListener;

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemViewType(int i) {
        return i;
    }

    public DatalistRecycler_Adapter(ArrayList<TangPain> arrayList, Activity activity, String str) {
        this.list_data = arrayList;
        this.lang = str;
        this.activity = activity;
    }

    public void setMyOnClickListener(MyOnClickListener myOnClickListener) {
        this.myOnClickListener = myOnClickListener;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new NormalViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_search_recycle, viewGroup, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int i) {
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(this.activity.getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface typefaceCreateFromAsset2 = Typeface.createFromAsset(this.activity.getAssets(), "fonts/IRANSansMobile.ttf");
        Typeface typefaceCreateFromAsset3 = Typeface.createFromAsset(this.activity.getAssets(), "fonts/ProductSansBold.ttf");
        Typeface typefaceCreateFromAsset4 = Typeface.createFromAsset(this.activity.getAssets(), "fonts/IRANSans_Bold.ttf");
        if (this.lang.equals("fa")) {
            NormalViewHolder normalViewHolder = (NormalViewHolder) viewHolder;
            normalViewHolder.title_item.setText(this.list_data.get(i).getTitleFa());
            normalViewHolder.discription_item.setText(this.list_data.get(i).getDescriptionFa());
            normalViewHolder.blue_img_right.setVisibility(0);
            normalViewHolder.blue_img_left.setVisibility(8);
            normalViewHolder.lock_img_left.setVisibility(8);
            normalViewHolder.lock_img_right.setVisibility(8);
            normalViewHolder.title_item.setGravity(GravityCompat.START);
            normalViewHolder.discription_item.setGravity(GravityCompat.START);
            if (Build.VERSION.SDK_INT >= 17) {
                normalViewHolder.title_item.setTextDirection(4);
                normalViewHolder.discription_item.setTextDirection(4);
            }
            normalViewHolder.title_item.setTypeface(typefaceCreateFromAsset4);
            normalViewHolder.discription_item.setTypeface(typefaceCreateFromAsset2);
            if (Build.VERSION.SDK_INT >= 17) {
                normalViewHolder.discription_item.setTextDirection(4);
                normalViewHolder.title_item.setTextDirection(4);
                return;
            }
            return;
        }
        NormalViewHolder normalViewHolder2 = (NormalViewHolder) viewHolder;
        normalViewHolder2.title_item.setTypeface(typefaceCreateFromAsset3);
        normalViewHolder2.discription_item.setTypeface(typefaceCreateFromAsset);
        normalViewHolder2.title_item.setText(this.list_data.get(i).getTitleEn());
        normalViewHolder2.discription_item.setText(this.list_data.get(i).getDescriptionEn());
        normalViewHolder2.lock_img_left.setVisibility(8);
        normalViewHolder2.lock_img_right.setVisibility(8);
        normalViewHolder2.blue_img_right.setVisibility(8);
        normalViewHolder2.blue_img_left.setVisibility(0);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.list_data.size();
    }

    public class NormalViewHolder extends RecyclerView.ViewHolder {
        private String TAG;
        ImageView blue_img_left;
        ImageView blue_img_right;
        RelativeLayout card_list_item;
        public TextView discription_item;
        ImageView lock_img_left;
        ImageView lock_img_right;
        public TextView title_item;

        public NormalViewHolder(View view) {
            super(view);
            this.TAG = getClass().getSimpleName();
            this.discription_item = (TextView) view.findViewById(R.id.discription_item);
            this.lock_img_left = (ImageView) view.findViewById(R.id.lock_img_left);
            this.lock_img_right = (ImageView) view.findViewById(R.id.lock_img_right);
            this.title_item = (TextView) view.findViewById(R.id.title_item);
            this.blue_img_right = (ImageView) view.findViewById(R.id.blue_img_right);
            this.blue_img_left = (ImageView) view.findViewById(R.id.blue_img_left);
            RelativeLayout relativeLayout = (RelativeLayout) view.findViewById(R.id.card_list_item);
            this.card_list_item = relativeLayout;
            relativeLayout.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.DatalistRecycler_Adapter.NormalViewHolder.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    int adapterPosition;
                    if (DatalistRecycler_Adapter.this.myOnClickListener == null || (adapterPosition = NormalViewHolder.this.getAdapterPosition()) == -1) {
                        return;
                    }
                    DatalistRecycler_Adapter.this.myOnClickListener.Pain_Normal(DatalistRecycler_Adapter.this.activity, adapterPosition, DatalistRecycler_Adapter.this.list_data.get(adapterPosition));
                }
            });
        }
    }
}
