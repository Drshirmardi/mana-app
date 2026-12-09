package ir.acupuncture.platform.Adapter;

import android.app.Activity;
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
import androidx.recyclerview.widget.RecyclerView;
import ir.acupuncture.platform.App;
import ir.acupuncture.platform.Listener.MyOnClickListener;
import ir.acupuncture.platform.Model.Bookmark;
import ir.acupuncture.platform.Model.Category;
import ir.acupuncture.platform.Model.DataModel.Diverjent.DiverjentPain;
import ir.acupuncture.platform.Model.DataModel.PsychoPain;
import ir.acupuncture.platform.Model.DataModel.TangPain;
import ir.acupuncture.platform.Model.DataModel.Treatment;
import ir.acupuncture.platform.database.DBHelper;
import ir.acupuncture.platform.fragments.DetailFragment;
import ir.acupuncture.platform.fragments.Disharmony_Detail_Fragment;
import ir.acupuncture.platform.fragments.Diverjent_Detail_Fragment;
import ir.acupuncture.platform.fragments.Psycho_Pain_Detail_Fragment;
import ir.acupuncture.platform.fragments.Shortcut_Detail_Fragment;
import ir.persiscode.subscribebazaar.R;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class Bkmark_Adapter extends RecyclerView.Adapter<Bkmark_Adapter.viewHoder> {
    private static final int DISHARMONY = 4;
    private static final int DIVER = 2;
    private static final int PSYCHO = 1;
    private static final int SHORTCUT = 3;
    private static final int TANG = 0;
    private ArrayList<Bookmark> bookmarkList;
    private Category category;
    private final DBHelper dbHelper;
    private List<DiverjentPain> diverjentDetails;
    private final String lang;
    private MyOnClickListener myOnClickListener;
    private List<PsychoPain> psychoPainList;
    private List<TangPain> tangPains;
    Activity this_activity;
    public String TAG = getClass().getSimpleName();
    private boolean state_checked_tang = true;

    public Bkmark_Adapter(Activity activity, List<TangPain> list, List<PsychoPain> list2, List<DiverjentPain> list3, String str) {
        this.tangPains = new ArrayList();
        this.psychoPainList = new ArrayList();
        this.diverjentDetails = new ArrayList();
        this.this_activity = activity;
        this.tangPains = list;
        this.diverjentDetails = list3;
        this.psychoPainList = list2;
        this.lang = str;
        this.dbHelper = new DBHelper(activity);
    }

    public Bkmark_Adapter(Activity activity, ArrayList<Bookmark> arrayList, String str) {
        this.bookmarkList = arrayList;
        this.this_activity = activity;
        this.lang = str;
        this.dbHelper = new DBHelper(activity);
    }

    public void setMyOnClickListener(MyOnClickListener myOnClickListener) {
        this.myOnClickListener = myOnClickListener;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemViewType(int i) {
        if (this.bookmarkList.get(i).getMethodId().equalsIgnoreCase("Tung")) {
            return 0;
        }
        if (this.bookmarkList.get(i).getMethodId().equalsIgnoreCase("Psychotype")) {
            return 1;
        }
        if (this.bookmarkList.get(i).getMethodId().equalsIgnoreCase("Diverjent")) {
            return 2;
        }
        return this.bookmarkList.get(i).getMethodId().equalsIgnoreCase("Shortcut") ? 3 : 4;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public viewHoder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new viewHoder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_bkmark_recycle, viewGroup, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(viewHoder viewhoder, int i) {
        Bookmark bookmark = this.bookmarkList.get(i);
        if (this.lang.equalsIgnoreCase("en-US")) {
            showEnglishContent(viewhoder, i, bookmark);
        } else {
            showPersianContent(viewhoder, i, bookmark);
        }
    }

    private void showPersianContent(final viewHoder viewhoder, final int i, final Bookmark bookmark) {
        viewhoder.title_item.setText(bookmark.getObjectNameFa());
        String methodId = bookmark.getMethodId();
        methodId.hashCode();
        int i2 = 0;
        switch (methodId) {
            case "Disharmony":
                StringBuilder sb = new StringBuilder();
                if (this.dbHelper.get_Disharmony_Pains_Id(bookmark.getObjectId()).getPublicSignsFa() != null) {
                    Iterator<String> it = this.dbHelper.get_Disharmony_Pains_Id(bookmark.getObjectId()).getPublicSignsFa().iterator();
                    while (it.hasNext()) {
                        sb.append(it.next() + "\n");
                    }
                }
                viewhoder.discription_item.setText(String.valueOf(sb));
                break;
            case "Shortcut":
                StringBuilder sb2 = new StringBuilder();
                if (this.dbHelper.getShortcutPain_Data(bookmark.getObjectId()).getShortcutDetails() != null) {
                    Iterator<Treatment> it2 = this.dbHelper.getShortcutPain_Data(bookmark.getObjectId()).getShortcutDetails().getAttachmentPoint().iterator();
                    while (it2.hasNext()) {
                        sb2.append(it2.next().getTitle() + "\n");
                    }
                }
                viewhoder.discription_item.setText(String.valueOf(sb2));
                break;
            case "Tung":
                viewhoder.discription_item.setText(this.dbHelper.getPain_data_Without_Catid(bookmark.getObjectNameFa(), bookmark.getObjectId()).getDescriptionFa());
                break;
            case "Diverjent":
                TextView textView = viewhoder.discription_item;
                DBHelper dBHelper = this.dbHelper;
                textView.setText(dBHelper.getDiverjent_Detail_Data(dBHelper.getDiverjentOfPain(bookmark.getObjectNameFa())).getSourceFa());
                break;
            case "Psychotype":
                StringBuilder sb3 = new StringBuilder();
                if (this.dbHelper.getPsyChoType_Pain_bkmark(bookmark.getObjectId()).getSignsFa() != null) {
                    while (i2 < this.dbHelper.getPsyChoType_Pain_bkmark(bookmark.getObjectId()).getSignsFa().size()) {
                        int i3 = i2 + 1;
                        if (i3 != this.dbHelper.getPsyChoType_Pain_bkmark(bookmark.getObjectId()).getSignsFa().size()) {
                            sb3.append(this.dbHelper.getPsyChoType_Pain_bkmark(bookmark.getObjectId()).getSignsFa().get(i2));
                            sb3.append("\n");
                        } else {
                            sb3.append(this.dbHelper.getPsyChoType_Pain_bkmark(bookmark.getObjectId()).getSignsFa().get(i2));
                        }
                        i2 = i3;
                    }
                }
                viewhoder.discription_item.setText(sb3.toString());
                break;
        }
        viewhoder.card_list_item.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Bkmark_Adapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (Bkmark_Adapter.this.myOnClickListener != null) {
                    if (i != -1) {
                        String methodId2 = bookmark.getMethodId();
                        methodId2.hashCode();
                        switch (methodId2) {
                            case "Disharmony":
                                Bkmark_Adapter bkmark_Adapter = Bkmark_Adapter.this;
                                bkmark_Adapter.openFragment(Disharmony_Detail_Fragment.newInstance(bkmark_Adapter.getPersianMethodName("Ã˜Â¯Ã›Å’Ã˜Â³ Ã™â€¡Ã˜Â§Ã˜Â±Ã™â€¦Ã™Ë†Ã™â€ Ã›Å’/"), bookmark.getObjectId()));
                                break;
                            case "Shortcut":
                                Bkmark_Adapter bkmark_Adapter2 = Bkmark_Adapter.this;
                                bkmark_Adapter2.openFragment(Shortcut_Detail_Fragment.newInstance(bkmark_Adapter2.getPersianMethodName("Ã˜Â´Ã™Ë†Ã˜Â±Ã˜Âª ÃšÂ©Ã˜Â§Ã˜Âª Ã˜Â§ÃšÂ©Ã˜Â³Ã˜ÂªÃ˜Â±Ã˜Â§/"), bookmark.getObjectId()));
                                break;
                            case "Tung":
                                Bkmark_Adapter bkmark_Adapter3 = Bkmark_Adapter.this;
                                bkmark_Adapter3.openFragment(DetailFragment.newInstance(bkmark_Adapter3.dbHelper.getPain_data_Without_Catid(bookmark.getObjectNameFa(), bookmark.getObjectId()).getCatId(), bookmark.getObjectId(), bookmark.getObjectNameFa(), bookmark.getObjectNameFa()));
                                break;
                            case "Diverjent":
                                Bkmark_Adapter.this.openFragment(Diverjent_Detail_Fragment.newInstance(bookmark.getObjectNameFa(), bookmark.getObjectNameEn(), bookmark.getObjectId(), Bkmark_Adapter.this.dbHelper.getDiverjentOfPain_diverId(bookmark.getObjectId())));
                                break;
                            case "Psychotype":
                                Bkmark_Adapter.this.openFragment(Psycho_Pain_Detail_Fragment.newInstance("Ã˜Â³Ã˜Â§Ã›Å’ÃšÂ©Ã™Ë†Ã˜ÂªÃ˜Â§Ã›Å’Ã™Â¾/" + Bkmark_Adapter.this.dbHelper.getPsyChoType(Bkmark_Adapter.this.dbHelper.getPsyChoType_Pain_bkmark(bookmark.getObjectId()).getPId()).getNameFa(), Bkmark_Adapter.this.dbHelper.getPsyChoType_Pain_bkmark(bookmark.getObjectId()).getPId(), bookmark.getObjectId(), bookmark.getObjectNameFa(), bookmark.getObjectNameFa()));
                                break;
                        }
                    }
                }
            }
        });
        viewhoder.img_bkmark_item.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Bkmark_Adapter.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (Bkmark_Adapter.this.myOnClickListener == null || i == -1) {
                    return;
                }
                if (Bkmark_Adapter.this.dbHelper.isBookmarked(bookmark.getObjectId(), bookmark.getMethodId())) {
                    Bkmark_Adapter.this.state_checked_tang = false;
                    viewhoder.img_bkmark_item.setImageDrawable(Bkmark_Adapter.this.this_activity.getResources().getDrawable(R.drawable.ic_bookmark));
                    Bkmark_Adapter.this.dbHelper.setBkmark("0", bookmark.getObjectNameFa(), bookmark.getObjectNameEn(), bookmark.getObjectId(), bookmark.getMethodId());
                    Bkmark_Adapter.this.bookmarkList.remove(bookmark);
                    Bkmark_Adapter.this.myOnClickListener.Pain_Bkmark(Bkmark_Adapter.this.this_activity);
                    return;
                }
                Bkmark_Adapter.this.state_checked_tang = true;
                viewhoder.img_bkmark_item.setImageDrawable(Bkmark_Adapter.this.this_activity.getResources().getDrawable(R.drawable.ic_bookmark_badge));
                Bkmark_Adapter.this.dbHelper.setBkmark("1", bookmark.getObjectNameFa(), bookmark.getObjectNameEn(), bookmark.getObjectId(), bookmark.getMethodId());
                Bkmark_Adapter.this.myOnClickListener.Pain_Bkmark(Bkmark_Adapter.this.this_activity);
            }
        });
    }

    private void showEnglishContent(final viewHoder viewhoder, final int i, final Bookmark bookmark) {
        viewhoder.title_item.setText(bookmark.getObjectNameEn());
        String methodId = bookmark.getMethodId();
        methodId.hashCode();
        int i2 = 0;
        switch (methodId) {
            case "Disharmony":
                StringBuilder sb = new StringBuilder();
                if (this.dbHelper.get_Disharmony_Pains_Id(bookmark.getObjectId()).getPublicSignsEn() != null) {
                    Iterator<String> it = this.dbHelper.get_Disharmony_Pains_Id(bookmark.getObjectId()).getPublicSignsEn().iterator();
                    while (it.hasNext()) {
                        sb.append(it.next() + "\n");
                    }
                }
                viewhoder.discription_item.setText(String.valueOf(sb));
                break;
            case "Shortcut":
                StringBuilder sb2 = new StringBuilder();
                if (this.dbHelper.getShortcutPain_Data(bookmark.getObjectId()).getShortcutDetails() != null) {
                    Iterator<Treatment> it2 = this.dbHelper.getShortcutPain_Data(bookmark.getObjectId()).getShortcutDetails().getAttachmentPoint().iterator();
                    while (it2.hasNext()) {
                        sb2.append(it2.next().getTitle() + "\n");
                    }
                }
                viewhoder.discription_item.setText(String.valueOf(sb2));
                break;
            case "Tung":
                viewhoder.discription_item.setText(this.dbHelper.getPain_data_Without_Catid(bookmark.getObjectNameEn(), bookmark.getObjectId()).getDescriptionEn());
                break;
            case "Diverjent":
                TextView textView = viewhoder.discription_item;
                DBHelper dBHelper = this.dbHelper;
                textView.setText(dBHelper.getDiverjent_Detail_Data(dBHelper.getDiverjentOfPain(bookmark.getObjectNameFa())).getSourceEn());
                break;
            case "Psychotype":
                StringBuilder sb3 = new StringBuilder();
                if (this.dbHelper.getPsyChoType_Pain_bkmark(bookmark.getObjectId()).getSignsEn() != null) {
                    while (i2 < this.dbHelper.getPsyChoType_Pain_bkmark(bookmark.getObjectId()).getSignsEn().size()) {
                        int i3 = i2 + 1;
                        if (i3 != this.dbHelper.getPsyChoType_Pain_bkmark(bookmark.getObjectId()).getSignsEn().size()) {
                            sb3.append(this.dbHelper.getPsyChoType_Pain_bkmark(bookmark.getObjectId()).getSignsEn().get(i2));
                            sb3.append("\n");
                        } else {
                            sb3.append(this.dbHelper.getPsyChoType_Pain_bkmark(bookmark.getObjectId()).getSignsEn().get(i2));
                        }
                        i2 = i3;
                    }
                }
                viewhoder.discription_item.setText(sb3.toString());
                break;
        }
        viewhoder.card_list_item.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Bkmark_Adapter.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (Bkmark_Adapter.this.myOnClickListener != null) {
                    if (i != -1) {
                        String methodId2 = bookmark.getMethodId();
                        methodId2.hashCode();
                        switch (methodId2) {
                            case "Disharmony":
                                Bkmark_Adapter bkmark_Adapter = Bkmark_Adapter.this;
                                bkmark_Adapter.openFragment(Disharmony_Detail_Fragment.newInstance(bkmark_Adapter.getPersianMethodName("Ã˜Â¯Ã›Å’Ã˜Â³ Ã™â€¡Ã˜Â§Ã˜Â±Ã™â€¦Ã™Ë†Ã™â€ Ã›Å’/"), bookmark.getObjectId()));
                                break;
                            case "Shortcut":
                                Bkmark_Adapter bkmark_Adapter2 = Bkmark_Adapter.this;
                                bkmark_Adapter2.openFragment(Shortcut_Detail_Fragment.newInstance(bkmark_Adapter2.getPersianMethodName("Ã˜Â´Ã™Ë†Ã˜Â±Ã˜Âª ÃšÂ©Ã˜Â§Ã˜Âª Ã˜Â§ÃšÂ©Ã˜Â³Ã˜ÂªÃ˜Â±Ã˜Â§/"), bookmark.getObjectId()));
                                break;
                            case "Tung":
                                Bkmark_Adapter bkmark_Adapter3 = Bkmark_Adapter.this;
                                bkmark_Adapter3.openFragment(DetailFragment.newInstance(bkmark_Adapter3.dbHelper.getPain_data_Without_Catid(bookmark.getObjectNameFa(), bookmark.getObjectId()).getCatId(), bookmark.getObjectId(), bookmark.getObjectNameFa(), bookmark.getObjectNameFa()));
                                break;
                            case "Diverjent":
                                Bkmark_Adapter.this.openFragment(Diverjent_Detail_Fragment.newInstance(bookmark.getObjectNameFa(), bookmark.getObjectNameFa(), bookmark.getObjectId(), Bkmark_Adapter.this.dbHelper.getDiverjentOfPain_diverId(bookmark.getObjectId())));
                                break;
                            case "Psychotype":
                                Bkmark_Adapter.this.openFragment(Psycho_Pain_Detail_Fragment.newInstance("Ã˜Â³Ã˜Â§Ã›Å’ÃšÂ©Ã™Ë†Ã˜ÂªÃ˜Â§Ã›Å’Ã™Â¾/" + Bkmark_Adapter.this.dbHelper.getPsyChoType(Bkmark_Adapter.this.dbHelper.getPsyChoType_Pain_bkmark(bookmark.getObjectId()).getPId()).getNameFa(), Bkmark_Adapter.this.dbHelper.getPsyChoType_Pain_bkmark(bookmark.getObjectId()).getPId(), bookmark.getObjectId(), bookmark.getObjectNameFa(), bookmark.getObjectNameFa()));
                                break;
                        }
                    }
                }
            }
        });
        viewhoder.img_bkmark_item.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Bkmark_Adapter.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (Bkmark_Adapter.this.myOnClickListener == null || i == -1) {
                    return;
                }
                if (Bkmark_Adapter.this.dbHelper.isBookmarked(bookmark.getObjectId(), bookmark.getMethodId())) {
                    Bkmark_Adapter.this.state_checked_tang = false;
                    viewhoder.img_bkmark_item.setImageDrawable(Bkmark_Adapter.this.this_activity.getResources().getDrawable(R.drawable.ic_bookmark));
                    Bkmark_Adapter.this.dbHelper.setBkmark("0", bookmark.getObjectNameEn(), bookmark.getObjectNameEn(), bookmark.getObjectId(), bookmark.getMethodId());
                    Bkmark_Adapter.this.bookmarkList.remove(bookmark);
                    Bkmark_Adapter.this.myOnClickListener.Pain_Bkmark(Bkmark_Adapter.this.this_activity);
                    return;
                }
                Bkmark_Adapter.this.state_checked_tang = true;
                viewhoder.img_bkmark_item.setImageDrawable(Bkmark_Adapter.this.this_activity.getResources().getDrawable(R.drawable.ic_bookmark_badge));
                Bkmark_Adapter.this.dbHelper.setBkmark("1", bookmark.getObjectNameEn(), bookmark.getObjectNameEn(), bookmark.getObjectId(), bookmark.getMethodId());
                Bkmark_Adapter.this.myOnClickListener.Pain_Bkmark(Bkmark_Adapter.this.this_activity);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String getPersianMethodName(String str) {
        str.hashCode();
        switch (str) {
            case "Disharmony":
                return "Ã˜Â¯Ã›Å’Ã˜Â³ Ã™â€¡Ã˜Â§Ã˜Â±Ã™â€¦Ã™Ë†Ã™â€ Ã›Å’";
            case "Shortcut":
                return "Ã˜Â´Ã™Ë†Ã˜Â±Ã˜Âª ÃšÂ©Ã˜Â§Ã˜Âª Ã˜Â§ÃšÂ©Ã˜Â³Ã˜ÂªÃ˜Â±Ã˜Â§";
            case "Tung":
                return "Ã˜ÂªÃ˜Â§Ã™â€ ÃšÂ¯";
            case "Diverjent":
                return "Ã˜Â¯Ã˜Â§Ã›Å’Ã™Ë†Ã˜Â±Ã˜Â¬Ã™â€ Ã˜Âª";
            case "Psychotype":
                return "Ã˜Â³Ã˜Â§Ã›Å’ÃšÂ©Ã™Ë†Ã˜ÂªÃ˜Â§Ã›Å’Ã™Â¾";
            default:
                return "";
        }
    }

    class viewHoder extends RecyclerView.ViewHolder {
        private String TAG;
        ImageView blue_img_left;
        ImageView blue_img_right;
        RelativeLayout card_list_item;
        public TextView discription_item;
        ImageView img_bkmark_item;
        public TextView title_item;

        public viewHoder(View view) {
            super(view);
            this.TAG = getClass().getSimpleName();
            this.discription_item = (TextView) view.findViewById(R.id.discription_item);
            this.title_item = (TextView) view.findViewById(R.id.title_item);
            this.card_list_item = (RelativeLayout) view.findViewById(R.id.card_list_item);
            this.blue_img_right = (ImageView) view.findViewById(R.id.blue_img_right);
            this.blue_img_left = (ImageView) view.findViewById(R.id.blue_img_left);
            this.img_bkmark_item = (ImageView) view.findViewById(R.id.img_bkmark_item);
        }
    }

    void Tang_ViewHolder(int i, ViewHolder_Tang viewHolder_Tang) {
        this.category = this.dbHelper.getCategory_data(this.tangPains.get(i).getCatId());
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSansMobile.ttf");
        Typeface typefaceCreateFromAsset2 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansBold.ttf");
        Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSans_Bold.ttf");
        viewHolder_Tang.title_item.setTypeface(typefaceCreateFromAsset2);
        viewHolder_Tang.discription_item.setTypeface(typefaceCreateFromAsset);
        viewHolder_Tang.title_item.setText(this.tangPains.get(i).getTitleEn());
        viewHolder_Tang.discription_item.setText(this.tangPains.get(i).getDescriptionEn());
        viewHolder_Tang.blue_img_right.setVisibility(8);
        viewHolder_Tang.blue_img_left.setVisibility(0);
        RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) viewHolder_Tang.img_bkmark_item.getLayoutParams();
        layoutParams.addRule(11);
        viewHolder_Tang.img_bkmark_item.setLayoutParams(layoutParams);
    }

    void Psycho_ViewHolder(int i, ViewHolder_Psycho viewHolder_Psycho) {
        viewHolder_Psycho.title_item.setText(this.psychoPainList.get(0).getTitleFa());
        StringBuilder sb = new StringBuilder();
        int i2 = 0;
        while (i2 < this.psychoPainList.get(0).getSignsFa().size()) {
            int i3 = i2 + 1;
            if (i3 != this.psychoPainList.get(0).getSignsFa().size()) {
                sb.append(this.psychoPainList.get(0).getSignsFa().get(i2));
                sb.append("\n");
            } else {
                sb.append(this.psychoPainList.get(0).getSignsFa().get(i2));
            }
            i2 = i3;
        }
        viewHolder_Psycho.discription_item.setText(sb);
        Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSansMobile.ttf");
        this.lang.equals("en-US");
    }

    void Diver_ViewHolder(int i, ViewHolder_Diver viewHolder_Diver) {
        viewHolder_Diver.title_item.setText(this.diverjentDetails.get(0).getNameFa());
        viewHolder_Diver.discription_item.setText(this.diverjentDetails.get(0).getNameFa());
        Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSansMobile.ttf");
        this.lang.equals("en-US");
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.bookmarkList.size();
    }

    public class ViewHolder_Psycho extends RecyclerView.ViewHolder {
        private String TAG;
        ImageView blue_img_left;
        ImageView blue_img_right;
        RelativeLayout card_list_item;
        public TextView discription_item;
        ImageView img_bkmark_item;
        public TextView title_item;

        public ViewHolder_Psycho(View view) {
            super(view);
            this.TAG = getClass().getSimpleName();
            this.discription_item = (TextView) view.findViewById(R.id.discription_item);
            this.title_item = (TextView) view.findViewById(R.id.title_item);
            this.card_list_item = (RelativeLayout) view.findViewById(R.id.card_list_item);
            this.blue_img_right = (ImageView) view.findViewById(R.id.blue_img_right);
            this.blue_img_left = (ImageView) view.findViewById(R.id.blue_img_left);
            this.img_bkmark_item = (ImageView) view.findViewById(R.id.img_bkmark_item);
            this.card_list_item.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Bkmark_Adapter.ViewHolder_Psycho.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    int adapterPosition;
                    if (Bkmark_Adapter.this.myOnClickListener == null || (adapterPosition = ViewHolder_Psycho.this.getAdapterPosition()) == -1) {
                        return;
                    }
                    Bkmark_Adapter.this.myOnClickListener.Pain_Normal(Bkmark_Adapter.this.this_activity, adapterPosition, (TangPain) Bkmark_Adapter.this.tangPains.get(adapterPosition));
                }
            });
            this.img_bkmark_item.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Bkmark_Adapter.ViewHolder_Psycho.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    if (Bkmark_Adapter.this.myOnClickListener == null || ViewHolder_Psycho.this.getAdapterPosition() == -1) {
                        return;
                    }
                    if (Bkmark_Adapter.this.state_checked_tang) {
                        Bkmark_Adapter.this.state_checked_tang = false;
                        ViewHolder_Psycho.this.img_bkmark_item.setImageDrawable(Bkmark_Adapter.this.this_activity.getResources().getDrawable(R.drawable.ic_bookmark));
                        Bkmark_Adapter.this.myOnClickListener.Pain_Bkmark(Bkmark_Adapter.this.this_activity);
                    } else {
                        Bkmark_Adapter.this.state_checked_tang = true;
                        ViewHolder_Psycho.this.img_bkmark_item.setImageDrawable(Bkmark_Adapter.this.this_activity.getResources().getDrawable(R.drawable.ic_bookmark_selected));
                        Bkmark_Adapter.this.myOnClickListener.Pain_Bkmark(Bkmark_Adapter.this.this_activity);
                    }
                }
            });
        }
    }

    public class ViewHolder_Diver extends RecyclerView.ViewHolder {
        private String TAG;
        ImageView blue_img_left;
        ImageView blue_img_right;
        RelativeLayout card_list_item;
        public TextView discription_item;
        ImageView img_bkmark_item;
        public TextView title_item;

        public ViewHolder_Diver(View view) {
            super(view);
            this.TAG = getClass().getSimpleName();
            this.discription_item = (TextView) view.findViewById(R.id.discription_item);
            this.title_item = (TextView) view.findViewById(R.id.title_item);
            this.card_list_item = (RelativeLayout) view.findViewById(R.id.card_list_item);
            this.blue_img_right = (ImageView) view.findViewById(R.id.blue_img_right);
            this.blue_img_left = (ImageView) view.findViewById(R.id.blue_img_left);
            this.img_bkmark_item = (ImageView) view.findViewById(R.id.img_bkmark_item);
            this.card_list_item.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Bkmark_Adapter.ViewHolder_Diver.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    int adapterPosition;
                    if (Bkmark_Adapter.this.myOnClickListener == null || (adapterPosition = ViewHolder_Diver.this.getAdapterPosition()) == -1) {
                        return;
                    }
                    Bkmark_Adapter.this.myOnClickListener.Pain_Normal(Bkmark_Adapter.this.this_activity, adapterPosition, (TangPain) Bkmark_Adapter.this.tangPains.get(adapterPosition));
                }
            });
            this.img_bkmark_item.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Bkmark_Adapter.ViewHolder_Diver.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    if (Bkmark_Adapter.this.myOnClickListener == null || ViewHolder_Diver.this.getAdapterPosition() == -1) {
                        return;
                    }
                    if (Bkmark_Adapter.this.state_checked_tang) {
                        Bkmark_Adapter.this.state_checked_tang = false;
                        ViewHolder_Diver.this.img_bkmark_item.setImageDrawable(Bkmark_Adapter.this.this_activity.getResources().getDrawable(R.drawable.ic_bookmark));
                        Bkmark_Adapter.this.myOnClickListener.Pain_Bkmark(Bkmark_Adapter.this.this_activity);
                    } else {
                        Bkmark_Adapter.this.state_checked_tang = true;
                        ViewHolder_Diver.this.img_bkmark_item.setImageDrawable(Bkmark_Adapter.this.this_activity.getResources().getDrawable(R.drawable.ic_bookmark_selected));
                        Bkmark_Adapter.this.myOnClickListener.Pain_Bkmark(Bkmark_Adapter.this.this_activity);
                    }
                }
            });
        }
    }

    public class ViewHolder_Tang extends RecyclerView.ViewHolder {
        private String TAG;
        ImageView blue_img_left;
        ImageView blue_img_right;
        RelativeLayout card_list_item;
        public TextView discription_item;
        ImageView img_bkmark_item;
        public TextView title_item;

        public ViewHolder_Tang(View view) {
            super(view);
            this.TAG = getClass().getSimpleName();
            this.discription_item = (TextView) view.findViewById(R.id.discription_item);
            this.title_item = (TextView) view.findViewById(R.id.title_item);
            this.card_list_item = (RelativeLayout) view.findViewById(R.id.card_list_item);
            this.blue_img_right = (ImageView) view.findViewById(R.id.blue_img_right);
            this.blue_img_left = (ImageView) view.findViewById(R.id.blue_img_left);
            this.img_bkmark_item = (ImageView) view.findViewById(R.id.img_bkmark_item);
            this.card_list_item.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Bkmark_Adapter.ViewHolder_Tang.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    int adapterPosition;
                    if (Bkmark_Adapter.this.myOnClickListener == null || (adapterPosition = ViewHolder_Tang.this.getAdapterPosition()) == -1) {
                        return;
                    }
                    Bkmark_Adapter.this.myOnClickListener.Pain_Normal(Bkmark_Adapter.this.this_activity, adapterPosition, (TangPain) Bkmark_Adapter.this.tangPains.get(adapterPosition));
                }
            });
            this.img_bkmark_item.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Bkmark_Adapter.ViewHolder_Tang.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    if (Bkmark_Adapter.this.myOnClickListener == null || ViewHolder_Tang.this.getAdapterPosition() == -1) {
                        return;
                    }
                    if (Bkmark_Adapter.this.state_checked_tang) {
                        Bkmark_Adapter.this.state_checked_tang = false;
                        ViewHolder_Tang.this.img_bkmark_item.setImageDrawable(Bkmark_Adapter.this.this_activity.getResources().getDrawable(R.drawable.ic_bookmark));
                        Bkmark_Adapter.this.myOnClickListener.Pain_Bkmark(Bkmark_Adapter.this.this_activity);
                    } else {
                        Bkmark_Adapter.this.state_checked_tang = true;
                        ViewHolder_Tang.this.img_bkmark_item.setImageDrawable(Bkmark_Adapter.this.this_activity.getResources().getDrawable(R.drawable.ic_bookmark_selected));
                        Bkmark_Adapter.this.myOnClickListener.Pain_Bkmark(Bkmark_Adapter.this.this_activity);
                    }
                }
            });
        }
    }

    public void openFragment(Fragment fragment) {
        App.getInstance().logEvent("BookmarkFragment openFragment", new String[0]);
        FragmentTransaction fragmentTransactionBeginTransaction = ((AppCompatActivity) this.this_activity).getSupportFragmentManager().beginTransaction();
        fragmentTransactionBeginTransaction.replace(R.id.container, fragment);
        fragmentTransactionBeginTransaction.addToBackStack(fragment + "");
        fragmentTransactionBeginTransaction.commit();
    }
}
