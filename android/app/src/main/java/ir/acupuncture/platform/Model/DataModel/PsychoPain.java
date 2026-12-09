package ir.acupuncture.platform.Model.DataModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class PsychoPain implements Serializable {
    String BkMark;

    @SerializedName("id")
    @Expose
    private String id;

    @SerializedName("isPublish")
    @Expose
    private String isPublish;

    @SerializedName("pId")
    @Expose
    private String pId;

    @SerializedName("titleEn")
    @Expose
    private String titleEn;

    @SerializedName("titleFa")
    @Expose
    private String titleFa;

    @SerializedName("signsFa")
    @Expose
    private List<String> signsFa = null;

    @SerializedName("signsEn")
    @Expose
    private List<String> signsEn = null;

    @SerializedName("treatment")
    @Expose
    private List<Treatment> treatment = null;

    public String getBkMark() {
        return this.BkMark;
    }

    public void setBkMark(String str) {
        this.BkMark = str;
    }

    public String getId() {
        return this.id;
    }

    public void setId(String str) {
        this.id = str;
    }

    public String getPId() {
        return this.pId;
    }

    public void setPId(String str) {
        this.pId = str;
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

    public List<String> getSignsFa() {
        return this.signsFa;
    }

    public void setSignsFa(List<String> list) {
        this.signsFa = list;
    }

    public List<String> getSignsEn() {
        return this.signsEn;
    }

    public void setSignsEn(List<String> list) {
        this.signsEn = list;
    }

    public List<Treatment> getTreatment() {
        return this.treatment;
    }

    public void setTreatment(List<Treatment> list) {
        this.treatment = list;
    }

    public String getIsPublish() {
        return this.isPublish;
    }

    public void setIsPublish(String str) {
        this.isPublish = str;
    }
}
