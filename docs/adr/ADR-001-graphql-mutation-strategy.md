# createProduct — GraphQL Design Decision

**Status:** Agreed, implemented

## Why GraphQL for createProduct?

We already use GraphQL for all product reads. Keeping `createProduct` in GraphQL gives a consistent API surface for all clients (mobile, portal, agent) through a single endpoint.

The key benefit: **each client requests only the response fields it needs** — mobile asks for `{ id, sku }`, portal asks for the full product graph. REST can't do this without over-fetching.

Partial input (mobile sends fewer fields, portal sends all) is handled naturally — optional fields in `ProductInput` are just omitted.

## Mutation

```graphql
mutation {
  createProduct(input: {
    sku: "ABC-001"
    name: "Widget"
    basePrice: 9.99
    # optional fields omitted by mobile, included by portal
  }) {
    id
    sku
    name
  }
}
```

## Client field expectations

| Client  | Sends                               | Response fields requested |
|---------|-------------------------------------|---------------------------|
| Mobile  | `sku`, `name`, `basePrice` only     | `id`, `sku`, `name`       |
| Portal  | All fields                          | Full `Product` graph      |
| Agent   | Varies                              | `id` only                 |

## REST endpoint

`POST /api/v1/products` is **removed**. All product creation goes through GraphQL mutation at `POST /graphql`.

`PUT /api/v1/products/{id}` remains on REST for updates.
