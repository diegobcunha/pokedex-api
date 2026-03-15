# Feature: Paginated Pokémon List

## Overview

Exposes a paginated list of Pokémon, returning only the Pokédex number of each entry. Data is seeded lazily from PokéAPI on the first request and stored in a local H2 database to avoid repeated external calls. Results are cached in-process with Caffeine.

---

## Endpoint Contract

```
GET /api/v1/pokemon
```

### Query Parameters

| Parameter | Type    | Default | Constraints          | Description                          |
|-----------|---------|---------|----------------------|--------------------------------------|
| `offset`  | integer | `0`     | `>= 0`               | Number of items to skip              |
| `limit`   | integer | `20`    | `>= 1` and `<= 100`  | Maximum number of items to return    |

### Response — 200 OK

```json
{
  "count": 1302,
  "results": [
    { "number": 1 },
    { "number": 2 },
    { "number": 3 }
  ],
  "hasNext": true
}
```

| Field     | Type            | Description                                          |
|-----------|-----------------|------------------------------------------------------|
| `count`   | long            | Total number of Pokémon in local storage             |
| `results` | array of object | Pokémon entries for the requested page               |
| `hasNext` | boolean         | `true` if `(offset + limit) < count`                 |

### Response — 400 Bad Request

Returned when `offset < 0`, `limit < 1`, or `limit > 100`.

```json
{
  "error": "listPokemon.offset: offset must be >= 0"
}
```

---

## Request / Response Examples

### Default pagination

```
GET /api/v1/pokemon
```
```json
{
  "count": 1302,
  "results": [
    { "number": 1 },
    { "number": 2 },
    ...
    { "number": 20 }
  ],
  "hasNext": true
}
```

### Custom offset and limit

```
GET /api/v1/pokemon?offset=100&limit=5
```
```json
{
  "count": 1302,
  "results": [
    { "number": 101 },
    { "number": 102 },
    { "number": 103 },
    { "number": 104 },
    { "number": 105 }
  ],
  "hasNext": true
}
```

### Last page

```
GET /api/v1/pokemon?offset=1300&limit=20
```
```json
{
  "count": 1302,
  "results": [
    { "number": 1301 },
    { "number": 1302 }
  ],
  "hasNext": false
}
```

### Invalid parameters

```
GET /api/v1/pokemon?offset=-1
```
```json
{
  "error": "listPokemon.offset: offset must be >= 0"
}
```

---

## Error Cases

| HTTP Status | Cause                          |
|-------------|--------------------------------|
| `200 OK`    | Successful response            |
| `400 Bad Request` | `offset < 0`, `limit < 1`, or `limit > 100` |
| `500 Internal Server Error` | PokéAPI unreachable on first request (DB empty) |

---

## Design Decisions

### Pokédex number as primary key
PokéAPI's `id` field is the national Pokédex number. It is used directly as the primary key in local storage, keeping the two identities in sync and avoiding an unnecessary surrogate key.

### Lazy seeding from PokéAPI
On the first request, if the local database is empty, all Pokémon are fetched from PokéAPI in a single bulk call (`limit=10000`) and persisted. Subsequent requests serve entirely from the local database. This avoids repeated external calls (DDoS concern) while keeping startup time fast (no `ApplicationReadyEvent` eager load).

### Single bulk fetch vs. paginated cursor
A single large request to PokéAPI is preferred over iterating through pages. The total payload is small (~1302 entries with only name and URL), and it eliminates multi-round-trip latency and cursor-loop complexity.

### Arbitrary offset support via `OffsetBasedPageRequest`
Spring Data's default `PageRequest` is page-number based, which breaks for non-page-aligned offsets (e.g., offset=5, limit=20). A custom `OffsetBasedPageRequest` implementing `Pageable` is used to pass raw `OFFSET`/`LIMIT` values directly to the underlying SQL query.

### Caffeine cache on service layer
Results are cached at the service level by `(offset, limit)` key with a 24-hour TTL and a max of 500 entries. Caching at the service layer (rather than controller) means cache hits bypass all repository interaction.

### `OffsetBasedPageRequest` for LIMIT/OFFSET
Since Pokémon data in the local DB is effectively static after seeding, no cache invalidation strategy is needed beyond TTL expiry. A manual evict endpoint can be added later if a data refresh mechanism is introduced.
