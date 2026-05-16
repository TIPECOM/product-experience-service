# Implementation Topics Index

This is your learning roadmap. Each topic has its own step-by-step guide.
Ask for one guide at a time. Implement it yourself before asking for the next.

---

## How to use these guides

1. Pick the next topic from the list below
2. Ask: *"give me the guide for [topic name]"*
3. Read the guide, implement it yourself in the codebase
4. Ask for the next topic

---

## Topic List

### GraphQL — Mutations

| # | Topic | Guide File |
|---|-------|------------|
| 1 | `createProduct` GraphQL mutation — schema, resolver, service wiring | `01_createProduct_GraphQL_Steps.md` |
| 2 | `updateProduct` GraphQL mutation | `02_updateProduct_GraphQL_Steps.md` |
| 3 | `deleteProduct` GraphQL mutation | `03_deleteProduct_GraphQL_Steps.md` |

### GraphQL — Queries

| # | Topic | Guide File |
|---|-------|------------|
| 4 | `getProduct` by ID — GraphQL query | `04_getProduct_GraphQL_Steps.md` |
| 5 | `getProducts` paginated + filtered — GraphQL query | `05_getProducts_GraphQL_Steps.md` |
| 6 | `getProductsByCategory` — GraphQL query | `06_getProductsByCategory_GraphQL_Steps.md` |
| 7 | `searchProducts` — GraphQL query | `07_searchProducts_GraphQL_Steps.md` |

### GraphQL — Cross-Cutting

| # | Topic | Guide File |
|---|-------|------------|
| 8 | GraphQL input validation (`ProductInput`, `ProductUpdateInput`) | `08_GraphQL_Input_Validation_Steps.md` |
| 9 | GraphQL error handling — domain exceptions → GraphQL error types | `09_GraphQL_Error_Handling_Steps.md` |

### Caching — createProduct

| # | Topic | Guide File |
|---|-------|------------|
| 10 | `createProduct` L1 Cache (Caffeine) — write to cache after create | `10_createProduct_L1_Cache_Steps.md` |
| 11 | `createProduct` L2 Cache (Redis) — write to Redis after create | `11_createProduct_L2_Cache_Steps.md` |

### Caching — getProduct

| # | Topic | Guide File |
|---|-------|------------|
| 12 | `getProduct` L1 Cache (Caffeine) — check L1 before calling downstream | `12_getProduct_L1_Cache_Steps.md` |
| 13 | `getProduct` L2 Cache (Redis) — check Redis on L1 miss | `13_getProduct_L2_Cache_Steps.md` |

### Caching — updateProduct & deleteProduct

| # | Topic | Guide File |
|---|-------|------------|
| 14 | Cache eviction on `updateProduct` and `deleteProduct` | `14_Cache_Eviction_Steps.md` |

### Downstream Service Clients (WebClient)

| # | Topic | Guide File |
|---|-------|------------|
| 15 | WebClient setup — base config, timeouts, base URLs | `15_WebClient_Config_Steps.md` |
| 16 | `ProductCatalogClient` — createProduct, getProductById, updateProduct, deleteProduct | `16_CatalogClient_Steps.md` |
| 17 | `ProductInventoryClient` — getInventory | `17_InventoryClient_Steps.md` |
| 18 | `ProductReviewClient` — getReviewSummary | `18_ReviewClient_Steps.md` |
| 19 | Parallel aggregation — zip catalog + inventory + reviews | `19_Parallel_Aggregation_Steps.md` |
| 20 | Graceful degradation — inventory/review failures don't block product response | `20_Graceful_Degradation_Steps.md` |

### Infrastructure & Config

| # | Topic | Guide File |
|---|-------|------------|
| 21 | Caffeine (L1) cache config — `CacheConfig`, TTL, max size | `21_Caffeine_Config_Steps.md` |
| 22 | Redis (L2) cache config — `RedisConfig`, ReactiveRedisTemplate, serialization | `22_Redis_Config_Steps.md` |
| 23 | Correlation ID filter — propagate `X-Correlation-ID` across request/response | `23_CorrelationId_Filter_Steps.md` |
| 24 | Custom health indicator — `ProductStoreHealthIndicator` | `24_Health_Indicator_Steps.md` |

### REST Endpoints

| # | Topic | Guide File |
|---|-------|------------|
| 25 | REST `POST /api/v1/products` — createProduct via REST (alternative to GraphQL) | `25_createProduct_REST_Steps.md` |
| 26 | REST `PUT /api/v1/products/{id}` — updateProduct | `26_updateProduct_REST_Steps.md` |
| 27 | REST `DELETE /api/v1/products/{id}` — deleteProduct | `27_deleteProduct_REST_Steps.md` |
| 28 | REST GET endpoints — getProduct, list, search, byCategory | `28_getProduct_REST_Steps.md` |
| 29 | REST global exception handler — `GlobalExceptionHandler` | `29_REST_Exception_Handler_Steps.md` |

---

## Suggested Learning Order

If you are starting from scratch, follow this order:

```
1 → 8 → 9          (GraphQL create + validation + error handling)
10 → 11             (cache the created product)
4 → 12 → 13         (get product with cache read)
2 → 14              (update + cache eviction)
3 → 14              (delete + cache eviction)
15 → 16 → 17 → 18  (downstream clients)
19 → 20             (parallel fetch + degradation)
5 → 6 → 7          (remaining queries)
21 → 22             (infra config)
23 → 24             (filter + health)
25–29               (REST layer, if needed)
```

---

## What already exists in the codebase (do NOT rewrite these)

These are already implemented. Read them to understand the pattern, then build on top:

- `ProductCreateRequest.java` — request DTO (record with validation annotations)
- `ProductUpdateRequest.java` — update DTO
- `ProductFilterRequest.java` — filter DTO
- `ProductResponse.java` — response DTO
- `ProductService.java` — service interface (all method signatures defined)
- `schema.graphqls` — GraphQL schema (types, inputs, queries, mutations already declared)
- `ProductCatalogClient.java` — catalog client interface
- `ProductInventoryClient.java` — inventory client interface
- `ProductReviewClient.java` — review client interface
