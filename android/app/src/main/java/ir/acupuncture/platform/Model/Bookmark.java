package ir.acupuncture.platform.Model;

/* JADX INFO: loaded from: classes2.dex */
public class Bookmark {
    private int id;
    private String methodId;
    private String objectId;
    private String objectNameEn;
    private String objectNameFa;

    public int getId() {
        return this.id;
    }

    public void setId(int i) {
        this.id = i;
    }

    public String getObjectId() {
        return this.objectId;
    }

    public void setObjectId(String str) {
        this.objectId = str;
    }

    public String getMethodId() {
        return this.methodId;
    }

    public void setMethodId(String str) {
        this.methodId = str;
    }

    public String getObjectNameFa() {
        return this.objectNameFa;
    }

    public void setObjectNameFa(String str) {
        this.objectNameFa = str;
    }

    public String getObjectNameEn() {
        return this.objectNameEn;
    }

    public void setObjectNameEn(String str) {
        this.objectNameEn = str;
    }
}
