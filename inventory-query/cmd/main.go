package main

import (
	"log"
	"net/http"

	"inventory-query/internal/api"
	"inventory-query/internal/consumer"
	"inventory-query/internal/elastic"

	"github.com/gorilla/mux"
)

func main() {
	es := elastic.NewClient()
	consumer.StartConsumer(es)

	r := mux.NewRouter()
	api.RegisterRoutes(r, es)

	log.Println("inventory-query running on :8081")
	log.Fatal(http.ListenAndServe(":8081", r))
}
