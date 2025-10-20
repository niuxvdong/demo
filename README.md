# es-node-selector

Spring Boot project demonstrating:
- Elasticsearch-based indexing: create index, index/search/delete docs
- File transfer APIs with pluggable storage (Local FS by default, MinIO optional)
- Reusable node selection strategies (RANDOM, ROUND_ROBIN, WEIGHTED, LEAST_LOADED) independent of Elasticsearch
- Redis-backed heartbeat registry storing live node metrics and computed weights

## Requirements
- Java 8+
- Maven 3.8+
- Elasticsearch 7.x reachable at `http://localhost:9200` (configurable via `spring.elasticsearch.rest.uris`)
- Redis reachable at `localhost:6379` (configurable via `spring.redis.*`)
- Optional MinIO at `http://localhost:9000` for object storage

## Build & Run
```
mvn spring-boot:run
```

## Endpoints

### Heartbeats
- POST `/api/heartbeat`
  Body:
  ```json
  {
    "nodeId": "node-1",
    "host": "127.0.0.1",
    "port": 9200,
    "cpuLoad": 0.2,
    "memLoad": 0.3,
    "loadAvg": 0.8,
    "baseWeight": 1.0,
    "metadata": {"rack": "r1"}
  }
  ```
  Stores/refreshes node info in Redis with TTL and updates a sorted-set for active node tracking.

### Node selection
- GET `/api/nodes/select?strategy=WEIGHTED` returns a node selected by the given strategy
- GET `/api/nodes/active` lists active nodes

Strategies:
- RANDOM: uniform random
- ROUND_ROBIN: global round-robin counter in Redis
- WEIGHTED: weighted random by `effectiveWeight`, computed from baseWeight and live loads (CPU/Mem)
- LEAST_LOADED: picks node with lowest avg(CPU, Mem)

Heartbeat TTL is controlled by `app.nodes.heartbeat-ttl-seconds`.

### Elasticsearch
- POST `/api/es/index/{indexName}` create index
- DELETE `/api/es/index/{indexName}` delete index
- POST `/api/es/doc` index a document:
  ```json
  {"indexName": "my-index", "id": "1", "document": {"content": "hello world"}}
  ```
- GET `/api/es/search?indexName=my-index&field=content&q=hello`
- DELETE `/api/es/doc/{indexName}/{id}`

### File Transfer
- POST `/api/files/upload` with multipart form-data `file` parameter
- GET `/api/files/{id}/meta` returns stored metadata
- GET `/api/files/{id}/download` downloads the file
- DELETE `/api/files/{id}` deletes the file and metadata

Storage can be switched via `app.storage.type` property: `local` (default) or `minio`.

## Notes
- Heartbeat data is stored as:
  - Key `node:{id}` -> JSON (TTL)
  - Sorted-set `nodes:active` -> member `{id}`, score = last heartbeat timestamp
  - Key `nodes:rr:counter` -> round-robin global counter
- File metadata: key `file:meta:{id}` -> JSON
- Effective weight = baseWeight * (0.2 + 0.8 * (1 - avg(cpu, mem))) to prefer less-loaded nodes while keeping a minimum base weight.
