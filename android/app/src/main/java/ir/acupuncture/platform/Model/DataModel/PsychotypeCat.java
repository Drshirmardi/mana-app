package ir.acupuncture.platform.Model.DataModel;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class PsychotypeCat {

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

    @SerializedName("subjectiveFa")
    @Expose
    private List<String> subjectiveFa = null;

    @SerializedName("subjectiveEn")
    @Expose
    private List<String> subjectiveEn = null;

    @SerializedName("objectiveFa")
    @Expose
    private List<String> objectiveFa = null;

    @SerializedName("objectiveEn")
    @Expose
    private List<String> objectiveEn = null;

    @SerializedName("psychoPains")
    @Expose
    private List<PsychoPain> psychoPains = null;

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

    public List<String> getSubjectiveFa() {
        return this.subjectiveFa;
    }

    public void setSubjectiveFa(List<String> list) {
        this.subjectiveFa = list;
    }

    public List<String> getSubjectiveEn() {
        return this.subjectiveEn;
    }

    public void setSubjectiveEn(List<String> list) {
        this.subjectiveEn = list;
    }

    public List<String> getObjectiveFa() {
        return this.objectiveFa;
    }

    public void setObjectiveFa(List<String> list) {
        this.objectiveFa = list;
    }

    public List<String> getObjectiveEn() {
        return this.objectiveEn;
    }

    public void setObjectiveEn(List<String> list) {
        this.objectiveEn = list;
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

    public List<PsychoPain> getPsychoPains() {
        return this.psychoPains;
    }

    public void setPsychoPains(List<PsychoPain> list) {
        this.psychoPains = list;
    }
}
