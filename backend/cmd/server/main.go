package main

import (
	"fmt"
	"log"
	"net/http"

	"crm-backend/internal/config"
	"crm-backend/internal/database"
	"crm-backend/internal/router"
)

func main() {
	cfg := config.Load()
	db := database.Connect(cfg)

	r := router.New(db)

	addr := fmt.Sprintf(":%s", cfg.ServerPort)
	log.Printf("server starting on %s", addr)
	if err := http.ListenAndServe(addr, r); err != nil {
		log.Fatalf("server failed: %v", err)
	}
}
