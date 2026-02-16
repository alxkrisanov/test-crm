package repository

import (
	"crm-backend/internal/model"

	"gorm.io/gorm"
)

type DashboardRepository struct {
	db *gorm.DB
}

func NewDashboardRepository(db *gorm.DB) *DashboardRepository {
	return &DashboardRepository{db: db}
}

type DashboardStats struct {
	TotalContacts  int64   `json:"total_contacts"`
	TotalCompanies int64   `json:"total_companies"`
	TotalDeals     int64   `json:"total_deals"`
	TotalTasks     int64   `json:"total_tasks"`
	OpenTasks      int64   `json:"open_tasks"`
	TotalDealValue float64 `json:"total_deal_value"`
	DealsByStage   []struct {
		Stage string `json:"stage"`
		Count int64  `json:"count"`
		Value float64 `json:"value"`
	} `json:"deals_by_stage"`
}

func (r *DashboardRepository) GetStats() (*DashboardStats, error) {
	var stats DashboardStats

	r.db.Model(&model.Contact{}).Count(&stats.TotalContacts)
	r.db.Model(&model.Company{}).Count(&stats.TotalCompanies)
	r.db.Model(&model.Deal{}).Count(&stats.TotalDeals)
	r.db.Model(&model.Task{}).Count(&stats.TotalTasks)
	r.db.Model(&model.Task{}).Where("completed = ?", false).Count(&stats.OpenTasks)

	var totalValue *float64
	r.db.Model(&model.Deal{}).Select("COALESCE(SUM(value), 0)").Scan(&totalValue)
	if totalValue != nil {
		stats.TotalDealValue = *totalValue
	}

	r.db.Model(&model.Deal{}).
		Select("stage, COUNT(*) as count, COALESCE(SUM(value), 0) as value").
		Group("stage").
		Scan(&stats.DealsByStage)

	return &stats, nil
}
