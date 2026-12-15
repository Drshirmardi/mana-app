package ir.acupuncture.platform.Model.DataModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class ResponseModel {

    @SerializedName("methods")
    @Expose
    private List<Method> methods = null;

    @SerializedName("content_version")
    @Expose
    private String contentVersion;

    public List<Method> getMethods() {
        return this.methods;
    }

    public void setMethods(List<Method> list) {
        this.methods = list;
    }

    public String getContentVersion() {
        return this.contentVersion;
    }
}
