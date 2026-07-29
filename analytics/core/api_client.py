import os

import requests


class APIClient:
    """A reusable API client for interacting with the backend."""

    def __init__(self, base_url=None):
        self.base_url = base_url or os.getenv("API_BASE_URL", "http://localhost:8080")

    def get(self, endpoint, params=None):
        """Send a GET request to the specified API endpoint."""
        url = f"{self.base_url}{endpoint}"
        try:
            response = requests.get(url, params=params)
            response.raise_for_status()
            return response.json()
        except requests.exceptions.RequestException as e:
            print(f"❌ GET request failed at {url}: {e}")
            return None

    def post(self, endpoint, json=None, data=None, headers=None):
        """Send a POST request to the specified API endpoint."""
        url = f"{self.base_url}{endpoint}"
        try:
            response = requests.post(url, json=json, data=data, headers=headers)
            response.raise_for_status()
            return response.json()
        except requests.exceptions.RequestException as e:
            print(f"❌ POST request failed at {url}: {e}")
            return None


# Example of extending the client with specific API actions
class MedSynthAPI(APIClient):
    """Custom API client with MedSynth-specific methods."""

    def fetch_all_patients(self, page=1, page_size=10):
        """Fetch a paginated list of patients."""
        return self.get("/v1/patients", params={"page": page, "pageSize": page_size})

    def fetch_stats_summary(self):
        """Fetch the statistics summary."""
        return self.get("/v1/stats/summary")

    def create_patient(self, patient):
        """Create a synthetic patient."""
        return self.post("/v1/patients", json=patient)

    def submit_fhir(self, fhir_bundle):
        """Submit a FHIR bundle."""
        headers = {"Content-Type": "application/fhir+json"}
        return self.post("/v1/message", json=fhir_bundle, headers=headers)

    def submit_hl7(self, hl7_message):
        """Submit a raw HL7 message."""
        headers = {"Content-Type": "text/plain"}
        return self.post("/v1/message", data=hl7_message, headers=headers)
