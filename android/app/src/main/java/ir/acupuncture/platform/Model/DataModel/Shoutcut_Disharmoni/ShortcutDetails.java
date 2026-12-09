package ir.acupuncture.platform.Model.DataModel.Shoutcut_Disharmoni;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import ir.acupuncture.platform.Model.DataModel.Treatment;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ShortcutDetails {

    @SerializedName("activing")
    @Expose
    private Treatment activing;

    @SerializedName("attachmentPoint")
    @Expose
    private List<Treatment> attachmentPoint = null;

    @SerializedName("copplePoint")
    @Expose
    private Treatment copplePoint;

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

    @SerializedName("masterPoint")
    @Expose
    private Treatment masterPoint;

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

    public Treatment getMasterPoint() {
        return this.masterPoint;
    }

    public void setMasterPoint(Treatment treatment) {
        this.masterPoint = treatment;
    }

    public Treatment getCopplePoint() {
        return this.copplePoint;
    }

    public void setCopplePoint(Treatment treatment) {
        this.copplePoint = treatment;
    }

    public Treatment getActiving() {
        return this.activing;
    }

    public void setActiving(Treatment treatment) {
        this.activing = treatment;
    }

    public List<Treatment> getAttachmentPoint() {
        return this.attachmentPoint;
    }

    public void setAttachmentPoint(List<Treatment> list) {
        this.attachmentPoint = list;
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
