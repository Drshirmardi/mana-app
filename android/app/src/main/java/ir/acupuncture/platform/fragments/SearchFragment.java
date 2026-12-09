package ir.acupuncture.platform.fragments;

import android.app.Activity;
import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProviders;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import ir.acupuncture.platform.Adapter.Search_Recycler_Adapter;
import ir.acupuncture.platform.App;
import ir.acupuncture.platform.Listener.MyOnClickListener;
import ir.acupuncture.platform.MainActivity;
import ir.acupuncture.platform.Model.Category;
import ir.acupuncture.platform.Model.DataModel.Diverjent.AccessPoint;
import ir.acupuncture.platform.Model.DataModel.Diverjent.DiverjentPain;
import ir.acupuncture.platform.Model.DataModel.Diverjent.FocusPoint;
import ir.acupuncture.platform.Model.DataModel.Diverjent.ReturnPoint;
import ir.acupuncture.platform.Model.DataModel.Method;
import ir.acupuncture.platform.Model.DataModel.PsychoPain;
import ir.acupuncture.platform.Model.DataModel.PsychotypeCat;
import ir.acupuncture.platform.Model.DataModel.Shoutcut_Disharmoni.DisharmonyPain;
import ir.acupuncture.platform.Model.DataModel.Shoutcut_Disharmoni.ShortcutExtraPain;
import ir.acupuncture.platform.Model.DataModel.TangPain;
import ir.acupuncture.platform.Model.DataModel.Treatment;
import ir.acupuncture.platform.ViewModel.MainViewModel;
import ir.acupuncture.platform.database.DBHelper;
import ir.persiscode.subscribebazaar.R;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.StringTokenizer;

/* JADX INFO: loaded from: classes2.dex */
public class SearchFragment extends Fragment implements MyOnClickListener {
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private static final char NEWLINE = '\n';
    private static final String SPACE_SEPARATOR = " ";
    private static final String SPLIT_REGEXP = "\\s+";
    static int count;
    private Search_Recycler_Adapter adapter;
    int count_search = 0;
    private ArrayList<TangPain> datalist = new ArrayList<>();
    private ArrayList<DiverjentPain> datalist_DiverjentPain = new ArrayList<>();
    private ArrayList<ShortcutExtraPain> datalist_ShortCutPain = new ArrayList<>();
    private ArrayList<DisharmonyPain> datalist_disharmony = new ArrayList<>();
    DBHelper dbHelper;
    ImageView img_clear_search;
    ImageView img_search;
    private LinearLayoutManager layoutManager;
    ProgressBar loading;
    private String mParam1;
    private String mParam2;
    private MainViewModel mainViewModel;
    private FrameLayout not_found;
    private FrameLayout nothing;
    private RecyclerView search_recycler;
    TextView txt_first;
    TextView txt_found;
    EditText txt_search;
    private static String[] persianNumbers = {"۰", "۱", "۲", "۳", "۴", "۵", "۶", "۷", "۸", "۹"};
    private static ArrayList<TangPain> filteredList = new ArrayList<>();
    private static ArrayList<DiverjentPain> filteredList_DiverjentPain = new ArrayList<>();
    private static ArrayList<ShortcutExtraPain> filteredList_ShortCutPain = new ArrayList<>();
    private static ArrayList<DisharmonyPain> filteredList_disharmony = new ArrayList<>();

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void Category_Normal(Activity activity, int i, Category category) {
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void Category_Premium(Activity activity, int i, Category category) {
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void Image_click(Context context, int i, ArrayList<String> arrayList, String str) {
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void Image_click_item(Context context, int i, String str) {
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
    public void PsyChoType_Normal(Activity activity, int i, PsychotypeCat psychotypeCat, String str) {
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void PsyChoType_Premium(Activity activity, int i, PsychotypeCat psychotypeCat, String str) {
    }

    public static SearchFragment newInstance(String str, String str2) {
        SearchFragment searchFragment = new SearchFragment();
        Bundle bundle = new Bundle();
        bundle.putString(ARG_PARAM1, str);
        bundle.putString(ARG_PARAM2, str2);
        searchFragment.setArguments(bundle);
        return searchFragment;
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        ((MainActivity) getActivity()).getNav().setVisibility(0);
        ((MainActivity) getActivity()).get_Fram().setVisibility(0);
        if (getArguments() != null) {
            this.mParam1 = getArguments().getString(ARG_PARAM1);
            this.mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        return layoutInflater.inflate(R.layout.fragment_search, viewGroup, false);
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        Log.e("TAG", "onResume: ");
        Load_Recycle_onresume();
        ((MainActivity) getActivity()).getNav().setVisibility(0);
        ((MainActivity) getActivity()).get_Fram().setVisibility(0);
    }

    private void Load_Recycle_onresume() {
        if (count == 4) {
            if (this.txt_search.getText().toString().isEmpty() || this.txt_search.getText().toString().length() == 0) {
                this.nothing.setVisibility(0);
                this.not_found.setVisibility(4);
            } else {
                Log.e("TAG", "Load_Recycle_onresume afterTextChanged: 8");
                this.not_found.setVisibility(0);
                this.nothing.setVisibility(4);
            }
            this.search_recycler.setVisibility(8);
            return;
        }
        Log.e("TAG", "Load_Recycle_onresume:filteredList   " + filteredList.size());
        Log.e("TAG", "Load_Recycle_onresume:filteredList_DiverjentPain    " + filteredList_DiverjentPain.size());
        Log.e("TAG", "Load_Recycle_onresume:filteredList_ShortCutPain    " + filteredList_ShortCutPain.size());
        Log.e("TAG", "Load_Recycle_onresume:filteredList_disharmony    " + filteredList_disharmony.size());
        if (filteredList.size() == 0 && filteredList_DiverjentPain.size() == 0 && filteredList_ShortCutPain.size() == 0 && filteredList_disharmony.size() == 0 && this.txt_search.getText().toString().isEmpty()) {
            if (this.txt_search.getText().toString().isEmpty() || this.txt_search.getText().toString().length() == 0) {
                this.nothing.setVisibility(0);
                this.not_found.setVisibility(4);
            } else {
                Log.e("TAG", "Load_Recycle_onresume afterTextChanged: 7");
                this.not_found.setVisibility(0);
                this.nothing.setVisibility(4);
            }
            this.search_recycler.setVisibility(8);
            return;
        }
        if (filteredList.size() == 0 && filteredList_DiverjentPain.size() == 0 && filteredList_ShortCutPain.size() == 0 && filteredList_disharmony.size() == 0 && !this.txt_search.getText().toString().isEmpty()) {
            if (this.txt_search.getText().toString().isEmpty() || this.txt_search.getText().toString().length() == 0) {
                this.nothing.setVisibility(0);
                this.not_found.setVisibility(4);
            } else {
                Log.e("TAG", "Load_Recycle_onresume afterTextChanged: 6");
                this.not_found.setVisibility(0);
                this.nothing.setVisibility(4);
            }
            this.search_recycler.setVisibility(8);
            return;
        }
        if (filteredList.size() == 0 && filteredList_DiverjentPain.size() == 0 && filteredList_ShortCutPain.size() == 0 && filteredList_disharmony.size() == 0) {
            return;
        }
        this.nothing.setVisibility(4);
        this.not_found.setVisibility(4);
        this.search_recycler.setVisibility(0);
        Search_Recycler_Adapter search_Recycler_Adapter = new Search_Recycler_Adapter(getActivity(), filteredList, filteredList_DiverjentPain, filteredList_disharmony, filteredList_ShortCutPain, this.mainViewModel.GetLanguage_Slcted());
        this.adapter = search_Recycler_Adapter;
        search_Recycler_Adapter.setMyOnClickListener(this);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getActivity());
        this.layoutManager = linearLayoutManager;
        this.search_recycler.setLayoutManager(linearLayoutManager);
        this.search_recycler.setAdapter(this.adapter);
        this.adapter.notifyDataSetChanged();
        this.search_recycler.setNestedScrollingEnabled(false);
    }

    @Override // androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle bundle) {
        super.onViewCreated(view, bundle);
        this.mainViewModel = (MainViewModel) ViewModelProviders.of(this).get(MainViewModel.class);
        App.getInstance().logEvent("SearchFragment onViewCreated", new String[0]);
        this.dbHelper = new DBHelper(getActivity());
        ((MainActivity) getActivity()).getNav().setVisibility(0);
        ((MainActivity) getActivity()).get_Fram().setVisibility(0);
        this.count_search = 0;
        count = 0;
        ProgressBar progressBar = (ProgressBar) view.findViewById(R.id.loading);
        this.loading = progressBar;
        progressBar.setVisibility(4);
        this.search_recycler = (RecyclerView) view.findViewById(R.id.search_recycler);
        this.img_search = (ImageView) view.findViewById(R.id.img_search);
        this.txt_search = (EditText) view.findViewById(R.id.txt_search);
        this.not_found = (FrameLayout) view.findViewById(R.id.not_found);
        this.nothing = (FrameLayout) view.findViewById(R.id.nothing);
        this.txt_found = (TextView) view.findViewById(R.id.txt_found);
        this.txt_first = (TextView) view.findViewById(R.id.txt_first);
        Log.e("TAG", "onViewCreated: " + this.txt_search.getText().toString());
        if (this.txt_search.getText().toString().isEmpty()) {
            Log.e("TAG", "onViewCreated:newArrayList  ");
            filteredList = new ArrayList<>();
            filteredList_disharmony = new ArrayList<>();
            filteredList_DiverjentPain = new ArrayList<>();
            filteredList_ShortCutPain = new ArrayList<>();
            Load_Recycle();
        }
        this.nothing.setVisibility(0);
        ImageView imageView = (ImageView) view.findViewById(R.id.img_clear_search);
        this.img_clear_search = imageView;
        imageView.setOnClickListener(new View.OnClickListener() { // from class: ir.acupuncture.platform.fragments.SearchFragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                SearchFragment.this.txt_search.setText("");
                ArrayList unused = SearchFragment.filteredList = new ArrayList();
                ArrayList unused2 = SearchFragment.filteredList_disharmony = new ArrayList();
                ArrayList unused3 = SearchFragment.filteredList_DiverjentPain = new ArrayList();
                ArrayList unused4 = SearchFragment.filteredList_ShortCutPain = new ArrayList();
                SearchFragment.this.not_found.setVisibility(8);
                SearchFragment.this.search_recycler.setVisibility(8);
            }
        });
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_first);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_found);
        } else {
            this.mainViewModel.Product_Regular(getActivity(), this.txt_first);
            this.mainViewModel.Product_Regular(getActivity(), this.txt_found);
        }
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            addTextListener_Fa();
            RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) this.img_clear_search.getLayoutParams();
            layoutParams.addRule(11);
            this.img_clear_search.setLayoutParams(layoutParams);
            this.mainViewModel.Iransans_Regular(getActivity(), this.txt_search);
            RelativeLayout.LayoutParams layoutParams2 = (RelativeLayout.LayoutParams) this.img_search.getLayoutParams();
            layoutParams2.addRule(9);
            this.img_search.setLayoutParams(layoutParams2);
            this.txt_search.setGravity(21);
            return;
        }
        addTextListener_En();
        this.mainViewModel.Product_Regular(getActivity(), this.txt_search);
        RelativeLayout.LayoutParams layoutParams3 = (RelativeLayout.LayoutParams) this.img_clear_search.getLayoutParams();
        layoutParams3.addRule(9);
        this.img_clear_search.setLayoutParams(layoutParams3);
        RelativeLayout.LayoutParams layoutParams4 = (RelativeLayout.LayoutParams) this.img_search.getLayoutParams();
        layoutParams4.addRule(11);
        this.img_search.setLayoutParams(layoutParams4);
    }

    class LoadData_Async extends AsyncTask<String, Integer, String> {
        String TAG = getClass().getSimpleName();

        LoadData_Async() {
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            super.onPreExecute();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public String doInBackground(String... strArr) {
            SearchFragment.count = 0;
            for (int i = 0; i < SearchFragment.this.dbHelper.getAllMethod(SearchFragment.this.mainViewModel).size(); i++) {
                if (SearchFragment.this.dbHelper.getAllMethod(SearchFragment.this.mainViewModel).get(i).getIsPremium().equals("1")) {
                    SearchFragment.count++;
                    Log.e(this.TAG, "LoadData_Async  doInBackground: for ");
                    if (SearchFragment.this.dbHelper.getAllMethod(SearchFragment.this.mainViewModel).get(i).getNameEn().equals("Tung")) {
                        ArrayList unused = SearchFragment.filteredList = new ArrayList();
                    } else if (SearchFragment.this.dbHelper.getAllMethod(SearchFragment.this.mainViewModel).get(i).getNameEn().equals("Divergent")) {
                        ArrayList unused2 = SearchFragment.filteredList_DiverjentPain = new ArrayList();
                    } else if (SearchFragment.this.dbHelper.getAllMethod(SearchFragment.this.mainViewModel).get(i).getNameEn().equals("Shortcut extra")) {
                        ArrayList unused3 = SearchFragment.filteredList_ShortCutPain = new ArrayList();
                    } else if (SearchFragment.this.dbHelper.getAllMethod(SearchFragment.this.mainViewModel).get(i).getNameEn().equals("Disharmony")) {
                        ArrayList unused4 = SearchFragment.filteredList_disharmony = new ArrayList();
                    }
                }
            }
            return "You are at PostExecute";
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onProgressUpdate(Integer... numArr) {
            super.onProgressUpdate((Object[]) numArr);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(String str) {
            super.onPostExecute(str);
            Log.e(this.TAG, "onPostExecute: getdattaaaa  " + SearchFragment.count);
            SearchFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: ir.acupuncture.platform.fragments.SearchFragment.LoadData_Async.1
                @Override // java.lang.Runnable
                public void run() {
                    SearchFragment.this.loading.setVisibility(8);
                }
            });
            Log.e(this.TAG, "LoadData_Async  onPostExecute: ");
            if (SearchFragment.count != 4) {
                Log.e(this.TAG, "run:filteredList   " + SearchFragment.filteredList.size());
                Log.e(this.TAG, "run:filteredList_DiverjentPain    " + SearchFragment.filteredList_DiverjentPain.size());
                Log.e(this.TAG, "run:filteredList_ShortCutPain    " + SearchFragment.filteredList_ShortCutPain.size());
                Log.e(this.TAG, "run:filteredList_disharmony    " + SearchFragment.filteredList_disharmony.size());
                if (SearchFragment.filteredList.size() != 0 || SearchFragment.filteredList_DiverjentPain.size() != 0 || SearchFragment.filteredList_ShortCutPain.size() != 0 || SearchFragment.filteredList_disharmony.size() != 0 || !SearchFragment.this.txt_search.getText().toString().isEmpty()) {
                    if (SearchFragment.filteredList.size() != 0 || SearchFragment.filteredList_DiverjentPain.size() != 0 || SearchFragment.filteredList_ShortCutPain.size() != 0 || SearchFragment.filteredList_disharmony.size() != 0 || SearchFragment.this.txt_search.getText().toString().isEmpty()) {
                        if (SearchFragment.filteredList.size() == 0 && SearchFragment.filteredList_DiverjentPain.size() == 0 && SearchFragment.filteredList_ShortCutPain.size() == 0 && SearchFragment.filteredList_disharmony.size() == 0) {
                            return;
                        }
                        SearchFragment.this.nothing.setVisibility(4);
                        SearchFragment.this.not_found.setVisibility(4);
                        SearchFragment.this.search_recycler.setVisibility(0);
                        SearchFragment.this.adapter = new Search_Recycler_Adapter(SearchFragment.this.getActivity(), SearchFragment.filteredList, SearchFragment.filteredList_DiverjentPain, SearchFragment.filteredList_disharmony, SearchFragment.filteredList_ShortCutPain, SearchFragment.this.mainViewModel.GetLanguage_Slcted());
                        SearchFragment.this.adapter.setMyOnClickListener(SearchFragment.this);
                        SearchFragment.this.layoutManager = new LinearLayoutManager(SearchFragment.this.getActivity());
                        SearchFragment.this.search_recycler.setLayoutManager(SearchFragment.this.layoutManager);
                        SearchFragment.this.search_recycler.setAdapter(SearchFragment.this.adapter);
                        SearchFragment.this.adapter.notifyDataSetChanged();
                        SearchFragment.this.search_recycler.setNestedScrollingEnabled(false);
                        return;
                    }
                    if (SearchFragment.this.txt_search.getText().toString().isEmpty() || SearchFragment.this.txt_search.getText().toString().length() == 0) {
                        SearchFragment.this.nothing.setVisibility(0);
                        SearchFragment.this.not_found.setVisibility(4);
                        return;
                    } else {
                        Log.e("TAG", "afterTextChanged: 6");
                        SearchFragment.this.not_found.setVisibility(0);
                        SearchFragment.this.nothing.setVisibility(4);
                        return;
                    }
                }
                if (SearchFragment.this.txt_search.getText().toString().isEmpty() || SearchFragment.this.txt_search.getText().toString().length() == 0) {
                    SearchFragment.this.nothing.setVisibility(0);
                    SearchFragment.this.not_found.setVisibility(4);
                } else {
                    Log.e("TAG", "afterTextChanged: 7");
                    SearchFragment.this.not_found.setVisibility(0);
                    SearchFragment.this.nothing.setVisibility(4);
                }
                SearchFragment.this.search_recycler.setVisibility(8);
                return;
            }
            if (SearchFragment.this.txt_search.getText().toString().isEmpty() || SearchFragment.this.txt_search.getText().toString().length() == 0) {
                SearchFragment.this.nothing.setVisibility(0);
                SearchFragment.this.not_found.setVisibility(4);
            } else {
                Log.e("TAG", "afterTextChanged: 8");
                SearchFragment.this.not_found.setVisibility(0);
                SearchFragment.this.nothing.setVisibility(4);
            }
            SearchFragment.this.search_recycler.setVisibility(8);
        }
    }

    class GetDB_Data extends AsyncTask<String, Integer, String> {
        String TAG = getClass().getSimpleName();

        GetDB_Data() {
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            super.onPreExecute();
            Log.d(this.TAG + " PreExceute", "On pre Exceute......");
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public String doInBackground(String... strArr) {
            Log.e(this.TAG, "GetDB_Data  doInBackground: ");
            SearchFragment searchFragment = SearchFragment.this;
            searchFragment.datalist = searchFragment.dbHelper.getAllPain();
            SearchFragment searchFragment2 = SearchFragment.this;
            searchFragment2.datalist_DiverjentPain = searchFragment2.dbHelper.getAll_DiverjentPains();
            SearchFragment searchFragment3 = SearchFragment.this;
            searchFragment3.datalist_disharmony = searchFragment3.dbHelper.getAll_Disharmony_Pains();
            SearchFragment searchFragment4 = SearchFragment.this;
            searchFragment4.datalist_ShortCutPain = searchFragment4.dbHelper.getAll_ShortcutExtra_Pains();
            return "You are at PostExecute";
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onProgressUpdate(Integer... numArr) {
            super.onProgressUpdate((Object[]) numArr);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(String str) {
            super.onPostExecute(str);
            Log.e(this.TAG, "GetDB_Data  onPostExecute: ");
            Log.e(this.TAG, "GetDB_Data:datalist onPostExecute   " + SearchFragment.this.datalist.size());
            Log.e(this.TAG, "GetDB_Data:datalist_DiverjentPain onPostExecute   " + SearchFragment.this.datalist_DiverjentPain.size());
            Log.e(this.TAG, "GetDB_Data:datalist_disharmony  onPostExecute  " + SearchFragment.this.datalist_disharmony.size());
            Log.e(this.TAG, "GetDB_Data:datalist_disharmony   onPostExecute  " + SearchFragment.this.datalist_disharmony.size());
            SearchFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: ir.acupuncture.platform.fragments.SearchFragment.GetDB_Data.1
                @Override // java.lang.Runnable
                public void run() {
                    SearchFragment.this.loading.setVisibility(0);
                }
            });
            SearchFragment.this.count_search = 0;
            SearchFragment.this.new TestAsync().execute(SearchFragment.this.txt_search.getText().toString());
            SearchFragment.this.new TestAsync2().execute(SearchFragment.this.txt_search.getText().toString());
            SearchFragment.this.new TestAsync3().execute(SearchFragment.this.txt_search.getText().toString());
            SearchFragment.this.new TestAsync4().execute(SearchFragment.this.txt_search.getText().toString());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void Load_Recycle() {
        getActivity().runOnUiThread(new Runnable() { // from class: ir.acupuncture.platform.fragments.SearchFragment.2
            @Override // java.lang.Runnable
            public void run() {
                if (SearchFragment.this.count_search != 0) {
                    SearchFragment.this.loading.setVisibility(0);
                } else {
                    SearchFragment.this.loading.setVisibility(8);
                }
            }
        });
        new LoadData_Async().execute(new String[0]);
        ((MainActivity) getActivity()).getNav().setVisibility(0);
        ((MainActivity) getActivity()).get_Fram().setVisibility(0);
    }

    public void addTextListener_Fa() {
        App.getInstance().logEvent("searchfragment addTextListener", new String[0]);
        this.txt_search.addTextChangedListener(new TextWatcher() { // from class: ir.acupuncture.platform.fragments.SearchFragment.3
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                if (editable.length() == 0) {
                    SearchFragment.this.nothing.setVisibility(0);
                    SearchFragment.this.not_found.setVisibility(8);
                    SearchFragment.this.img_clear_search.setVisibility(8);
                    SearchFragment.this.search_recycler.setVisibility(8);
                    return;
                }
                if (SearchFragment.filteredList.size() == 0 || SearchFragment.filteredList_DiverjentPain.size() == 0 || SearchFragment.filteredList_disharmony.size() == 0 || SearchFragment.filteredList_ShortCutPain.size() == 0) {
                    SearchFragment.this.search_recycler.setVisibility(8);
                } else {
                    SearchFragment.this.search_recycler.setVisibility(0);
                    SearchFragment.this.not_found.setVisibility(4);
                }
                Log.e("TAG", "afterTextChanged:txt_search  " + SearchFragment.this.txt_search.getText().toString());
                SearchFragment.this.nothing.setVisibility(4);
                SearchFragment.this.img_clear_search.setVisibility(0);
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
                Log.e("TAG", "onTextChanged:newArrayList   " + charSequence.toString());
                charSequence.toString();
                SearchFragment.this.nothing.setVisibility(4);
                SearchFragment.this.not_found.setVisibility(4);
                ArrayList unused = SearchFragment.filteredList = new ArrayList();
                ArrayList unused2 = SearchFragment.filteredList_disharmony = new ArrayList();
                ArrayList unused3 = SearchFragment.filteredList_DiverjentPain = new ArrayList();
                ArrayList unused4 = SearchFragment.filteredList_ShortCutPain = new ArrayList();
            }
        });
        this.txt_search.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: ir.acupuncture.platform.fragments.SearchFragment.4
            @Override // android.widget.TextView.OnEditorActionListener
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i != 3) {
                    return false;
                }
                if (SearchFragment.this.txt_search.getText().toString().isEmpty()) {
                    SearchFragment.count = 0;
                } else {
                    SearchFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: ir.acupuncture.platform.fragments.SearchFragment.4.1
                        @Override // java.lang.Runnable
                        public void run() {
                            SearchFragment.this.loading.setVisibility(0);
                        }
                    });
                    SearchFragment.count = 0;
                    SearchFragment.this.new GetDB_Data().execute(new String[0]);
                }
                return true;
            }
        });
    }

    public void addTextListener_En() {
        App.getInstance().logEvent("searchfragment addTextListener", new String[0]);
        this.txt_search.addTextChangedListener(new TextWatcher() { // from class: ir.acupuncture.platform.fragments.SearchFragment.5
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                if (SearchFragment.filteredList.size() == 0 || SearchFragment.filteredList_DiverjentPain.size() == 0 || SearchFragment.filteredList_disharmony.size() == 0 || SearchFragment.filteredList_ShortCutPain.size() == 0) {
                    SearchFragment.this.search_recycler.setVisibility(8);
                } else {
                    SearchFragment.this.search_recycler.setVisibility(0);
                    SearchFragment.this.not_found.setVisibility(4);
                }
                Log.e("TAG", "afterTextChanged:txt_search  " + SearchFragment.this.txt_search.getText().toString());
                SearchFragment.this.nothing.setVisibility(4);
                SearchFragment.this.img_clear_search.setVisibility(0);
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
                charSequence.toString();
                SearchFragment.this.nothing.setVisibility(4);
                ArrayList unused = SearchFragment.filteredList = new ArrayList();
                ArrayList unused2 = SearchFragment.filteredList_disharmony = new ArrayList();
                ArrayList unused3 = SearchFragment.filteredList_DiverjentPain = new ArrayList();
                ArrayList unused4 = SearchFragment.filteredList_ShortCutPain = new ArrayList();
            }
        });
        this.txt_search.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: ir.acupuncture.platform.fragments.SearchFragment.6
            @Override // android.widget.TextView.OnEditorActionListener
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i != 3) {
                    return false;
                }
                if (!SearchFragment.this.txt_search.getText().toString().isEmpty()) {
                    SearchFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: ir.acupuncture.platform.fragments.SearchFragment.6.1
                        @Override // java.lang.Runnable
                        public void run() {
                            SearchFragment.this.loading.setVisibility(0);
                        }
                    });
                    SearchFragment.this.new GetDB_Data().execute(new String[0]);
                }
                return true;
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void ShortCutPain_Search_fa(CharSequence charSequence) {
        for (int i = 0; i < this.datalist_ShortCutPain.size(); i++) {
            String nameFa = this.datalist_ShortCutPain.get(i).getShortcutDetails().getNameFa();
            String nameFa2 = this.datalist_ShortCutPain.get(i).getNameFa();
            StringBuilder sb = new StringBuilder();
            if (this.datalist_ShortCutPain.get(i).getShortcutDetails() != null && this.datalist_ShortCutPain.get(i).getShortcutDetails().getAttachmentPoint() != null) {
                Iterator<Treatment> it = this.datalist_ShortCutPain.get(i).getShortcutDetails().getAttachmentPoint().iterator();
                while (it.hasNext()) {
                    sb.append(it.next().getTitle() + "\n");
                }
            }
            String string = sb.toString();
            String nameEn = "";
            String title = (this.datalist_ShortCutPain.get(i).getShortcutDetails() == null || this.datalist_ShortCutPain.get(i).getShortcutDetails().getActiving() == null) ? "" : this.datalist_ShortCutPain.get(i).getShortcutDetails().getActiving().getTitle();
            String title2 = (this.datalist_ShortCutPain.get(i).getShortcutDetails() == null || this.datalist_ShortCutPain.get(i).getShortcutDetails().getCopplePoint() == null) ? "" : this.datalist_ShortCutPain.get(i).getShortcutDetails().getCopplePoint().getTitle();
            String title3 = (this.datalist_ShortCutPain.get(i).getShortcutDetails() == null || this.datalist_ShortCutPain.get(i).getShortcutDetails().getMasterPoint() == null) ? "" : this.datalist_ShortCutPain.get(i).getShortcutDetails().getMasterPoint().getTitle();
            if (this.datalist_ShortCutPain.get(i).getNameFa() != null || this.datalist_ShortCutPain.get(i).getNameEn() != null) {
                this.datalist_ShortCutPain.get(i).getNameFa();
                nameEn = this.datalist_ShortCutPain.get(i).getNameEn();
            }
            if (nameFa2.contains(charSequence) || nameFa.contains(charSequence) || nameEn.contains(charSequence) || string.contains(charSequence) || title.contains(charSequence) || title2.contains(charSequence) || title3.contains(charSequence)) {
                filteredList_ShortCutPain.add(this.datalist_ShortCutPain.get(i));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void DiverPain_Search_fa(CharSequence charSequence) {
        for (int i = 0; i < this.datalist_DiverjentPain.size(); i++) {
            String name = this.datalist_DiverjentPain.get(i).getDiverjentDetails().getName();
            String nameFa = this.datalist_DiverjentPain.get(i).getNameFa();
            if (this.datalist_DiverjentPain.get(i).getDiverjentDetails() != null && this.datalist_DiverjentPain.get(i).getDiverjentDetails().getAccessPoint() != null) {
                Iterator<AccessPoint> it = this.datalist_DiverjentPain.get(i).getDiverjentDetails().getAccessPoint().iterator();
                while (it.hasNext()) {
                    if (it.next().getTitle().contains(charSequence)) {
                        filteredList_DiverjentPain.add(this.datalist_DiverjentPain.get(i));
                    }
                }
            }
            if (this.datalist_DiverjentPain.get(i).getDiverjentDetails() != null && this.datalist_DiverjentPain.get(i).getDiverjentDetails().getReturnPoint() != null) {
                Iterator<ReturnPoint> it2 = this.datalist_DiverjentPain.get(i).getDiverjentDetails().getReturnPoint().iterator();
                while (it2.hasNext()) {
                    if (it2.next().getTitle().contains(charSequence)) {
                        filteredList_DiverjentPain.add(this.datalist_DiverjentPain.get(i));
                    }
                }
            }
            if (this.datalist_DiverjentPain.get(i).getDiverjentDetails() != null && this.datalist_DiverjentPain.get(i).getDiverjentDetails().getFocusPoint() != null) {
                Iterator<FocusPoint> it3 = this.datalist_DiverjentPain.get(i).getDiverjentDetails().getFocusPoint().iterator();
                while (it3.hasNext()) {
                    if (it3.next().getTitle().contains(charSequence)) {
                        filteredList_DiverjentPain.add(this.datalist_DiverjentPain.get(i));
                    }
                }
            }
            if ((this.datalist_DiverjentPain.get(i).getDiverjentDetails() != null ? this.datalist_DiverjentPain.get(i).getDiverjentDetails().getSourceFa() : "").contains(charSequence) || name.contains(charSequence) || nameFa.contains(charSequence)) {
                filteredList_DiverjentPain.add(this.datalist_DiverjentPain.get(i));
            }
        }
    }

    public static String toPersianNumber(String str) {
        String str2 = "";
        if (str.length() == 0) {
            return "";
        }
        int length = str.length();
        for (int i = 0; i < length; i++) {
            char cCharAt = str.charAt(i);
            if ('0' <= cCharAt && cCharAt <= '9') {
                str2 = str2 + persianNumbers[Integer.parseInt(String.valueOf(cCharAt))];
            } else if (cCharAt == 1643) {
                str2 = str2 + (char) 1548;
            } else {
                str2 = str2 + cCharAt;
            }
        }
        return str2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void Category_Search_fa(CharSequence charSequence) {
        for (int i = 0; i < this.datalist.size(); i++) {
            String string = this.datalist.get(i).getTitleFa().toString();
            String string2 = this.datalist.get(i).getDescriptionFa().toString();
            StringBuilder sb = new StringBuilder();
            Iterator<Treatment> it = this.datalist.get(i).getTreatment().iterator();
            while (it.hasNext()) {
                if (it.next().getTitle().contains(charSequence)) {
                    filteredList.add(this.datalist.get(i));
                }
            }
            splitIntoLine(sb.toString(), 15);
            if (string.contains(charSequence) || string2.contains(charSequence)) {
                filteredList.add(this.datalist.get(i));
            }
        }
    }

    class TestAsync extends AsyncTask<String, Integer, String> {
        String TAG = getClass().getSimpleName();

        TestAsync() {
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            super.onPreExecute();
            Log.e(this.TAG + " TestAsync", "On pre Exceute......");
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public String doInBackground(String... strArr) {
            Log.e(this.TAG + " TestAsync", "On doInBackground..." + strArr[0]);
            SearchFragment.this.Category_Search_fa(strArr[0]);
            SearchFragment.this.count_search++;
            return "You are at PostExecute";
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onProgressUpdate(Integer... numArr) {
            super.onProgressUpdate((Object[]) numArr);
            Log.e(this.TAG + " TestAsync", "You are in progress update ... " + numArr[0]);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(String str) {
            super.onPostExecute(str);
            Log.e(this.TAG, "run:filteredList 1 TestAsync  " + SearchFragment.this.count_search);
            Log.e(this.TAG, "run:filteredList_DiverjentPain TestAsync   " + SearchFragment.filteredList_DiverjentPain.size());
            Log.e(this.TAG, "run:filteredList_ShortCutPain  TestAsync  " + SearchFragment.filteredList_ShortCutPain.size());
            Log.e(this.TAG, "run:filteredList_disharmony   TestAsync  " + SearchFragment.filteredList_disharmony.size());
            if (SearchFragment.this.count_search == 4) {
                SearchFragment.this.Load_Recycle();
            }
            Log.e(this.TAG, " TestAsync onPostExecute" + str);
        }
    }

    class TestAsync2 extends AsyncTask<String, Integer, String> {
        String TAG = getClass().getSimpleName();

        TestAsync2() {
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            super.onPreExecute();
            Log.e(this.TAG + " TestAsync", "On pre Exceute......");
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public String doInBackground(String... strArr) {
            Log.e(this.TAG + " TestAsync", "On doInBackground..." + strArr[0]);
            SearchFragment.this.count_search++;
            SearchFragment.this.Disharmony_pain_search_fa(strArr[0]);
            return "You are at PostExecute";
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onProgressUpdate(Integer... numArr) {
            super.onProgressUpdate((Object[]) numArr);
            Log.e(this.TAG + " TestAsync", "You are in progress update ... " + numArr[0]);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(String str) {
            super.onPostExecute(str);
            Log.e(this.TAG, "run:filteredList 2 TestAsync  " + SearchFragment.this.count_search);
            Log.e(this.TAG, "run:filteredList_DiverjentPain TestAsync   " + SearchFragment.filteredList_DiverjentPain.size());
            Log.e(this.TAG, "run:filteredList_ShortCutPain  TestAsync  " + SearchFragment.filteredList_ShortCutPain.size());
            Log.e(this.TAG, "run:filteredList_disharmony   TestAsync  " + SearchFragment.filteredList_disharmony.size());
            if (SearchFragment.this.count_search == 4) {
                SearchFragment.this.Load_Recycle();
            }
            Log.e(this.TAG, " TestAsync onPostExecute" + str);
        }
    }

    class TestAsync3 extends AsyncTask<String, Integer, String> {
        String TAG = getClass().getSimpleName();

        TestAsync3() {
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            super.onPreExecute();
            Log.e(this.TAG + " TestAsync", "On pre Exceute......");
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public String doInBackground(String... strArr) {
            Log.e(this.TAG + " TestAsync", "On doInBackground..." + strArr[0]);
            SearchFragment.this.count_search++;
            SearchFragment.this.DiverPain_Search_fa(strArr[0]);
            return "You are at PostExecute";
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onProgressUpdate(Integer... numArr) {
            super.onProgressUpdate((Object[]) numArr);
            Log.e(this.TAG + " TestAsync", "You are in progress update ... " + numArr[0]);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(String str) {
            super.onPostExecute(str);
            Log.e(this.TAG, "run:filteredList 3 TestAsync  " + SearchFragment.this.count_search);
            Log.e(this.TAG, "run:filteredList_DiverjentPain TestAsync   " + SearchFragment.filteredList_DiverjentPain.size());
            Log.e(this.TAG, "run:filteredList_ShortCutPain  TestAsync  " + SearchFragment.filteredList_ShortCutPain.size());
            Log.e(this.TAG, "run:filteredList_disharmony   TestAsync  " + SearchFragment.filteredList_disharmony.size());
            if (SearchFragment.this.count_search == 4) {
                SearchFragment.this.Load_Recycle();
            }
            Log.e(this.TAG, " TestAsync onPostExecute" + str);
        }
    }

    class TestAsync4 extends AsyncTask<String, Integer, String> {
        String TAG = getClass().getSimpleName();

        TestAsync4() {
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            super.onPreExecute();
            Log.e(this.TAG + " TestAsync", "On pre Exceute......");
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public String doInBackground(String... strArr) {
            Log.e(this.TAG + " TestAsync", "On doInBackground..." + strArr[0]);
            SearchFragment.this.count_search++;
            SearchFragment.this.ShortCutPain_Search_fa(strArr[0]);
            return "You are at PostExecute";
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onProgressUpdate(Integer... numArr) {
            super.onProgressUpdate((Object[]) numArr);
            Log.e(this.TAG + " TestAsync", "You are in progress update ... " + numArr[0]);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(String str) {
            super.onPostExecute(str);
            Log.e(this.TAG, "run:filteredList 4 count_search  " + SearchFragment.this.count_search);
            Log.e(this.TAG, "run:filteredList_DiverjentPain TestAsync   " + SearchFragment.filteredList_DiverjentPain.size());
            Log.e(this.TAG, "run:filteredList_ShortCutPain  TestAsync  " + SearchFragment.filteredList_ShortCutPain.size());
            Log.e(this.TAG, "run:filteredList_disharmony   TestAsync  " + SearchFragment.filteredList_disharmony.size());
            if (SearchFragment.this.count_search == 4) {
                SearchFragment.this.Load_Recycle();
            }
            Log.e(this.TAG, " TestAsync onPostExecute" + str);
        }
    }

    public String[] splitIntoLine(String str, int i) {
        StringTokenizer stringTokenizer = new StringTokenizer(str, SPACE_SEPARATOR);
        StringBuilder sb = new StringBuilder(str.length());
        int length = 0;
        while (stringTokenizer.hasMoreTokens()) {
            String strNextToken = stringTokenizer.nextToken();
            while (strNextToken.length() > i) {
                int i2 = i - length;
                sb.append(strNextToken.substring(0, i2) + "\n");
                strNextToken = strNextToken.substring(i2);
                length = 0;
            }
            if (strNextToken.length() + length > i) {
                sb.append("\n");
                length = 0;
            }
            sb.append(strNextToken + SPACE_SEPARATOR);
            length += strNextToken.length() + 1;
        }
        return sb.toString().split("\n");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void Disharmony_pain_search_fa(CharSequence charSequence) {
        for (int i = 0; i < this.datalist_disharmony.size(); i++) {
            String nameFa = this.datalist_disharmony.get(i).getNameFa();
            StringBuilder sb = new StringBuilder();
            Iterator<String> it = this.datalist_disharmony.get(i).getSpecificSignsFa().iterator();
            while (it.hasNext()) {
                sb.append(it.next() + "\n");
            }
            String strValueOf = String.valueOf(sb);
            StringBuilder sb2 = new StringBuilder();
            if (this.datalist_disharmony.get(i).getTreatment() != null) {
                Iterator<String> it2 = this.datalist_disharmony.get(i).getPublicSignsEn().iterator();
                while (it2.hasNext()) {
                    sb2.append(it2.next() + "\n");
                }
            }
            String strValueOf2 = String.valueOf(sb2);
            StringBuilder sb3 = new StringBuilder();
            if (this.datalist_disharmony.get(i).getTreatment() != null) {
                Iterator<String> it3 = this.datalist_disharmony.get(i).getPublicSignsFa().iterator();
                while (it3.hasNext()) {
                    sb3.append(it3.next() + "\n");
                }
            }
            String strValueOf3 = String.valueOf(sb3);
            StringBuilder sb4 = new StringBuilder();
            if (this.datalist_disharmony.get(i).getTreatment() != null) {
                Iterator<String> it4 = this.datalist_disharmony.get(i).getSpecificSignsEn().iterator();
                while (it4.hasNext()) {
                    sb4.append(it4.next() + "\n");
                }
            }
            String strValueOf4 = String.valueOf(sb4);
            StringBuilder sb5 = new StringBuilder();
            if (this.datalist_disharmony.get(i).getTreatment() != null) {
                Iterator<Treatment> it5 = this.datalist_disharmony.get(i).getTreatment().iterator();
                while (it5.hasNext()) {
                    if (it5.next().getTitle().contains(charSequence)) {
                        filteredList_disharmony.add(this.datalist_disharmony.get(i));
                    }
                }
            }
            String strValueOf5 = String.valueOf(sb5);
            if (nameFa.contains(charSequence) || strValueOf.contains(charSequence) || strValueOf2.contains(charSequence) || strValueOf3.contains(charSequence) || strValueOf4.contains(charSequence) || strValueOf5.contains(charSequence)) {
                filteredList_disharmony.add(this.datalist_disharmony.get(i));
            }
        }
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void Pain_Normal(Activity activity, int i, TangPain tangPain) {
        MainActivity.isbkmark = true;
        openFragment(DetailFragment.newInstance(tangPain.getCatId(), tangPain.getId(), tangPain.getTitleEn(), tangPain.getTitleFa()));
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void ShortcutPain_Normal(Activity activity, int i, ShortcutExtraPain shortcutExtraPain) {
        MainActivity.isbkmark = true;
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            openFragment(Shortcut_Detail_Fragment.newInstance("شورت کات اکسترا/", shortcutExtraPain.getId()));
        } else {
            openFragment(Shortcut_Detail_Fragment.newInstance("ShortcutExtra/", shortcutExtraPain.getId()));
        }
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void Disharmony_Normal(Activity activity, int i, DisharmonyPain disharmonyPain) {
        MainActivity.isbkmark = true;
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            openFragment(Disharmony_Detail_Fragment.newInstance("دیس هارمونی/", disharmonyPain.getId()));
        } else {
            openFragment(Disharmony_Detail_Fragment.newInstance("Disharmony/", disharmonyPain.getId()));
        }
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void DiverlentPains_Normal(Activity activity, int i, DiverjentPain diverjentPain) {
        MainActivity.isbkmark = true;
        openFragment(Diverjent_Detail_Fragment.newInstance(diverjentPain.getNameFa(), diverjentPain.getNameEn(), diverjentPain.getId(), diverjentPain.getDiverjentId()));
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void DiverlentPains_Premium(Activity activity, int i, DiverjentPain diverjentPain) {
        openFragment(Purchase_DiverPain_Fragment.newInstance(diverjentPain));
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void PsyChoTypePain_Normal(Activity activity, int i, PsychoPain psychoPain) {
        if (this.mainViewModel.GetLanguage_Slcted().equals("fa")) {
            openFragment(Psycho_Pain_Detail_Fragment.newInstance("سایکوتایپ/", psychoPain.getPId(), psychoPain.getId(), psychoPain.getTitleEn(), psychoPain.getTitleFa()));
        } else {
            openFragment(Psycho_Pain_Detail_Fragment.newInstance("PsychoType/", psychoPain.getPId(), psychoPain.getId(), psychoPain.getTitleEn(), psychoPain.getTitleFa()));
        }
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void PsyChoTypePain_Premium(Activity activity, int i, PsychoPain psychoPain) {
        openFragment(Purchase_PsychoPain_Fragment.newInstance(psychoPain.getPId(), ""));
    }

    public void openFragment(Fragment fragment) {
        ((MainActivity) getActivity()).getNav().setVisibility(8);
        ((MainActivity) getActivity()).get_Fram().setVisibility(8);
        FragmentTransaction fragmentTransactionBeginTransaction = getActivity().getSupportFragmentManager().beginTransaction();
        fragmentTransactionBeginTransaction.add(R.id.container, fragment);
        fragmentTransactionBeginTransaction.addToBackStack(fragment + "");
        fragmentTransactionBeginTransaction.commit();
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void Disharmony_Premium(Activity activity, int i, DisharmonyPain disharmonyPain) {
        openFragment(Purchase_Disharmony_Fragment.newInstance(disharmonyPain));
    }

    @Override // ir.acupuncture.platform.Listener.MyOnClickListener
    public void ShortcutPain_Premium(Activity activity, int i, ShortcutExtraPain shortcutExtraPain) {
        openFragment(Purchase_ShortCutPain_Fragment.newInstance(shortcutExtraPain));
    }

    private void ShortCutPain_Search_en(CharSequence charSequence) {
        for (int i = 0; i < this.datalist_ShortCutPain.size(); i++) {
            String nameEn = this.datalist_ShortCutPain.get(i).getShortcutDetails().getNameEn();
            String nameEn2 = this.datalist_ShortCutPain.get(i).getNameEn();
            StringBuilder sb = new StringBuilder();
            if (this.datalist_ShortCutPain.get(i).getShortcutDetails() != null && this.datalist_ShortCutPain.get(i).getShortcutDetails().getAttachmentPoint() != null) {
                Iterator<Treatment> it = this.datalist_ShortCutPain.get(i).getShortcutDetails().getAttachmentPoint().iterator();
                while (it.hasNext()) {
                    if (it.next().getTitle().contains(charSequence)) {
                        filteredList_ShortCutPain.add(this.datalist_ShortCutPain.get(i));
                    }
                }
            }
            String string = sb.toString();
            String title = "";
            String title2 = (this.datalist_ShortCutPain.get(i).getShortcutDetails() == null || this.datalist_ShortCutPain.get(i).getShortcutDetails().getActiving() == null) ? "" : this.datalist_ShortCutPain.get(i).getShortcutDetails().getActiving().getTitle();
            String title3 = (this.datalist_ShortCutPain.get(i).getShortcutDetails() == null || this.datalist_ShortCutPain.get(i).getShortcutDetails().getCopplePoint() == null) ? "" : this.datalist_ShortCutPain.get(i).getShortcutDetails().getCopplePoint().getTitle();
            if (this.datalist_ShortCutPain.get(i).getShortcutDetails() != null && this.datalist_ShortCutPain.get(i).getShortcutDetails().getMasterPoint() != null) {
                title = this.datalist_ShortCutPain.get(i).getShortcutDetails().getMasterPoint().getTitle();
            }
            if (nameEn2.contains(charSequence) || nameEn.contains(charSequence) || string.contains(charSequence) || title2.contains(charSequence) || title3.contains(charSequence) || title.contains(charSequence)) {
                filteredList_ShortCutPain.add(this.datalist_ShortCutPain.get(i));
            }
        }
    }

    private void DiverPain_Search_en(CharSequence charSequence) {
        for (int i = 0; i < this.datalist_DiverjentPain.size(); i++) {
            String nameEn = this.datalist_DiverjentPain.get(i).getNameEn();
            StringBuilder sb = new StringBuilder();
            if (this.datalist_DiverjentPain.get(i).getDiverjentDetails() != null && this.datalist_DiverjentPain.get(i).getDiverjentDetails().getAccessPoint() != null) {
                Iterator<AccessPoint> it = this.datalist_DiverjentPain.get(i).getDiverjentDetails().getAccessPoint().iterator();
                while (it.hasNext()) {
                    if (it.next().getTitle().contains(charSequence)) {
                        filteredList_DiverjentPain.add(this.datalist_DiverjentPain.get(i));
                    }
                }
            }
            String strValueOf = String.valueOf(sb);
            StringBuilder sb2 = new StringBuilder();
            if (this.datalist_DiverjentPain.get(i).getDiverjentDetails() != null && this.datalist_DiverjentPain.get(i).getDiverjentDetails().getReturnPoint() != null) {
                Iterator<ReturnPoint> it2 = this.datalist_DiverjentPain.get(i).getDiverjentDetails().getReturnPoint().iterator();
                while (it2.hasNext()) {
                    if (it2.next().getTitle().contains(charSequence)) {
                        filteredList_DiverjentPain.add(this.datalist_DiverjentPain.get(i));
                    }
                }
            }
            String strValueOf2 = String.valueOf(sb2);
            StringBuilder sb3 = new StringBuilder();
            if (this.datalist_DiverjentPain.get(i).getDiverjentDetails() != null && this.datalist_DiverjentPain.get(i).getDiverjentDetails().getFocusPoint() != null) {
                Iterator<FocusPoint> it3 = this.datalist_DiverjentPain.get(i).getDiverjentDetails().getFocusPoint().iterator();
                while (it3.hasNext()) {
                    if (it3.next().getTitle().contains(charSequence)) {
                        filteredList_DiverjentPain.add(this.datalist_DiverjentPain.get(i));
                    }
                }
            }
            String strValueOf3 = String.valueOf(sb3);
            if ((this.datalist_DiverjentPain.get(i).getDiverjentDetails() != null ? this.datalist_DiverjentPain.get(i).getDiverjentDetails().getSourceEn() : "").contains(charSequence) || strValueOf3.contains(charSequence) || strValueOf2.contains(charSequence) || strValueOf.contains(charSequence) || nameEn.contains(charSequence)) {
                filteredList_DiverjentPain.add(this.datalist_DiverjentPain.get(i));
            }
        }
    }

    private void Category_Search_en(CharSequence charSequence) {
        for (int i = 0; i < this.datalist.size(); i++) {
            String string = this.datalist.get(i).getTitleEn().toString();
            String string2 = this.datalist.get(i).getDescriptionEn().toString();
            Iterator<Treatment> it = this.datalist.get(i).getTreatment().iterator();
            while (it.hasNext()) {
                if (it.next().getTitle().contains(charSequence)) {
                    filteredList.add(this.datalist.get(i));
                }
            }
            if (string.contains(charSequence) || string2.contains(charSequence)) {
                filteredList.add(this.datalist.get(i));
            }
        }
    }

    private void Disharmony_pain_search_en(CharSequence charSequence) {
        for (int i = 0; i < this.datalist_disharmony.size(); i++) {
            String nameEn = this.datalist_disharmony.get(i).getNameEn();
            StringBuilder sb = new StringBuilder();
            if (this.datalist_disharmony.get(i).getTreatment() != null) {
                Iterator<String> it = this.datalist_disharmony.get(i).getPublicSignsEn().iterator();
                while (it.hasNext()) {
                    sb.append(it.next() + "\n");
                }
            }
            String strValueOf = String.valueOf(sb);
            StringBuilder sb2 = new StringBuilder();
            if (this.datalist_disharmony.get(i).getTreatment() != null) {
                Iterator<String> it2 = this.datalist_disharmony.get(i).getSpecificSignsEn().iterator();
                while (it2.hasNext()) {
                    sb2.append(it2.next() + "\n");
                }
            }
            String strValueOf2 = String.valueOf(sb2);
            if (this.datalist_disharmony.get(i).getTreatment() != null) {
                Iterator<Treatment> it3 = this.datalist_disharmony.get(i).getTreatment().iterator();
                while (it3.hasNext()) {
                    if (it3.next().getTitle().contains(charSequence)) {
                        filteredList_disharmony.add(this.datalist_disharmony.get(i));
                    }
                }
            }
            if (nameEn.contains(charSequence) || strValueOf.contains(charSequence) || strValueOf2.contains(charSequence)) {
                filteredList_disharmony.add(this.datalist_disharmony.get(i));
            }
        }
    }
}
