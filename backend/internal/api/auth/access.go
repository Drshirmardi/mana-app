package auth

import (
	"context"
	"net/http"

	"mana-app/backend/internal/api/shared"
)

func (h *Handler) Authorize(w http.ResponseWriter, r *http.Request) (string, bool) {
	token := shared.Bearer(r)
	if token == "" {
		shared.WriteError(w, 401, "unauthorized")
		return "", false
	}
	var phone string
	err := h.db.QueryRowContext(r.Context(), `SELECT phone FROM ApiTokens WHERE tokenHash=? AND revokedAt IS NULL AND expiresAt>strftime('%Y-%m-%d %H:%M:%S','now')`, shared.TokenHash(token)).Scan(&phone)
	if err != nil {
		shared.WriteError(w, 401, "unauthorized")
		return "", false
	}
	return phone, true
}

func (h *Handler) HasEntitlement(r *http.Request, phone string) bool {
	var n int
	return h.db.QueryRowContext(r.Context(), `SELECT 1 FROM AppEntitlements WHERE phone=? AND startsAt<=strftime('%Y-%m-%d %H:%M:%S','now') AND expiresAt>strftime('%Y-%m-%d %H:%M:%S','now')`, phone).Scan(&n) == nil
}
func (h *Handler) IsPublicMethodIcon(ctx context.Context, id string) bool {
	var n int
	return h.db.QueryRowContext(ctx, `SELECT 1 FROM ManaPublicIcons WHERE mediaId=? LIMIT 1`, id).Scan(&n) == nil
}
