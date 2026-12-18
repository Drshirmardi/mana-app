package api

import (
	"log/slog"
	"net/http"
	"time"
)

func (s *Server) logging(next http.Handler) http.Handler {
	return http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		started := time.Now()
		tracked := &trackedResponseWriter{ResponseWriter: w}
		next.ServeHTTP(tracked, r)
		duration := time.Since(started)
		if tracked.status >= 500 {
			slog.Error("request failed", "method", r.Method, "path", r.URL.Path, "status", tracked.status, "duration", duration.String())
		} else if duration > time.Second {
			slog.Warn("slow request", "method", r.Method, "path", r.URL.Path, "status", tracked.status, "duration", duration.String())
		}
	})
}

type trackedResponseWriter struct {
	http.ResponseWriter
	status int
}

func (w *trackedResponseWriter) WriteHeader(status int) {
	if w.status != 0 {
		return
	}
	w.status = status
	w.ResponseWriter.WriteHeader(status)
}

func (w *trackedResponseWriter) Write(body []byte) (int, error) {
	if w.status == 0 {
		w.WriteHeader(http.StatusOK)
	}
	return w.ResponseWriter.Write(body)
}

func (w *trackedResponseWriter) Flush() {
	if w.status == 0 {
		w.WriteHeader(http.StatusOK)
	}
	if flusher, ok := w.ResponseWriter.(http.Flusher); ok {
		flusher.Flush()
	}
}

func (w *trackedResponseWriter) Unwrap() http.ResponseWriter { return w.ResponseWriter }
func (s *Server) securityHeaders(next http.Handler) http.Handler {
	return http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		w.Header().Set("X-Content-Type-Options", "nosniff")
		w.Header().Set("Referrer-Policy", "strict-origin-when-cross-origin")
		next.ServeHTTP(w, r)
	})
}
