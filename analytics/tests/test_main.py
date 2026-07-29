import json
from pathlib import Path
from unittest.mock import Mock

import pytest
from analytics.main import analyze_file, generate_patient, main, seed_patients
from faker import Faker


def test_generate_patient_matches_backend_contract():
    patient = generate_patient(Faker(), __import__("random").Random(1))

    assert set(patient) == {"firstName", "lastName", "age", "gender"}
    assert patient["firstName"]
    assert patient["lastName"]
    assert 18 <= patient["age"] <= 90
    assert patient["gender"] in {"female", "male", "other", "unknown"}


def test_seed_patients_submits_requested_count():
    api = Mock()
    api.create_patient.side_effect = lambda patient: {"id": "created", **patient}

    assert seed_patients(api, 3, seed=7) == 3
    assert api.create_patient.call_count == 3


def test_seed_patients_rejects_invalid_count():
    with pytest.raises(ValueError):
        seed_patients(Mock(), 0)


def test_analyze_file(tmp_path: Path):
    source = tmp_path / "patients.json"
    source.write_text(
        json.dumps([{"age": 30, "gender": "female"}]),
        encoding="utf-8",
    )

    result = analyze_file(source)

    assert result["ageDistribution"]["mean_age"] == 30
    assert result["genderBreakdown"]["counts"] == {"female": 1}
    assert result["anomalies"] == []


def test_stats_command_prints_json(monkeypatch, capsys):
    api = Mock()
    api.fetch_stats_summary.return_value = {"totalCount": 2}
    monkeypatch.setattr("analytics.main.MedSynthAPI", lambda base_url: api)

    assert main(["stats"]) == 0
    assert json.loads(capsys.readouterr().out) == {"totalCount": 2}
