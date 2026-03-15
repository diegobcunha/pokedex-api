# Pokédex API — Project Guidelines

## Project Context

This is a Spring Boot REST API exposing Pokémon data, built as a showcase project for a **senior Android developer** preparing for a Java/Spring Boot interview. The goal is to demonstrate clean backend architecture, REST API design, and Spring Boot best practices.

**Stack:** Java 21 · Spring Boot 4.0.3 · Gradle 9.3.1 · Lombok · JUnit 5

**Base package:** `com.diegocunha.pokedexapi`

---

## Development Workflow (SDD — Specification-Driven Development)

Every feature follows this strict sequence. Do not skip steps.

### 1. Interview Phase
Before any planning or coding, conduct a short interview to gather requirements:
- Ask **functional questions** (what should the endpoint do? what data is returned? edge cases?)
- Ask **technical questions** (pagination? error handling? caching? external API integration?)
- Wait for answers before proceeding.

### 2. Plan Mode
After the interview, enter Plan Mode (`/plan`) to design the solution:
- Define the endpoint contract (method, path, request/response shape)
- Identify layers to create/modify (Controller, Service, Client, Model, Config)
- List external dependencies if any (e.g., PokéAPI calls)
- Highlight any technical decisions or trade-offs

### 3. Documentation
Before writing code, create or update a markdown file in the `docs/` folder:
- One file per feature/endpoint group (e.g., `docs/pokemon-list.md`)
- Include: overview, endpoint contract, request/response examples, error cases, design decisions
- This file serves as the source of truth for future developers

### 4. Implementation
Implement the feature following the approved plan.

### 5. Tests
Write unit and/or integration tests covering happy path and key error cases.

---

## Code Conventions

- Follow standard Spring Boot layered architecture: `controller` → `service` → `client` / `repository`
- Use Lombok to reduce boilerplate (`@Data`, `@Builder`, `@RequiredArgsConstructor`)
- Return meaningful HTTP status codes
- Use `record` types for DTOs where appropriate (Java 21)
- Keep controllers thin — business logic belongs in the service layer
- Document public APIs with Javadoc where it adds value

---

## Docs Folder

All feature documentation lives in `docs/`. Structure:

```
docs/
└── <feature-name>.md   # one file per feature or endpoint group
```

Each doc must include:
- **Overview** — what this feature does and why
- **Endpoint contract** — HTTP method, path, query params, headers
- **Request/Response examples** — JSON samples
- **Error cases** — possible HTTP errors and their meaning
- **Design decisions** — any notable technical choices made
