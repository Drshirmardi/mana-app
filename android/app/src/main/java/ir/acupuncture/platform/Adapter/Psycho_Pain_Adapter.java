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
import ir.acupuncture.platform.Model.DataModel.PsychoPain;
import ir.persiscode.subscribebazaar.R;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: classes2.dex */
public class Psycho_Pain_Adapter extends RecyclerView.Adapter {
    private final Activity activity;
    private final String lang;
    ArrayList<PsychoPain> list_data;
    private MyOnClickListener myOnClickListener;

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemViewType(int i) {
        return i;
    }

    public Psycho_Pain_Adapter(ArrayList<PsychoPain> arrayList, Activity activity, String str) {
        this.list_data = arrayList;
        this.lang = str;
        this.activity = activity;
    }

    public void setMyOnClickListener(MyOnClickListener myOnClickListener) {
        this.myOnClickListener = myOnClickListener;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new NormalViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_psycho_pain_recycle, viewGroup, false));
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
            StringBuilder sb = new StringBuilder();
            Iterator<String> it = this.list_data.get(i).getSignsFa().iterator();
            while (it.hasNext()) {
                sb.append(it.next() + "\n");
            }
            normalViewHolder.discription_item.setText(sb.toString());
            if (Build.VERSION.SDK_INT >= 17) {
                normalViewHolder.discription_item.setTextDirection(4);
                normalViewHolder.title_item.setTextDirection(4);
            }
            normalViewHolder.blue_img_right.setVisibility(0);
            normalViewHolder.blue_img_left.setVisibility(8);
            normalViewHolder.title_item.setGravity(5);
            normalViewHolder.discription_item.setGravity(GravityCompat.START);
            normalViewHolder.title_item.setTypeface(typefaceCreateFromAsset4);
            normalViewHolder.discription_item.setTypeface(typefaceCreateFromAsset2);
            return;
        }
        NormalViewHolder normalViewHolder2 = (NormalViewHolder) viewHolder;
        normalViewHolder2.title_item.setTypeface(typefaceCreateFromAsset3);
        normalViewHolder2.discription_item.setTypeface(typefaceCreateFromAsset);
        normalViewHolder2.title_item.setText(this.list_data.get(i).getTitleEn());
        StringBuilder sb2 = new StringBuilder();
        Iterator<String> it2 = this.list_data.get(i).getSignsEn().iterator();
        while (it2.hasNext()) {
            sb2.append(it2.next() + "\n");
        }
        normalViewHolder2.discription_item.setText(sb2.toString());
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
        public TextView title_item;

        public NormalViewHolder(View view) {
            super(view);
            this.TAG = getClass().getSimpleName();
            this.discription_item = (TextView) view.findViewById(R.id.discription_item);
            this.title_item = (TextView) view.findViewById(R.id.title_item);
            this.blue_img_right = (ImageView) view.findViewById(R.id.blue_img_right);
            this.blue_img_left = (ImageView) view.findViewById(R.id.blue_img_left);
            RelativeLayout relativeLayout = (RelativeLayout) view.findViewById(R.id.card_list_item);
            this.card_list_item = relativeLayout;
            relativeLayout.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Psycho_Pain_Adapter.NormalViewHolder.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    int adapterPosition;
                    if (Psycho_Pain_Adapter.this.myOnClickListener == null || (adapterPosition = NormalViewHolder.this.getAdapterPosition()) == -1) {
                        return;
                    }
                    Psycho_Pain_Adapter.this.myOnClickListener.PsyChoTypePain_Normal(Psycho_Pain_Adapter.this.activity, adapterPosition, Psycho_Pain_Adapter.this.list_data.get(adapterPosition));
                }
            });
        }
    }
}
