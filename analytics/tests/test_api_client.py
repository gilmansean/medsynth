from unittest.mock import Mock, patch

from analytics.core.api_client import MedSynthAPI


@patch("analytics.core.api_client.requests.get")
def test_fetch_all_patients_uses_backend_pagination(mock_get):
    response = Mock()
    response.json.return_value = {"patients": [], "totalCount": 0}
    mock_get.return_value = response

    result = MedSynthAPI("http://backend:8080").fetch_all_patients(2, 25)

    assert result == {"patients": [], "totalCount": 0}
    mock_get.assert_called_once_with(
        "http://backend:8080/v1/patients",
        params={"page": 2, "pageSize": 25},
    )


@patch("analytics.core.api_client.requests.post")
def test_create_patient_posts_backend_contract(mock_post):
    response = Mock()
    response.json.return_value = {"id": "created"}
    mock_post.return_value = response
    patient = {"firstName": "Ada", "lastName": "Lovelace", "age": 36, "gender": "female"}

    result = MedSynthAPI("http://backend:8080").create_patient(patient)

    assert result == {"id": "created"}
    mock_post.assert_called_once_with(
        "http://backend:8080/v1/patients",
        json=patient,
        data=None,
        headers=None,
    )
