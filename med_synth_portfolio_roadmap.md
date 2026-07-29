# MedSynth Portfolio Roadmap

This roadmap is the issue-planning source for the remaining portfolio work. Completed implementation details live in
pull requests and the module documentation rather than a separate TODO file.

## Completed baseline

- Green backend test suite with an enforced JaCoCo coverage gate
- Validated patient CRUD, filtering, and pagination contracts
- RFC 9457 Problem Details for patient API failures
- React dashboard, patient search, and patient detail views
- Frontend unit/component tests and a Playwright browser smoke test
- Supported Python analytics and synthetic-data CLI with pytest coverage
- Dockerfiles, Compose orchestration, health checks, and deterministic seeding
- GitHub Actions CI, CodeQL, dependency review, and Dependabot
- Architecture documentation and a three-minute demo walkthrough

## Milestone: Portfolio presentation

### Add repository screenshots and demo media

Acceptance criteria:

- Dashboard, patient search, and Swagger UI screenshots are stored under `docs/images/`.
- README includes a compact visual preview.
- Images contain only synthetic data and remain readable on GitHub.

### Add CI and coverage badges

Acceptance criteria:

- The first GitHub Actions run on `main` is green.
- README links to CI status and relevant coverage output.
- Badges are not added until their targets exist publicly.

### Publish GitHub issues from this roadmap

Acceptance criteria:

- Each remaining roadmap item is a scoped issue using the repository templates.
- Issues have module and milestone labels.
- Acceptance criteria are copied into each issue.

## Milestone: Deployment

### Choose and document a hosting target

Acceptance criteria:

- Cost, sleep behavior, Java memory limits, and persistent-storage trade-offs are recorded.
- The deployment continues to use synthetic data only.
- Required environment variables and rollback steps are documented.

### Deploy an optional public demo

Acceptance criteria:

- Public frontend, Swagger UI, and health URLs are documented.
- The demo can be reseeded without manual database access.
- Resource limits and abuse protections are configured.

## Milestone: Observability showcase

### Add Prometheus and Grafana to an optional Compose profile

Acceptance criteria:

- `docker compose --profile observability up` starts Prometheus and Grafana.
- A checked-in dashboard shows request count, latency, JVM health, and patient totals.
- The default lightweight demo remains available without the profile.

### Surface operational metrics in the frontend

Acceptance criteria:

- The dashboard displays two or three stable operational measures.
- Metrics failures do not prevent patient workflows.
- Unit and browser tests cover the loading and error states.

## Stretch ideas

- Expand HL7-to-FHIR examples and fixture coverage.
- Add contract generation for the TypeScript API client from OpenAPI.
- Exercise MySQL persistence with Testcontainers.
- Add structured logging with correlation IDs.
- Add a documented load-test scenario and results.
