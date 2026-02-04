package api

import (
	"bytes"
	"encoding/json"
	"io"
	"net/http"

	"github.com/elastic/go-elasticsearch/v8"
	"github.com/gorilla/mux"
)

func RegisterRoutes(r *mux.Router, es *elasticsearch.Client) {
	r.HandleFunc("/inventory/id/{id}", getByID(es)).Methods("GET")
	r.HandleFunc("/inventory/search", search(es)).Methods("GET")
}

func getByID(es *elasticsearch.Client) http.HandlerFunc {
	return func(w http.ResponseWriter, r *http.Request) {
		id := mux.Vars(r)["id"]

		res, err := es.Get("inventory_items_v1", id)
		if err != nil {
			http.Error(w, err.Error(), 500)
			return
		}
		defer res.Body.Close()

		body, _ := io.ReadAll(res.Body)

		w.Header().Set("Content-Type", "application/json")
		w.Write(body)
	}
}

func search(es *elasticsearch.Client) http.HandlerFunc {
	return func(w http.ResponseWriter, r *http.Request) {
		q := r.URL.Query().Get("q")

		query := map[string]interface{}{
			"query": map[string]interface{}{
				"match": map[string]interface{}{
					"name": q,
				},
			},
		}

		body, _ := json.Marshal(query)

		res, err := es.Search(
			es.Search.WithIndex("inventory_items_v1"),
			es.Search.WithBody(bytes.NewReader(body)),
		)
		if err != nil {
			http.Error(w, err.Error(), 500)
			return
		}
		defer res.Body.Close()

		respBody, _ := io.ReadAll(res.Body)

		w.Header().Set("Content-Type", "application/json")
		w.Write(respBody)
	}
}
