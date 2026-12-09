package ir.acupuncture.platform.Model.DataModel.Diverjent;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class DiverjentDetails {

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

    @SerializedName("name")
    @Expose
    private String name;

    @SerializedName(FirebaseAnalytics.Param.PRICE)
    @Expose
    private String price;

    @SerializedName("sku")
    @Expose
    private String sku;

    @SerializedName("sourceEn")
    @Expose
    private String sourceEn;

    @SerializedName("sourceFa")
    @Expose
    private String sourceFa;

    @SerializedName("focusPoint")
    @Expose
    private List<FocusPoint> focusPoint = null;

    @SerializedName("returnPoint")
    @Expose
    private List<ReturnPoint> returnPoint = null;

    @SerializedName("accessPoint")
    @Expose
    private List<AccessPoint> accessPoint = null;

    public String getId() {
        return this.id;
    }

    public void setId(String str) {
        this.id = str;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String str) {
        this.name = str;
    }

    public String getSourceFa() {
        return this.sourceFa;
    }

    public void setSourceFa(String str) {
        this.sourceFa = str;
    }

    public String getSourceEn() {
        return this.sourceEn;
    }

    public void setSourceEn(String str) {
        this.sourceEn = str;
    }

    public List<FocusPoint> getFocusPoint() {
        return this.focusPoint;
    }

    public void setFocusPoint(List<FocusPoint> list) {
        this.focusPoint = list;
    }

    public List<ReturnPoint> getReturnPoint() {
        return this.returnPoint;
    }

    public void setReturnPoint(List<ReturnPoint> list) {
        this.returnPoint = list;
    }

    public List<AccessPoint> getAccessPoint() {
        return this.accessPoint;
    }

    public void setAccessPoint(List<AccessPoint> list) {
        this.accessPoint = list;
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
