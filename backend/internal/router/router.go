package router

import (
	"crm-backend/internal/handler"
	"crm-backend/internal/middleware"
	"crm-backend/internal/repository"

	"github.com/go-chi/chi/v5"
	chimw "github.com/go-chi/chi/v5/middleware"
	"gorm.io/gorm"
)

func New(db *gorm.DB) *chi.Mux {
	r := chi.NewRouter()

	r.Use(chimw.Logger)
	r.Use(chimw.Recoverer)
	r.Use(middleware.CORS)

	contactRepo := repository.NewContactRepository(db)
	companyRepo := repository.NewCompanyRepository(db)
	dealRepo := repository.NewDealRepository(db)
	taskRepo := repository.NewTaskRepository(db)
	dashboardRepo := repository.NewDashboardRepository(db)

	contacts := handler.NewContactHandler(contactRepo)
	companies := handler.NewCompanyHandler(companyRepo)
	deals := handler.NewDealHandler(dealRepo)
	tasks := handler.NewTaskHandler(taskRepo)
	dashboard := handler.NewDashboardHandler(dashboardRepo)

	r.Route("/api", func(r chi.Router) {
		r.Route("/contacts", func(r chi.Router) {
			r.Get("/", contacts.List)
			r.Post("/", contacts.Create)
			r.Get("/{id}", contacts.Get)
			r.Put("/{id}", contacts.Update)
			r.Delete("/{id}", contacts.Delete)
		})

		r.Route("/companies", func(r chi.Router) {
			r.Get("/", companies.List)
			r.Post("/", companies.Create)
			r.Get("/{id}", companies.Get)
			r.Put("/{id}", companies.Update)
			r.Delete("/{id}", companies.Delete)
		})

		r.Route("/deals", func(r chi.Router) {
			r.Get("/", deals.List)
			r.Post("/", deals.Create)
			r.Get("/{id}", deals.Get)
			r.Put("/{id}", deals.Update)
			r.Delete("/{id}", deals.Delete)
		})

		r.Route("/tasks", func(r chi.Router) {
			r.Get("/", tasks.List)
			r.Post("/", tasks.Create)
			r.Get("/{id}", tasks.Get)
			r.Put("/{id}", tasks.Update)
			r.Delete("/{id}", tasks.Delete)
		})

		r.Get("/dashboard/stats", dashboard.Stats)
	})

	return r
}
