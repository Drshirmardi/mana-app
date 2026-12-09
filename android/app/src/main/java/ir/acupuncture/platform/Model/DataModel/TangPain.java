package ir.acupuncture.platform.Model.DataModel;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class TangPain {
    String Bkmark;

    @SerializedName("catId")
    @Expose
    private String catId;

    @SerializedName("descriptionEn")
    @Expose
    private String descriptionEn;

    @SerializedName("descriptionFa")
    @Expose
    private String descriptionFa;

    @SerializedName("icon")
    @Expose
    private String icon;

    @SerializedName("id")
    @Expose
    private String id;

    @SerializedName("isPremium")
    @Expose
    private String isPremium;

    @SerializedName("isPublish")
    @Expose
    private String isPublish;

    @SerializedName(FirebaseAnalytics.Param.PRICE)
    @Expose
    private String price;

    @SerializedName("titleEn")
    @Expose
    private String titleEn;

    @SerializedName("titleFa")
    @Expose
    private String titleFa;

    @SerializedName("treatment")
    @Expose
    private List<Treatment> treatment = null;

    @SerializedName("treatmentEn")
    @Expose
    private String treatmentEn;

    @SerializedName("treatmentFa")
    @Expose
    private String treatmentFa;

    public String getBkmark() {
        return this.Bkmark;
    }

    public void setBkmark(String str) {
        this.Bkmark = str;
    }

    public String getId() {
        return this.id;
    }

    public void setId(String str) {
        this.id = str;
    }

    public String getCatId() {
        return this.catId;
    }

    public void setCatId(String str) {
        this.catId = str;
    }

    public String getTitleFa() {
        return this.titleFa;
    }

    public void setTitleFa(String str) {
        this.titleFa = str;
    }

    public String getTitleEn() {
        return this.titleEn;
    }

    public void setTitleEn(String str) {
        this.titleEn = str;
    }

    public String getDescriptionFa() {
        return this.descriptionFa;
    }

    public void setDescriptionFa(String str) {
        this.descriptionFa = str;
    }

    public String getDescriptionEn() {
        return this.descriptionEn;
    }

    public void setDescriptionEn(String str) {
        this.descriptionEn = str;
    }

    public String getTreatmentFa() {
        return this.treatmentFa;
    }

    public void setTreatmentFa(String str) {
        this.treatmentFa = str;
    }

    public String getTreatmentEn() {
        return this.treatmentEn;
    }

    public void setTreatmentEn(String str) {
        this.treatmentEn = str;
    }

    public List<Treatment> getTreatment() {
        return this.treatment;
    }

    public void setTreatment(List<Treatment> list) {
        this.treatment = list;
    }

    public String getIcon() {
        return this.icon;
    }

    public void setIcon(String str) {
        this.icon = str;
    }

    public String getIsPremium() {
        return this.isPremium;
    }

    public void setIsPremium(String str) {
        this.isPremium = str;
    }

    public String getPrice() {
        return this.price;
    }

    public void setPrice(String str) {
        this.price = str;
    }

    public String getIsPublish() {
        return this.isPublish;
    }

    public void setIsPublish(String str) {
        this.isPublish = str;
    }
}
