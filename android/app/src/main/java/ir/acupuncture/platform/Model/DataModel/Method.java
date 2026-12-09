package ir.acupuncture.platform.Model.DataModel;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import ir.acupuncture.platform.Model.DataModel.Diverjent.DiverjentPain;
import ir.acupuncture.platform.Model.DataModel.Shoutcut_Disharmoni.DisharmonyPain;
import ir.acupuncture.platform.Model.DataModel.Shoutcut_Disharmoni.ShortcutExtraPain;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class Method {

    @SerializedName("guideEn")
    @Expose
    private String guideEn;

    @SerializedName("guideFa")
    @Expose
    private String guideFa;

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

    @SerializedName("moreDetailsEn")
    @Expose
    private String moreDetailsEn;

    @SerializedName("moreDetailsFa")
    @Expose
    private String moreDetailsFa;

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

    @SerializedName("date")
    @Expose
    private String date = null;

    @SerializedName("tangCats")
    @Expose
    private List<TangCat> tangCats = null;

    @SerializedName("psychotypeCats")
    @Expose
    private List<PsychotypeCat> psychotypeCats = null;

    @SerializedName("diverjentPains")
    @Expose
    private List<DiverjentPain> diverjentPains = null;

    @SerializedName("shortcutExtraPains")
    @Expose
    private List<ShortcutExtraPain> shortcutExtraPains = null;

    @SerializedName("disharmonyPains")
    @Expose
    private List<DisharmonyPain> disharmonyPains = null;

    public String getDate() {
        return this.date;
    }

    public void setDate(String str) {
        this.date = str;
    }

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

    public String getGuideFa() {
        return this.guideFa;
    }

    public void setGuideFa(String str) {
        this.guideFa = str;
    }

    public String getGuideEn() {
        return this.guideEn;
    }

    public void setGuideEn(String str) {
        this.guideEn = str;
    }

    public String getMoreDetailsFa() {
        return this.moreDetailsFa;
    }

    public void setMoreDetailsFa(String str) {
        this.moreDetailsFa = str;
    }

    public String getMoreDetailsEn() {
        return this.moreDetailsEn;
    }

    public void setMoreDetailsEn(String str) {
        this.moreDetailsEn = str;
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

    public List<TangCat> getTangCats() {
        return this.tangCats;
    }

    public void setTangCats(List<TangCat> list) {
        this.tangCats = list;
    }

    public List<PsychotypeCat> getPsychotypeCats() {
        return this.psychotypeCats;
    }

    public void setPsychotypeCats(List<PsychotypeCat> list) {
        this.psychotypeCats = list;
    }

    public List<DiverjentPain> getDiverjentPains() {
        return this.diverjentPains;
    }

    public void setDiverjentPains(List<DiverjentPain> list) {
        this.diverjentPains = list;
    }

    public List<ShortcutExtraPain> getShortcutExtraPains() {
        return this.shortcutExtraPains;
    }

    public void setShortcutExtraPains(List<ShortcutExtraPain> list) {
        this.shortcutExtraPains = list;
    }

    public List<DisharmonyPain> getDisharmonyPains() {
        return this.disharmonyPains;
    }

    public void setDisharmonyPains(List<DisharmonyPain> list) {
        this.disharmonyPains = list;
    }
}
