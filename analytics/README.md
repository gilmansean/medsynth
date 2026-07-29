# MedSynth Analytics Utilities

This module contains Python utilities for generating synthetic patients, ingesting FHIR and HL7 test data, querying the
MedSynth API, and calculating basic demographic summaries.

> **Status:** Work in progress. The scripts are usable individually, but a unified CLI and automated test suite are
> still planned.

## Setup

Requires Python 3.9 or newer.

```bash
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
```

Start the backend before running scripts that call the API. They use `http://localhost:8080` by default.

## Generate and create patients

```bash
python scripts/test_data/generate_patients.py --count 20
```

Override the patient endpoint when necessary:

```bash
API_BASE_URL=http://localhost:8080/v1/patients \
  python scripts/test_data/generate_patients.py --count 20
```

Generated records use Faker and are synthetic.

## Query patients

```bash
python scripts/fetch_patients.py --all --page 1 --pageSize 10
python scripts/fetch_patients.py --id PATIENT_ID
```

## Other utilities

- `scripts/test_data/ingest_fhir.py` submits sample FHIR data.
- `scripts/test_data/ingest_hl7.py` submits sample HL7 messages.
- `scripts/simulate_load.py` exercises the API with repeated requests.
- `core/data_processing.py` calculates age and gender summaries and identifies malformed demographic values.
- `core/exporters.py` contains output helpers for analysis results.

The example payloads under `data/` are synthetic test fixtures.

## Supported CLI

From the repository root:

```bash
python -m analytics.main seed --count 20 --seed 42
python -m analytics.main patients --page 1 --page-size 10
python -m analytics.main stats
python -m analytics.main analyze path/to/patients.json
```

Set `API_BASE_URL` or pass `--base-url` before the subcommand to target another backend.

## Tests

```bash
pip install -r analytics/requirements-dev.txt
pytest analytics/tests
```

## Planned work

- Add an end-to-end smoke test that generates, ingests, and verifies a dataset.
- Add structured logging and consistent exit codes.
