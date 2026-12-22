package main

import (
	"context"
	"errors"
	"fmt"
	"log/slog"
	"net/http"
	"os"
	"os/signal"
	"path/filepath"
	"syscall"
	"time"

	"mana-app/backend/internal/api"
	contentapi "mana-app/backend/internal/api/content"
	"mana-app/backend/internal/config"
	"mana-app/backend/internal/database"
)

func main() {
	slog.SetDefault(slog.New(slog.NewJSONHandler(os.Stdout, nil)))
	if len(os.Args) > 1 && os.Args[1] == "financial-diff" {
		if len(os.Args) != 5 {
			fmt.Fprintln(os.Stderr, "usage: mana-server financial-diff <baseline.sqlite> <current.sqlite> <output.jsonl>")
			os.Exit(2)
		}
		ctx, cancel := context.WithTimeout(context.Background(), 10*time.Minute)
		defer cancel()
		if err := financialDiff(ctx, os.Args[2], os.Args[3], os.Args[4]); err != nil {
			slog.Error("financial diff failed", "error", err)
			os.Exit(1)
		}
		return
	}
	if len(os.Args) > 1 && os.Args[1] == "healthcheck" {
		address := os.Getenv("MANA_LISTEN_ADDR")
		if address == "" {
			address = ":8080"
		}
		if len(address) > 0 && address[0] == ':' {
			address = "127.0.0.1" + address
		}
		client := http.Client{Timeout: 2 * time.Second}
		response, err := client.Get("http://" + address + "/health/ready")
		if err != nil || response.StatusCode != http.StatusOK {
			os.Exit(1)
		}
		response.Body.Close()
		return
	}
	if len(os.Args) > 1 && os.Args[1] == "backup" {
		cfg, err := config.Load()
		if err != nil {
			slog.Error("load config", "error", err)
			os.Exit(1)
		}
		ctx, cancel := context.WithTimeout(context.Background(), 10*time.Minute)
		defer cancel()
		db, err := database.Open(ctx, cfg.DataDir)
		if err != nil {
			slog.Error("open database", "error", err)
			os.Exit(1)
		}
		defer db.Close()
		name := "mana-" + time.Now().UTC().Format("20060102T150405.000000000Z") + ".sqlite"
		path := filepath.Join(cfg.DataDir, "backups", name)
		if err = database.Backup(ctx, db, path); err != nil {
			slog.Error("create database backup", "error", err)
			os.Exit(1)
		}
		fmt.Println(path)
		return
	}
	cfg, err := config.Load()
	if err != nil {
		slog.Error("load config", "error", err)
		os.Exit(1)
	}
	if err = cfg.ValidateProduction(); err != nil {
		slog.Error("invalid production configuration", "error", err)
		os.Exit(1)
	}
	ctx, stop := signal.NotifyContext(context.Background(), os.Interrupt, syscall.SIGTERM)
	defer stop()
	if info, statErr := os.Stat(filepath.Join(cfg.DataDir, "database", "mana.sqlite")); statErr != nil || !info.Mode().IsRegular() {
		slog.Error("database file is required in the data directory", "path", filepath.Join(cfg.DataDir, "database", "mana.sqlite"), "error", statErr)
		os.Exit(1)
	}
	db, err := database.Open(ctx, cfg.DataDir)
	if err != nil {
		slog.Error("open database", "error", err)
		os.Exit(1)
	}
	defer db.Close()
	if err = contentapi.RebasePublishedMedia(ctx, db, cfg.PublicAPIURL); err != nil {
		slog.Error("update published media URLs", "error", err)
		os.Exit(1)
	}
	if err = contentapi.EnsureContentArtifacts(ctx, db, cfg.DataDir); err != nil {
		slog.Error("prepare published content artifacts", "error", err)
		os.Exit(1)
	}
	server := &http.Server{Addr: cfg.ListenAddr, Handler: api.New(db, cfg), ReadHeaderTimeout: 5 * time.Second, ReadTimeout: 20 * time.Second, WriteTimeout: 2 * time.Minute, IdleTimeout: 60 * time.Second, MaxHeaderBytes: 16 << 10}
	go func() {
		<-ctx.Done()
		shutdown, cancel := context.WithTimeout(context.Background(), 15*time.Second)
		defer cancel()
		if err := server.Shutdown(shutdown); err != nil {
			slog.Error("shutdown server", "error", err)
		}
	}()
	slog.Info("Mana API starting", "address", cfg.ListenAddr)
	if err := server.ListenAndServe(); err != nil && !errors.Is(err, http.ErrServerClosed) {
		slog.Error("serve", "error", err)
		os.Exit(1)
	}
}
