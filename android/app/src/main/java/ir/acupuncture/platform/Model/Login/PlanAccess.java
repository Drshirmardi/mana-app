package ir.acupuncture.platform.Model.Login;

import com.google.gson.annotations.SerializedName;

public class PlanAccess {
    @SerializedName("status") private String status;
    @SerializedName("active") private boolean active;
    @SerializedName("expires_at") private String expiresAt;
    public String getStatus() { return status; }
    public boolean isActive() { return active; }
    public String getExpiresAt() { return expiresAt; }
}
