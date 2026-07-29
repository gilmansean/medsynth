from analytics.core.data_processing import DataProcessing


def test_calculates_demographic_summaries():
    patients = [
        {"id": "1", "age": 20, "gender": "female"},
        {"id": "2", "age": 40, "gender": "male"},
        {"id": "3", "age": 30, "gender": "female"},
    ]

    ages = DataProcessing.calculate_age_distribution(patients)
    genders = DataProcessing.calculate_gender_breakdown(patients)

    assert ages["min_age"] == 20
    assert ages["max_age"] == 40
    assert ages["mean_age"] == 30
    assert ages["median_age"] == 30
    assert genders["counts"] == {"female": 2, "male": 1}
    assert genders["percentages"]["female"] == 2 / 3 * 100


def test_detects_invalid_demographics():
    patients = [
        {"id": "1", "age": -1, "gender": "invalid"},
        {"id": "2"},
    ]

    anomalies = DataProcessing.detect_anomalies(patients)

    assert len(anomalies) == 4
    assert {item["error"] for item in anomalies} == {
        "Invalid age",
        "Invalid or missing gender",
    }


def test_reports_empty_data():
    assert DataProcessing.calculate_age_distribution([]) == {
        "error": "No valid age data found."
    }
    assert DataProcessing.calculate_gender_breakdown([]) == {
        "error": "No valid gender data found."
    }
