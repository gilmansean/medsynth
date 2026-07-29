# MedSynth

MedSynth is a work-in-progress platform for ingesting, exploring, and analyzing **synthetic** healthcare data. It
combines a Spring Boot API, a React dashboard, and Python data-generation and ingestion tools to demonstrate modular
system design around FHIR R4 and HL7v2 workflows.

> **Project status:** Active portfolio development. The backend and frontend are functional, while analytics tooling and
> end-to-end orchestration are still being consolidated. See the [portfolio roadmap](med_synth_portfolio_roadmap.md) for
> planned work.

## What this project demonstrates

- FHIR R4 and HL7v2 message ingestion
- Extensible resource handlers and transaction planning
- Repository abstraction with in-memory, flat-file, and MySQL implementations
- A documented REST API with OpenAPI and Swagger UI
- Metrics through Spring Boot Actuator, Micrometer, and Prometheus
- A React and TypeScript dashboard with patient search, detail, and summary views
- Python utilities for generating and ingesting synthetic test data
- Backend unit and web-layer testing with an enforced JaCoCo coverage threshold

## Architecture

| Module      | Stack                                   | Responsibility                                            |
|-------------|-----------------------------------------|-----------------------------------------------------------|
| `backend`   | Java 23, Spring Boot, Gradle, HAPI FHIR | Ingest, process, store, and expose synthetic patient data |
| `frontend`  | React 19, TypeScript, Vite, React Query | Dashboard, patient search, and patient details            |
| `analytics` | Python 3                                | Generate, ingest, export, and analyze synthetic datasets  |

The frontend calls the versioned REST API under `/v1`. Python scripts can generate synthetic records and submit data to
the same backend. The backend translates supported FHIR resources into domain objects through resource-specific handlers
and a repository abstraction.

For design decisions and planned data flows, see [medsynth-design.md](medsynth-design.md).

## Current capabilities

- Patient CRUD endpoints
- Paginated patient search with name, age, and gender filters
- Validated request DTOs with RFC 9457 Problem Details errors
- FHIR bundle ingestion and resource-handler dispatch
- HL7v2-to-FHIR conversion support
- Summary statistics for patient count, average age, and gender distribution
- Dashboard and patient browsing UI
- Prometheus-compatible application metrics

All bundled example data is synthetic. MedSynth is not intended to process real protected health information or provide
clinical guidance.

## Run locally

### One-command demo

With Docker running:

```bash
docker compose up --build
```

Compose builds the backend and frontend, waits for the backend health check, and seeds 20 deterministic synthetic
patients. Open:

- Dashboard: `http://localhost:5173`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Backend health: `http://localhost:8080/actuator/health`
- Prometheus metrics: `http://localhost:8080/actuator/prometheus`

Set `SEED_PATIENT_COUNT` to change the demo dataset:

```bash
SEED_PATIENT_COUNT=50 docker compose up --build
```

See the [demo walkthrough](docs/demo.md) for a short portfolio tour.

### Run modules directly

### Prerequisites

- JDK 23
- Node.js 20 or newer
- Python 3.9 or newer for analytics scripts

#### Backend

```bash
cd backend
./gradlew bootRun
```

The API starts at `http://localhost:8080`. Swagger UI is available at `http://localhost:8080/swagger-ui.html`.

Run backend verification with:

```bash
./gradlew test
```

#### Frontend

In a second terminal:

```bash
cd frontend
npm install
npm run dev
```

Vite serves the UI at `http://localhost:5173` and proxies `/v1` requests to the backend. For a custom API location, copy
`frontend/.env.example` to an appropriate local environment file and change `VITE_API_BASE_URL`.

Verify the frontend with:

```bash
npm run lint
npm run build
```

#### Analytics utilities

```bash
cd analytics
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
```

The supported CLI can seed the backend, inspect patients and statistics, or analyze a local JSON array:

```bash
python -m analytics.main --help
python -m analytics.main seed --count 20 --seed 42
python -m analytics.main stats
```

See [analytics/README.md](analytics/README.md) for all workflows.

## API documentation

- [Checked-in OpenAPI specification](backend/src/docs/openapi/medSynthOpenApi.json)
- [Backend module guide](backend/README.md)
- [Frontend module guide](frontend/README.md)
- [Analytics module guide](analytics/README.md)
- [Architecture and trade-offs](docs/architecture.md)
- [Demo walkthrough](docs/demo.md)

## Roadmap

Current automated verification covers backend tests and coverage, frontend lint/build/component tests, a Playwright
browser smoke test, analytics tests, a container smoke test, CodeQL analysis, and pull-request dependency review through
GitHub Actions.

The next portfolio milestones are:

1. Add screenshots or a short demo recording.
2. Add optional Prometheus/Grafana dashboards.
3. Deploy an optional public demonstration environment.

Detailed acceptance criteria are tracked in [med_synth_portfolio_roadmap.md](med_synth_portfolio_roadmap.md).

## License

Licensed under the [MIT License](LICENSE).
