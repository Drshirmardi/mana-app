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
import ir.acupuncture.platform.Model.DataModel.Diverjent.DiverjentPain;
import ir.acupuncture.platform.Model.DataModel.PsychoPain;
import ir.acupuncture.platform.Model.DataModel.Shoutcut_Disharmoni.DisharmonyPain;
import ir.acupuncture.platform.Model.DataModel.Shoutcut_Disharmoni.ShortcutExtraPain;
import ir.acupuncture.platform.Model.DataModel.TangPain;
import ir.acupuncture.platform.Model.DataModel.Treatment;
import ir.acupuncture.platform.database.DBHelper;
import ir.persiscode.subscribebazaar.R;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class Search_Recycler_Adapter extends RecyclerView.Adapter {
    private static final int CATEGORY_ITEM = 0;
    private static final int Disharmony_ITEM = 4;
    private static final int Pain_D_ITEM = 2;
    private static final int ShortCut_ITEM = 3;
    private List<DisharmonyPain> Disharmony_list;
    private List<DiverjentPain> DiverjentPain_list;
    private List<ShortcutExtraPain> ShortCutPain_list;
    String amount_charge;
    private List<TangPain> category_list;
    DBHelper dbHelper;
    private final String lang;
    private MyOnClickListener myOnClickListener;
    Activity this_activity;
    public String TAG = getClass().getSimpleName();
    private List<Object> Object_list = new ArrayList();

    public Search_Recycler_Adapter(Activity activity, List<TangPain> list, ArrayList<DiverjentPain> arrayList, ArrayList<DisharmonyPain> arrayList2, ArrayList<ShortcutExtraPain> arrayList3, String str) {
        this.ShortCutPain_list = new ArrayList();
        this.DiverjentPain_list = new ArrayList();
        this.Disharmony_list = new ArrayList();
        this.category_list = new ArrayList();
        this.this_activity = activity;
        this.category_list = list;
        this.Object_list.addAll(list);
        this.Object_list.addAll(arrayList);
        this.Object_list.addAll(arrayList3);
        this.Object_list.addAll(arrayList2);
        this.ShortCutPain_list = arrayList3;
        this.Disharmony_list = arrayList2;
        this.DiverjentPain_list = arrayList;
        this.lang = str;
        this.dbHelper = new DBHelper(this.this_activity);
    }

    public void setMyOnClickListener(MyOnClickListener myOnClickListener) {
        this.myOnClickListener = myOnClickListener;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        LayoutInflater layoutInflaterFrom = LayoutInflater.from(viewGroup.getContext());
        View viewInflate = (i == 0 || i == 2 || i == 3 || i == 4) ? layoutInflaterFrom.inflate(R.layout.item_search_recycle, viewGroup, false) : null;
        return new ViewHolder_Normal_search(viewInflate);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int i) {
        int itemViewType = getItemViewType(i);
        if (itemViewType == 0) {
            TangPain tangPain = (TangPain) this.Object_list.get(i);
            if (this.dbHelper.getCategory_data(tangPain.getCatId()).getIsPremium().equals("1")) {
                Premium_ViewHolder(i, (ViewHolder_Normal_search) viewHolder);
                return;
            } else {
                if (this.dbHelper.getCategory_data(tangPain.getCatId()).getIsPremium().equals("0")) {
                    Normal_ViewHolder(i, (ViewHolder_Normal_search) viewHolder);
                    return;
                }
                return;
            }
        }
        if (itemViewType == 2) {
            DiverjentPain diverjentPain = (DiverjentPain) this.Object_list.get(i);
            if (diverjentPain.getIsPremium().equals("1")) {
                Premium_Pain_D_ViewHolder(i, (ViewHolder_Normal_search) viewHolder);
                return;
            } else {
                if (diverjentPain.getIsPremium().equals("0")) {
                    Normal_Pain_D_ViewHolder(i, (ViewHolder_Normal_search) viewHolder);
                    return;
                }
                return;
            }
        }
        if (itemViewType == 3) {
            ShortcutExtraPain shortcutExtraPain = (ShortcutExtraPain) this.Object_list.get(i);
            if (shortcutExtraPain.getIsPremium().equals("1")) {
                Premium_ShortCutPain_ViewHolder(i, (ViewHolder_Normal_search) viewHolder);
                return;
            } else {
                if (shortcutExtraPain.getIsPremium().equals("0")) {
                    Normal_ShortCutPain_ViewHolder(i, (ViewHolder_Normal_search) viewHolder);
                    return;
                }
                return;
            }
        }
        if (itemViewType != 4) {
            return;
        }
        DisharmonyPain disharmonyPain = (DisharmonyPain) this.Object_list.get(i);
        if (disharmonyPain.getIsPremium().equals("1")) {
            Premium_Disharmony_ViewHolder(i, (ViewHolder_Normal_search) viewHolder);
        } else if (disharmonyPain.getIsPremium().equals("0")) {
            Normal_Disharmony_ViewHolder(i, (ViewHolder_Normal_search) viewHolder);
        }
    }

    void Premium_ViewHolder(final int i, ViewHolder_Normal_search viewHolder_Normal_search) {
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface typefaceCreateFromAsset2 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSansMobile.ttf");
        Typeface typefaceCreateFromAsset3 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansBold.ttf");
        Typeface typefaceCreateFromAsset4 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSans_Bold.ttf");
        TangPain tangPain = (TangPain) this.Object_list.get(i);
        if (this.lang.equals("fa")) {
            viewHolder_Normal_search.discription_item.setText(tangPain.getDescriptionFa());
            viewHolder_Normal_search.title_item.setText(tangPain.getTitleFa());
            if (Build.VERSION.SDK_INT >= 17) {
                viewHolder_Normal_search.discription_item.setTextDirection(4);
                viewHolder_Normal_search.title_item.setTextDirection(4);
            }
            viewHolder_Normal_search.lock_img_left.setVisibility(0);
            viewHolder_Normal_search.lock_img_right.setVisibility(8);
            viewHolder_Normal_search.blue_img_right.setVisibility(0);
            viewHolder_Normal_search.blue_img_left.setVisibility(8);
            viewHolder_Normal_search.title_item.setTypeface(typefaceCreateFromAsset4);
            viewHolder_Normal_search.discription_item.setTypeface(typefaceCreateFromAsset2);
            viewHolder_Normal_search.title_item.setGravity(GravityCompat.START);
            viewHolder_Normal_search.discription_item.setGravity(GravityCompat.START);
        } else {
            if (Build.VERSION.SDK_INT >= 17) {
                viewHolder_Normal_search.discription_item.setTextDirection(3);
                viewHolder_Normal_search.title_item.setTextDirection(3);
            }
            viewHolder_Normal_search.discription_item.setText(tangPain.getDescriptionEn());
            viewHolder_Normal_search.title_item.setText(tangPain.getTitleEn());
            viewHolder_Normal_search.title_item.setTypeface(typefaceCreateFromAsset3);
            viewHolder_Normal_search.discription_item.setTypeface(typefaceCreateFromAsset);
        }
        viewHolder_Normal_search.card_list_item.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Search_Recycler_Adapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (Search_Recycler_Adapter.this.myOnClickListener == null || i == -1) {
                    return;
                }
                Search_Recycler_Adapter.this.myOnClickListener.Category_Premium(Search_Recycler_Adapter.this.this_activity, i, Search_Recycler_Adapter.this.dbHelper.getCategory_data(((TangPain) Search_Recycler_Adapter.this.category_list.get(i)).getCatId()));
            }
        });
    }

    void Premium_PsychotypeCat_ViewHolder(final int i, ViewHolder_Normal_search viewHolder_Normal_search) {
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface typefaceCreateFromAsset2 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSansMobile.ttf");
        Typeface typefaceCreateFromAsset3 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansBold.ttf");
        Typeface typefaceCreateFromAsset4 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSans_Bold.ttf");
        final PsychoPain psychoPain = (PsychoPain) this.Object_list.get(i);
        if (this.lang.equals("fa")) {
            if (Build.VERSION.SDK_INT >= 17) {
                viewHolder_Normal_search.discription_item.setTextDirection(4);
                viewHolder_Normal_search.title_item.setTextDirection(4);
            }
            viewHolder_Normal_search.lock_img_left.setVisibility(0);
            viewHolder_Normal_search.lock_img_right.setVisibility(8);
            viewHolder_Normal_search.blue_img_right.setVisibility(0);
            viewHolder_Normal_search.blue_img_left.setVisibility(8);
            viewHolder_Normal_search.title_item.setTypeface(typefaceCreateFromAsset4);
            viewHolder_Normal_search.discription_item.setTypeface(typefaceCreateFromAsset2);
            viewHolder_Normal_search.title_item.setGravity(GravityCompat.START);
            viewHolder_Normal_search.discription_item.setGravity(GravityCompat.START);
        } else {
            if (Build.VERSION.SDK_INT >= 17) {
                viewHolder_Normal_search.discription_item.setTextDirection(3);
                viewHolder_Normal_search.title_item.setTextDirection(3);
            }
            StringBuilder sb = new StringBuilder();
            Iterator<String> it = psychoPain.getSignsEn().iterator();
            while (it.hasNext()) {
                sb.append(it.next() + "\n");
            }
            viewHolder_Normal_search.discription_item.setText(sb);
            viewHolder_Normal_search.title_item.setText(psychoPain.getTitleEn());
            viewHolder_Normal_search.title_item.setTypeface(typefaceCreateFromAsset3);
            viewHolder_Normal_search.discription_item.setTypeface(typefaceCreateFromAsset);
        }
        viewHolder_Normal_search.card_list_item.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Search_Recycler_Adapter.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Search_Recycler_Adapter.this.myOnClickListener.PsyChoTypePain_Premium(Search_Recycler_Adapter.this.this_activity, i, psychoPain);
            }
        });
    }

    void Premium_Pain_D_ViewHolder(final int i, ViewHolder_Normal_search viewHolder_Normal_search) {
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface typefaceCreateFromAsset2 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSansMobile.ttf");
        Typeface typefaceCreateFromAsset3 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansBold.ttf");
        Typeface typefaceCreateFromAsset4 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSans_Bold.ttf");
        final DiverjentPain diverjentPain = (DiverjentPain) this.Object_list.get(i);
        if (this.lang.equals("fa")) {
            if (Build.VERSION.SDK_INT >= 17) {
                viewHolder_Normal_search.discription_item.setTextDirection(4);
                viewHolder_Normal_search.title_item.setTextDirection(4);
            }
            if (diverjentPain.getDiverjentDetails() != null) {
                viewHolder_Normal_search.discription_item.setText(diverjentPain.getDiverjentDetails().getSourceFa());
            } else {
                viewHolder_Normal_search.discription_item.setText("");
            }
            viewHolder_Normal_search.title_item.setText(diverjentPain.getNameFa());
            viewHolder_Normal_search.lock_img_left.setVisibility(0);
            viewHolder_Normal_search.lock_img_right.setVisibility(8);
            viewHolder_Normal_search.blue_img_right.setVisibility(0);
            viewHolder_Normal_search.blue_img_left.setVisibility(8);
            viewHolder_Normal_search.title_item.setTypeface(typefaceCreateFromAsset4);
            viewHolder_Normal_search.discription_item.setTypeface(typefaceCreateFromAsset2);
            viewHolder_Normal_search.title_item.setGravity(GravityCompat.START);
            viewHolder_Normal_search.discription_item.setGravity(GravityCompat.START);
        } else {
            if (Build.VERSION.SDK_INT >= 17) {
                viewHolder_Normal_search.discription_item.setTextDirection(3);
                viewHolder_Normal_search.title_item.setTextDirection(3);
            }
            if (diverjentPain.getDiverjentDetails() != null) {
                viewHolder_Normal_search.discription_item.setText(diverjentPain.getDiverjentDetails().getSourceEn());
            } else {
                viewHolder_Normal_search.discription_item.setText("");
            }
            viewHolder_Normal_search.title_item.setText(diverjentPain.getNameEn());
            viewHolder_Normal_search.title_item.setTypeface(typefaceCreateFromAsset3);
            viewHolder_Normal_search.discription_item.setTypeface(typefaceCreateFromAsset);
        }
        viewHolder_Normal_search.card_list_item.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Search_Recycler_Adapter.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Search_Recycler_Adapter.this.myOnClickListener.DiverlentPains_Premium(Search_Recycler_Adapter.this.this_activity, i, diverjentPain);
            }
        });
    }

    void Premium_Disharmony_ViewHolder(final int i, ViewHolder_Normal_search viewHolder_Normal_search) {
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface typefaceCreateFromAsset2 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSansMobile.ttf");
        Typeface typefaceCreateFromAsset3 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansBold.ttf");
        Typeface typefaceCreateFromAsset4 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSans_Bold.ttf");
        final DisharmonyPain disharmonyPain = (DisharmonyPain) this.Object_list.get(i);
        if (this.lang.equals("fa")) {
            if (Build.VERSION.SDK_INT >= 17) {
                viewHolder_Normal_search.discription_item.setTextDirection(4);
                viewHolder_Normal_search.title_item.setTextDirection(4);
            }
            if (disharmonyPain.getPublicSignsFa() != null) {
                StringBuilder sb = new StringBuilder();
                Iterator<String> it = disharmonyPain.getPublicSignsFa().iterator();
                while (it.hasNext()) {
                    sb.append(it.next() + "\n");
                }
                viewHolder_Normal_search.discription_item.setText(String.valueOf(sb));
            } else {
                viewHolder_Normal_search.discription_item.setText("");
            }
            viewHolder_Normal_search.title_item.setText(disharmonyPain.getNameFa());
            viewHolder_Normal_search.lock_img_left.setVisibility(0);
            viewHolder_Normal_search.lock_img_right.setVisibility(8);
            viewHolder_Normal_search.blue_img_right.setVisibility(0);
            viewHolder_Normal_search.blue_img_left.setVisibility(8);
            viewHolder_Normal_search.title_item.setTypeface(typefaceCreateFromAsset4);
            viewHolder_Normal_search.discription_item.setTypeface(typefaceCreateFromAsset2);
            viewHolder_Normal_search.title_item.setGravity(GravityCompat.START);
            viewHolder_Normal_search.discription_item.setGravity(GravityCompat.START);
        } else {
            if (Build.VERSION.SDK_INT >= 17) {
                viewHolder_Normal_search.discription_item.setTextDirection(3);
                viewHolder_Normal_search.title_item.setTextDirection(3);
            }
            if (disharmonyPain.getPublicSignsEn() != null) {
                StringBuilder sb2 = new StringBuilder();
                Iterator<String> it2 = disharmonyPain.getPublicSignsEn().iterator();
                while (it2.hasNext()) {
                    sb2.append(it2.next() + "\n");
                }
                viewHolder_Normal_search.discription_item.setText(String.valueOf(sb2));
            } else {
                viewHolder_Normal_search.discription_item.setText("");
            }
            viewHolder_Normal_search.title_item.setText(disharmonyPain.getNameEn());
            viewHolder_Normal_search.title_item.setTypeface(typefaceCreateFromAsset3);
            viewHolder_Normal_search.discription_item.setTypeface(typefaceCreateFromAsset);
        }
        viewHolder_Normal_search.card_list_item.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Search_Recycler_Adapter.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Search_Recycler_Adapter.this.myOnClickListener.Disharmony_Premium(Search_Recycler_Adapter.this.this_activity, i, disharmonyPain);
            }
        });
    }

    void Premium_ShortCutPain_ViewHolder(final int i, ViewHolder_Normal_search viewHolder_Normal_search) {
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface typefaceCreateFromAsset2 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSansMobile.ttf");
        Typeface typefaceCreateFromAsset3 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansBold.ttf");
        Typeface typefaceCreateFromAsset4 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSans_Bold.ttf");
        final ShortcutExtraPain shortcutExtraPain = (ShortcutExtraPain) this.Object_list.get(i);
        if (this.lang.equals("fa")) {
            if (Build.VERSION.SDK_INT >= 17) {
                viewHolder_Normal_search.discription_item.setTextDirection(4);
                viewHolder_Normal_search.title_item.setTextDirection(4);
            }
            viewHolder_Normal_search.title_item.setText(shortcutExtraPain.getNameFa());
            if (shortcutExtraPain.getShortcutDetails() != null && shortcutExtraPain.getShortcutDetails().getAttachmentPoint() != null) {
                StringBuilder sb = new StringBuilder();
                Iterator<Treatment> it = shortcutExtraPain.getShortcutDetails().getAttachmentPoint().iterator();
                while (it.hasNext()) {
                    sb.append(it.next().getTitle() + "\n");
                }
                viewHolder_Normal_search.discription_item.setText(String.valueOf(sb));
            } else {
                viewHolder_Normal_search.discription_item.setText("");
            }
            viewHolder_Normal_search.lock_img_left.setVisibility(0);
            viewHolder_Normal_search.lock_img_right.setVisibility(8);
            viewHolder_Normal_search.blue_img_right.setVisibility(0);
            viewHolder_Normal_search.blue_img_left.setVisibility(8);
            viewHolder_Normal_search.title_item.setTypeface(typefaceCreateFromAsset4);
            viewHolder_Normal_search.discription_item.setTypeface(typefaceCreateFromAsset2);
            viewHolder_Normal_search.title_item.setGravity(GravityCompat.START);
            viewHolder_Normal_search.discription_item.setGravity(GravityCompat.START);
        } else {
            if (Build.VERSION.SDK_INT >= 17) {
                viewHolder_Normal_search.discription_item.setTextDirection(3);
                viewHolder_Normal_search.title_item.setTextDirection(3);
            }
            viewHolder_Normal_search.title_item.setText(shortcutExtraPain.getNameEn());
            if (shortcutExtraPain.getShortcutDetails() != null && shortcutExtraPain.getShortcutDetails().getAttachmentPoint() != null) {
                StringBuilder sb2 = new StringBuilder();
                Iterator<Treatment> it2 = shortcutExtraPain.getShortcutDetails().getAttachmentPoint().iterator();
                while (it2.hasNext()) {
                    sb2.append(it2.next().getTitle() + "\n");
                }
                viewHolder_Normal_search.discription_item.setText(String.valueOf(sb2));
            } else {
                viewHolder_Normal_search.discription_item.setText("");
            }
            viewHolder_Normal_search.title_item.setTypeface(typefaceCreateFromAsset3);
            viewHolder_Normal_search.discription_item.setTypeface(typefaceCreateFromAsset);
        }
        viewHolder_Normal_search.card_list_item.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Search_Recycler_Adapter.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Search_Recycler_Adapter.this.myOnClickListener.ShortcutPain_Premium(Search_Recycler_Adapter.this.this_activity, i, shortcutExtraPain);
            }
        });
    }

    void Normal_Pain_D_ViewHolder(final int i, ViewHolder_Normal_search viewHolder_Normal_search) {
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface typefaceCreateFromAsset2 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSansMobile.ttf");
        Typeface typefaceCreateFromAsset3 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansBold.ttf");
        Typeface typefaceCreateFromAsset4 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSans_Bold.ttf");
        final DiverjentPain diverjentPain = (DiverjentPain) this.Object_list.get(i);
        if (this.lang.equals("fa")) {
            if (Build.VERSION.SDK_INT >= 17) {
                viewHolder_Normal_search.discription_item.setTextDirection(4);
                viewHolder_Normal_search.title_item.setTextDirection(4);
            }
            viewHolder_Normal_search.title_item.setText(diverjentPain.getNameFa());
            if (diverjentPain.getDiverjentDetails() != null) {
                viewHolder_Normal_search.discription_item.setText(diverjentPain.getDiverjentDetails().getSourceFa());
            } else {
                viewHolder_Normal_search.discription_item.setText("");
            }
            viewHolder_Normal_search.lock_img_left.setVisibility(8);
            viewHolder_Normal_search.lock_img_right.setVisibility(8);
            viewHolder_Normal_search.blue_img_right.setVisibility(0);
            viewHolder_Normal_search.blue_img_left.setVisibility(8);
            viewHolder_Normal_search.title_item.setTypeface(typefaceCreateFromAsset4);
            viewHolder_Normal_search.discription_item.setTypeface(typefaceCreateFromAsset2);
            viewHolder_Normal_search.title_item.setGravity(GravityCompat.START);
            viewHolder_Normal_search.discription_item.setGravity(GravityCompat.START);
        } else {
            if (Build.VERSION.SDK_INT >= 17) {
                viewHolder_Normal_search.discription_item.setTextDirection(3);
                viewHolder_Normal_search.title_item.setTextDirection(3);
            }
            viewHolder_Normal_search.title_item.setText(diverjentPain.getNameEn());
            if (diverjentPain.getDiverjentDetails() != null) {
                viewHolder_Normal_search.discription_item.setText(diverjentPain.getDiverjentDetails().getSourceEn());
            } else {
                viewHolder_Normal_search.discription_item.setText("");
            }
            viewHolder_Normal_search.lock_img_left.setVisibility(8);
            viewHolder_Normal_search.lock_img_right.setVisibility(8);
            viewHolder_Normal_search.blue_img_right.setVisibility(8);
            viewHolder_Normal_search.blue_img_left.setVisibility(0);
            viewHolder_Normal_search.title_item.setTypeface(typefaceCreateFromAsset3);
            viewHolder_Normal_search.discription_item.setTypeface(typefaceCreateFromAsset);
        }
        viewHolder_Normal_search.card_list_item.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Search_Recycler_Adapter.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Search_Recycler_Adapter.this.myOnClickListener.DiverlentPains_Normal(Search_Recycler_Adapter.this.this_activity, i, diverjentPain);
            }
        });
    }

    void Normal_Disharmony_ViewHolder(final int i, ViewHolder_Normal_search viewHolder_Normal_search) {
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface typefaceCreateFromAsset2 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSansMobile.ttf");
        Typeface typefaceCreateFromAsset3 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansBold.ttf");
        Typeface typefaceCreateFromAsset4 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSans_Bold.ttf");
        final DisharmonyPain disharmonyPain = (DisharmonyPain) this.Object_list.get(i);
        if (this.lang.equals("fa")) {
            if (Build.VERSION.SDK_INT >= 17) {
                viewHolder_Normal_search.discription_item.setTextDirection(4);
                viewHolder_Normal_search.title_item.setTextDirection(4);
            }
            viewHolder_Normal_search.title_item.setText(disharmonyPain.getNameFa());
            if (disharmonyPain.getPublicSignsFa() != null) {
                StringBuilder sb = new StringBuilder();
                Iterator<String> it = disharmonyPain.getPublicSignsFa().iterator();
                while (it.hasNext()) {
                    sb.append(it.next() + "\n");
                }
                viewHolder_Normal_search.discription_item.setText(String.valueOf(sb));
            } else {
                viewHolder_Normal_search.discription_item.setText("");
            }
            viewHolder_Normal_search.lock_img_left.setVisibility(8);
            viewHolder_Normal_search.lock_img_right.setVisibility(8);
            viewHolder_Normal_search.blue_img_right.setVisibility(0);
            viewHolder_Normal_search.blue_img_left.setVisibility(8);
            viewHolder_Normal_search.title_item.setTypeface(typefaceCreateFromAsset4);
            viewHolder_Normal_search.discription_item.setTypeface(typefaceCreateFromAsset2);
            viewHolder_Normal_search.title_item.setGravity(GravityCompat.START);
            viewHolder_Normal_search.discription_item.setGravity(GravityCompat.START);
        } else {
            if (Build.VERSION.SDK_INT >= 17) {
                viewHolder_Normal_search.discription_item.setTextDirection(3);
                viewHolder_Normal_search.title_item.setTextDirection(3);
            }
            viewHolder_Normal_search.title_item.setText(disharmonyPain.getNameEn());
            if (disharmonyPain.getPublicSignsEn() != null) {
                StringBuilder sb2 = new StringBuilder();
                Iterator<String> it2 = disharmonyPain.getPublicSignsEn().iterator();
                while (it2.hasNext()) {
                    sb2.append(it2.next() + "\n");
                }
                viewHolder_Normal_search.discription_item.setText(String.valueOf(sb2));
            } else {
                viewHolder_Normal_search.discription_item.setText("");
            }
            viewHolder_Normal_search.lock_img_left.setVisibility(8);
            viewHolder_Normal_search.lock_img_right.setVisibility(8);
            viewHolder_Normal_search.blue_img_right.setVisibility(8);
            viewHolder_Normal_search.blue_img_left.setVisibility(0);
            viewHolder_Normal_search.title_item.setTypeface(typefaceCreateFromAsset3);
            viewHolder_Normal_search.discription_item.setTypeface(typefaceCreateFromAsset);
        }
        viewHolder_Normal_search.card_list_item.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Search_Recycler_Adapter.7
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Search_Recycler_Adapter.this.myOnClickListener.Disharmony_Normal(Search_Recycler_Adapter.this.this_activity, i, disharmonyPain);
            }
        });
    }

    void Normal_ShortCutPain_ViewHolder(final int i, ViewHolder_Normal_search viewHolder_Normal_search) {
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface typefaceCreateFromAsset2 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSansMobile.ttf");
        Typeface typefaceCreateFromAsset3 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansBold.ttf");
        Typeface typefaceCreateFromAsset4 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSans_Bold.ttf");
        final ShortcutExtraPain shortcutExtraPain = (ShortcutExtraPain) this.Object_list.get(i);
        if (this.lang.equals("fa")) {
            if (Build.VERSION.SDK_INT >= 17) {
                viewHolder_Normal_search.discription_item.setTextDirection(4);
                viewHolder_Normal_search.title_item.setTextDirection(4);
            }
            viewHolder_Normal_search.title_item.setText(shortcutExtraPain.getShortcutDetails().getNameFa());
            if (shortcutExtraPain.getShortcutDetails() != null) {
                if (shortcutExtraPain.getShortcutDetails().getAttachmentPoint() != null) {
                    StringBuilder sb = new StringBuilder();
                    Iterator<Treatment> it = shortcutExtraPain.getShortcutDetails().getAttachmentPoint().iterator();
                    while (it.hasNext()) {
                        sb.append(it.next().getTitle() + "\n");
                    }
                    viewHolder_Normal_search.discription_item.setText(String.valueOf(sb));
                } else {
                    viewHolder_Normal_search.discription_item.setText("");
                }
            }
            viewHolder_Normal_search.lock_img_left.setVisibility(8);
            viewHolder_Normal_search.lock_img_right.setVisibility(8);
            viewHolder_Normal_search.blue_img_right.setVisibility(0);
            viewHolder_Normal_search.blue_img_left.setVisibility(8);
            viewHolder_Normal_search.title_item.setTypeface(typefaceCreateFromAsset4);
            viewHolder_Normal_search.discription_item.setTypeface(typefaceCreateFromAsset2);
            viewHolder_Normal_search.title_item.setGravity(GravityCompat.START);
            viewHolder_Normal_search.discription_item.setGravity(GravityCompat.START);
        } else {
            if (Build.VERSION.SDK_INT >= 17) {
                viewHolder_Normal_search.discription_item.setTextDirection(3);
                viewHolder_Normal_search.title_item.setTextDirection(3);
            }
            viewHolder_Normal_search.title_item.setText(shortcutExtraPain.getShortcutDetails().getNameEn());
            if (shortcutExtraPain.getShortcutDetails() != null) {
                if (shortcutExtraPain.getShortcutDetails().getAttachmentPoint() != null) {
                    StringBuilder sb2 = new StringBuilder();
                    Iterator<Treatment> it2 = shortcutExtraPain.getShortcutDetails().getAttachmentPoint().iterator();
                    while (it2.hasNext()) {
                        sb2.append(it2.next().getTitle() + "\n");
                    }
                    viewHolder_Normal_search.discription_item.setText(String.valueOf(sb2));
                } else {
                    viewHolder_Normal_search.discription_item.setText("");
                }
            }
            viewHolder_Normal_search.lock_img_left.setVisibility(8);
            viewHolder_Normal_search.lock_img_right.setVisibility(8);
            viewHolder_Normal_search.blue_img_right.setVisibility(8);
            viewHolder_Normal_search.blue_img_left.setVisibility(0);
            viewHolder_Normal_search.title_item.setTypeface(typefaceCreateFromAsset3);
            viewHolder_Normal_search.discription_item.setTypeface(typefaceCreateFromAsset);
        }
        viewHolder_Normal_search.card_list_item.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Search_Recycler_Adapter.8
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Search_Recycler_Adapter.this.myOnClickListener.ShortcutPain_Normal(Search_Recycler_Adapter.this.this_activity, i, shortcutExtraPain);
            }
        });
    }

    void Normal_ViewHolder(final int i, ViewHolder_Normal_search viewHolder_Normal_search) {
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface typefaceCreateFromAsset2 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSansMobile.ttf");
        Typeface typefaceCreateFromAsset3 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansBold.ttf");
        Typeface typefaceCreateFromAsset4 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSans_Bold.ttf");
        TangPain tangPain = (TangPain) this.Object_list.get(i);
        if (this.lang.equals("fa")) {
            if (Build.VERSION.SDK_INT >= 17) {
                viewHolder_Normal_search.discription_item.setTextDirection(4);
                viewHolder_Normal_search.title_item.setTextDirection(4);
            }
            viewHolder_Normal_search.title_item.setText(tangPain.getTitleFa());
            viewHolder_Normal_search.discription_item.setText(tangPain.getDescriptionFa());
            viewHolder_Normal_search.lock_img_left.setVisibility(8);
            viewHolder_Normal_search.lock_img_right.setVisibility(8);
            viewHolder_Normal_search.blue_img_right.setVisibility(0);
            viewHolder_Normal_search.blue_img_left.setVisibility(8);
            viewHolder_Normal_search.title_item.setTypeface(typefaceCreateFromAsset4);
            viewHolder_Normal_search.discription_item.setTypeface(typefaceCreateFromAsset2);
            viewHolder_Normal_search.title_item.setGravity(GravityCompat.START);
            viewHolder_Normal_search.discription_item.setGravity(GravityCompat.START);
        } else {
            if (Build.VERSION.SDK_INT >= 17) {
                viewHolder_Normal_search.discription_item.setTextDirection(3);
                viewHolder_Normal_search.title_item.setTextDirection(3);
            }
            viewHolder_Normal_search.title_item.setText(tangPain.getTitleEn());
            viewHolder_Normal_search.discription_item.setText(tangPain.getDescriptionEn());
            viewHolder_Normal_search.lock_img_left.setVisibility(8);
            viewHolder_Normal_search.lock_img_right.setVisibility(8);
            viewHolder_Normal_search.blue_img_right.setVisibility(8);
            viewHolder_Normal_search.blue_img_left.setVisibility(0);
            viewHolder_Normal_search.title_item.setTypeface(typefaceCreateFromAsset3);
            viewHolder_Normal_search.discription_item.setTypeface(typefaceCreateFromAsset);
        }
        viewHolder_Normal_search.card_list_item.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Search_Recycler_Adapter.9
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (i != -1) {
                    Search_Recycler_Adapter.this.myOnClickListener.Pain_Normal(Search_Recycler_Adapter.this.this_activity, i, (TangPain) Search_Recycler_Adapter.this.category_list.get(i));
                }
            }
        });
    }

    void Normal_P_Cat_ViewHolder(final int i, ViewHolder_Normal_search viewHolder_Normal_search) {
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansRegular.ttf");
        Typeface typefaceCreateFromAsset2 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSansMobile.ttf");
        Typeface typefaceCreateFromAsset3 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/ProductSansBold.ttf");
        Typeface typefaceCreateFromAsset4 = Typeface.createFromAsset(this.this_activity.getAssets(), "fonts/IRANSans_Bold.ttf");
        final PsychoPain psychoPain = (PsychoPain) this.Object_list.get(i);
        if (this.lang.equals("fa")) {
            if (Build.VERSION.SDK_INT >= 17) {
                viewHolder_Normal_search.discription_item.setTextDirection(4);
                viewHolder_Normal_search.title_item.setTextDirection(4);
            }
            viewHolder_Normal_search.title_item.setText(psychoPain.getTitleFa());
            StringBuilder sb = new StringBuilder();
            Iterator<String> it = psychoPain.getSignsFa().iterator();
            while (it.hasNext()) {
                sb.append(it.next() + "\n");
            }
            viewHolder_Normal_search.discription_item.setText(sb);
            viewHolder_Normal_search.lock_img_left.setVisibility(8);
            viewHolder_Normal_search.lock_img_right.setVisibility(8);
            viewHolder_Normal_search.blue_img_right.setVisibility(0);
            viewHolder_Normal_search.blue_img_left.setVisibility(8);
            viewHolder_Normal_search.title_item.setTypeface(typefaceCreateFromAsset4);
            viewHolder_Normal_search.discription_item.setTypeface(typefaceCreateFromAsset2);
            viewHolder_Normal_search.title_item.setGravity(GravityCompat.START);
            viewHolder_Normal_search.discription_item.setGravity(GravityCompat.START);
        } else {
            if (Build.VERSION.SDK_INT >= 17) {
                viewHolder_Normal_search.discription_item.setTextDirection(3);
                viewHolder_Normal_search.title_item.setTextDirection(3);
            }
            viewHolder_Normal_search.title_item.setText(psychoPain.getTitleEn());
            StringBuilder sb2 = new StringBuilder();
            Iterator<String> it2 = psychoPain.getSignsEn().iterator();
            while (it2.hasNext()) {
                sb2.append(it2.next() + "\n");
            }
            viewHolder_Normal_search.discription_item.setText(sb2);
            viewHolder_Normal_search.lock_img_left.setVisibility(8);
            viewHolder_Normal_search.lock_img_right.setVisibility(8);
            viewHolder_Normal_search.blue_img_right.setVisibility(8);
            viewHolder_Normal_search.blue_img_left.setVisibility(0);
            viewHolder_Normal_search.title_item.setTypeface(typefaceCreateFromAsset3);
            viewHolder_Normal_search.discription_item.setTypeface(typefaceCreateFromAsset);
        }
        viewHolder_Normal_search.card_list_item.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.Adapter.Search_Recycler_Adapter.10
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Search_Recycler_Adapter.this.myOnClickListener.PsyChoTypePain_Normal(Search_Recycler_Adapter.this.this_activity, i, psychoPain);
            }
        });
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.Object_list.size();
    }

    public class ViewHolder_Normal_search extends RecyclerView.ViewHolder {
        private String TAG;
        ImageView blue_img_left;
        ImageView blue_img_right;
        RelativeLayout card_list_item;
        public TextView discription_item;
        ImageView lock_img_left;
        ImageView lock_img_right;
        public TextView title_item;

        public ViewHolder_Normal_search(View view) {
            super(view);
            this.TAG = getClass().getSimpleName();
            this.discription_item = (TextView) view.findViewById(R.id.discription_item);
            this.title_item = (TextView) view.findViewById(R.id.title_item);
            this.card_list_item = (RelativeLayout) view.findViewById(R.id.card_list_item);
            this.blue_img_right = (ImageView) view.findViewById(R.id.blue_img_right);
            this.lock_img_right = (ImageView) view.findViewById(R.id.lock_img_right);
            this.lock_img_left = (ImageView) view.findViewById(R.id.lock_img_left);
            this.blue_img_left = (ImageView) view.findViewById(R.id.blue_img_left);
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemViewType(int i) {
        if (this.Object_list.get(i) instanceof TangPain) {
            return 0;
        }
        if (this.Object_list.get(i) instanceof DisharmonyPain) {
            return 4;
        }
        return this.Object_list.get(i) instanceof ShortcutExtraPain ? 3 : 2;
    }
}
