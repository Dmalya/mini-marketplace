package consumer

import (
    "bytes"
	"context"
	"encoding/json"
	"log"

	"github.com/elastic/go-elasticsearch/v8"
	"github.com/segmentio/kafka-go"
)

type InventoryEvent struct {
	ItemID     string `json:"itemId"`
	OccurredAt string `json:"occurredAt"`
	Name       string `json:"name"`
	EventType  string `json:"eventType"`
	Quantity   int    `json:"quantity"`
	Price      float32 `json:"price"`
}

func StartConsumer(es *elasticsearch.Client) {
	log.Println("Starting Kafka consumer for inventory-events")
	reader := kafka.NewReader(kafka.ReaderConfig{
		Brokers: []string{"localhost:9092"},
		Topic:   "inventory-events",
		GroupID: "inventory-query",
	})
    log.Println("Kafka consumer started, listening to inventory-events")

	go func() {
		for {
			msg, err := reader.ReadMessage(context.Background())
			if err != nil {
				log.Println("Kafka read error:", err)
				continue
			}
            log.Printf(
            			"Kafka message received | key=%s | value=%s",
            			string(msg.Key),
            			string(msg.Value),
            			)

			var raw string
            if err := json.Unmarshal(msg.Value, &raw); err != nil {
            	log.Printf("failed to unmarshal raw message: %v", err)
            	continue
            }

            var event InventoryEvent
            if err := json.Unmarshal([]byte(raw), &event); err != nil {
            	log.Printf("failed to unmarshal event: %v", err)
            	continue
            }

            log.Printf("Parsed event: %+v", event)

			handleUpsert(es, event)
		}
	}()
}


func handleUpsert(es *elasticsearch.Client, event InventoryEvent) {
	if event.ItemID == "" {
		log.Printf("Invalid event: missing itemId: %+v", event)
		return
	}

// 	doc := map[string]interface{}{
// 		"itemId":            event.ItemID,
// 		"occurredAt":        event.OccurredAt,
// 		"name":              event.Name,
// 		"eventType":         event.EventType,
// 		"quantity":          event.Quantity,
// 		"price":             event.Price,
// 	}

    body, _ := json.Marshal(event)

	log.Printf("Upserting document %s into ES: %s", event.ItemID, body)

	res, err := es.Index(
		"inventory_items_v1",
		bytes.NewReader(body),
		es.Index.WithDocumentID(event.ItemID),
		es.Index.WithRefresh("true"),
	)

	if err != nil {
		log.Printf("ES upsert failed: %v", err)
		return
	}
	defer res.Body.Close()

	log.Printf("Upsert successful for itemId=%s", event.ItemID)
}

