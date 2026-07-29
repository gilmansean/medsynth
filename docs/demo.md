# MedSynth Demo Walkthrough

This walkthrough is designed to show the project in roughly three minutes.

## Start the system

```bash
docker compose up --build
```

Wait for the `seed` service to report `{"created": 20}`.

## 1. Dashboard

Open `http://localhost:5173`.

- Confirm the total-patient card is populated.
- Show the gender-distribution chart.
- Mention that the values come from the live Spring Boot summary endpoint.

## 2. Patient search

Open the Search page.

- Filter by an age range and gender.
- Change the page size.
- Open a patient detail record.

This demonstrates the shared frontend/backend filter contract, server-side pagination, React Query state management, and
synthetic-only data model.

## 3. API design

Open `http://localhost:8080/swagger-ui.html`.

- Show the patient CRUD endpoints.
- Show the FHIR/HL7 message endpoint.
- Open the checked-in OpenAPI schema from the repository.

## 4. Processing architecture

Open [architecture.md](architecture.md).

Explain how message planning, resource handlers, and repository providers make the ingestion path extensible without
coupling controllers to storage.

## 5. Quality and observability

- Open `http://localhost:8080/actuator/health`.
- Open `http://localhost:8080/actuator/prometheus`.
- Show the GitHub Actions workflow and the backend coverage gate.

## Stop the demo

```bash
docker compose down
```

The default in-memory repository discards the generated dataset when the backend stops.
