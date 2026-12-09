package ir.acupuncture.platform.Model.DataModel.Diverjent;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class AccessPoint {
    private boolean expanded;

    @SerializedName("id")
    @Expose
    private String id;

    @SerializedName("imageUrls")
    @Expose
    private List<String> imageUrls = null;

    @SerializedName("title")
    @Expose
    private String title;

    public boolean isExpanded() {
        return this.expanded;
    }

    public void setExpanded(boolean z) {
        this.expanded = z;
    }

    public String getId() {
        return this.id;
    }

    public void setId(String str) {
        this.id = str;
    }

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String str) {
        this.title = str;
    }

    public List<String> getImageUrls() {
        return this.imageUrls;
    }

    public void setImageUrls(List<String> list) {
        this.imageUrls = list;
    }
}
