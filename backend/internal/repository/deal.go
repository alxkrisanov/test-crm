package repository

import (
	"crm-backend/internal/model"

	"gorm.io/gorm"
)

type DealRepository struct {
	db *gorm.DB
}

func NewDealRepository(db *gorm.DB) *DealRepository {
	return &DealRepository{db: db}
}

func (r *DealRepository) List() ([]model.Deal, error) {
	var deals []model.Deal
	err := r.db.Preload("Contact").Preload("Company").Find(&deals).Error
	return deals, err
}

func (r *DealRepository) GetByID(id uint) (*model.Deal, error) {
	var deal model.Deal
	err := r.db.Preload("Contact").Preload("Company").First(&deal, id).Error
	return &deal, err
}

func (r *DealRepository) Create(deal *model.Deal) error {
	return r.db.Create(deal).Error
}

func (r *DealRepository) Update(deal *model.Deal) error {
	return r.db.Save(deal).Error
}

func (r *DealRepository) Delete(id uint) error {
	return r.db.Delete(&model.Deal{}, id).Error
}
