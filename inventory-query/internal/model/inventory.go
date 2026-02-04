package model

import "time"

type InventoryItem struct {
	ID                string    `json:"id"`
	Name              string    `json:"name"`
	TotalQuantity     int       `json:"totalQuantity"`
	AvailableQuantity int       `json:"availableQuantity"`
	Price             float64   `json:"price"`
	CreatedAt         time.Time `json:"createdAt"`
	UpdatedAt         time.Time `json:"updatedAt"`
}
