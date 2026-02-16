# CRM Project

## Tech Stack
- **Backend:** Go 1.22+, Chi router, GORM, PostgreSQL 16
- **Frontend:** React 18, TypeScript, Vite, TanStack Query, Tailwind CSS

## Project Structure
- `backend/` — Go API server (Chi + GORM)
- `frontend/` — React SPA (Vite + TypeScript)
- `docker-compose.yml` — PostgreSQL

## Development

```bash
# Start Postgres
docker compose up -d

# Run backend (port 8080)
make run

# Run frontend dev server (port 5173, proxies /api to backend)
make frontend
```

## Key Conventions
- REST API under `/api/` prefix
- GORM models in `backend/internal/model/`
- Handlers accept/return JSON
- Frontend API hooks use TanStack Query in `frontend/src/api/`
- All entity pages follow list + detail/edit pattern
