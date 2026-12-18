package api

import (
	"database/sql"
	"net/http"

	"mana-app/backend/internal/config"
	adminapi "mana-app/backend/internal/api/admin"
	aiapi "mana-app/backend/internal/api/ai"
	"mana-app/backend/internal/api/auth"
	billapi "mana-app/backend/internal/api/billing"
	contentapi "mana-app/backend/internal/api/content"
	updatesapi "mana-app/backend/internal/api/updates"

	"mana-app/backend/internal/api/shared"
)

type Server struct {
	db      *sql.DB
	cfg     config.Config
	mux     *http.ServeMux
	auth    *auth.Handler
	ai      *aiapi.Handler
	billing *billapi.Handler
	content *contentapi.Handler
	admin   *adminapi.Handler
	updates *updatesapi.Handler
}

func New(db *sql.DB, cfg config.Config) http.Handler {
	authHandler := auth.New(db, cfg)
	s := &Server{db: db, cfg: cfg, mux: http.NewServeMux(), auth: authHandler}
	s.ai = aiapi.New(db, cfg, authHandler)
	s.billing = billapi.New(db, cfg)
	s.content = contentapi.New(db, cfg, authHandler)
	s.admin = adminapi.New(db, cfg)
	s.updates = updatesapi.New(cfg)
	s.routes()
	return s.logging(s.securityHeaders(s.mux))
}

func (s *Server) routes() {
	s.mux.HandleFunc("GET /health", s.health)
	s.mux.HandleFunc("GET /health/live", func(w http.ResponseWriter, _ *http.Request) {
		shared.WriteJSON(w, 200, map[string]string{"status": "ok"})
	})
	s.mux.HandleFunc("GET /health/ready", s.ready)
	s.admin.RegisterRoutes(s.mux, s.diagnostics)
	s.updates.RegisterRoutes(s.mux)
	s.auth.RegisterRoutes(s.mux)
	s.ai.RegisterRoutes(s.mux)
	s.billing.RegisterRoutes(s.mux)
	s.content.RegisterRoutes(s.mux)
}
