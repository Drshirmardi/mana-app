package api

import (
	"context"
	"net/http"
	"runtime"
	"time"

	"mana-app/backend/internal/api/shared"
)

func (s *Server) diagnostics(w http.ResponseWriter, _ *http.Request) {
	stats := s.db.Stats()
	var memory runtime.MemStats
	runtime.ReadMemStats(&memory)
	shared.WriteJSON(w, http.StatusOK, map[string]any{
		"database": map[string]any{
			"open_connections": stats.OpenConnections,
			"in_use":           stats.InUse,
			"wait_count":       stats.WaitCount,
			"wait_duration_ms": float64(stats.WaitDuration) / float64(time.Millisecond),
		},
		"process": map[string]any{
			"heap_bytes":    memory.HeapAlloc,
			"runtime_bytes": memory.Sys,
			"goroutines":    runtime.NumGoroutine(),
		},
	})
}

func (s *Server) health(w http.ResponseWriter, r *http.Request) {
	ctx, cancel := context.WithTimeout(r.Context(), 2*time.Second)
	defer cancel()
	if err := s.db.PingContext(ctx); err != nil {
		shared.WriteJSON(w, 503, map[string]string{"status": "unavailable"})
		return
	}
	shared.WriteJSON(w, 200, map[string]string{"status": "ok"})
}

func (s *Server) ready(w http.ResponseWriter, r *http.Request) {
	ctx, cancel := context.WithTimeout(r.Context(), 2*time.Second)
	defer cancel()
	if err := s.db.PingContext(ctx); err != nil {
		shared.WriteJSON(w, 503, map[string]string{"status": "unavailable"})
		return
	}
	var available int
	err := s.db.QueryRowContext(ctx, `SELECT 1 FROM ManaContent WHERE singleton=1 AND length(contentGzip)>0`).Scan(&available)
	if err != nil {
		shared.WriteJSON(w, 503, map[string]string{"status": "content unavailable"})
		return
	}
	shared.WriteJSON(w, 200, map[string]string{"status": "ok"})
}
