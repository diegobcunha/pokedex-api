# Pokédex API — Documentation

This folder contains feature documentation for the Pokédex API. Each file covers one feature or endpoint group and serves as the source of truth for developers working on this project.

## Index

| File | Feature | Status |
|------|---------|--------|
| [pokemon-list.md](pokemon-list.md) | `GET /api/v1/pokemon` — paginated Pokémon list | Done |

## Document Structure

Every feature doc follows this structure:

1. **Overview** — what the feature does and why it exists
2. **Endpoint contract** — HTTP method, path, query params, headers, auth
3. **Request/Response examples** — JSON samples for happy path and errors
4. **Error cases** — possible HTTP errors and their meaning
5. **Design decisions** — notable technical choices and trade-offs
