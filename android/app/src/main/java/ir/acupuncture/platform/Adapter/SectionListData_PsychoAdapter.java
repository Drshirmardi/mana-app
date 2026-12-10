package ir.acupuncture.platform.Adapter;
import ir.acupuncture.platform.util.ProtectedImage;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.BaseRequestOptions;
import com.bumptech.glide.request.RequestOptions;
import ir.acupuncture.platform.Listener.MyOnClickListener;
import ir.persiscode.subscribebazaar.R;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class SectionListData_PsychoAdapter extends RecyclerView.Adapter<SectionListData_PsychoAdapter.SingleItemRowHolder> {
    private List<String> items_url;
    private Context mContext;
    private MyOnClickListener myOnClickListener;
    String title;

    public void setMyOnClickListener(MyOnClickListener myOnClickListener) {
        this.myOnClickListener = myOnClickListener;
    }

    public SectionListData_PsychoAdapter(Context context, List<String> list, String str) {
        this.items_url = list;
        this.mContext = context;
        this.title = str;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public SingleItemRowHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new SingleItemRowHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_detail_child, (ViewGroup) null));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(SingleItemRowHolder singleItemRowHolder, int i) {
        if (this.items_url.get(i).isEmpty()) {
            return;
        }
        Glide.with(this.mContext).load(ProtectedImage.source(this.items_url.get(i))).apply(ProtectedImage.noCache()).placeholder(R.drawable.ic_skeleton).apply((BaseRequestOptions<?>) new RequestOptions().override(100, 100)).into(singleItemRowHolder.itemImage);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        List<String> list = this.items_url;
        if (list != null) {
            return list.size();
        }
        return 0;
    }

    public class SingleItemRowHolder extends RecyclerView.ViewHolder {
        protected RelativeLayout card_item3;
        protected ImageView itemImage;

        public SingleItemRowHolder(View view) {
            super(view);
            this.card_item3 = (RelativeLayout) view.findViewById(R.id.card_item3);
            this.itemImage = (ImageView) view.findViewById(R.id.child_imageView);
            this.card_item3.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.SectionListData_PsychoAdapter.SingleItemRowHolder.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    int adapterPosition;
                    if (SectionListData_PsychoAdapter.this.myOnClickListener == null || (adapterPosition = SingleItemRowHolder.this.getAdapterPosition()) == -1) {
                        return;
                    }
                    SectionListData_PsychoAdapter.this.myOnClickListener.Image_click(SectionListData_PsychoAdapter.this.mContext, adapterPosition, (ArrayList) SectionListData_PsychoAdapter.this.items_url, SectionListData_PsychoAdapter.this.title);
                }
            });
        }
    }
}
