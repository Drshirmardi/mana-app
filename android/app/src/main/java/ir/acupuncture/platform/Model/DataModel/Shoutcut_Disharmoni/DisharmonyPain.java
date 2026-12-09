package ir.acupuncture.platform.Model.DataModel.Shoutcut_Disharmoni;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import ir.acupuncture.platform.Model.DataModel.Treatment;
import java.io.Serializable;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class DisharmonyPain implements Serializable {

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

    @SerializedName("nameEn")
    @Expose
    private String nameEn;

    @SerializedName("nameFa")
    @Expose
    private String nameFa;

    @SerializedName(FirebaseAnalytics.Param.PRICE)
    @Expose
    private String price;

    @SerializedName("sku")
    @Expose
    private String sku;

    @SerializedName("publicSignsFa")
    @Expose
    private List<String> publicSignsFa = null;

    @SerializedName("publicSignsEn")
    @Expose
    private List<String> publicSignsEn = null;

    @SerializedName("specificSignsFa")
    @Expose
    private List<String> specificSignsFa = null;

    @SerializedName("specificSignsEn")
    @Expose
    private List<String> specificSignsEn = null;

    @SerializedName("treatment")
    @Expose
    private List<Treatment> treatment = null;

    public String getId() {
        return this.id;
    }

    public void setId(String str) {
        this.id = str;
    }

    public String getNameFa() {
        return this.nameFa;
    }

    public void setNameFa(String str) {
        this.nameFa = str;
    }

    public String getNameEn() {
        return this.nameEn;
    }

    public void setNameEn(String str) {
        this.nameEn = str;
    }

    public List<String> getPublicSignsFa() {
        return this.publicSignsFa;
    }

    public void setPublicSignsFa(List<String> list) {
        this.publicSignsFa = list;
    }

    public List<String> getPublicSignsEn() {
        return this.publicSignsEn;
    }

    public void setPublicSignsEn(List<String> list) {
        this.publicSignsEn = list;
    }

    public List<String> getSpecificSignsFa() {
        return this.specificSignsFa;
    }

    public void setSpecificSignsFa(List<String> list) {
        this.specificSignsFa = list;
    }

    public List<String> getSpecificSignsEn() {
        return this.specificSignsEn;
    }

    public void setSpecificSignsEn(List<String> list) {
        this.specificSignsEn = list;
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

    public String getSku() {
        return this.sku;
    }

    public void setSku(String str) {
        this.sku = str;
    }

    public String getIsPublish() {
        return this.isPublish;
    }

    public void setIsPublish(String str) {
        this.isPublish = str;
    }
}
