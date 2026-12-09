package ir.acupuncture.platform.Model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import ir.acupuncture.platform.Model.DataModel.TangPain;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class AllData {

    @SerializedName("category")
    @Expose
    private List<Category> category = null;

    @SerializedName("pains")
    @Expose
    private List<TangPain> pains = null;

    public List<Category> getCategory() {
        return this.category;
    }

    public void setCategory(List<Category> list) {
        this.category = list;
    }

    public List<TangPain> getPains() {
        return this.pains;
    }

    public void setPains(List<TangPain> list) {
        this.pains = list;
    }
}
