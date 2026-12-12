package ir.acupuncture.platform.fragments;
import ir.acupuncture.platform.util.ProtectedImage;

import android.app.Activity;
import android.content.Context;
import android.graphics.Matrix;
import android.graphics.PointF;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProviders;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;
import com.bumptech.glide.Glide;
import com.github.chrisbanes.photoview.PhotoView;
import ir.acupuncture.platform.Adapter.recyclerViewPagerImageIndicator;
import ir.acupuncture.platform.App;
import ir.acupuncture.platform.Listener.MyOnClickListener;
import ir.acupuncture.platform.Model.Category;
import ir.acupuncture.platform.Model.DataModel.Diverjent.DiverjentPain;
import ir.acupuncture.platform.Model.DataModel.Method;
import ir.acupuncture.platform.Model.DataModel.PsychoPain;
import ir.acupuncture.platform.Model.DataModel.PsychotypeCat;
import ir.acupuncture.platform.Model.DataModel.Shoutcut_Disharmoni.DisharmonyPain;
import ir.acupuncture.platform.Model.DataModel.Shoutcut_Disharmoni.ShortcutExtraPain;
import ir.acupuncture.platform.Model.DataModel.TangPain;
import ir.acupuncture.platform.ViewModel.MainViewModel;
import ir.persiscode.subscribebazaar.R;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes2.dex */
public class pictureBrowserFragment extends Fragment implements MyOnClickListener {
    private static final String ARG_IMAGES = "gallery_images";
    private static final String ARG_POSITION = "gallery_position";
    private static final String ARG_TOOLBAR_TITLE = "gallery_toolbar_title";
    private static final String ARG_IMAGE_TITLE = "gallery_image_title";
    static final int DRAG = 1;
    private static final float MAX_ZOOM = 1.0f;
    private static final float MIN_ZOOM = 1.0f;
    static final int NONE = 0;
    static final int ZOOM = 2;
    private ArrayList<String> allImages;
    private Context animeContx;
    ImageView back_gallery;
    TextView child_textView_viewpager;
    private PhotoView image;
    private ViewPager imagePager;
    private recyclerViewPagerImageIndicator indicatorAdapter;
    private RecyclerView indicatorRecycler;
    private MainViewModel mainViewModel;
    Matrix matrix;
    PointF mid;
    int mode;
    float oldDist;
    private ImagesPagerAdapter pagingImages;
    private int position;
    private int previousSelected;
    Matrix savedMatrix;
    PointF start;
    String title_click;
    String title_tlbar;
    TextView txt_title_before;
    private int viewVisibilityController;
    private int viewVisibilitylooper;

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
    public void Image_click(Context context, int i, ArrayList<String> arrayList, String str) {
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

    public pictureBrowserFragment() {
        this.allImages = new ArrayList<>();
        this.position = 0;
        this.previousSelected = -1;
        this.matrix = new Matrix();
        this.savedMatrix = new Matrix();
        this.mode = 0;
        this.start = new PointF();
        this.mid = new PointF();
        this.oldDist = 1.0f;
    }

    public pictureBrowserFragment(ArrayList<String> arrayList, Context context, String str, String str2) {
        this.allImages = new ArrayList<>();
        this.position = 0;
        this.previousSelected = -1;
        this.matrix = new Matrix();
        this.savedMatrix = new Matrix();
        this.mode = 0;
        this.start = new PointF();
        this.mid = new PointF();
        this.oldDist = 1.0f;
        this.allImages = arrayList;
        this.animeContx = context;
        this.title_tlbar = str;
        this.title_click = str2;
    }

    public static pictureBrowserFragment newInstance(ArrayList<String> arrayList, Context context, String str, String str2) {
        return newInstance(arrayList, context, str, str2, 0);
    }

    public static pictureBrowserFragment newInstance(ArrayList<String> arrayList, Context context, String str,
            String str2, int initialPosition) {
        pictureBrowserFragment fragment = new pictureBrowserFragment();
        Bundle args = new Bundle();
        args.putStringArrayList(ARG_IMAGES, arrayList == null ? new ArrayList<String>() : arrayList);
        args.putString(ARG_TOOLBAR_TITLE, str == null ? "" : str);
        args.putString(ARG_IMAGE_TITLE, str2 == null ? "" : str2);
        args.putInt(ARG_POSITION, Math.max(0, initialPosition));
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle args = getArguments();
        if (args != null) {
            this.allImages = args.getStringArrayList(ARG_IMAGES);
            this.title_tlbar = args.getString(ARG_TOOLBAR_TITLE, "");
            this.title_click = args.getString(ARG_IMAGE_TITLE, "");
            this.position = args.getInt(ARG_POSITION, 0);
        }
        if (this.allImages == null) this.allImages = new ArrayList<>();
        this.position = Math.max(0, Math.min(this.position, Math.max(0, this.allImages.size() - 1)));
        if (this.title_tlbar == null) this.title_tlbar = "";
        if (this.title_click == null) this.title_click = "";
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        return layoutInflater.inflate(R.layout.picture_browser, viewGroup, false);
    }

    @Override // androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle bundle) {
        super.onViewCreated(view, bundle);
        this.mainViewModel = (MainViewModel) ViewModelProviders.of(this).get(MainViewModel.class);
        App.getInstance().logEvent("pictureBrowserFragment onViewCreated", new String[0]);
        this.viewVisibilityController = 0;
        this.viewVisibilitylooper = 0;
        this.imagePager = (ViewPager) view.findViewById(R.id.imagePager);
        ImagesPagerAdapter imagesPagerAdapter = new ImagesPagerAdapter();
        this.pagingImages = imagesPagerAdapter;
        this.imagePager.setAdapter(imagesPagerAdapter);
        this.imagePager.setOffscreenPageLimit(3);
        this.imagePager.setCurrentItem(this.position);
        this.back_gallery = (ImageView) view.findViewById(R.id.back_gallery);
        this.child_textView_viewpager = (TextView) view.findViewById(R.id.child_textView_viewpager);
        this.txt_title_before = (TextView) view.findViewById(R.id.txt_title_before);
        this.child_textView_viewpager.setText(this.title_click);
        if (this.title_tlbar.length() > 15) {
            this.txt_title_before.setTextSize(10.0f);
        } else {
            this.txt_title_before.setTextSize(16.0f);
        }
        this.txt_title_before.setText(this.title_tlbar);
        this.back_gallery.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.pictureBrowserFragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                pictureBrowserFragment.this.getActivity().getSupportFragmentManager().popBackStack();
            }
        });
        RecyclerView recyclerView = (RecyclerView) view.findViewById(R.id.indicatorRecycler);
        this.indicatorRecycler = recyclerView;
        recyclerView.hasFixedSize();
        this.indicatorRecycler.setLayoutManager(new GridLayoutManager(getContext(), 1, 0, false));
        recyclerViewPagerImageIndicator recyclerviewpagerimageindicator = new recyclerViewPagerImageIndicator(this.allImages, getContext());
        this.indicatorAdapter = recyclerviewpagerimageindicator;
        recyclerviewpagerimageindicator.setMyOnClickListener(this);
        this.indicatorRecycler.setAdapter(this.indicatorAdapter);
        this.previousSelected = this.position;
        this.indicatorAdapter.notifyDataSetChanged();
        this.indicatorRecycler.scrollToPosition(this.position);
        this.imagePager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() { // from class: ir.acupuncture.platform.fragments.pictureBrowserFragment.2
            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageScrollStateChanged(int i) {
            }

            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageScrolled(int i, float f, int i2) {
            }

            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageSelected(int i) {
                if (pictureBrowserFragment.this.previousSelected != -1) {
                    pictureBrowserFragment.this.previousSelected = i;
                    pictureBrowserFragment.this.indicatorRecycler.getAdapter().notifyDataSetChanged();
                    pictureBrowserFragment.this.indicatorRecycler.scrollToPosition(i);
                } else {
                    pictureBrowserFragment.this.previousSelected = i;
                    pictureBrowserFragment.this.indicatorRecycler.getAdapter().notifyDataSetChanged();
                    pictureBrowserFragment.this.indicatorRecycler.scrollToPosition(i);
                }
            }
        });
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.back_gallery.getLayoutParams();
            layoutParams.addRule(11);
            this.back_gallery.setLayoutParams(layoutParams);
            this.back_gallery.setImageResource(R.drawable.ic_back);
            this.mainViewModel.Iransans_Regular(getActivity(), this.child_textView_viewpager);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_title_before);
            this.txt_title_before.setGravity(GravityCompat.START);
        } else {
            this.mainViewModel.Product_Regular(getActivity(), this.txt_title_before);
            this.mainViewModel.Product_Regular(getActivity(), this.child_textView_viewpager);
            this.back_gallery.setImageResource(R.drawable.ic_back_left);
            RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) this.back_gallery.getLayoutParams();
            layoutParams2.addRule(9);
            this.back_gallery.setLayoutParams(layoutParams2);
        }
        this.indicatorRecycler.setOnTouchListener(new View.OnTouchListener() { // from class: ir.acupuncture.platform.fragments.pictureBrowserFragment.3
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view2, MotionEvent motionEvent) {
                return false;
            }
        });
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void Image_click_item(Context context, int i, String str) {
        if (this.previousSelected != -1) {
            this.previousSelected = i;
            this.indicatorRecycler.getAdapter().notifyDataSetChanged();
        } else {
            this.previousSelected = i;
        }
        this.imagePager.setCurrentItem(i);
    }

    private class ImagesPagerAdapter extends PagerAdapter {
        private ImagesPagerAdapter() {
        }

        @Override // androidx.viewpager.widget.PagerAdapter
        public int getCount() {
            return pictureBrowserFragment.this.allImages.size();
        }

        @Override // androidx.viewpager.widget.PagerAdapter
        public Object instantiateItem(ViewGroup viewGroup, int i) {
            View viewInflate = ((LayoutInflater) viewGroup.getContext().getSystemService("layout_inflater")).inflate(R.layout.picture_browser_pager, (ViewGroup) null);
            pictureBrowserFragment.this.image = (PhotoView) viewInflate.findViewById(R.id.image);
            ViewCompat.setTransitionName(pictureBrowserFragment.this.image, String.valueOf(i) + "picture");
            String str = (String) pictureBrowserFragment.this.allImages.get(i);
            if (!str.isEmpty()) {
                Glide.with(pictureBrowserFragment.this.getActivity()).load(ProtectedImage.source(str)).apply(ProtectedImage.noCache()).placeholder(R.drawable.ic_skeleton).into(pictureBrowserFragment.this.image);
            }
            pictureBrowserFragment.this.image.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.pictureBrowserFragment.ImagesPagerAdapter.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (pictureBrowserFragment.this.indicatorRecycler.getVisibility() == 8) {
                        pictureBrowserFragment.this.indicatorRecycler.setVisibility(0);
                    } else {
                        pictureBrowserFragment.this.indicatorRecycler.setVisibility(8);
                    }
                }
            });
            ((ViewPager) viewGroup).addView(viewInflate);
            return viewInflate;
        }

        @Override // androidx.viewpager.widget.PagerAdapter
        public void destroyItem(ViewGroup viewGroup, int i, Object obj) {
            ((ViewPager) viewGroup).removeView((View) obj);
        }

        @Override // androidx.viewpager.widget.PagerAdapter
        public boolean isViewFromObject(View view, Object obj) {
            return view == ((View) obj);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void visibiling() {
        this.viewVisibilityController = 1;
        final int i = this.viewVisibilitylooper;
        new Handler().postDelayed(new Runnable() { // from class: ir.acupuncture.platform.fragments.pictureBrowserFragment.4
            @Override // java.lang.Runnable
            public void run() {
                if (pictureBrowserFragment.this.viewVisibilitylooper > i) {
                    pictureBrowserFragment.this.visibiling();
                    return;
                }
                pictureBrowserFragment.this.indicatorRecycler.setVisibility(8);
                pictureBrowserFragment.this.viewVisibilityController = 0;
                pictureBrowserFragment.this.viewVisibilitylooper = 0;
            }
        }, 4000L);
    }
}
