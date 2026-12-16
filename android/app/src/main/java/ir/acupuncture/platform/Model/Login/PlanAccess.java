package ir.acupuncture.platform.Model.Login;

import com.google.gson.annotations.SerializedName;

public class PlanAccess {
    @SerializedName("status") private String status;
    @SerializedName("active") private boolean active;
    @SerializedName("expires_at") private String expiresAt;
    @SerializedName("starts_at") private String startsAt;
    @SerializedName("server_now") private String serverNow;
    @SerializedName("token_expires_at") private String tokenExpiresAt;
    @SerializedName("manifest_version") private String manifestVersion;
    @SerializedName("content_version") private String contentVersion;
    @SerializedName("plan") private Plan plan;

    public String getTokenExpiresAt() { return tokenExpiresAt; }
    public String getManifestVersion() { return manifestVersion; }
    public String getStatus() { return status; }
    public boolean isActive() { return active; }
    public String getExpiresAt() { return expiresAt; }
    public String getStartsAt() { return startsAt; }
    public String getServerNow() { return serverNow; }
    public String getContentVersion() { return contentVersion; }
    public Plan getPlan() { return plan; }

    public static class Plan {
        @SerializedName("price") private String price;
        @SerializedName("price_unit") private String priceUnit;
        @SerializedName("price_irr") private Long priceIrr;
        @SerializedName("currency") private String currency;
        @SerializedName("duration_days") private int durationDays;
        @SerializedName("enabled") private boolean enabled;
        @SerializedName("checkout_enabled") private boolean checkoutEnabled;

        public String getPrice() { return price; }
        public String getPriceUnit() { return priceUnit; }
        public Long getPriceIrr() { return priceIrr; }
        public String getCurrency() { return currency; }
        public int getDurationDays() { return durationDays; }
        public boolean isEnabled() { return enabled; }
        public boolean isCheckoutEnabled() { return checkoutEnabled; }
    }
}
