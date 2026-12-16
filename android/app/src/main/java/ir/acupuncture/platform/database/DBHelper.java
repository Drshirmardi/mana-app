package ir.acupuncture.platform.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;
import com.google.android.gms.analytics.ecommerce.ProductAction;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import ir.acupuncture.platform.Model.Bookmark;
import ir.acupuncture.platform.Model.Category;
import ir.acupuncture.platform.Model.DataModel.Diverjent.AccessPoint;
import ir.acupuncture.platform.Model.DataModel.Diverjent.DiverjentDetails;
import ir.acupuncture.platform.Model.DataModel.Diverjent.DiverjentPain;
import ir.acupuncture.platform.Model.DataModel.Diverjent.FocusPoint;
import ir.acupuncture.platform.Model.DataModel.Diverjent.ReturnPoint;
import ir.acupuncture.platform.Model.DataModel.Method;
import ir.acupuncture.platform.Model.DataModel.PsychoPain;
import ir.acupuncture.platform.Model.DataModel.PsychotypeCat;
import ir.acupuncture.platform.Model.DataModel.Shoutcut_Disharmoni.DisharmonyPain;
import ir.acupuncture.platform.Model.DataModel.Shoutcut_Disharmoni.ShortcutDetails;
import ir.acupuncture.platform.Model.DataModel.Shoutcut_Disharmoni.ShortcutExtraPain;
import ir.acupuncture.platform.Model.DataModel.TangCat;
import ir.acupuncture.platform.Model.DataModel.TangPain;
import ir.acupuncture.platform.Model.DataModel.Treatment;
import ir.acupuncture.platform.ViewModel.MainViewModel;
import ir.acupuncture.platform.util.SubscriptionAccess;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class DBHelper extends SQLiteOpenHelper {
    private boolean hasPremiumAccess(String sku) {
        return this._context.getSharedPreferences("prefs", 0).getBoolean(sku + "_paid", false)
                || SubscriptionAccess.isActive(this._context);
    }

    private static String legacyPurchaseValue(String value) {
        return value == null ? "" : value;
    }

    private static final String DATABASE_NAME = "records.db";
    private static final int DATABASE_VERSION = 13;
    private static final String KEY_BKMARK = "bkmark";
    private static final String KEY_CAT_ID = "cat_id";
    private static final String KEY_DISCRIP_EN = "discrip_en";
    private static final String KEY_DISCRIP_FA = "discirp_fa";
    private static final String KEY_DIVERJENTPAINS_BKMARK = "bkmark_diver";
    private static final String KEY_DIVERJENTPAINS_DIVERJENTID = "diverid";
    private static final String KEY_DIVERJENTPAINS_ICON = "icon_d";
    private static final String KEY_DIVERJENTPAINS_ID = "id";
    private static final String KEY_DIVERJENTPAINS_ISPREMIUM = "ispremium";
    private static final String KEY_DIVERJENTPAINS_ISPUB = "ispub";
    private static final String KEY_DIVERJENTPAINS_NAMEEN = "nameen";
    private static final String KEY_DIVERJENTPAINS_NAMEFA = "namefa";
    private static final String KEY_DIVERJENTPAINS_PRICE = "price";
    private static final String KEY_DIVERJENTPAINS_SKU = "sku";
    private static final String KEY_DIVERJENTPAINS_detail = "detail_diver";
    private static final String KEY_DIVERJENT_ID = "id";
    private static final String KEY_DIVERJENT_IFPREMIUM = "ispremium";
    private static final String KEY_DIVERJENT_NAMEFA = "namefa";
    private static final String KEY_DIVERJENT_PRICE = "price";
    private static final String KEY_DIVERJENT_PUBLISHED = "ispublish";
    private static final String KEY_DIVERJENT_RETURNPoint = "returnpoint";
    private static final String KEY_DIVERJENT_SKU = "sku";
    private static final String KEY_DIVERJENT_accessPoint = "accesspoint";
    private static final String KEY_DIVERJENT_focusPoint = "focuspoint";
    private static final String KEY_DIVERJENT_icon = "icon";
    private static final String KEY_DIVERJENT_sourceEn = "sourceen";
    private static final String KEY_DIVERJENT_sourceFa = "sourcefa";
    private static final String KEY_ID = "pain_id";
    private static final String KEY_IMAGE = "image_info";
    private static final String KEY_ISPUB = "ispub";
    private static final String KEY_METHOD_DATE = "date_publish";
    private static final String KEY_METHOD_ICON = "icon";
    private static final String KEY_METHOD_ID = "id";
    private static final String KEY_METHOD_ISPREMIUM = "ispremium";
    private static final String KEY_METHOD_ISPUB = "ispublish";
    private static final String KEY_METHOD_MORE_DETAILS_EN = "moredetailsen";
    private static final String KEY_METHOD_MORE_DETAILS_FA = "moredetailsfa";
    private static final String KEY_METHOD_NAMEEN = "nameEn";
    private static final String KEY_METHOD_NAMEFA = "nameFa";
    private static final String KEY_METHOD_PRICE = "price";
    private static final String KEY_METHOD_SKU = "sku";
    private static final String KEY_METHOD_guideEn = "guideEn";
    private static final String KEY_METHOD_guideFa = "guideFa";
    private static final String KEY_PSYCHOPAINS_BKMARK = "bkmark_pain";
    private static final String KEY_PSYCHOPAINS_ID = "id";
    private static final String KEY_PSYCHOPAINS_ISPUBLISH = "ispublish";
    private static final String KEY_PSYCHOPAINS_PID = "pid";
    private static final String KEY_PSYCHOPAINS_SIGNSEN = "signsen";
    private static final String KEY_PSYCHOPAINS_SIGNSFA = "signsfa";
    private static final String KEY_PSYCHOPAINS_TITLEEN = "titleen";
    private static final String KEY_PSYCHOPAINS_TITLEFA = "titlefa";
    private static final String KEY_PSYCHOPAINS_TREATMENT = "treatment";
    private static final String KEY_PSYCHOTYPE_DISCRIPEN = "descriptionen";
    private static final String KEY_PSYCHOTYPE_DISCRIPFA = "descriptionfa";
    private static final String KEY_PSYCHOTYPE_ICON = "icon";
    private static final String KEY_PSYCHOTYPE_ID = "id";
    private static final String KEY_PSYCHOTYPE_ISPREMIUM = "ispremium";
    private static final String KEY_PSYCHOTYPE_ISPUB = "ispublish";
    private static final String KEY_PSYCHOTYPE_NAMEEN = "nameen";
    private static final String KEY_PSYCHOTYPE_NAMEFA = "namefa";
    private static final String KEY_PSYCHOTYPE_OBJECTEN = "objectiveen";
    private static final String KEY_PSYCHOTYPE_OBJECTFA = "objectivefa";
    private static final String KEY_PSYCHOTYPE_PRICE = "price";
    private static final String KEY_PSYCHOTYPE_SKU = "sku";
    private static final String KEY_PSYCHOTYPE_SUBJECTEN = "subjectiveen";
    private static final String KEY_PSYCHOTYPE_SUBJECTFA = "subjectivefa";
    private static final String KEY_TITLE_EN = "title_en";
    private static final String KEY_TITLE_FA = "title_fa";
    private static final String KEY_TREATMENT_EN = "treatment_en";
    private static final String KEY_TREATMENT_FA = "treatment_fa";
    private static final String KEY_TREATMENT_ID = "id";
    private static final String KEY_TREATMENT_IMGURLS = "url_img";
    private static final String KEY_TREATMENT_TITLE = "tite";
    private static final String TABLE_BOOKMARK = "bookmark";
    private static final String TABLE_CATEGORY = "category";
    private static final String TABLE_DISHARMONY = "disharmony";
    private static final String TABLE_DIVERJENT = "diverjent";
    private static final String TABLE_DIVERJENTPAINS = "painsdiverjent";
    private static final String TABLE_METHOD = "method";
    private static final String TABLE_PAIN = "pain";
    private static final String TABLE_PSYCHOPAINS = "psychopains";
    private static final String TABLE_PSYCHOTYPE = "psychotype";
    private static final String TABLE_ShortcutExtra = "shortcutextra";
    private static final String TABLE_ShortcutExtraPain = "shortcutpains";
    private static final String TABLE_TREATMENT = "treatment";
    private static final String TAG = "DBHelper";
    private String KEY_BOOKMARK_ID;
    private String KEY_BOOKMARK_METHOD_ID;
    private String KEY_BOOKMARK_OBJECT_ID;
    private String KEY_BOOKMARK_OBJECT_NAME_EN;
    private String KEY_BOOKMARK_OBJECT_NAME_FA;
    private String KEY_CATEGORY_ID;
    private String KEY_CAT_ICON;
    private String KEY_CAT_IFPREMIUM;
    private String KEY_CAT_NAME_EN;
    private String KEY_CAT_NAME_FA;
    private String KEY_CAT_PRICE;
    private String KEY_CAT_PUBLISHED;
    private String KEY_CAT_SKU;
    private String KEY_Disharmony_ID;
    private String KEY_Disharmony_icon;
    private String KEY_Disharmony_isPremium;
    private String KEY_Disharmony_isPublish;
    private String KEY_Disharmony_nameEn;
    private String KEY_Disharmony_nameFa;
    private String KEY_Disharmony_price;
    private String KEY_Disharmony_publicSignsEn;
    private String KEY_Disharmony_publicSignsFa;
    private String KEY_Disharmony_sku;
    private String KEY_Disharmony_specificSignsEn;
    private String KEY_Disharmony_specificSignsFa;
    private String KEY_Disharmony_treatment;
    private String KEY_ShortcutExtra_ID;
    private String KEY_ShortcutExtra_Pain_ID;
    private String KEY_ShortcutExtra_Pain_detail;
    private String KEY_ShortcutExtra_Pain_icon;
    private String KEY_ShortcutExtra_Pain_isPremium;
    private String KEY_ShortcutExtra_Pain_isPublish;
    private String KEY_ShortcutExtra_Pain_nameEn;
    private String KEY_ShortcutExtra_Pain_nameFa;
    private String KEY_ShortcutExtra_Pain_price;
    private String KEY_ShortcutExtra_Pain_sId;
    private String KEY_ShortcutExtra_Pain_sku;
    private String KEY_ShortcutExtra_activing;
    private String KEY_ShortcutExtra_attachmentPoint;
    private String KEY_ShortcutExtra_copplePoint;
    private String KEY_ShortcutExtra_icon;
    private String KEY_ShortcutExtra_isPremium;
    private String KEY_ShortcutExtra_isPublish;
    private String KEY_ShortcutExtra_masterPoint;
    private String KEY_ShortcutExtra_nameEn;
    private String KEY_ShortcutExtra_nameFa;
    private String KEY_ShortcutExtra_price;
    private String KEY_ShortcutExtra_sku;
    private final Context _context;
    private ArrayList<Treatment> arrayList;
    private ArrayList<AccessPoint> arrayList_AccessPoint;
    private ArrayList<FocusPoint> arrayList_FocusPoint;
    private ArrayList<Treatment> arrayList_MasterPoint;
    private ArrayList<ReturnPoint> arrayList_ReturnPoint;
    private ArrayList<Treatment> arrayList_activing;
    private ArrayList<Treatment> arrayList_attachment;
    private ArrayList<Treatment> arrayList_coppl;
    private List<String> arrayList_obfa;
    private List<String> arrayList_onen;
    private List<String> arrayList_signEn;
    private List<String> arrayList_signEn_pain;
    private List<String> arrayList_signFa;
    private List<String> arrayList_signFa_pain;
    private List<String> arrayList_suben;
    private List<String> arrayList_subfa;
    private List<Treatment> arrayList_treatment;
    private List<Treatment> arrayList_treatment_pain;
    private ShortcutDetails detail_shortcutPain;
    private String skuApp;

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, (SQLiteDatabase.CursorFactory) null, 13);
        this.KEY_CATEGORY_ID = "id_category";
        this.KEY_CAT_NAME_FA = "name_fa";
        this.KEY_CAT_NAME_EN = "name_en";
        this.KEY_CAT_ICON = "cat_icon";
        this.KEY_CAT_IFPREMIUM = "ispremium";
        this.KEY_CAT_SKU = "sku";
        this.KEY_CAT_PRICE = FirebaseAnalytics.Param.PRICE;
        this.KEY_CAT_PUBLISHED = "ispublish";
        this.KEY_BOOKMARK_METHOD_ID = "methodId";
        this.KEY_BOOKMARK_OBJECT_ID = "objectId";
        this.KEY_BOOKMARK_OBJECT_NAME_FA = "objectNameFa";
        this.KEY_BOOKMARK_OBJECT_NAME_EN = "objectNameEn";
        this.KEY_BOOKMARK_ID = "id";
        this.KEY_Disharmony_ID = "id";
        this.KEY_Disharmony_nameFa = "namefa";
        this.KEY_Disharmony_nameEn = "nameen";
        this.KEY_Disharmony_publicSignsFa = "publicsignsfa";
        this.KEY_Disharmony_publicSignsEn = "publicsignsen";
        this.KEY_Disharmony_specificSignsFa = "specificsignsfa";
        this.KEY_Disharmony_specificSignsEn = "specificsignsen";
        this.KEY_Disharmony_treatment = "treatment";
        this.KEY_Disharmony_icon = "icon";
        this.KEY_Disharmony_isPremium = "ispremium";
        this.KEY_Disharmony_price = FirebaseAnalytics.Param.PRICE;
        this.KEY_Disharmony_sku = "sku";
        this.KEY_Disharmony_isPublish = "ispublish";
        this.KEY_ShortcutExtra_ID = "id";
        this.KEY_ShortcutExtra_nameFa = "namefa";
        this.KEY_ShortcutExtra_nameEn = "nameen";
        this.KEY_ShortcutExtra_masterPoint = "masterpoint";
        this.KEY_ShortcutExtra_copplePoint = "copplepoint";
        this.KEY_ShortcutExtra_activing = "activing";
        this.KEY_ShortcutExtra_attachmentPoint = "attachmentpoint";
        this.KEY_ShortcutExtra_icon = "icon";
        this.KEY_ShortcutExtra_isPremium = "ispremium";
        this.KEY_ShortcutExtra_price = FirebaseAnalytics.Param.PRICE;
        this.KEY_ShortcutExtra_sku = "sku";
        this.KEY_ShortcutExtra_isPublish = "ispublish";
        this.KEY_ShortcutExtra_Pain_ID = "id";
        this.KEY_ShortcutExtra_Pain_nameFa = "namefa";
        this.KEY_ShortcutExtra_Pain_nameEn = "nameen";
        this.KEY_ShortcutExtra_Pain_sId = "sid";
        this.KEY_ShortcutExtra_Pain_icon = "icon";
        this.KEY_ShortcutExtra_Pain_isPremium = "ispremium";
        this.KEY_ShortcutExtra_Pain_price = FirebaseAnalytics.Param.PRICE;
        this.KEY_ShortcutExtra_Pain_sku = "sku";
        this.KEY_ShortcutExtra_Pain_isPublish = "ispublish";
        this.KEY_ShortcutExtra_Pain_detail = ProductAction.ACTION_DETAIL;
        this._context = context;
        this.skuApp = context.getSharedPreferences("prefs", 0).getString("sku_app", "");
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onCreate(SQLiteDatabase sQLiteDatabase) {
        createTable_pain(sQLiteDatabase, TABLE_PAIN);
        createTable_Category(sQLiteDatabase, TABLE_CATEGORY);
        createTable_Method(sQLiteDatabase, "method");
        createTable_PsychoPains(sQLiteDatabase, TABLE_PSYCHOPAINS);
        createTable_PsychoType(sQLiteDatabase, TABLE_PSYCHOTYPE);
        createTable_Treatment(sQLiteDatabase, "treatment");
        createTable_Diverjent(sQLiteDatabase, TABLE_DIVERJENT);
        createTable_DiverjentPains(sQLiteDatabase, TABLE_DIVERJENTPAINS);
        createTable_Disharmony(sQLiteDatabase, TABLE_DISHARMONY);
        createTable_ShortcutExtra(sQLiteDatabase, TABLE_ShortcutExtra);
        createTable_ShortcutExtraPain(sQLiteDatabase, TABLE_ShortcutExtraPain);
        createTable_BookMark(sQLiteDatabase, TABLE_BOOKMARK);
    }

    private void createTable_ShortcutExtraPain(SQLiteDatabase sQLiteDatabase, String str) {
        try {
            sQLiteDatabase.execSQL("CREATE TABLE " + str + "(" + this.KEY_ShortcutExtra_Pain_ID + " INTEGER NOT NULL," + this.KEY_ShortcutExtra_Pain_nameFa + " TEXT NOT NULL," + this.KEY_ShortcutExtra_Pain_nameEn + " TEXT NOT NULL," + this.KEY_ShortcutExtra_Pain_sId + " INTEGER NOT NULL," + this.KEY_ShortcutExtra_Pain_icon + " TEXT NOT NULL," + this.KEY_ShortcutExtra_Pain_isPremium + " INTEGER NOT NULL," + this.KEY_ShortcutExtra_Pain_price + " TEXT NOT NULL," + this.KEY_ShortcutExtra_Pain_sku + " TEXT NOT NULL," + this.KEY_ShortcutExtra_Pain_isPublish + " INTEGER NOT NULL," + this.KEY_ShortcutExtra_Pain_detail + " TEXT NOT NULL) ");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void createTable_BookMark(SQLiteDatabase sQLiteDatabase, String str) {
        sQLiteDatabase.execSQL("CREATE TABLE " + str + "(" + this.KEY_BOOKMARK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " + this.KEY_BOOKMARK_OBJECT_ID + " TEXT, " + this.KEY_BOOKMARK_OBJECT_NAME_FA + " TEXT, " + this.KEY_BOOKMARK_OBJECT_NAME_EN + " TEXT, " + this.KEY_BOOKMARK_METHOD_ID + " TEXT) ");
    }

    private void createTable_Category(SQLiteDatabase sQLiteDatabase, String str) {
        sQLiteDatabase.execSQL("CREATE TABLE " + str + "(" + this.KEY_CATEGORY_ID + " INTEGER NOT NULL, " + this.KEY_CAT_NAME_FA + " TEXT, " + this.KEY_CAT_NAME_EN + " TEXT, " + this.KEY_CAT_ICON + " TEXT, " + this.KEY_CAT_IFPREMIUM + " TEXT, " + this.KEY_CAT_SKU + " TEXT, " + this.KEY_CAT_PRICE + " TEXT, " + this.KEY_CAT_PUBLISHED + " TEXT) ");
    }

    private void createTable_Diverjent(SQLiteDatabase sQLiteDatabase, String str) {
        try {
            sQLiteDatabase.execSQL("CREATE TABLE " + str + "(id INTEGER NOT NULL, namefa TEXT NOT NULL, " + KEY_DIVERJENT_sourceFa + " TEXT NOT NULL, " + KEY_DIVERJENT_sourceEn + " TEXT NOT NULL, " + KEY_DIVERJENT_focusPoint + " TEXT NOT NULL, " + KEY_DIVERJENT_RETURNPoint + " TEXT NOT NULL, " + KEY_DIVERJENT_accessPoint + " TEXT NOT NULL, icon TEXT NOT NULL, ispremium TEXT NOT NULL, sku TEXT NOT NULL, " + FirebaseAnalytics.Param.PRICE + " TEXT NOT NULL, ispublish TEXT NOT NULL)");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onUpgrade(SQLiteDatabase sQLiteDatabase, int i, int i2) {
        sQLiteDatabase.execSQL("drop table if exists category");
        sQLiteDatabase.execSQL("drop table if exists pain");
        sQLiteDatabase.execSQL("drop table if exists method");
        sQLiteDatabase.execSQL("drop table if exists psychopains");
        sQLiteDatabase.execSQL("drop table if exists psychotype");
        sQLiteDatabase.execSQL("drop table if exists treatment");
        sQLiteDatabase.execSQL("drop table if exists painsdiverjent");
        sQLiteDatabase.execSQL("drop table if exists diverjent");
        sQLiteDatabase.execSQL("drop table if exists disharmony");
        sQLiteDatabase.execSQL("drop table if exists shortcutextra");
        sQLiteDatabase.execSQL("drop table if exists bookmark");
        onCreate(sQLiteDatabase);
    }

    private void createTable_pain(SQLiteDatabase sQLiteDatabase, String str) {
        sQLiteDatabase.execSQL("CREATE TABLE " + str + "(" + KEY_ID + " INTEGER NOT NULL," + KEY_CAT_ID + " TEXT NOT NULL," + KEY_TITLE_FA + " TEXT NOT NULL," + KEY_TITLE_EN + " TEXT NOT NULL," + KEY_DISCRIP_FA + " TEXT NOT NULL," + KEY_DISCRIP_EN + " TEXT NOT NULL," + KEY_TREATMENT_FA + " TEXT NOT NULL," + KEY_TREATMENT_EN + " TEXT NOT NULL," + KEY_IMAGE + " TEXT NOT NULL,ispub TEXT NOT NULL," + KEY_BKMARK + " BOOLEAN )");
    }

    private void createTable_DiverjentPains(SQLiteDatabase sQLiteDatabase, String str) {
        try {
            sQLiteDatabase.execSQL("CREATE TABLE " + str + " (id INTEGER NOT NULL,namefa TEXT NOT NULL,nameen TEXT NOT NULL," + KEY_DIVERJENTPAINS_DIVERJENTID + " TEXT NOT NULL," + KEY_DIVERJENTPAINS_ICON + " TEXT NOT NULL,ispremium TEXT NOT NULL," + FirebaseAnalytics.Param.PRICE + " TEXT NOT NULL,sku TEXT NOT NULL,ispub TEXT NOT NULL," + KEY_DIVERJENTPAINS_detail + " TEXT," + KEY_DIVERJENTPAINS_BKMARK + " BOOLEAN )");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void createTable_Disharmony(SQLiteDatabase sQLiteDatabase, String str) {
        try {
            sQLiteDatabase.execSQL("CREATE TABLE " + str + " (" + this.KEY_Disharmony_ID + " INTEGER NOT NULL," + this.KEY_Disharmony_nameFa + " TEXT NOT NULL," + this.KEY_Disharmony_nameEn + " TEXT NOT NULL," + this.KEY_Disharmony_publicSignsFa + " TEXT NOT NULL," + this.KEY_Disharmony_publicSignsEn + " TEXT NOT NULL," + this.KEY_Disharmony_specificSignsFa + " TEXT NOT NULL," + this.KEY_Disharmony_specificSignsEn + " TEXT NOT NULL," + this.KEY_Disharmony_treatment + " TEXT NOT NULL," + this.KEY_Disharmony_icon + " TEXT NOT NULL," + this.KEY_Disharmony_isPremium + " INTEGER NOT NULL," + this.KEY_Disharmony_price + " TEXT NOT NULL," + this.KEY_Disharmony_sku + " TEXT NOT NULL," + this.KEY_Disharmony_isPublish + " INTEGER NOT NULL)");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void createTable_ShortcutExtra(SQLiteDatabase sQLiteDatabase, String str) {
        try {
            sQLiteDatabase.execSQL("CREATE TABLE " + str + " (" + this.KEY_ShortcutExtra_ID + " INTEGER NOT NULL," + this.KEY_ShortcutExtra_nameFa + " TEXT NOT NULL," + this.KEY_ShortcutExtra_nameEn + " TEXT NOT NULL," + this.KEY_ShortcutExtra_masterPoint + " TEXT NOT NULL," + this.KEY_ShortcutExtra_copplePoint + " TEXT NOT NULL," + this.KEY_ShortcutExtra_activing + " TEXT NOT NULL," + this.KEY_ShortcutExtra_attachmentPoint + " TEXT NOT NULL," + this.KEY_ShortcutExtra_icon + " TEXT NOT NULL," + this.KEY_ShortcutExtra_isPremium + " INTEGER NOT NULL," + this.KEY_ShortcutExtra_price + " TEXT NOT NULL," + this.KEY_ShortcutExtra_sku + " TEXT NOT NULL," + this.KEY_ShortcutExtra_isPublish + " INTEGER NOT NULL)");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void createTable_Method(SQLiteDatabase sQLiteDatabase, String str) {
        sQLiteDatabase.execSQL("CREATE TABLE " + str + " (id INTEGER NOT NULL," + KEY_METHOD_NAMEFA + " TEXT NOT NULL, " + KEY_METHOD_NAMEEN + " TEXT NOT NULL, " + KEY_METHOD_DATE + " TEXT NOT NULL, " + KEY_METHOD_guideFa + " TEXT NOT NULL, " + KEY_METHOD_guideEn + " TEXT NOT NULL, icon TEXT NOT NULL, ispremium INTEGER NOT NULL, " + FirebaseAnalytics.Param.PRICE + " TEXT NOT NULL, sku TEXT NOT NULL, ispublish INTEGER NOT NULL," + KEY_METHOD_MORE_DETAILS_FA + " TEXT NOT NULL," + KEY_METHOD_MORE_DETAILS_EN + " TEXT NOT NULL)");
    }

    private void createTable_PsychoPains(SQLiteDatabase sQLiteDatabase, String str) {
        try {
            sQLiteDatabase.execSQL("CREATE TABLE " + str + " (id INTEGER NOT NULL," + KEY_PSYCHOPAINS_PID + "  INTEGER NOT NULL," + KEY_PSYCHOPAINS_TITLEFA + " TEXT NOT NULL," + KEY_PSYCHOPAINS_TITLEEN + " TEXT NOT NULL," + KEY_PSYCHOPAINS_SIGNSFA + " TEXT NOT NULL," + KEY_PSYCHOPAINS_SIGNSEN + " TEXT NOT NULL,treatment TEXT NOT NULL,ispublish INTEGER NOT NULL," + KEY_PSYCHOPAINS_BKMARK + " BOOLEAN )");
        } catch (SQLiteException unused) {
        }
    }

    private void createTable_PsychoType(SQLiteDatabase sQLiteDatabase, String str) {
        sQLiteDatabase.execSQL("CREATE TABLE " + str + "(id INTEGER NOT NULL,namefa  TEXT NOT NULL,nameen TEXT NOT NULL," + KEY_PSYCHOTYPE_DISCRIPFA + " TEXT NOT NULL," + KEY_PSYCHOTYPE_DISCRIPEN + " TEXT NOT NULL," + KEY_PSYCHOTYPE_SUBJECTFA + " TEXT NOT NULL," + KEY_PSYCHOTYPE_SUBJECTEN + " TEXT NOT NULL," + KEY_PSYCHOTYPE_OBJECTFA + " TEXT NOT NULL," + KEY_PSYCHOTYPE_OBJECTEN + " TEXT NOT NULL,icon TEXT NOT NULL,ispremium INTEGER NOT NULL," + FirebaseAnalytics.Param.PRICE + " TEXT NOT NULL,sku TEXT NOT NULL,ispublish INTEGER NOT NULL)");
    }

    private void createTable_Treatment(SQLiteDatabase sQLiteDatabase, String str) {
        try {
            sQLiteDatabase.execSQL("CREATE TABLE " + str + "(id INTEGER NOT NULL," + KEY_TREATMENT_TITLE + "  TEXT NOT NULL," + KEY_TREATMENT_IMGURLS + " TEXT NOT NULL)");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void AddDiverjent(DiverjentDetails diverjentDetails) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        Gson gson = new Gson();
        String json = gson.toJson(diverjentDetails.getFocusPoint());
        String json2 = gson.toJson(diverjentDetails.getAccessPoint());
        String json3 = gson.toJson(diverjentDetails.getReturnPoint());
        contentValues.put("id", diverjentDetails.getId());
        contentValues.put("namefa", diverjentDetails.getName());
        contentValues.put(KEY_DIVERJENT_sourceFa, diverjentDetails.getSourceFa());
        contentValues.put(KEY_DIVERJENT_sourceEn, diverjentDetails.getSourceEn());
        contentValues.put(KEY_DIVERJENT_focusPoint, json);
        contentValues.put(KEY_DIVERJENT_RETURNPoint, json3);
        contentValues.put(KEY_DIVERJENT_accessPoint, json2);
        contentValues.put("icon", diverjentDetails.getIcon());
        contentValues.put("ispremium", diverjentDetails.getIsPremium());
        contentValues.put("sku", legacyPurchaseValue(diverjentDetails.getSku()));
        contentValues.put(FirebaseAnalytics.Param.PRICE, legacyPurchaseValue(diverjentDetails.getPrice()));
        contentValues.put("ispublish", diverjentDetails.getIsPublish());
        insertContentRow(writableDatabase, TABLE_DIVERJENT, contentValues);
    }

    public void AddDisharmony(List<DisharmonyPain> list) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        for (int i = 0; i < list.size(); i++) {
            Gson gson = new Gson();
            String json = gson.toJson(list.get(i).getSpecificSignsEn());
            String json2 = gson.toJson(list.get(i).getSpecificSignsFa());
            String json3 = gson.toJson(list.get(i).getPublicSignsEn());
            String json4 = gson.toJson(list.get(i).getPublicSignsFa());
            String json5 = gson.toJson(list.get(i).getTreatment());
            contentValues.put(this.KEY_Disharmony_ID, list.get(i).getId());
            contentValues.put(this.KEY_Disharmony_nameFa, list.get(i).getNameFa());
            contentValues.put(this.KEY_Disharmony_nameEn, list.get(i).getNameEn());
            contentValues.put(this.KEY_Disharmony_publicSignsFa, json4);
            contentValues.put(this.KEY_Disharmony_publicSignsEn, json3);
            contentValues.put(this.KEY_Disharmony_specificSignsFa, json2);
            contentValues.put(this.KEY_Disharmony_specificSignsEn, json);
            contentValues.put(this.KEY_Disharmony_treatment, json5);
            contentValues.put(this.KEY_Disharmony_icon, list.get(i).getIcon());
            contentValues.put(this.KEY_Disharmony_isPremium, list.get(i).getIsPremium());
            contentValues.put(this.KEY_Disharmony_price, legacyPurchaseValue(list.get(i).getPrice()));
            contentValues.put(this.KEY_Disharmony_sku, legacyPurchaseValue(list.get(i).getSku()));
            contentValues.put(this.KEY_Disharmony_isPublish, list.get(i).getIsPublish());
            insertContentRow(writableDatabase, TABLE_DISHARMONY, contentValues);
        }
    }

    public void Add_ShortcutExtra_Deatil(List<ShortcutExtraPain> list) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        for (int i = 0; i < list.size(); i++) {
            new Gson();
            writableDatabase.insert(TABLE_ShortcutExtra, null, contentValues);
        }
    }

    public void Add_ShortcutExtra_Pain(List<ShortcutExtraPain> list) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        for (int i = 0; i < list.size(); i++) {
            String json = new Gson().toJson(list.get(i).getShortcutDetails());
            contentValues.put(this.KEY_ShortcutExtra_Pain_ID, list.get(i).getId());
            contentValues.put(this.KEY_ShortcutExtra_Pain_nameFa, list.get(i).getNameFa());
            contentValues.put(this.KEY_ShortcutExtra_Pain_nameEn, list.get(i).getNameEn());
            contentValues.put(this.KEY_ShortcutExtra_Pain_sId, list.get(i).getSId());
            contentValues.put(this.KEY_ShortcutExtra_Pain_icon, list.get(i).getIcon());
            contentValues.put(this.KEY_ShortcutExtra_Pain_isPremium, list.get(i).getIsPremium());
            contentValues.put(this.KEY_ShortcutExtra_Pain_price, legacyPurchaseValue(list.get(i).getPrice()));
            contentValues.put(this.KEY_ShortcutExtra_Pain_sku, legacyPurchaseValue(list.get(i).getSku()));
            contentValues.put(this.KEY_ShortcutExtra_Pain_isPublish, list.get(i).getIsPublish());
            contentValues.put(this.KEY_ShortcutExtra_Pain_detail, json);
            insertContentRow(writableDatabase, TABLE_ShortcutExtraPain, contentValues);
        }
    }

    public void AddShortcutDetails(ShortcutDetails shortcutDetails) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        Gson gson = new Gson();
        String json = gson.toJson(shortcutDetails.getAttachmentPoint());
        String json2 = gson.toJson(shortcutDetails.getActiving());
        String json3 = gson.toJson(shortcutDetails.getCopplePoint());
        String json4 = gson.toJson(shortcutDetails.getMasterPoint());
        contentValues.put(this.KEY_ShortcutExtra_ID, shortcutDetails.getId());
        contentValues.put(this.KEY_ShortcutExtra_nameFa, shortcutDetails.getNameFa());
        contentValues.put(this.KEY_ShortcutExtra_nameEn, shortcutDetails.getNameEn());
        contentValues.put(this.KEY_ShortcutExtra_masterPoint, json4);
        contentValues.put(this.KEY_ShortcutExtra_copplePoint, json3);
        contentValues.put(this.KEY_ShortcutExtra_activing, json2);
        contentValues.put(this.KEY_ShortcutExtra_attachmentPoint, json);
        contentValues.put(this.KEY_ShortcutExtra_icon, shortcutDetails.getIcon());
        contentValues.put(this.KEY_ShortcutExtra_isPremium, shortcutDetails.getIsPremium());
        contentValues.put(this.KEY_ShortcutExtra_price, legacyPurchaseValue(shortcutDetails.getPrice()));
        contentValues.put(this.KEY_ShortcutExtra_sku, legacyPurchaseValue(shortcutDetails.getSku()));
        contentValues.put(this.KEY_ShortcutExtra_isPublish, shortcutDetails.getIsPublish());
        insertContentRow(writableDatabase, TABLE_ShortcutExtra, contentValues);
    }

    public void AddPain(List<TangPain> list) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        for (int i = 0; i < list.size(); i++) {
            String json = new Gson().toJson(list.get(i).getTreatment());
            contentValues.put(KEY_ID, list.get(i).getId());
            contentValues.put(KEY_CAT_ID, list.get(i).getCatId());
            contentValues.put(KEY_TITLE_FA, list.get(i).getTitleFa());
            contentValues.put(KEY_TITLE_EN, list.get(i).getTitleEn());
            contentValues.put(KEY_DISCRIP_FA, list.get(i).getDescriptionFa());
            contentValues.put(KEY_DISCRIP_EN, list.get(i).getDescriptionEn());
            contentValues.put(KEY_TREATMENT_FA, list.get(i).getTreatmentFa());
            contentValues.put(KEY_TREATMENT_EN, list.get(i).getTreatmentEn());
            contentValues.put(KEY_IMAGE, json);
            contentValues.put("ispub", list.get(i).getIsPublish());
            insertContentRow(writableDatabase, TABLE_PAIN, contentValues);
        }
    }

    public void AddTreatment(List<Treatment> list) {
        if (list != null) {
            SQLiteDatabase writableDatabase = getWritableDatabase();
            ContentValues contentValues = new ContentValues();
            for (int i = 0; i < list.size(); i++) {
                String json = new Gson().toJson(list.get(i).getImageUrls());
                contentValues.put("id", list.get(i).getId());
                contentValues.put(KEY_TREATMENT_TITLE, list.get(i).getTitle());
                contentValues.put(KEY_TREATMENT_IMGURLS, json);
                insertContentRow(writableDatabase, "treatment", contentValues);
            }
        }
    }

    public void AddMethod(List<Method> list) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        for (int i = 0; i < list.size(); i++) {
            contentValues.put("id", list.get(i).getId());
            contentValues.put(KEY_METHOD_NAMEFA, legacyPurchaseValue(list.get(i).getNameFa()));
            contentValues.put(KEY_METHOD_NAMEEN, legacyPurchaseValue(list.get(i).getNameEn()));
            contentValues.put(KEY_METHOD_DATE, legacyPurchaseValue(list.get(i).getDate()));
            contentValues.put(KEY_METHOD_guideFa, legacyPurchaseValue(list.get(i).getGuideFa()));
            contentValues.put(KEY_METHOD_guideEn, legacyPurchaseValue(list.get(i).getGuideEn()));
            contentValues.put("icon", legacyPurchaseValue(list.get(i).getIcon()));
            if (hasPremiumAccess(list.get(i).getSku())) {
                contentValues.put("ispremium", "0");
            } else {
                contentValues.put("ispremium", list.get(i).getIsPremium() == null ? "1" : list.get(i).getIsPremium());
            }
            contentValues.put(FirebaseAnalytics.Param.PRICE, legacyPurchaseValue(list.get(i).getPrice()));
            contentValues.put("sku", legacyPurchaseValue(list.get(i).getSku()));
            contentValues.put("ispublish", list.get(i).getIsPublish() == null ? "1" : list.get(i).getIsPublish());
            contentValues.put(KEY_METHOD_MORE_DETAILS_FA, legacyPurchaseValue(list.get(i).getMoreDetailsFa()));
            contentValues.put(KEY_METHOD_MORE_DETAILS_EN, legacyPurchaseValue(list.get(i).getMoreDetailsEn()));
            insertContentRow(writableDatabase, "method", contentValues);
        }
    }

    public void AddPsychoPains(List<PsychoPain> list) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        for (int i = 0; i < list.size(); i++) {
            Gson gson = new Gson();
            String json = gson.toJson(list.get(i).getSignsFa());
            String json2 = gson.toJson(list.get(i).getSignsEn());
            String json3 = gson.toJson(list.get(i).getTreatment());
            contentValues.put("id", list.get(i).getId());
            contentValues.put(KEY_PSYCHOPAINS_PID, list.get(i).getPId());
            contentValues.put(KEY_PSYCHOPAINS_TITLEFA, list.get(i).getTitleFa());
            contentValues.put(KEY_PSYCHOPAINS_TITLEEN, list.get(i).getTitleEn());
            contentValues.put(KEY_PSYCHOPAINS_SIGNSFA, json);
            contentValues.put(KEY_PSYCHOPAINS_SIGNSEN, json2);
            contentValues.put("treatment", json3);
            contentValues.put("ispublish", list.get(i).getIsPublish());
            insertContentRow(writableDatabase, TABLE_PSYCHOPAINS, contentValues);
        }
    }

    public void AddPsychoType(List<PsychotypeCat> list) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        for (int i = 0; i < list.size(); i++) {
            Gson gson = new Gson();
            String json = gson.toJson(list.get(i).getSubjectiveFa());
            String json2 = gson.toJson(list.get(i).getSubjectiveEn());
            String json3 = gson.toJson(list.get(i).getObjectiveFa());
            String json4 = gson.toJson(list.get(i).getObjectiveEn());
            contentValues.put("id", list.get(i).getId());
            contentValues.put("namefa", list.get(i).getNameFa());
            contentValues.put("nameen", list.get(i).getNameEn());
            contentValues.put(KEY_PSYCHOTYPE_DISCRIPFA, list.get(i).getDescriptionFa());
            contentValues.put(KEY_PSYCHOTYPE_DISCRIPEN, list.get(i).getDescriptionEn());
            contentValues.put(KEY_PSYCHOTYPE_SUBJECTFA, json);
            contentValues.put(KEY_PSYCHOTYPE_SUBJECTEN, json2);
            contentValues.put(KEY_PSYCHOTYPE_OBJECTFA, json3);
            contentValues.put(KEY_PSYCHOTYPE_OBJECTEN, json4);
            contentValues.put("icon", list.get(i).getIcon());
            contentValues.put("ispremium", list.get(i).getIsPremium());
            contentValues.put(FirebaseAnalytics.Param.PRICE, legacyPurchaseValue(list.get(i).getPrice()));
            contentValues.put("sku", legacyPurchaseValue(list.get(i).getSku()));
            contentValues.put("ispublish", list.get(i).getIsPublish());
            insertContentRow(writableDatabase, TABLE_PSYCHOTYPE, contentValues);
        }
    }

    public ArrayList<Category> getAllCategory() {
        ArrayList<Category> arrayList = new ArrayList<>();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM category GROUP BY id_category", null);
        if (cursorRawQuery.moveToFirst()) {
            do {
                Category category = new Category();
                category.setId(cursorRawQuery.getString(0));
                category.setNameFa(cursorRawQuery.getString(1));
                category.setNameEn(cursorRawQuery.getString(2));
                category.setIcon(cursorRawQuery.getString(3));
                category.setIsPremium(cursorRawQuery.getString(4));
                category.setSku(cursorRawQuery.getString(5));
                category.setPrice(cursorRawQuery.getString(6));
                category.setIsPublish(cursorRawQuery.getString(7));
                if (hasPremiumAccess(category.getSku())) {
                    category.setIsPremium("0");
                }
                arrayList.add(category);
            } while (cursorRawQuery.moveToNext());
        }
        return arrayList;
    }

    public ArrayList<Method> getAllMethod(MainViewModel mainViewModel) {
        ArrayList<Method> arrayList = new ArrayList<>();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM method WHERE nameFa NOT LIKE '%سایکو%'  GROUP BY id", null);
        if (cursorRawQuery.moveToFirst()) {
            do {
                Method method = new Method();
                method.setId(cursorRawQuery.getString(0));
                method.setNameFa(cursorRawQuery.getString(1));
                method.setNameEn(cursorRawQuery.getString(2));
                method.setDate(cursorRawQuery.getString(3));
                method.setGuideFa(cursorRawQuery.getString(4));
                method.setGuideEn(cursorRawQuery.getString(5));
                method.setIcon(cursorRawQuery.getString(6));
                method.setSku(cursorRawQuery.getString(9));
                if (hasPremiumAccess(method.getSku())
                        || mainViewModel.Get_Buyed_item_Sku(method.getId()).equals("1")) {
                    method.setIsPremium("0");
                } else {
                    method.setIsPremium(cursorRawQuery.getString(7));
                }
                method.setPrice(cursorRawQuery.getString(8));
                method.setIsPublish(cursorRawQuery.getString(10));
                method.setMoreDetailsFa(cursorRawQuery.getString(11));
                method.setMoreDetailsEn(cursorRawQuery.getString(12));
                arrayList.add(method);
            } while (cursorRawQuery.moveToNext());
        }
        return arrayList;
    }

    public ArrayList<PsychotypeCat> getAllPsychoType() {
        ArrayList<PsychotypeCat> arrayList = new ArrayList<>();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM psychotype GROUP BY id", null);
        if (cursorRawQuery.moveToFirst()) {
            do {
                Gson gson = new Gson();
                gson.toJson(cursorRawQuery.getString(5));
                gson.toJson(cursorRawQuery.getString(6));
                gson.toJson(cursorRawQuery.getString(7));
                gson.toJson(cursorRawQuery.getString(8));
                this.arrayList_subfa = (List) gson.fromJson(cursorRawQuery.getString(5), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.1
                }.getType());
                this.arrayList_suben = (List) gson.fromJson(cursorRawQuery.getString(6), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.2
                }.getType());
                this.arrayList_obfa = (List) gson.fromJson(cursorRawQuery.getString(7), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.3
                }.getType());
                this.arrayList_onen = (List) gson.fromJson(cursorRawQuery.getString(8), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.4
                }.getType());
                PsychotypeCat psychotypeCat = new PsychotypeCat();
                psychotypeCat.setId(cursorRawQuery.getString(0));
                psychotypeCat.setNameFa(cursorRawQuery.getString(1));
                psychotypeCat.setNameEn(cursorRawQuery.getString(2));
                psychotypeCat.setDescriptionFa(cursorRawQuery.getString(3));
                psychotypeCat.setDescriptionEn(cursorRawQuery.getString(4));
                psychotypeCat.setSubjectiveFa(this.arrayList_subfa);
                psychotypeCat.setSubjectiveEn(this.arrayList_suben);
                psychotypeCat.setObjectiveFa(this.arrayList_obfa);
                psychotypeCat.setObjectiveEn(this.arrayList_onen);
                psychotypeCat.setIcon(cursorRawQuery.getString(9));
                psychotypeCat.setIsPremium(cursorRawQuery.getString(10));
                psychotypeCat.setPrice(cursorRawQuery.getString(11));
                psychotypeCat.setSku(cursorRawQuery.getString(12));
                psychotypeCat.setIsPublish(cursorRawQuery.getString(13));
                if (hasPremiumAccess(psychotypeCat.getSku())) {
                    psychotypeCat.setIsPremium("0");
                }
                arrayList.add(psychotypeCat);
            } while (cursorRawQuery.moveToNext());
        }
        return arrayList;
    }

    public ArrayList<TangPain> getAllPain() {
        ArrayList<TangPain> arrayList = new ArrayList<>();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM pain GROUP BY pain_id", null);
        if (cursorRawQuery.moveToFirst()) {
            do {
                TangPain tangPain = new TangPain();
                tangPain.setId(cursorRawQuery.getString(0));
                tangPain.setCatId(cursorRawQuery.getString(1));
                tangPain.setTitleFa(cursorRawQuery.getString(2));
                tangPain.setTitleEn(cursorRawQuery.getString(3));
                tangPain.setDescriptionFa(cursorRawQuery.getString(4));
                tangPain.setDescriptionEn(cursorRawQuery.getString(5));
                tangPain.setTreatmentFa(cursorRawQuery.getString(6));
                tangPain.setTreatmentEn(cursorRawQuery.getString(7));
                ArrayList<Treatment> arrayList2 = (ArrayList) new Gson().fromJson(cursorRawQuery.getString(8), new TypeToken<List<Treatment>>() { // from class: ir.acupuncture.platform.database.DBHelper.5
                }.getType());
                this.arrayList = arrayList2;
                tangPain.setTreatment(arrayList2);
                tangPain.setIsPublish(cursorRawQuery.getString(9));
                arrayList.add(tangPain);
            } while (cursorRawQuery.moveToNext());
        }
        return arrayList;
    }

    public ArrayList<DiverjentPain> getAll_DiverjentPains() {
        ArrayList<DiverjentPain> arrayList = new ArrayList<>();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM painsdiverjent GROUP BY id", null);
        if (cursorRawQuery.moveToFirst()) {
            do {
                DiverjentDetails diverjentDetails = (DiverjentDetails) new Gson().fromJson(cursorRawQuery.getString(9), new TypeToken<DiverjentDetails>() { // from class: ir.acupuncture.platform.database.DBHelper.6
                }.getType());
                DiverjentPain diverjentPain = new DiverjentPain();
                diverjentPain.setId(cursorRawQuery.getString(0));
                diverjentPain.setNameFa(cursorRawQuery.getString(1));
                diverjentPain.setNameEn(cursorRawQuery.getString(2));
                diverjentPain.setDiverjentId(cursorRawQuery.getString(3));
                diverjentPain.setIcon(cursorRawQuery.getString(4));
                diverjentPain.setIsPremium(cursorRawQuery.getString(5));
                diverjentPain.setPrice(cursorRawQuery.getString(6));
                diverjentPain.setSku(cursorRawQuery.getString(7));
                diverjentPain.setIsPublish(cursorRawQuery.getString(8));
                diverjentPain.setDiverjentDetails(diverjentDetails);
                diverjentPain.setBkmark(cursorRawQuery.getString(10));
                if (hasPremiumAccess(diverjentPain.getSku())) {
                    diverjentPain.setIsPremium("0");
                }
                arrayList.add(diverjentPain);
            } while (cursorRawQuery.moveToNext());
        }
        return arrayList;
    }

    public DiverjentPain get_Diverjent_Data(String str) {
        DiverjentPain diverjentPain = new DiverjentPain();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM painsdiverjent WHERE id LIKE " + str + " GROUP BY id", null);
        if (cursorRawQuery.moveToFirst()) {
            do {
                DiverjentDetails diverjentDetails = (DiverjentDetails) new Gson().fromJson(cursorRawQuery.getString(9), new TypeToken<DiverjentDetails>() { // from class: ir.acupuncture.platform.database.DBHelper.7
                }.getType());
                diverjentPain.setId(cursorRawQuery.getString(0));
                diverjentPain.setNameFa(cursorRawQuery.getString(1));
                diverjentPain.setNameEn(cursorRawQuery.getString(2));
                diverjentPain.setDiverjentId(cursorRawQuery.getString(3));
                diverjentPain.setIcon(cursorRawQuery.getString(4));
                diverjentPain.setIsPremium(cursorRawQuery.getString(5));
                diverjentPain.setPrice(cursorRawQuery.getString(6));
                diverjentPain.setSku(cursorRawQuery.getString(7));
                diverjentPain.setIsPublish(cursorRawQuery.getString(8));
                diverjentPain.setDiverjentDetails(diverjentDetails);
                diverjentPain.setBkmark(cursorRawQuery.getString(10));
            } while (cursorRawQuery.moveToNext());
        }
        return diverjentPain;
    }

    public ArrayList<TangPain> getPain_CatId(String str) {
        ArrayList<TangPain> arrayList = new ArrayList<>();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM pain WHERE cat_id LIKE " + str + " GROUP BY pain_id", null);
        this.arrayList = new ArrayList<>();
        if (cursorRawQuery.moveToFirst()) {
            do {
                TangPain tangPain = new TangPain();
                tangPain.setId(cursorRawQuery.getString(0));
                tangPain.setCatId(cursorRawQuery.getString(1));
                tangPain.setTitleFa(cursorRawQuery.getString(2));
                tangPain.setTitleEn(cursorRawQuery.getString(3));
                tangPain.setDescriptionFa(cursorRawQuery.getString(4));
                tangPain.setDescriptionEn(cursorRawQuery.getString(5));
                tangPain.setTreatmentFa(cursorRawQuery.getString(6));
                tangPain.setTreatmentEn(cursorRawQuery.getString(7));
                ArrayList<Treatment> arrayList2 = (ArrayList) new Gson().fromJson(cursorRawQuery.getString(8), new TypeToken<List<Treatment>>() { // from class: ir.acupuncture.platform.database.DBHelper.8
                }.getType());
                this.arrayList = arrayList2;
                tangPain.setTreatment(arrayList2);
                tangPain.setIsPublish(cursorRawQuery.getString(9));
                tangPain.setBkmark(cursorRawQuery.getString(10));
                arrayList.add(tangPain);
            } while (cursorRawQuery.moveToNext());
        }
        return arrayList;
    }

    public ArrayList<ShortcutExtraPain> getAll_ShortcutExtra_Pains() {
        ArrayList<ShortcutExtraPain> arrayList = new ArrayList<>();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM shortcutpains GROUP BY id", null);
        this.arrayList = new ArrayList<>();
        if (cursorRawQuery.moveToFirst()) {
            do {
                this.detail_shortcutPain = new ShortcutDetails();
                this.detail_shortcutPain = (ShortcutDetails) new Gson().fromJson(cursorRawQuery.getString(9), new TypeToken<ShortcutDetails>() { // from class: ir.acupuncture.platform.database.DBHelper.9
                }.getType());
                ShortcutExtraPain shortcutExtraPain = new ShortcutExtraPain();
                shortcutExtraPain.setId(cursorRawQuery.getString(0));
                shortcutExtraPain.setNameFa(cursorRawQuery.getString(1));
                shortcutExtraPain.setNameEn(cursorRawQuery.getString(2));
                shortcutExtraPain.setSId(cursorRawQuery.getString(3));
                shortcutExtraPain.setIcon(cursorRawQuery.getString(4));
                shortcutExtraPain.setIsPremium(cursorRawQuery.getString(5));
                shortcutExtraPain.setPrice(cursorRawQuery.getString(6));
                shortcutExtraPain.setSku(cursorRawQuery.getString(7));
                shortcutExtraPain.setIsPublish(cursorRawQuery.getString(8));
                shortcutExtraPain.setShortcutDetails(this.detail_shortcutPain);
                if (hasPremiumAccess(shortcutExtraPain.getSku())) {
                    shortcutExtraPain.setIsPremium("0");
                }
                arrayList.add(shortcutExtraPain);
            } while (cursorRawQuery.moveToNext());
        }
        return arrayList;
    }

    public ArrayList<DisharmonyPain> getAll_Disharmony_Pains() {
        ArrayList<DisharmonyPain> arrayList = new ArrayList<>();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM disharmony GROUP BY id", null);
        this.arrayList = new ArrayList<>();
        if (cursorRawQuery.moveToFirst()) {
            do {
                Gson gson = new Gson();
                gson.toJson(cursorRawQuery.getString(5));
                gson.toJson(cursorRawQuery.getString(6));
                gson.toJson(cursorRawQuery.getString(7));
                gson.toJson(cursorRawQuery.getString(8));
                List<String> list = (List) gson.fromJson(cursorRawQuery.getString(3), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.10
                }.getType());
                List<String> list2 = (List) gson.fromJson(cursorRawQuery.getString(4), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.11
                }.getType());
                List<String> list3 = (List) gson.fromJson(cursorRawQuery.getString(5), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.12
                }.getType());
                List<String> list4 = (List) gson.fromJson(cursorRawQuery.getString(6), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.13
                }.getType());
                List<Treatment> list5 = (List) gson.fromJson(cursorRawQuery.getString(7), new TypeToken<List<Treatment>>() { // from class: ir.acupuncture.platform.database.DBHelper.14
                }.getType());
                DisharmonyPain disharmonyPain = new DisharmonyPain();
                disharmonyPain.setId(cursorRawQuery.getString(0));
                disharmonyPain.setNameFa(cursorRawQuery.getString(1));
                disharmonyPain.setNameEn(cursorRawQuery.getString(2));
                disharmonyPain.setPublicSignsFa(list);
                disharmonyPain.setPublicSignsEn(list2);
                disharmonyPain.setSpecificSignsFa(list3);
                disharmonyPain.setSpecificSignsEn(list4);
                disharmonyPain.setTreatment(list5);
                disharmonyPain.setIcon(cursorRawQuery.getString(8));
                disharmonyPain.setIsPremium(cursorRawQuery.getString(9));
                disharmonyPain.setPrice(cursorRawQuery.getString(10));
                disharmonyPain.setSku(cursorRawQuery.getString(11));
                disharmonyPain.setIsPublish(cursorRawQuery.getString(12));
                if (hasPremiumAccess(disharmonyPain.getSku())) {
                    disharmonyPain.setIsPremium("0");
                }
                arrayList.add(disharmonyPain);
            } while (cursorRawQuery.moveToNext());
        }
        return arrayList;
    }

    public DisharmonyPain get_Disharmony_Pains_Id(String str) {
        DisharmonyPain disharmonyPain = new DisharmonyPain();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM disharmony WHERE id LIKE " + str + " GROUP BY id", null);
        this.arrayList = new ArrayList<>();
        if (cursorRawQuery.moveToFirst()) {
            do {
                Gson gson = new Gson();
                List<String> list = (List) gson.fromJson(cursorRawQuery.getString(3), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.15
                }.getType());
                List<String> list2 = (List) gson.fromJson(cursorRawQuery.getString(4), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.16
                }.getType());
                List<String> list3 = (List) gson.fromJson(cursorRawQuery.getString(5), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.17
                }.getType());
                List<String> list4 = (List) gson.fromJson(cursorRawQuery.getString(6), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.18
                }.getType());
                List<Treatment> list5 = (List) gson.fromJson(cursorRawQuery.getString(7), new TypeToken<List<Treatment>>() { // from class: ir.acupuncture.platform.database.DBHelper.19
                }.getType());
                disharmonyPain.setId(cursorRawQuery.getString(0));
                disharmonyPain.setNameFa(cursorRawQuery.getString(1));
                disharmonyPain.setNameEn(cursorRawQuery.getString(2));
                disharmonyPain.setPublicSignsFa(list);
                disharmonyPain.setPublicSignsEn(list2);
                disharmonyPain.setSpecificSignsFa(list3);
                disharmonyPain.setSpecificSignsEn(list4);
                disharmonyPain.setTreatment(list5);
                disharmonyPain.setIcon(cursorRawQuery.getString(8));
                disharmonyPain.setIsPremium(cursorRawQuery.getString(9));
                disharmonyPain.setPrice(cursorRawQuery.getString(10));
                disharmonyPain.setSku(cursorRawQuery.getString(11));
                disharmonyPain.setIsPublish(cursorRawQuery.getString(12));
            } while (cursorRawQuery.moveToNext());
        }
        return disharmonyPain;
    }

    public ArrayList<PsychoPain> getPsyChoType_Pain(String str) {
        ArrayList<PsychoPain> arrayList = new ArrayList<>();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM psychopains WHERE pid LIKE " + str + " GROUP BY id", null);
        this.arrayList = new ArrayList<>();
        if (cursorRawQuery.moveToFirst()) {
            do {
                Gson gson = new Gson();
                this.arrayList_signFa = (List) gson.fromJson(cursorRawQuery.getString(4), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.20
                }.getType());
                this.arrayList_signEn = (List) gson.fromJson(cursorRawQuery.getString(5), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.21
                }.getType());
                this.arrayList_treatment = (List) gson.fromJson(cursorRawQuery.getString(6), new TypeToken<List<Treatment>>() { // from class: ir.acupuncture.platform.database.DBHelper.22
                }.getType());
                PsychoPain psychoPain = new PsychoPain();
                psychoPain.setId(cursorRawQuery.getString(0));
                psychoPain.setPId(cursorRawQuery.getString(1));
                psychoPain.setTitleFa(cursorRawQuery.getString(2));
                psychoPain.setTitleEn(cursorRawQuery.getString(3));
                psychoPain.setSignsFa(this.arrayList_signFa);
                psychoPain.setSignsEn(this.arrayList_signEn);
                psychoPain.setTreatment(this.arrayList_treatment);
                psychoPain.setIsPublish(cursorRawQuery.getString(7));
                psychoPain.setBkMark(cursorRawQuery.getString(8));
                arrayList.add(psychoPain);
            } while (cursorRawQuery.moveToNext());
        }
        return arrayList;
    }

    public PsychoPain getPsyChoType_Pain_bkmark(String str) {
        PsychoPain psychoPain = new PsychoPain();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM psychopains WHERE id LIKE " + str + " GROUP BY id", null);
        this.arrayList = new ArrayList<>();
        if (cursorRawQuery.moveToFirst()) {
            do {
                Gson gson = new Gson();
                this.arrayList_signFa = (List) gson.fromJson(cursorRawQuery.getString(4), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.23
                }.getType());
                this.arrayList_signEn = (List) gson.fromJson(cursorRawQuery.getString(5), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.24
                }.getType());
                this.arrayList_treatment = (List) gson.fromJson(cursorRawQuery.getString(6), new TypeToken<List<Treatment>>() { // from class: ir.acupuncture.platform.database.DBHelper.25
                }.getType());
                psychoPain.setId(cursorRawQuery.getString(0));
                psychoPain.setPId(cursorRawQuery.getString(1));
                psychoPain.setTitleFa(cursorRawQuery.getString(2));
                psychoPain.setTitleEn(cursorRawQuery.getString(3));
                psychoPain.setSignsFa(this.arrayList_signFa);
                psychoPain.setSignsEn(this.arrayList_signEn);
                psychoPain.setTreatment(this.arrayList_treatment);
                psychoPain.setIsPublish(cursorRawQuery.getString(7));
                psychoPain.setBkMark(cursorRawQuery.getString(8));
            } while (cursorRawQuery.moveToNext());
        }
        return psychoPain;
    }

    public ArrayList<TangPain> getCat_Premium_Zero() {
        ArrayList<Category> arrayList = new ArrayList<>();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM category GROUP BY id_category", null);
        this.arrayList = new ArrayList<>();
        if (cursorRawQuery.moveToFirst()) {
            do {
                Category category = new Category();
                category.setId(cursorRawQuery.getString(0));
                category.setNameFa(cursorRawQuery.getString(1));
                category.setNameEn(cursorRawQuery.getString(2));
                category.setIcon(cursorRawQuery.getString(3));
                category.setIsPremium(cursorRawQuery.getString(4));
                category.setSku(cursorRawQuery.getString(5));
                category.setPrice(cursorRawQuery.getString(6));
                category.setIsPublish(cursorRawQuery.getString(7));
                arrayList.add(category);
            } while (cursorRawQuery.moveToNext());
        }
        return getPain_Free(arrayList);
    }

    public ArrayList<TangPain> getPain_Free(ArrayList<Category> arrayList) {
        ArrayList<TangPain> arrayList2 = new ArrayList<>();
        for (int i = 0; i < arrayList.size(); i++) {
            Cursor cursorQuery = getWritableDatabase().query(TABLE_PAIN, null, "cat_id=?", new String[]{arrayList.get(i).getId()}, null, null, null);
            if (cursorQuery.getCount() != 0) {
                cursorQuery.moveToFirst();
                TangPain tangPain = new TangPain();
                tangPain.setId(cursorQuery.getString(0));
                tangPain.setCatId(cursorQuery.getString(1));
                tangPain.setTitleFa(cursorQuery.getString(2));
                tangPain.setTitleEn(cursorQuery.getString(3));
                tangPain.setDescriptionFa(cursorQuery.getString(4));
                tangPain.setDescriptionEn(cursorQuery.getString(5));
                tangPain.setTreatmentFa(cursorQuery.getString(6));
                tangPain.setTreatmentEn(cursorQuery.getString(7));
                ArrayList<Treatment> arrayList3 = (ArrayList) new Gson().fromJson(cursorQuery.getString(8), new TypeToken<List<Treatment>>() { // from class: ir.acupuncture.platform.database.DBHelper.26
                }.getType());
                this.arrayList = arrayList3;
                tangPain.setTreatment(arrayList3);
                tangPain.setIsPublish(cursorQuery.getString(9));
                tangPain.setBkmark(cursorQuery.getString(10));
                arrayList2.add(tangPain);
            }
        }
        return arrayList2;
    }

    public TangPain getPain_data(String str, String str2) {
        String str3;
        if (str.equalsIgnoreCase("null")) {
            str3 = "SELECT * FROM pain WHERE pain_id LIKE " + str2 + " GROUP BY pain_id";
        } else {
            str3 = "SELECT * FROM pain WHERE cat_id LIKE " + str + " AND pain_id LIKE " + str2 + " GROUP BY pain_id";
        }
        TangPain tangPain = new TangPain();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery(str3, null);
        this.arrayList = new ArrayList<>();
        if (cursorRawQuery.moveToFirst()) {
            tangPain.setId(cursorRawQuery.getString(0));
            tangPain.setCatId(cursorRawQuery.getString(1));
            tangPain.setTitleFa(cursorRawQuery.getString(2));
            tangPain.setTitleEn(cursorRawQuery.getString(3));
            tangPain.setDescriptionFa(cursorRawQuery.getString(4));
            tangPain.setDescriptionEn(cursorRawQuery.getString(5));
            tangPain.setTreatmentFa(cursorRawQuery.getString(6));
            tangPain.setTreatmentEn(cursorRawQuery.getString(7));
            ArrayList<Treatment> arrayList = (ArrayList) new Gson().fromJson(cursorRawQuery.getString(8), new TypeToken<List<Treatment>>() { // from class: ir.acupuncture.platform.database.DBHelper.27
            }.getType());
            this.arrayList = arrayList;
            tangPain.setTreatment(arrayList);
            tangPain.setIsPublish(cursorRawQuery.getString(9));
            tangPain.setBkmark(cursorRawQuery.getString(10));
        }
        return tangPain;
    }

    public PsychotypeCat getPsyChoType(String str) {
        PsychotypeCat psychotypeCat = new PsychotypeCat();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM psychotype WHERE id LIKE " + str + " GROUP BY id", null);
        this.arrayList = new ArrayList<>();
        if (cursorRawQuery.moveToFirst()) {
            Gson gson = new Gson();
            gson.toJson(cursorRawQuery.getString(5));
            gson.toJson(cursorRawQuery.getString(6));
            gson.toJson(cursorRawQuery.getString(7));
            gson.toJson(cursorRawQuery.getString(8));
            this.arrayList_subfa = (List) gson.fromJson(cursorRawQuery.getString(5), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.28
            }.getType());
            this.arrayList_suben = (List) gson.fromJson(cursorRawQuery.getString(6), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.29
            }.getType());
            this.arrayList_obfa = (List) gson.fromJson(cursorRawQuery.getString(7), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.30
            }.getType());
            this.arrayList_onen = (List) gson.fromJson(cursorRawQuery.getString(8), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.31
            }.getType());
            psychotypeCat.setId(cursorRawQuery.getString(0));
            psychotypeCat.setNameFa(cursorRawQuery.getString(1));
            psychotypeCat.setNameEn(cursorRawQuery.getString(2));
            psychotypeCat.setDescriptionFa(cursorRawQuery.getString(3));
            psychotypeCat.setDescriptionEn(cursorRawQuery.getString(4));
            psychotypeCat.setSubjectiveFa(this.arrayList_subfa);
            psychotypeCat.setSubjectiveEn(this.arrayList_suben);
            psychotypeCat.setObjectiveFa(this.arrayList_obfa);
            psychotypeCat.setObjectiveEn(this.arrayList_onen);
            psychotypeCat.setIcon(cursorRawQuery.getString(9));
            psychotypeCat.setIsPremium(cursorRawQuery.getString(10));
            psychotypeCat.setPrice(cursorRawQuery.getString(11));
            psychotypeCat.setSku(cursorRawQuery.getString(12));
            psychotypeCat.setIsPublish(cursorRawQuery.getString(13));
        }
        return psychotypeCat;
    }

    public PsychoPain getPsyChoPain(String str, String str2) {
        String str3;
        if (str2.equalsIgnoreCase("null")) {
            str3 = "SELECT * FROM psychopains WHERE id LIKE " + str;
        } else {
            str3 = "SELECT * FROM psychopains WHERE id LIKE '" + str + "' AND pid LIKE " + str2 + " GROUP BY id";
        }
        PsychoPain psychoPain = new PsychoPain();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery(str3, null);
        this.arrayList = new ArrayList<>();
        if (cursorRawQuery.moveToFirst()) {
            Gson gson = new Gson();
            this.arrayList_signEn_pain = (List) gson.fromJson(cursorRawQuery.getString(5), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.32
            }.getType());
            this.arrayList_signFa_pain = (List) gson.fromJson(cursorRawQuery.getString(4), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.33
            }.getType());
            this.arrayList_treatment_pain = (List) gson.fromJson(cursorRawQuery.getString(6), new TypeToken<List<Treatment>>() { // from class: ir.acupuncture.platform.database.DBHelper.34
            }.getType());
            psychoPain.setId(cursorRawQuery.getString(0));
            psychoPain.setPId(cursorRawQuery.getString(1));
            psychoPain.setTitleFa(cursorRawQuery.getString(2));
            psychoPain.setTitleEn(cursorRawQuery.getString(3));
            psychoPain.setSignsFa(this.arrayList_signFa_pain);
            psychoPain.setSignsEn(this.arrayList_signEn_pain);
            psychoPain.setTreatment(this.arrayList_treatment_pain);
            psychoPain.setIsPublish(cursorRawQuery.getString(7));
            psychoPain.setBkMark(cursorRawQuery.getString(8));
        }
        return psychoPain;
    }

    public Category getCategory_data(String str) {
        Category category = new Category();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM category WHERE id_category LIKE " + str + " GROUP BY id_category", null);
        this.arrayList = new ArrayList<>();
        if (cursorRawQuery.moveToFirst()) {
            category.setId(cursorRawQuery.getString(0));
            category.setNameFa(cursorRawQuery.getString(1));
            category.setNameEn(cursorRawQuery.getString(2));
            category.setIcon(cursorRawQuery.getString(3));
            category.setIsPremium(cursorRawQuery.getString(4));
            category.setSku(cursorRawQuery.getString(5));
            category.setPrice(cursorRawQuery.getString(6));
            category.setIsPublish(cursorRawQuery.getString(7));
        }
        return category;
    }

    public PsychotypeCat getPsycho_data(String str) {
        PsychotypeCat psychotypeCat = new PsychotypeCat();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM psychotype WHERE id LIKE " + str + " GROUP BY id", null);
        if (cursorRawQuery.moveToFirst()) {
            Gson gson = new Gson();
            gson.toJson(cursorRawQuery.getString(5));
            gson.toJson(cursorRawQuery.getString(6));
            gson.toJson(cursorRawQuery.getString(7));
            gson.toJson(cursorRawQuery.getString(8));
            this.arrayList_subfa = (List) gson.fromJson(cursorRawQuery.getString(5), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.35
            }.getType());
            this.arrayList_suben = (List) gson.fromJson(cursorRawQuery.getString(6), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.36
            }.getType());
            this.arrayList_obfa = (List) gson.fromJson(cursorRawQuery.getString(7), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.37
            }.getType());
            this.arrayList_onen = (List) gson.fromJson(cursorRawQuery.getString(8), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.38
            }.getType());
            psychotypeCat.setId(cursorRawQuery.getString(0));
            psychotypeCat.setNameFa(cursorRawQuery.getString(1));
            psychotypeCat.setNameEn(cursorRawQuery.getString(2));
            psychotypeCat.setDescriptionFa(cursorRawQuery.getString(3));
            psychotypeCat.setDescriptionEn(cursorRawQuery.getString(4));
            psychotypeCat.setSubjectiveFa(this.arrayList_subfa);
            psychotypeCat.setSubjectiveEn(this.arrayList_suben);
            psychotypeCat.setObjectiveFa(this.arrayList_obfa);
            psychotypeCat.setObjectiveEn(this.arrayList_onen);
            psychotypeCat.setIcon(cursorRawQuery.getString(9));
            psychotypeCat.setIsPremium(cursorRawQuery.getString(10));
            psychotypeCat.setPrice(cursorRawQuery.getString(11));
            psychotypeCat.setSku(cursorRawQuery.getString(12));
            psychotypeCat.setIsPublish(cursorRawQuery.getString(13));
        }
        return psychotypeCat;
    }

    public TangPain getPain_data_Without_Catid(String str, String str2) {
        String str3 = "SELECT * FROM pain WHERE title_fa LIKE '%" + str + "%' AND pain_id LIKE " + str2 + " GROUP BY pain_id";
        TangPain tangPain = new TangPain();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery(str3, null);
        this.arrayList = new ArrayList<>();
        if (cursorRawQuery.moveToFirst()) {
            tangPain.setId(cursorRawQuery.getString(0));
            tangPain.setCatId(cursorRawQuery.getString(1));
            tangPain.setTitleFa(cursorRawQuery.getString(2));
            tangPain.setTitleEn(cursorRawQuery.getString(3));
            tangPain.setDescriptionFa(cursorRawQuery.getString(4));
            tangPain.setDescriptionEn(cursorRawQuery.getString(5));
            tangPain.setTreatmentFa(cursorRawQuery.getString(6));
            tangPain.setTreatmentEn(cursorRawQuery.getString(7));
            ArrayList<Treatment> arrayList = (ArrayList) new Gson().fromJson(cursorRawQuery.getString(8), new TypeToken<List<Treatment>>() { // from class: ir.acupuncture.platform.database.DBHelper.39
            }.getType());
            this.arrayList = arrayList;
            tangPain.setTreatment(arrayList);
            tangPain.setIsPublish(cursorRawQuery.getString(9));
            tangPain.setBkmark(cursorRawQuery.getString(10));
        }
        return tangPain;
    }

    public Category getcategory_data(String str) {
        Category category = new Category();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM category WHERE id_category LIKE " + str + " GROUP BY id_category", null);
        this.arrayList = new ArrayList<>();
        if (cursorRawQuery.moveToFirst()) {
            category.setId(cursorRawQuery.getString(0));
            category.setNameFa(cursorRawQuery.getString(1));
            category.setNameEn(cursorRawQuery.getString(2));
            category.setIcon(cursorRawQuery.getString(3));
            category.setIsPremium(cursorRawQuery.getString(4));
            category.setSku(cursorRawQuery.getString(5));
            category.setPrice(cursorRawQuery.getString(6));
            category.setIsPublish(cursorRawQuery.getString(7));
        }
        return category;
    }

    public int findDiverjentIdByName(String str) {
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT `id` FROM painsdiverjent WHERE namefa LIKE '" + str + "'", null);
        cursorRawQuery.moveToFirst();
        return cursorRawQuery.getInt(cursorRawQuery.getColumnIndex("id"));
    }

    public DiverjentPain getBkmark_Diver(String str, String str2) {
        String str3 = "SELECT * FROM painsdiverjent WHERE namefa LIKE '%" + str + "%' AND diverid LIKE '%" + str2 + "%' GROUP BY id";
        DiverjentPain diverjentPain = new DiverjentPain();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery(str3, null);
        this.arrayList = new ArrayList<>();
        if (cursorRawQuery.moveToFirst()) {
            diverjentPain.setId(cursorRawQuery.getString(0));
            diverjentPain.setNameFa(cursorRawQuery.getString(1));
            diverjentPain.setNameEn(cursorRawQuery.getString(2));
            diverjentPain.setDiverjentId(cursorRawQuery.getString(3));
            diverjentPain.setIcon(cursorRawQuery.getString(4));
            diverjentPain.setIsPremium(cursorRawQuery.getString(5));
            diverjentPain.setPrice(cursorRawQuery.getString(6));
            diverjentPain.setSku(cursorRawQuery.getString(7));
            diverjentPain.setIsPublish(cursorRawQuery.getString(8));
            diverjentPain.setBkmark(cursorRawQuery.getString(9));
        }
        return diverjentPain;
    }

    public ArrayList<TangPain> getPain_Bkmark() {
        ArrayList<TangPain> arrayList = new ArrayList<>();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM pain WHERE bkmark LIKE 1 GROUP BY pain_id", null);
        if (cursorRawQuery.moveToFirst()) {
            do {
                TangPain tangPain = new TangPain();
                Gson gson = new Gson();
                this.arrayList = new ArrayList<>();
                tangPain.setId(cursorRawQuery.getString(0));
                tangPain.setCatId(cursorRawQuery.getString(1));
                tangPain.setTitleFa(cursorRawQuery.getString(2));
                tangPain.setTitleEn(cursorRawQuery.getString(3));
                tangPain.setDescriptionFa(cursorRawQuery.getString(4));
                tangPain.setDescriptionEn(cursorRawQuery.getString(5));
                tangPain.setTreatmentFa(cursorRawQuery.getString(6));
                tangPain.setTreatmentEn(cursorRawQuery.getString(7));
                ArrayList<Treatment> arrayList2 = (ArrayList) gson.fromJson(cursorRawQuery.getString(8), new TypeToken<List<Treatment>>() { // from class: ir.acupuncture.platform.database.DBHelper.40
                }.getType());
                this.arrayList = arrayList2;
                tangPain.setTreatment(arrayList2);
                tangPain.setIsPublish(cursorRawQuery.getString(9));
                tangPain.setBkmark(cursorRawQuery.getString(10));
                arrayList.add(tangPain);
            } while (cursorRawQuery.moveToNext());
        }
        return arrayList;
    }

    public ArrayList<PsychoPain> getPsycho_Bkmark() {
        ArrayList<PsychoPain> arrayList = new ArrayList<>();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM psychopains WHERE bkmark_pain LIKE 1 GROUP BY id", null);
        if (cursorRawQuery.moveToFirst()) {
            do {
                PsychoPain psychoPain = new PsychoPain();
                Gson gson = new Gson();
                this.arrayList_signEn_pain = (List) gson.fromJson(cursorRawQuery.getString(5), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.41
                }.getType());
                this.arrayList_signFa_pain = (List) gson.fromJson(cursorRawQuery.getString(4), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.42
                }.getType());
                this.arrayList_treatment_pain = (List) gson.fromJson(cursorRawQuery.getString(6), new TypeToken<List<Treatment>>() { // from class: ir.acupuncture.platform.database.DBHelper.43
                }.getType());
                psychoPain.setId(cursorRawQuery.getString(0));
                psychoPain.setPId(cursorRawQuery.getString(1));
                psychoPain.setTitleFa(cursorRawQuery.getString(2));
                psychoPain.setTitleEn(cursorRawQuery.getString(3));
                psychoPain.setSignsFa(this.arrayList_signFa_pain);
                psychoPain.setSignsEn(this.arrayList_signEn_pain);
                psychoPain.setTreatment(this.arrayList_treatment_pain);
                psychoPain.setIsPublish(cursorRawQuery.getString(7));
                psychoPain.setBkMark(cursorRawQuery.getString(8));
                arrayList.add(psychoPain);
            } while (cursorRawQuery.moveToNext());
        }
        return arrayList;
    }

    public ArrayList<DiverjentPain> getDiver_Bkmark() {
        ArrayList<DiverjentPain> arrayList = new ArrayList<>();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM painsdiverjent WHERE bkmark_diver LIKE 1 GROUP BY id", null);
        if (cursorRawQuery.moveToFirst()) {
            do {
                DiverjentPain diverjentPain = new DiverjentPain();
                diverjentPain.setId(cursorRawQuery.getString(0));
                diverjentPain.setNameFa(cursorRawQuery.getString(1));
                diverjentPain.setNameEn(cursorRawQuery.getString(2));
                diverjentPain.setDiverjentId(cursorRawQuery.getString(3));
                diverjentPain.setIcon(cursorRawQuery.getString(4));
                diverjentPain.setIsPremium(cursorRawQuery.getString(5));
                diverjentPain.setPrice(cursorRawQuery.getString(6));
                diverjentPain.setSku(cursorRawQuery.getString(7));
                diverjentPain.setIsPublish(cursorRawQuery.getString(8));
                diverjentPain.setBkmark(cursorRawQuery.getString(9));
                arrayList.add(diverjentPain);
            } while (cursorRawQuery.moveToNext());
        }
        return arrayList;
    }

    public void setBkmark(String str, String str2, String str3, String str4, String str5) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        new ContentValues();
        if (str.equalsIgnoreCase("1")) {
            writableDatabase.execSQL("INSERT INTO bookmark (" + this.KEY_BOOKMARK_METHOD_ID + "," + this.KEY_BOOKMARK_OBJECT_ID + "," + this.KEY_BOOKMARK_OBJECT_NAME_FA + "," + this.KEY_BOOKMARK_OBJECT_NAME_EN + ") VALUES ('" + str5 + "'," + str4 + ",'" + str2 + "','" + str3 + "')");
        } else {
            writableDatabase.execSQL("DELETE FROM bookmark WHERE " + this.KEY_BOOKMARK_OBJECT_ID + " LIKE " + str4 + " AND " + this.KEY_BOOKMARK_METHOD_ID + " LIKE '" + str5 + "'");
        }
        writableDatabase.close();
    }

    public void setBkmark_PsychoDetaill(String str, String str2, String str3) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(KEY_PSYCHOPAINS_BKMARK, str);
        writableDatabase.update(TABLE_PSYCHOPAINS, contentValues, "id ='" + str3 + "' AND " + KEY_PSYCHOPAINS_PID + "=' " + str2 + "' ", null);
        writableDatabase.close();
    }

    public void setBkmark_Diverjent(String str, String str2, String str3) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(KEY_DIVERJENTPAINS_BKMARK, str);
        writableDatabase.update(TABLE_DIVERJENTPAINS, contentValues, "id ='" + str2 + "' AND namefa='%" + str3 + "%' ", null);
        writableDatabase.close();
    }

    public void setTungCatfree(String str, String str2) {
        if (str.equals("-1")) {
            SQLiteDatabase writableDatabase = getWritableDatabase();
            ContentValues contentValues = new ContentValues();
            contentValues.put(this.KEY_CAT_IFPREMIUM, str2);
            writableDatabase.update(TABLE_CATEGORY, contentValues, null, null);
            writableDatabase.close();
            return;
        }
        SQLiteDatabase writableDatabase2 = getWritableDatabase();
        ContentValues contentValues2 = new ContentValues();
        contentValues2.put(this.KEY_CAT_IFPREMIUM, str2);
        writableDatabase2.update(TABLE_CATEGORY, contentValues2, this.KEY_CATEGORY_ID + " = ?", new String[]{str});
        writableDatabase2.close();
    }

    public void setMethodFree(String str, String str2) {
        if (str.equals("-1")) {
            SQLiteDatabase writableDatabase = getWritableDatabase();
            ContentValues contentValues = new ContentValues();
            contentValues.put("ispremium", str2);
            writableDatabase.update("method", contentValues, null, null);
            writableDatabase.close();
            return;
        }
        SQLiteDatabase writableDatabase2 = getWritableDatabase();
        ContentValues contentValues2 = new ContentValues();
        contentValues2.put("ispremium", str2);
        writableDatabase2.update("method", contentValues2, "id = ?", new String[]{str});
        writableDatabase2.close();
    }

    public void setMethodFree_Sku(MainViewModel mainViewModel, String str, String str2) {
        if (str.equals("Tung")) {
            setTungCatfree("-1", "0");
        }
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("ispremium", str2);
        writableDatabase.update("method", contentValues, "sku = ?", new String[]{str});
        if (str.equals("all")) {
            for (Method method : getAllMethod(mainViewModel)) {
                contentValues.put("ispremium", str2);
                writableDatabase.update("method", contentValues, "sku = ?", new String[]{method.getSku()});
            }
        }
        writableDatabase.close();
    }

    public void setDiverPainfree(String str, String str2) {
        if (str.equals("-1")) {
            SQLiteDatabase writableDatabase = getWritableDatabase();
            ContentValues contentValues = new ContentValues();
            contentValues.put("ispremium", str2);
            writableDatabase.update(TABLE_DIVERJENTPAINS, contentValues, null, null);
            writableDatabase.close();
            return;
        }
        SQLiteDatabase writableDatabase2 = getWritableDatabase();
        ContentValues contentValues2 = new ContentValues();
        contentValues2.put("ispremium", str2);
        writableDatabase2.update(TABLE_DIVERJENTPAINS, contentValues2, "id = ?", new String[]{str});
        writableDatabase2.close();
    }

    public void setDishramonyPainfree(String str, String str2) {
        if (str.equals("-1")) {
            SQLiteDatabase writableDatabase = getWritableDatabase();
            ContentValues contentValues = new ContentValues();
            contentValues.put(this.KEY_Disharmony_isPremium, str2);
            writableDatabase.update(TABLE_DISHARMONY, contentValues, null, null);
            writableDatabase.close();
            return;
        }
        SQLiteDatabase writableDatabase2 = getWritableDatabase();
        ContentValues contentValues2 = new ContentValues();
        contentValues2.put(this.KEY_Disharmony_isPremium, str2);
        writableDatabase2.update(TABLE_DISHARMONY, contentValues2, this.KEY_Disharmony_ID + " = ?", new String[]{str});
        writableDatabase2.close();
    }

    public void setShortcutPainfree(String str, String str2) {
        if (str.equals("-1")) {
            SQLiteDatabase writableDatabase = getWritableDatabase();
            ContentValues contentValues = new ContentValues();
            contentValues.put(this.KEY_ShortcutExtra_isPremium, str2);
            writableDatabase.update(TABLE_ShortcutExtraPain, contentValues, null, null);
            writableDatabase.close();
            return;
        }
        SQLiteDatabase writableDatabase2 = getWritableDatabase();
        ContentValues contentValues2 = new ContentValues();
        contentValues2.put(this.KEY_ShortcutExtra_isPremium, str2);
        writableDatabase2.update(TABLE_ShortcutExtraPain, contentValues2, this.KEY_ShortcutExtra_Pain_ID + " = ?", new String[]{str});
        writableDatabase2.close();
    }

    public void clear_All_Table() {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        clearContent(writableDatabase);
    }

    public void replaceContent(Runnable importRows) {
        replaceContent(importRows, "", "");
    }

    public void replaceContent(Runnable importRows, String owner, String version) {
        SQLiteDatabase database = getWritableDatabase();
        database.beginTransaction();
        try {
            clearContent(database);
            importRows.run();
            if (!owner.isEmpty() && !version.isEmpty()) {
                ContentValues state = new ContentValues();
                state.put("owner", owner);
                state.put("version", version);
                database.insertOrThrow("mana_content_state", null, state);
            }
            database.setTransactionSuccessful();
        } finally {
            database.endTransaction();
        }
    }

    private void insertContentRow(SQLiteDatabase database, String table, ContentValues values) {
        for (String column : values.keySet()) {
            if (values.get(column) == null && !column.equals("id") && !column.equals(KEY_CATEGORY_ID)) {
                values.put(column, "");
            }
        }
        database.insertOrThrow(table, null, values);
    }

    public String[] getCommittedContentState() {
        SQLiteDatabase database = getWritableDatabase();
        database.execSQL("CREATE TABLE IF NOT EXISTS mana_content_state (owner TEXT NOT NULL, version TEXT NOT NULL)");
        try (Cursor cursor = database.rawQuery("SELECT owner,version FROM mana_content_state LIMIT 1", null)) {
            return cursor.moveToFirst() ? new String[]{cursor.getString(0), cursor.getString(1)} : null;
        }
    }

    private void clearContent(SQLiteDatabase writableDatabase) {
        writableDatabase.execSQL("CREATE TABLE IF NOT EXISTS mana_content_state (owner TEXT NOT NULL, version TEXT NOT NULL)");
        writableDatabase.delete("mana_content_state", null, null);
        writableDatabase.delete("method", null, null);
        writableDatabase.delete(TABLE_PSYCHOPAINS, null, null);
        writableDatabase.delete(TABLE_DIVERJENTPAINS, null, null);
        writableDatabase.delete(TABLE_PAIN, null, null);
        writableDatabase.delete(TABLE_DIVERJENT, null, null);
        writableDatabase.delete("treatment", null, null);
        writableDatabase.delete(TABLE_PSYCHOTYPE, null, null);
        writableDatabase.delete(TABLE_ShortcutExtraPain, null, null);
        writableDatabase.delete(TABLE_ShortcutExtra, null, null);
        writableDatabase.delete(TABLE_DISHARMONY, null, null);
        writableDatabase.delete(TABLE_CATEGORY, null, null);
    }

    public boolean isAvailableRow_CATEGORY() {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        boolean z = false;
        try {
            Cursor cursorRawQuery = writableDatabase.rawQuery("SELECT * FROM category", null);
            z = cursorRawQuery.getCount() > 0;
            cursorRawQuery.close();
        } catch (SQLiteException e) {
            FirebaseCrashlytics.getInstance().recordException(e);
            e.printStackTrace();
            writableDatabase.close();
        }
        return z;
    }

    public boolean isAvailableRow_DISHARMONY() {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        boolean z = false;
        try {
            Cursor cursorRawQuery = writableDatabase.rawQuery("SELECT * FROM disharmony", null);
            z = cursorRawQuery.getCount() > 0;
            cursorRawQuery.close();
        } catch (SQLiteException e) {
            FirebaseCrashlytics.getInstance().recordException(e);
            e.printStackTrace();
            writableDatabase.close();
        }
        return z;
    }

    public boolean isAvailableRow_Extra_Pain() {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        boolean z = false;
        try {
            Cursor cursorRawQuery = writableDatabase.rawQuery("SELECT * FROM shortcutpains", null);
            z = cursorRawQuery.getCount() > 0;
            cursorRawQuery.close();
        } catch (SQLiteException e) {
            FirebaseCrashlytics.getInstance().recordException(e);
            e.printStackTrace();
            writableDatabase.close();
        }
        return z;
    }

    public boolean isAvailableRow_PAIN() {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        boolean z = false;
        try {
            Cursor cursorRawQuery = writableDatabase.rawQuery("SELECT * FROM pain", null);
            z = cursorRawQuery.getCount() > 0;
            cursorRawQuery.close();
        } catch (SQLiteException e) {
            e.printStackTrace();
            writableDatabase.close();
        }
        return z;
    }

    public boolean isAvailableRow_PsychoPains() {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        boolean z = false;
        try {
            Cursor cursorRawQuery = writableDatabase.rawQuery("SELECT * FROM psychopains", null);
            z = cursorRawQuery.getCount() > 0;
            cursorRawQuery.close();
        } catch (SQLiteException e) {
            e.printStackTrace();
            writableDatabase.close();
        }
        return z;
    }

    public boolean isAvailableRow_PsychotypeCats() {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        boolean z = false;
        try {
            Cursor cursorRawQuery = writableDatabase.rawQuery("SELECT * FROM psychotype", null);
            z = cursorRawQuery.getCount() > 0;
            cursorRawQuery.close();
        } catch (SQLiteException e) {
            e.printStackTrace();
            writableDatabase.close();
        }
        return z;
    }

    public boolean isAvailableRow_DiverJentPains() {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        boolean z = false;
        try {
            Cursor cursorRawQuery = writableDatabase.rawQuery("SELECT * FROM painsdiverjent", null);
            z = cursorRawQuery.getCount() > 0;
            cursorRawQuery.close();
        } catch (SQLiteException e) {
            e.printStackTrace();
            writableDatabase.close();
        }
        return z;
    }

    public boolean isAvailableRow_Treatment() {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        boolean z = false;
        try {
            Cursor cursorRawQuery = writableDatabase.rawQuery("SELECT * FROM treatment", null);
            z = cursorRawQuery.getCount() > 0;
            cursorRawQuery.close();
        } catch (SQLiteException e) {
            e.printStackTrace();
            writableDatabase.close();
        }
        return z;
    }

    public boolean isAvailableRow_Diver() {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        boolean z = false;
        try {
            Cursor cursorRawQuery = writableDatabase.rawQuery("SELECT * FROM diverjent", null);
            z = cursorRawQuery.getCount() > 0;
            cursorRawQuery.close();
        } catch (SQLiteException e) {
            e.printStackTrace();
            writableDatabase.close();
        }
        return z;
    }

    public boolean isAvailableRow_ShortcutDetails() {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        boolean z = false;
        try {
            Cursor cursorRawQuery = writableDatabase.rawQuery("SELECT * FROM shortcutextra", null);
            z = cursorRawQuery.getCount() > 0;
            cursorRawQuery.close();
        } catch (SQLiteException e) {
            e.printStackTrace();
            writableDatabase.close();
        }
        return z;
    }

    public boolean isAvailableRow_Method() {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        boolean z = false;
        try {
            Cursor cursorRawQuery = writableDatabase.rawQuery("SELECT * FROM method", null);
            z = cursorRawQuery.getCount() > 0;
            cursorRawQuery.close();
        } catch (SQLiteException e) {
            e.printStackTrace();
            writableDatabase.close();
        }
        return z;
    }

    public void AddDiverJentPains(List<DiverjentPain> list) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        for (int i = 0; i < list.size(); i++) {
            String json = list.get(i).getDiverjentDetails() != null ? new Gson().toJson(list.get(i).getDiverjentDetails()) : "";
            contentValues.put("id", list.get(i).getId());
            contentValues.put("namefa", list.get(i).getNameFa());
            contentValues.put("nameen", list.get(i).getNameEn());
            contentValues.put(KEY_DIVERJENTPAINS_DIVERJENTID, list.get(i).getDiverjentId());
            contentValues.put(KEY_DIVERJENTPAINS_ICON, list.get(i).getIcon());
            contentValues.put("ispremium", list.get(i).getIsPremium());
            contentValues.put(FirebaseAnalytics.Param.PRICE, legacyPurchaseValue(list.get(i).getPrice()));
            contentValues.put("sku", legacyPurchaseValue(list.get(i).getSku()));
            contentValues.put("ispub", list.get(i).getIsPublish());
            contentValues.put(KEY_DIVERJENTPAINS_detail, json);
            insertContentRow(writableDatabase, TABLE_DIVERJENTPAINS, contentValues);
        }
    }

    public DiverjentDetails getDiverjent_Detail_Data(String str) {
        DiverjentDetails diverjentDetails = new DiverjentDetails();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM diverjent WHERE namefa LIKE '%" + str + "%' GROUP BY id", null);
        this.arrayList = new ArrayList<>();
        if (cursorRawQuery.moveToFirst()) {
            Gson gson = new Gson();
            this.arrayList_AccessPoint = (ArrayList) gson.fromJson(cursorRawQuery.getString(6), new TypeToken<List<AccessPoint>>() { // from class: ir.acupuncture.platform.database.DBHelper.44
            }.getType());
            this.arrayList_ReturnPoint = (ArrayList) gson.fromJson(cursorRawQuery.getString(5), new TypeToken<List<ReturnPoint>>() { // from class: ir.acupuncture.platform.database.DBHelper.45
            }.getType());
            this.arrayList_FocusPoint = (ArrayList) gson.fromJson(cursorRawQuery.getString(4), new TypeToken<List<FocusPoint>>() { // from class: ir.acupuncture.platform.database.DBHelper.46
            }.getType());
            diverjentDetails.setId(cursorRawQuery.getString(0));
            diverjentDetails.setName(cursorRawQuery.getString(1));
            diverjentDetails.setSourceFa(cursorRawQuery.getString(2));
            diverjentDetails.setSourceEn(cursorRawQuery.getString(3));
            diverjentDetails.setFocusPoint(this.arrayList_FocusPoint);
            diverjentDetails.setReturnPoint(this.arrayList_ReturnPoint);
            diverjentDetails.setAccessPoint(this.arrayList_AccessPoint);
            diverjentDetails.setIcon(cursorRawQuery.getString(7));
            diverjentDetails.setIsPremium(cursorRawQuery.getString(8));
            diverjentDetails.setPrice(cursorRawQuery.getString(9));
            diverjentDetails.setSku(cursorRawQuery.getString(10));
            diverjentDetails.setIsPublish(cursorRawQuery.getString(11));
        }
        return diverjentDetails;
    }

    public void AddCategory(List<TangCat> list) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        for (int i = 0; i < list.size(); i++) {
            contentValues.put(this.KEY_CATEGORY_ID, list.get(i).getId());
            contentValues.put(this.KEY_CAT_NAME_FA, list.get(i).getNameFa());
            contentValues.put(this.KEY_CAT_NAME_EN, list.get(i).getNameEn());
            contentValues.put(this.KEY_CAT_ICON, list.get(i).getIcon());
            contentValues.put(this.KEY_CAT_IFPREMIUM, list.get(i).getIsPremium());
            contentValues.put(this.KEY_CAT_SKU, legacyPurchaseValue(list.get(i).getSku()));
            contentValues.put(this.KEY_CAT_PRICE, legacyPurchaseValue(list.get(i).getPrice()));
            contentValues.put(this.KEY_CAT_PUBLISHED, list.get(i).getIsPublish());
            insertContentRow(writableDatabase, TABLE_CATEGORY, contentValues);
        }
    }

    public ArrayList<PsychoPain> getAll_Psycho_Pain() {
        ArrayList<PsychoPain> arrayList = new ArrayList<>();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM psychopains GROUP BY id", null);
        if (cursorRawQuery.moveToFirst()) {
            do {
                PsychoPain psychoPain = new PsychoPain();
                Gson gson = new Gson();
                this.arrayList_signEn_pain = (List) gson.fromJson(cursorRawQuery.getString(5), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.47
                }.getType());
                this.arrayList_signFa_pain = (List) gson.fromJson(cursorRawQuery.getString(4), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.48
                }.getType());
                this.arrayList_treatment_pain = (List) gson.fromJson(cursorRawQuery.getString(6), new TypeToken<List<Treatment>>() { // from class: ir.acupuncture.platform.database.DBHelper.49
                }.getType());
                psychoPain.setId(cursorRawQuery.getString(0));
                psychoPain.setPId(cursorRawQuery.getString(1));
                psychoPain.setTitleFa(cursorRawQuery.getString(2));
                psychoPain.setTitleEn(cursorRawQuery.getString(3));
                psychoPain.setSignsFa(this.arrayList_signFa_pain);
                psychoPain.setSignsEn(this.arrayList_signEn_pain);
                psychoPain.setTreatment(this.arrayList_treatment_pain);
                psychoPain.setIsPublish(cursorRawQuery.getString(7));
                psychoPain.setBkMark(cursorRawQuery.getString(8));
                arrayList.add(psychoPain);
            } while (cursorRawQuery.moveToNext());
        }
        return arrayList;
    }

    public ArrayList<DiverjentDetails> getAllDiverjentDetails() {
        DiverjentDetails diverjentDetails = new DiverjentDetails();
        ArrayList<DiverjentDetails> arrayList = new ArrayList<>();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM diverjent GROUP BY id", null);
        if (cursorRawQuery.moveToFirst()) {
            do {
                Gson gson = new Gson();
                this.arrayList_AccessPoint = (ArrayList) gson.fromJson(cursorRawQuery.getString(6), new TypeToken<List<AccessPoint>>() { // from class: ir.acupuncture.platform.database.DBHelper.50
                }.getType());
                this.arrayList_ReturnPoint = (ArrayList) gson.fromJson(cursorRawQuery.getString(5), new TypeToken<List<ReturnPoint>>() { // from class: ir.acupuncture.platform.database.DBHelper.51
                }.getType());
                this.arrayList_FocusPoint = (ArrayList) gson.fromJson(cursorRawQuery.getString(4), new TypeToken<List<FocusPoint>>() { // from class: ir.acupuncture.platform.database.DBHelper.52
                }.getType());
                diverjentDetails.setId(cursorRawQuery.getString(0));
                diverjentDetails.setName(cursorRawQuery.getString(1));
                diverjentDetails.setSourceFa(cursorRawQuery.getString(2));
                diverjentDetails.setSourceEn(cursorRawQuery.getString(3));
                diverjentDetails.setFocusPoint(this.arrayList_FocusPoint);
                diverjentDetails.setReturnPoint(this.arrayList_ReturnPoint);
                diverjentDetails.setAccessPoint(this.arrayList_AccessPoint);
                diverjentDetails.setIcon(cursorRawQuery.getString(7));
                diverjentDetails.setIsPremium(cursorRawQuery.getString(8));
                diverjentDetails.setPrice(cursorRawQuery.getString(9));
                diverjentDetails.setSku(cursorRawQuery.getString(10));
                diverjentDetails.setIsPublish(cursorRawQuery.getString(11));
                if (hasPremiumAccess(diverjentDetails.getSku())) {
                    diverjentDetails.setIsPremium("0");
                }
                arrayList.add(diverjentDetails);
            } while (cursorRawQuery.moveToNext());
        }
        return arrayList;
    }

    public boolean isBookmarked(String str, String str2) {
        return getWritableDatabase().rawQuery(new StringBuilder().append("SELECT * FROM bookmark WHERE ").append(this.KEY_BOOKMARK_OBJECT_ID).append(" LIKE ").append(str).append(" AND ").append(this.KEY_BOOKMARK_METHOD_ID).append(" LIKE '").append(str2).append("'").toString(), null).getCount() > 0;
    }

    public ArrayList<Bookmark> getAllBookmarks() {
        ArrayList<Bookmark> arrayList = new ArrayList<>();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM bookmark", null);
        if (cursorRawQuery.moveToFirst()) {
            do {
                Bookmark bookmark = new Bookmark();
                bookmark.setId(cursorRawQuery.getInt(cursorRawQuery.getColumnIndex("id")));
                bookmark.setMethodId(cursorRawQuery.getString(cursorRawQuery.getColumnIndex("methodId")));
                bookmark.setObjectId(cursorRawQuery.getString(cursorRawQuery.getColumnIndex("objectId")));
                bookmark.setObjectNameFa(cursorRawQuery.getString(cursorRawQuery.getColumnIndex("objectNameFa")));
                bookmark.setObjectNameEn(cursorRawQuery.getString(cursorRawQuery.getColumnIndex("objectNameEn")));
                arrayList.add(bookmark);
            } while (cursorRawQuery.moveToNext());
        }
        return arrayList;
    }

    public ShortcutExtraPain getShortcutPain_Data(String str) {
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM shortcutpains WHERE id LIKE " + str + " GROUP BY id", null);
        ShortcutExtraPain shortcutExtraPain = new ShortcutExtraPain();
        if (cursorRawQuery.moveToFirst()) {
            do {
                this.detail_shortcutPain = (ShortcutDetails) new Gson().fromJson(cursorRawQuery.getString(9), new TypeToken<ShortcutDetails>() { // from class: ir.acupuncture.platform.database.DBHelper.53
                }.getType());
                shortcutExtraPain.setId(cursorRawQuery.getString(0));
                shortcutExtraPain.setNameFa(cursorRawQuery.getString(1));
                shortcutExtraPain.setNameEn(cursorRawQuery.getString(2));
                shortcutExtraPain.setSId(cursorRawQuery.getString(3));
                shortcutExtraPain.setIcon(cursorRawQuery.getString(4));
                shortcutExtraPain.setIsPremium(cursorRawQuery.getString(5));
                shortcutExtraPain.setPrice(cursorRawQuery.getString(6));
                shortcutExtraPain.setSku(cursorRawQuery.getString(7));
                shortcutExtraPain.setIsPublish(cursorRawQuery.getString(8));
                shortcutExtraPain.setShortcutDetails(this.detail_shortcutPain);
            } while (cursorRawQuery.moveToNext());
        }
        return shortcutExtraPain;
    }

    public String getDiverjentOfPain(String str) {
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT diverid FROM painsdiverjent WHERE namefa LIKE '" + str + "'", null);
        cursorRawQuery.moveToFirst();
        return cursorRawQuery.getString(cursorRawQuery.getColumnIndex(KEY_DIVERJENTPAINS_DIVERJENTID));
    }

    public String getDiverjentOfPain_diverId(String str) {
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT diverid FROM painsdiverjent WHERE id LIKE '" + str + "'", null);
        cursorRawQuery.moveToFirst();
        return cursorRawQuery.getString(cursorRawQuery.getColumnIndex(KEY_DIVERJENTPAINS_DIVERJENTID));
    }

    public Method getMethodInfo(String str) {
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM method WHERE nameFa LIKE '%" + str + "%' GROUP BY id", null);
        Method method = new Method();
        if (cursorRawQuery.moveToFirst()) {
            do {
                method.setId(cursorRawQuery.getString(0));
                method.setNameFa(cursorRawQuery.getString(1));
                method.setNameEn(cursorRawQuery.getString(2));
                method.setDate(cursorRawQuery.getString(3));
                method.setGuideFa(cursorRawQuery.getString(4));
                method.setGuideEn(cursorRawQuery.getString(5));
                method.setIcon(cursorRawQuery.getString(6));
                method.setIsPremium(cursorRawQuery.getString(7));
                method.setPrice(cursorRawQuery.getString(8));
                method.setSku(cursorRawQuery.getString(9));
                method.setIsPublish(cursorRawQuery.getString(10));
                method.setMoreDetailsFa(cursorRawQuery.getString(11));
                method.setMoreDetailsEn(cursorRawQuery.getString(12));
            } while (cursorRawQuery.moveToNext());
        }
        return method;
    }

    public Method getMethodInfo_Id(String str) {
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM method WHERE id LIKE '" + str + "' GROUP BY id", null);
        Method method = new Method();
        if (cursorRawQuery.moveToFirst()) {
            do {
                method.setId(cursorRawQuery.getString(0));
                method.setNameFa(cursorRawQuery.getString(1));
                method.setNameEn(cursorRawQuery.getString(2));
                method.setDate(cursorRawQuery.getString(3));
                method.setGuideFa(cursorRawQuery.getString(4));
                method.setGuideEn(cursorRawQuery.getString(5));
                method.setIcon(cursorRawQuery.getString(6));
                method.setIsPremium(cursorRawQuery.getString(7));
                method.setPrice(cursorRawQuery.getString(8));
                method.setSku(cursorRawQuery.getString(9));
                method.setIsPublish(cursorRawQuery.getString(10));
                method.setMoreDetailsFa(cursorRawQuery.getString(11));
                method.setMoreDetailsEn(cursorRawQuery.getString(12));
            } while (cursorRawQuery.moveToNext());
        }
        return method;
    }

    public ArrayList<PsychoPain> searchInPsychoPain(String str) {
        ArrayList<PsychoPain> arrayList = new ArrayList<>();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM psychopains WHERE titlefa LIKE '%" + str + "%' GROUP BY id", null);
        this.arrayList = new ArrayList<>();
        if (cursorRawQuery.moveToFirst()) {
            do {
                Gson gson = new Gson();
                this.arrayList_signFa = (List) gson.fromJson(cursorRawQuery.getString(4), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.54
                }.getType());
                this.arrayList_signEn = (List) gson.fromJson(cursorRawQuery.getString(5), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.55
                }.getType());
                this.arrayList_treatment = (List) gson.fromJson(cursorRawQuery.getString(6), new TypeToken<List<Treatment>>() { // from class: ir.acupuncture.platform.database.DBHelper.56
                }.getType());
                PsychoPain psychoPain = new PsychoPain();
                psychoPain.setId(cursorRawQuery.getString(0));
                psychoPain.setPId(cursorRawQuery.getString(1));
                psychoPain.setTitleFa(cursorRawQuery.getString(2));
                psychoPain.setTitleEn(cursorRawQuery.getString(3));
                psychoPain.setSignsFa(this.arrayList_signFa);
                psychoPain.setSignsEn(this.arrayList_signEn);
                psychoPain.setTreatment(this.arrayList_treatment);
                psychoPain.setIsPublish(cursorRawQuery.getString(7));
                psychoPain.setBkMark(cursorRawQuery.getString(8));
                arrayList.add(psychoPain);
            } while (cursorRawQuery.moveToNext());
        }
        return arrayList;
    }

    public ArrayList<DiverjentPain> searchIn_DiverjentPains(String str) {
        ArrayList<DiverjentPain> arrayList = new ArrayList<>();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM painsdiverjent WHERE namefa LIKE '%" + str + "%' GROUP BY id", null);
        if (cursorRawQuery.moveToFirst()) {
            do {
                DiverjentPain diverjentPain = new DiverjentPain();
                diverjentPain.setId(cursorRawQuery.getString(0));
                diverjentPain.setNameFa(cursorRawQuery.getString(1));
                diverjentPain.setNameEn(cursorRawQuery.getString(2));
                diverjentPain.setDiverjentId(cursorRawQuery.getString(3));
                diverjentPain.setIcon(cursorRawQuery.getString(4));
                diverjentPain.setIsPremium(cursorRawQuery.getString(5));
                diverjentPain.setPrice(cursorRawQuery.getString(6));
                diverjentPain.setSku(cursorRawQuery.getString(7));
                diverjentPain.setIsPublish(cursorRawQuery.getString(8));
                diverjentPain.setBkmark(cursorRawQuery.getString(9));
                arrayList.add(diverjentPain);
            } while (cursorRawQuery.moveToNext());
        }
        return arrayList;
    }

    public ArrayList<ShortcutExtraPain> searchIn_ShortcutExtra_Pains(String str) {
        ArrayList<ShortcutExtraPain> arrayList = new ArrayList<>();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM shortcutpains WHERE namefa LIKE '%" + str + "%' GROUP BY id", null);
        this.arrayList = new ArrayList<>();
        if (cursorRawQuery.moveToFirst()) {
            do {
                ShortcutExtraPain shortcutExtraPain = new ShortcutExtraPain();
                shortcutExtraPain.setId(cursorRawQuery.getString(0));
                shortcutExtraPain.setNameFa(cursorRawQuery.getString(1));
                shortcutExtraPain.setNameEn(cursorRawQuery.getString(2));
                shortcutExtraPain.setSId(cursorRawQuery.getString(3));
                shortcutExtraPain.setIcon(cursorRawQuery.getString(4));
                shortcutExtraPain.setIsPremium(cursorRawQuery.getString(5));
                shortcutExtraPain.setPrice(cursorRawQuery.getString(6));
                shortcutExtraPain.setSku(cursorRawQuery.getString(7));
                shortcutExtraPain.setIsPublish(cursorRawQuery.getString(8));
                arrayList.add(shortcutExtraPain);
            } while (cursorRawQuery.moveToNext());
        }
        return arrayList;
    }

    public ArrayList<DisharmonyPain> searchIn_Disharmony_Pains(String str) {
        ArrayList<DisharmonyPain> arrayList = new ArrayList<>();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM disharmony WHERE namefa LIKE '%" + str + "%' GROUP BY id", null);
        this.arrayList = new ArrayList<>();
        if (cursorRawQuery.moveToFirst()) {
            do {
                Gson gson = new Gson();
                gson.toJson(cursorRawQuery.getString(5));
                gson.toJson(cursorRawQuery.getString(6));
                gson.toJson(cursorRawQuery.getString(7));
                gson.toJson(cursorRawQuery.getString(8));
                List<String> list = (List) gson.fromJson(cursorRawQuery.getString(3), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.57
                }.getType());
                List<String> list2 = (List) gson.fromJson(cursorRawQuery.getString(4), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.58
                }.getType());
                List<String> list3 = (List) gson.fromJson(cursorRawQuery.getString(5), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.59
                }.getType());
                List<String> list4 = (List) gson.fromJson(cursorRawQuery.getString(6), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.60
                }.getType());
                List<Treatment> list5 = (List) gson.fromJson(cursorRawQuery.getString(7), new TypeToken<List<Treatment>>() { // from class: ir.acupuncture.platform.database.DBHelper.61
                }.getType());
                DisharmonyPain disharmonyPain = new DisharmonyPain();
                disharmonyPain.setId(cursorRawQuery.getString(0));
                disharmonyPain.setNameFa(cursorRawQuery.getString(1));
                disharmonyPain.setNameEn(cursorRawQuery.getString(2));
                disharmonyPain.setPublicSignsFa(list);
                disharmonyPain.setPublicSignsEn(list2);
                disharmonyPain.setSpecificSignsFa(list3);
                disharmonyPain.setSpecificSignsEn(list4);
                disharmonyPain.setTreatment(list5);
                disharmonyPain.setIcon(cursorRawQuery.getString(8));
                disharmonyPain.setIsPremium(cursorRawQuery.getString(9));
                disharmonyPain.setPrice(cursorRawQuery.getString(10));
                disharmonyPain.setSku(cursorRawQuery.getString(11));
                disharmonyPain.setIsPublish(cursorRawQuery.getString(12));
                arrayList.add(disharmonyPain);
            } while (cursorRawQuery.moveToNext());
        }
        return arrayList;
    }

    public ArrayList<TangPain> searchIn_Pain(String str) {
        ArrayList<TangPain> arrayList = new ArrayList<>();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery("SELECT * FROM pain WHERE title_fa LIKE '%" + str + "%' GROUP BY pain_id", null);
        if (cursorRawQuery.moveToFirst()) {
            do {
                TangPain tangPain = new TangPain();
                tangPain.setId(cursorRawQuery.getString(0));
                tangPain.setCatId(cursorRawQuery.getString(1));
                tangPain.setTitleFa(cursorRawQuery.getString(2));
                tangPain.setTitleEn(cursorRawQuery.getString(3));
                tangPain.setDescriptionFa(cursorRawQuery.getString(4));
                tangPain.setDescriptionEn(cursorRawQuery.getString(5));
                tangPain.setTreatmentFa(cursorRawQuery.getString(6));
                tangPain.setTreatmentEn(cursorRawQuery.getString(7));
                ArrayList<Treatment> arrayList2 = (ArrayList) new Gson().fromJson(cursorRawQuery.getString(8), new TypeToken<List<Treatment>>() { // from class: ir.acupuncture.platform.database.DBHelper.62
                }.getType());
                this.arrayList = arrayList2;
                tangPain.setTreatment(arrayList2);
                tangPain.setIsPublish(cursorRawQuery.getString(9));
                arrayList.add(tangPain);
            } while (cursorRawQuery.moveToNext());
        }
        return arrayList;
    }

    public DisharmonyPain getDisharmony_data(String str) {
        String str2 = "SELECT * FROM disharmony WHERE " + this.KEY_Disharmony_ID + " LIKE " + str + " GROUP BY " + this.KEY_Disharmony_ID;
        DisharmonyPain disharmonyPain = new DisharmonyPain();
        Cursor cursorRawQuery = getWritableDatabase().rawQuery(str2, null);
        this.arrayList = new ArrayList<>();
        if (cursorRawQuery.moveToFirst()) {
            Gson gson = new Gson();
            gson.toJson(cursorRawQuery.getString(5));
            gson.toJson(cursorRawQuery.getString(6));
            gson.toJson(cursorRawQuery.getString(7));
            gson.toJson(cursorRawQuery.getString(8));
            List<String> list = (List) gson.fromJson(cursorRawQuery.getString(3), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.63
            }.getType());
            List<String> list2 = (List) gson.fromJson(cursorRawQuery.getString(4), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.64
            }.getType());
            List<String> list3 = (List) gson.fromJson(cursorRawQuery.getString(5), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.65
            }.getType());
            List<String> list4 = (List) gson.fromJson(cursorRawQuery.getString(6), new TypeToken<List<String>>() { // from class: ir.acupuncture.platform.database.DBHelper.66
            }.getType());
            List<Treatment> list5 = (List) gson.fromJson(cursorRawQuery.getString(7), new TypeToken<List<Treatment>>() { // from class: ir.acupuncture.platform.database.DBHelper.67
            }.getType());
            disharmonyPain.setId(cursorRawQuery.getString(0));
            disharmonyPain.setNameFa(cursorRawQuery.getString(1));
            disharmonyPain.setNameEn(cursorRawQuery.getString(2));
            disharmonyPain.setPublicSignsFa(list);
            disharmonyPain.setPublicSignsEn(list2);
            disharmonyPain.setSpecificSignsFa(list3);
            disharmonyPain.setSpecificSignsEn(list4);
            disharmonyPain.setTreatment(list5);
            disharmonyPain.setIcon(cursorRawQuery.getString(8));
            disharmonyPain.setIsPremium(cursorRawQuery.getString(9));
            disharmonyPain.setPrice(cursorRawQuery.getString(10));
            disharmonyPain.setSku(cursorRawQuery.getString(11));
            disharmonyPain.setIsPublish(cursorRawQuery.getString(12));
        }
        return disharmonyPain;
    }
}
