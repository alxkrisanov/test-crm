package repository

import (
	"crm-backend/internal/model"

	"gorm.io/gorm"
)

type ContactRepository struct {
	db *gorm.DB
}

func NewContactRepository(db *gorm.DB) *ContactRepository {
	return &ContactRepository{db: db}
}

func (r *ContactRepository) List() ([]model.Contact, error) {
	var contacts []model.Contact
	err := r.db.Preload("Company").Find(&contacts).Error
	return contacts, err
}

func (r *ContactRepository) GetByID(id uint) (*model.Contact, error) {
	var contact model.Contact
	err := r.db.Preload("Company").First(&contact, id).Error
	return &contact, err
}

func (r *ContactRepository) Create(contact *model.Contact) error {
	return r.db.Create(contact).Error
}

func (r *ContactRepository) Update(contact *model.Contact) error {
	return r.db.Save(contact).Error
}

func (r *ContactRepository) Delete(id uint) error {
	return r.db.Delete(&model.Contact{}, id).Error
}
