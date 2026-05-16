# Developer Guide — Product Experience Service

## Tech Stack

- Spring Boot 3.3.5 + WebFlux (reactive)
- Spring GraphQL (mutations + queries)
- Redis (product cache)
- Caffeine (local cache)

---

## API Endpoints

### GraphQL — `POST /graphql`

All product mutations go through GraphQL. Queries are available via both GraphQL and REST.

**Playground (dev):** `http://localhost:8080/graphiql`

#### createProduct (mutation)

```graphql
mutation CreateProduct($input: ProductInput!) {
  createProduct(input: $input) {
    id
    sku
    name
    basePrice
    active
  }
}
```

**Variables — minimum (mobile):**
```json
{
  "input": {
    "sku": "ABC-001",
    "name": "Widget",
    "basePrice": 9.99
  }
}
```

**Variables — full (portal):**
```json
{
  "input": {
    "sku": "ABC-001",
    "name": "Widget",
    "description": "A great widget",
    "brand": "Acme",
    "categoryId": "cat-123",
    "basePrice": 9.99,
    "salePrice": 7.99,
    "currency": "USD",
    "tags": ["sale", "new"],
    "active": true
  }
}
```

**Required fields:** `sku`, `name`, `basePrice`  
**Optional fields:** all others (currency defaults to `USD`, active defaults to `true`)

#### Other mutations

```graphql
updateProduct(id: ID!, input: ProductUpdateInput!): Product!
deleteProduct(id: ID!): Boolean!
```

#### Queries

```graphql
product(id: ID!): Product
products(categoryId, brand, minPrice, maxPrice, active, tags, page, size): ProductPage
productsByCategory(categoryId: ID!): [Product]
searchProducts(query: String!): [Product]
```

---

### REST — `/api/v1/products`

REST is used for reads and updates. **createProduct is GraphQL-only.**

| Method | Path                              | Description          |
|--------|-----------------------------------|----------------------|
| GET    | `/api/v1/products/{id}`           | Get product by ID    |
| GET    | `/api/v1/products`                | List/filter products |
| GET    | `/api/v1/products/search?q=`      | Search products      |
| GET    | `/api/v1/products/category/{id}`  | By category          |
| PUT    | `/api/v1/products/{id}`           | Full update          |
| DELETE | `/api/v1/products/{id}`           | Delete product       |

---

## Running Locally

```bash
mvn spring-boot:run -Plocal
```

Service starts on port `8080`. Requires Redis on `localhost:6379`.

---

## Project Structure

```
controller/       REST endpoints (reads + update + delete)
graphql/          GraphQL resolvers (createProduct, updateProduct, deleteProduct, queries)
service/          Business logic (ProductService / ProductServiceImpl)
dto/request/      ProductCreateRequest, ProductUpdateRequest, ProductFilterRequest
dto/response/     ProductResponse, PagedResponse, ApiResponse
client/           WebClient adapters for catalog, inventory, review services
config/           Redis, cache, WebClient, WebFlux config
exception/        Global exception handlers (REST + GraphQL)
```

---

## Schema

Schema file: `src/main/resources/graphql/schema.graphqls`

Key input types:

| Type               | Mandatory fields          | Optional fields                                      |
|--------------------|---------------------------|------------------------------------------------------|
| `ProductInput`     | `sku`, `name`, `basePrice`| `description`, `brand`, `categoryId`, `salePrice`, `currency`, `tags`, `active` |
| `ProductUpdateInput` | none (all optional)     | same as above minus `sku`                            |
