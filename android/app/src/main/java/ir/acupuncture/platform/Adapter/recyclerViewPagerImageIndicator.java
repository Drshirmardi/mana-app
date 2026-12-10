package ir.acupuncture.platform.Adapter;
import ir.acupuncture.platform.util.ProtectedImage;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.BaseRequestOptions;
import com.bumptech.glide.request.RequestOptions;
import ir.acupuncture.platform.Listener.MyOnClickListener;
import ir.persiscode.subscribebazaar.R;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class recyclerViewPagerImageIndicator extends RecyclerView.Adapter {
    private MyOnClickListener myOnClickListener;
    Context pictureContx;
    ArrayList<String> pictureList;

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemViewType(int i) {
        return i;
    }

    public recyclerViewPagerImageIndicator(ArrayList<String> arrayList, Context context) {
        this.pictureList = arrayList;
        this.pictureContx = context;
    }

    public void setMyOnClickListener(MyOnClickListener myOnClickListener) {
        this.myOnClickListener = myOnClickListener;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new NormalViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.indicator_holder, viewGroup, false));
    }

    public class NormalViewHolder extends RecyclerView.ViewHolder {
        private String TAG;
        public ImageView imageIndicator;

        public NormalViewHolder(View view) {
            super(view);
            this.TAG = getClass().getSimpleName();
            this.imageIndicator = (ImageView) view.findViewById(R.id.imageIndicator);
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, final int i) {
        NormalViewHolder normalViewHolder = (NormalViewHolder) viewHolder;
        normalViewHolder.imageIndicator.setBackgroundColor(Color.parseColor("#707070"));
        if (!this.pictureList.get(i).isEmpty()) {
            Glide.with(this.pictureContx).load(ProtectedImage.source(this.pictureList.get(i))).apply(ProtectedImage.noCache()).placeholder(R.drawable.ic_skeleton).apply((BaseRequestOptions<?>) new RequestOptions().override(45, 45)).into(normalViewHolder.imageIndicator);
        }
        normalViewHolder.imageIndicator.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.recyclerViewPagerImageIndicator.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                recyclerViewPagerImageIndicator.this.notifyDataSetChanged();
                recyclerViewPagerImageIndicator.this.myOnClickListener.Image_click_item(recyclerViewPagerImageIndicator.this.pictureContx, i, recyclerViewPagerImageIndicator.this.pictureList.get(i));
            }
        });
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.pictureList.size();
    }
}
