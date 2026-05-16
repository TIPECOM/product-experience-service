# GUIDE-01 — createProduct GraphQL Mutation

## What You Will Build

A GraphQL mutation that accepts product creation input and returns only the fields
the client requests. One endpoint, one schema — mobile sends 3 fields, portal sends
all fields, agent sends whatever it has.

**Files to create:**
```
src/main/java/com/tipecom/product/
├── graphql/
│   └── ProductGraphQlController.java
└── service/
    └── impl/
        └── ProductServiceImpl.java
```

**Files to read first (do not modify):**
```
src/main/resources/graphql/schema.graphqls
service/ProductService.java
client/catalog/ProductCatalogClient.java
dto/request/ProductCreateRequest.java
dto/response/ProductResponse.java
```

---

## Request Flow

```
POST /graphql
  { mutation createProduct(input: {...}) { id sku name } }
          │
          ▼
  ProductGraphQlController      @Controller — thin, no logic, delegates immediately
          │
          ▼
  ProductService                interface — never depend on the impl directly
          │
          ▼
  ProductServiceImpl            @Service — owns business logic
          │
          ▼
  ProductCatalogClient          interface — downstream HTTP (implemented in GUIDE-16)
          │  Mono<CatalogProductResponse>
          ▼
  map → ProductResponse
          │
          ▼
  GraphQL engine returns only the fields the client selected
```

---

## Step 1 — Read the Schema

Open `src/main/resources/graphql/schema.graphqls`. Locate:

```graphql
input ProductInput {
    sku:        String!    # mandatory — String! means non-null, enforced by GraphQL engine
    name:       String!    # mandatory
    price:      Float!     # mandatory
    categoryId: String     # optional — mobile omits, portal sends
    active:     Boolean    # optional — defaults to false if absent
}

type Mutation {
    createProduct(input: ProductInput!): Product!
}
```

> **`String!` vs `String`** — The `!` means non-null. If a client omits a `String!` field,
> the GraphQL engine rejects the request before your Java code runs. No extra null-check needed.
> `String` (no `!`) is optional — your Java record receives `null` if the client omits it.

---

## Step 2 — Create ProductGraphQlController

**File:** `src/main/java/com/tipecom/product/graphql/ProductGraphQlController.java`

### Design patterns applied

| Pattern | How |
|---|---|
| Thin Controller | Zero business logic — one line delegates to service |
| Constructor Injection | `@RequiredArgsConstructor` — never `@Autowired` on fields |
| Single Responsibility | Only maps GraphQL wire format ↔ service calls |

### Annotation notes

> **`@Controller`** — Tells Spring to scan this class for GraphQL handler methods.
> Do NOT use `@RestController` here — that registers REST endpoints, not GraphQL resolvers.

> **`@MutationMapping`** — Maps this Java method to the GraphQL mutation with the same name.
> Method name `createProduct` matches `mutation { createProduct(...) }` in the schema.
> GraphQL has a single endpoint (`POST /graphql`) — no URL mapping like REST.

> **`@Argument`** — Extracts a named argument from the incoming GraphQL request and binds it to
> the Java parameter. The name in `@Argument` must match the argument name in the schema.
> Spring GraphQL maps `ProductInput` fields → `ProductCreateRequest` fields by matching names.

> **`@RequiredArgsConstructor`** — Lombok generates a constructor with one parameter per
> `private final` field. Spring uses this constructor to inject dependencies.
> Always prefer constructor injection over `@Autowired` on fields.

> **`@Slf4j`** — Lombok injects `private static final Logger log = LoggerFactory.getLogger(...)`.
> Use `log.debug(...)`, `log.info(...)`. Never use `System.out.println` in production code.

### Complete code

```java
package com.tipecom.product.graphql;

import com.tipecom.product.dto.request.ProductCreateRequest;
import com.tipecom.product.dto.response.ProductResponse;
import com.tipecom.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Mono;

@Controller
@RequiredArgsConstructor
@Slf4j
public class ProductGraphQlController {

    private final ProductService productService;

    @MutationMapping
    public Mono<ProductResponse> createProduct(@Argument ProductCreateRequest input) {
        log.debug("GraphQL mutation createProduct: sku={}", input.sku());
        return productService.createProduct(input);
    }
}
```

---

## Step 3 — Create ProductServiceImpl

**File:** `src/main/java/com/tipecom/product/service/impl/ProductServiceImpl.java`

### Design patterns applied

| Pattern | How |
|---|---|
| Strategy Pattern | Implements `ProductService` interface — controller never imports this class |
| Reactive Chain | `.map()`, `.doOnSuccess()` — no `.block()` anywhere |
| Separation of Concerns | Mapping logic in a private method, not inlined in the chain |
| Structured Logging | `log.info("key={}", value)` — not string concatenation |

### Annotation notes

> **`@Service`** — Spring stereotype. Marks this as a service-layer bean, auto-detected
> by component scan. No manual registration needed.

> **`@Override`** — Always annotate interface method implementations. If your method signature
> drifts from the interface (wrong return type, typo), the compiler errors immediately
> instead of a silent runtime bug.

> **`Mono<T>`** — Reactor type representing a single async value (0 or 1 result).
> Think of it as a reactive alternative to `CompletableFuture<T>`. Chain operations with
> `.map()`, `.flatMap()`, `.doOnSuccess()`. Never call `.block()` — that kills reactivity.

> **`this::toCatalogOnlyResponse`** — Method reference. Same as writing
> `.map(catalog -> toCatalogOnlyResponse(catalog))` but cleaner.

### Complete code

```java
package com.tipecom.product.service.impl;

import com.tipecom.product.client.catalog.ProductCatalogClient;
import com.tipecom.product.client.catalog.dto.CatalogProductResponse;
import com.tipecom.product.dto.request.ProductCreateRequest;
import com.tipecom.product.dto.request.ProductFilterRequest;
import com.tipecom.product.dto.request.ProductUpdateRequest;
import com.tipecom.product.dto.response.PagedResponse;
import com.tipecom.product.dto.response.ProductResponse;
import com.tipecom.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductCatalogClient catalogClient;

    // ─────────────────────────────────────────────
    // Mutation — createProduct
    // ─────────────────────────────────────────────

    @Override
    public Mono<ProductResponse> createProduct(ProductCreateRequest request) {
        return catalogClient.createProduct(request)
                .map(this::toResponse)
                .doOnSuccess(r -> log.info("Product created: id={} sku={}", r.id(), r.sku()));
    }

    // ─────────────────────────────────────────────
    // Stubs — implemented in later guides
    // ─────────────────────────────────────────────

    @Override
    public Mono<ProductResponse> getProductById(String id) {
        return Mono.error(new UnsupportedOperationException("Implemented in GUIDE-04"));
    }

    @Override
    public Mono<PagedResponse<ProductResponse>> getProducts(ProductFilterRequest filter, int page, int size) {
        return Mono.error(new UnsupportedOperationException("Implemented in GUIDE-05"));
    }

    @Override
    public Flux<ProductResponse> getProductsByCategory(String categoryId) {
        return Flux.error(new UnsupportedOperationException("Implemented in GUIDE-06"));
    }

    @Override
    public Flux<ProductResponse> searchProducts(String query) {
        return Flux.error(new UnsupportedOperationException("Implemented in GUIDE-07"));
    }

    @Override
    public Mono<ProductResponse> updateProduct(String id, ProductUpdateRequest request) {
        return Mono.error(new UnsupportedOperationException("Implemented in GUIDE-02"));
    }

    @Override
    public Mono<Void> deleteProduct(String id) {
        return Mono.error(new UnsupportedOperationException("Implemented in GUIDE-03"));
    }

    // ─────────────────────────────────────────────
    // Private mapping
    // ─────────────────────────────────────────────

    private ProductResponse toResponse(CatalogProductResponse catalog) {
        return new ProductResponse(
                catalog.id(),
                catalog.sku(),
                catalog.name(),
                catalog.price(),
                catalog.categoryId(),
                catalog.active(),
                catalog.createdAt(),
                null,   // stockQuantity — enriched in GUIDE-19
                null    // averageRating — enriched in GUIDE-19
        );
    }
}
```

---

## Step 4 — Compile

```bash
mvn compile -q
```

Expected: `BUILD SUCCESS`

| Error | Cause | Fix |
|---|---|---|
| `No qualifying bean of type 'ProductCatalogClient'` | No WebClient impl yet | Normal — compile passes, app won't start until GUIDE-16 |
| `Cannot find symbol` on `ProductResponse(...)` | Wrong constructor arg order | Check `ProductResponse.java` — records use positional args |
| `does not override abstract method` | Signature mismatch with interface | Match return type and param types to `ProductService.java` exactly |

---

## Step 5 — Test (after GUIDE-16)

Open `http://localhost:8080/graphiql`

**Mobile — minimum input, minimum response:**
```graphql
mutation {
  createProduct(input: {
    sku: "MOB-001"
    name: "Wireless Earbuds"
    price: 29.99
  }) {
    id
    sku
    name
  }
}
```

**Portal — full input, full response:**
```graphql
mutation {
  createProduct(input: {
    sku: "PRT-001"
    name: "Wireless Earbuds Pro"
    price: 79.99
    categoryId: "cat-audio"
    active: true
  }) {
    id
    sku
    name
    price
    categoryId
    active
    createdAt
  }
}
```

**Schema validation (automatic — no code needed):**
```json
{
  "errors": [{
    "message": "Variable 'input' has an invalid value: Missing field 'sku'",
    "extensions": { "classification": "ValidationError" }
  }]
}
```

---

## Checklist

- [ ] `ProductGraphQlController` — package `com.tipecom.product.graphql`, annotated `@Controller`
- [ ] Method name `createProduct` matches schema mutation name exactly
- [ ] `@Argument` name `input` matches schema argument name exactly
- [ ] Single line body — delegates to `productService.createProduct(input)`
- [ ] `ProductServiceImpl` — package `com.tipecom.product.service.impl`, annotated `@Service`
- [ ] `implements ProductService` — all 7 methods present
- [ ] `createProduct` uses reactive chain `.map(this::toResponse).doOnSuccess(...)`
- [ ] Mapping in private `toResponse()` method, not inlined
- [ ] No `.block()` anywhere
- [ ] Logging uses `key=value` format
- [ ] All 6 stubs use `Mono.error(...)` or `Flux.error(...)`
- [ ] `mvn compile -q` → `BUILD SUCCESS`

---

## Next Step

Use this exact prompt to get the next guide (it carries all standards forward):

> "give me guide for topic 2 — updateProduct GraphQL mutation.
> Follow all the same standards as GUIDE-01:
> - Complete production-ready code for every class, no skeleton or pseudocode
> - Short blockquote notes for every annotation or concept that is new in this topic
> - Design patterns and standards called out per step in a table
> - Compile step with error table
> - Test examples with GraphQL queries
> - Checklist at the end
> - Next step prompt at the bottom carrying these same instructions forward"
