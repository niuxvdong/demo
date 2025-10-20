# es-node-selector

Spring Boot project demonstrating:
- Elasticsearch-based indexing: create index, index/search/delete docs
- Node selection strategies (RANDOM, ROUND_ROBIN, WEIGHTED, LEAST_LOADED)
- Redis-backed heartbeat registry storing live node metrics and computed weights

## Requirements
- Java 17+
- Maven 3.9+
- Elasticsearch 8.x reachable at `http://localhost:9200` (configurable via `spring.elasticsearch.uris`)
- Redis reachable at `localhost:6379` (configurable via `spring.redis.*`)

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

## Notes
- Heartbeat data is stored as:
  - Key `node:{id}` -> JSON (TTL)
  - Sorted-set `nodes:active` -> member `{id}`, score = last heartbeat timestamp
  - Key `nodes:rr:counter` -> round-robin global counter
- Effective weight = baseWeight * (0.2 + 0.8 * (1 - avg(cpu, mem))) to prefer less-loaded nodes while keeping a minimum base weight.
