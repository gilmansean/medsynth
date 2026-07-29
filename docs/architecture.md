# MedSynth Architecture

## System context

```mermaid
flowchart LR
    User["Portfolio user"] --> UI["React dashboard"]
    UI --> API["Spring Boot REST API"]
    Seeder["Python CLI / seed job"] --> API
    API --> Processor["FHIR and HL7 processing"]
    Processor --> Handlers["Resource handlers"]
    Handlers --> Repository["Repository abstraction"]
    Repository --> Memory["In-memory store"]
    Repository -. optional .-> FlatFile["Flat-file store"]
    Repository -. optional .-> MySQL["MySQL store"]
    API --> Metrics["Actuator / Prometheus metrics"]
```

## Runtime flow

1. The frontend requests patients and summary statistics through `/v1`.
2. The API validates list filters and maps domain patients to stable response DTOs.
3. FHIR or HL7 payloads enter through the message endpoint.
4. The message processor plans resource operations and delegates to registered handlers.
5. Handlers translate external resources into internal domain models and write through the selected repository.
6. Micrometer records request and service metrics for Prometheus scraping.

## Module boundaries

### Backend

The backend owns API contracts, validation, message processing, transaction planning, and storage abstractions.
Controllers delegate patient filtering and pagination to the service layer. Spring/Jackson binding and Jakarta
Validation protect the DTO boundary, and API failures use RFC 9457 Problem Details. The in-memory repository is the
default demo implementation so the project cannot accidentally retain synthetic test data between runs.

### Frontend

The frontend owns presentation and server-state management. TanStack React Query handles caching and request lifecycle
state. It consumes the backend DTO contract directly rather than accepting multiple speculative response shapes.

### Analytics

The Python module owns reproducible synthetic-data generation, API seeding, local demographic analysis, and ingestion
utilities. Its supported CLI is also used as the Compose seed job.

## Deliberate trade-offs

- **Ephemeral storage:** ideal for a safe portfolio demo, but not durable or horizontally scalable.
- **Modular monorepo:** keeps the full data flow inspectable, at the cost of three toolchains.
- **Checked-in OpenAPI:** easy to review on GitHub, but it must be regenerated when contracts change.
- **Simple summary endpoint:** keeps the dashboard responsive; deeper analytics remain a separate concern.
- **No authentication yet:** appropriate only for local synthetic data. Authentication and authorization are required
  before any real deployment or sensitive-data use.

## Verification strategy

- Backend: JUnit, Spring MVC tests, JaCoCo coverage gate.
- Frontend: ESLint, TypeScript production build, Vitest component and contract tests.
- Analytics: pytest tests for processing, API calls, generation, and CLI behavior.
- Integration: Playwright verifies the primary browser flow, while Docker Compose validates builds, health checks,
  seeding, and service wiring.
