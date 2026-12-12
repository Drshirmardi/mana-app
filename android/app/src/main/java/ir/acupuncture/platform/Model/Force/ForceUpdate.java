package ir.acupuncture.platform.Model.Force;

import com.google.gson.annotations.SerializedName;

/* JADX INFO: loaded from: classes2.dex */
public class ForceUpdate {

    @SerializedName("mode")
    private String mMode;

    @SerializedName("forceEnable")
    private Boolean mForceEnable;

    @SerializedName("lastVC")
    private Long mLastVC;

    @SerializedName("link")
    private String mLink;

    @SerializedName("msgEn")
    private String mMsgEn;

    @SerializedName("msgFa")
    private String mMsgFa;

    @SerializedName("skipEnable")
    private Boolean mSkipEnable;

    public String getMode() {
        return this.mMode;
    }

    public void setMode(String mode) {
        this.mMode = mode;
    }

    public Boolean getForceEnable() {
        return this.mForceEnable;
    }

    public void setForceEnable(Boolean bool) {
        this.mForceEnable = bool;
    }

    public Long getLastVC() {
        return this.mLastVC;
    }

    public void setLastVC(Long l) {
        this.mLastVC = l;
    }

    public String getLink() {
        return this.mLink;
    }

    public void setLink(String str) {
        this.mLink = str;
    }

    public String getMsgEn() {
        return this.mMsgEn;
    }

    public void setMsgEn(String str) {
        this.mMsgEn = str;
    }

    public String getMsgFa() {
        return this.mMsgFa;
    }

    public void setMsgFa(String str) {
        this.mMsgFa = str;
    }

    public Boolean getSkipEnable() {
        return this.mSkipEnable;
    }

    public void setSkipEnable(Boolean bool) {
        this.mSkipEnable = bool;
    }
}
