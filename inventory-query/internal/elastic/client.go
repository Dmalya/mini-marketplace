package elastic

import (
	"log"

	"github.com/elastic/go-elasticsearch/v8"
)

func NewClient() *elasticsearch.Client {
	cfg := elasticsearch.Config{
		Addresses: []string{"http://localhost:9200"},
	}

	es, err := elasticsearch.NewClient(cfg)
	if err != nil {
		log.Fatalf("Error creating ES client: %v", err)
	}

	return es
}
