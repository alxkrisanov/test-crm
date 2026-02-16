.PHONY: run build dev frontend migrate-up migrate-down mobile-build mobile-install

run:
	cd backend && go run ./cmd/server

build:
	cd backend && go build -o bin/server ./cmd/server

dev:
	cd backend && air

frontend:
	cd frontend && npm run dev

migrate-up:
	cd backend && go run ./cmd/server -migrate=up

migrate-down:
	cd backend && go run ./cmd/server -migrate=down

mobile-build:
	cd mobile && ./gradlew :androidApp:assembleDebug

mobile-install:
	cd mobile && ./gradlew :androidApp:installDebug
