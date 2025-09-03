import json
import os

import requests

# API Endpoint for FHIR Bundle ingestion
FHIR_API_URL = os.getenv("API_FHIR_URL", "http://localhost:8080/v1/message")


def upload_fhir_bundle(file_path):
    """Upload a FHIR bundle to the configured endpoint."""
    try:
        with open(file_path, "r") as f:
            fhir_bundle = json.load(f)  # Load the JSON file containing the FHIR bundle

        headers = {"Content-Type": "application/fhir+json"}
        response = requests.post(FHIR_API_URL, headers=headers, json=fhir_bundle)

        if response.status_code == 201:
            print(f"✅ Successfully ingested FHIR bundle from '{file_path}'.")
        else:
            print(f"❌ Failed to ingest FHIR bundle: {response.status_code} - {response.text}")
    except FileNotFoundError:
        print(f"❌ File not found: {file_path}")
    except json.JSONDecodeError:
        print(f"❌ Invalid JSON format in: {file_path}")
    except Exception as e:
        print(f"❌ Unexpected error: {str(e)}")


if __name__ == "__main__":
    import argparse

    parser = argparse.ArgumentParser(description="Upload a FHIR bundle to the backend.")
    parser.add_argument(
        "--file",
        required=True,
        help="Path to the FHIR bundle JSON file to be uploaded."
    )
    args = parser.parse_args()

    upload_fhir_bundle(args.file)
