package model

import (
	"time"

	"gorm.io/gorm"
)

type Company struct {
	ID        uint           `json:"id" gorm:"primaryKey"`
	Name      string         `json:"name" gorm:"not null"`
	Domain    string         `json:"domain"`
	Industry  string         `json:"industry"`
	Address   string         `json:"address"`
	CreatedAt time.Time      `json:"created_at"`
	UpdatedAt time.Time      `json:"updated_at"`
	DeletedAt gorm.DeletedAt `json:"-" gorm:"index"`
}

type Contact struct {
	ID        uint           `json:"id" gorm:"primaryKey"`
	Name      string         `json:"name" gorm:"not null"`
	Email     string         `json:"email"`
	Phone     string         `json:"phone"`
	CompanyID *uint          `json:"company_id"`
	Company   *Company       `json:"company,omitempty" gorm:"foreignKey:CompanyID"`
	Notes     string         `json:"notes"`
	CreatedAt time.Time      `json:"created_at"`
	UpdatedAt time.Time      `json:"updated_at"`
	DeletedAt gorm.DeletedAt `json:"-" gorm:"index"`
}

type DealStage string

const (
	StageLead        DealStage = "lead"
	StageQualified   DealStage = "qualified"
	StageProposal    DealStage = "proposal"
	StageNegotiation DealStage = "negotiation"
	StageWon         DealStage = "won"
	StageLost        DealStage = "lost"
)

type Deal struct {
	ID                uint           `json:"id" gorm:"primaryKey"`
	Title             string         `json:"title" gorm:"not null"`
	Value             float64        `json:"value"`
	Currency          string         `json:"currency" gorm:"default:USD"`
	Stage             DealStage      `json:"stage" gorm:"default:lead"`
	ContactID         *uint          `json:"contact_id"`
	Contact           *Contact       `json:"contact,omitempty" gorm:"foreignKey:ContactID"`
	CompanyID         *uint          `json:"company_id"`
	Company           *Company       `json:"company,omitempty" gorm:"foreignKey:CompanyID"`
	ExpectedCloseDate *time.Time     `json:"expected_close_date"`
	CreatedAt         time.Time      `json:"created_at"`
	UpdatedAt         time.Time      `json:"updated_at"`
	DeletedAt         gorm.DeletedAt `json:"-" gorm:"index"`
}

type Task struct {
	ID          uint           `json:"id" gorm:"primaryKey"`
	Title       string         `json:"title" gorm:"not null"`
	Description string         `json:"description"`
	DueDate     *time.Time     `json:"due_date"`
	Completed   bool           `json:"completed" gorm:"default:false"`
	DealID      *uint          `json:"deal_id"`
	Deal        *Deal          `json:"deal,omitempty" gorm:"foreignKey:DealID"`
	ContactID   *uint          `json:"contact_id"`
	Contact     *Contact       `json:"contact,omitempty" gorm:"foreignKey:ContactID"`
	CreatedAt   time.Time      `json:"created_at"`
	UpdatedAt   time.Time      `json:"updated_at"`
	DeletedAt   gorm.DeletedAt `json:"-" gorm:"index"`
}
