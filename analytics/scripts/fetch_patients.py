import os

import requests

# Base API URL
BASE_URL = os.getenv("API_BASE_URL", "http://localhost:8080/v1/patients")


def fetch_all_patients(page, page_size):
    """Fetch a paginated list of patients."""
    params = {"page": page, "pageSize": page_size}
    try:
        print(f"GET URL: {BASE_URL}")
        print(f"Params: {params}")
        response = requests.get(BASE_URL, params=params)
        if response.status_code == 200:
            data = response.json()
            print(f"✅ Retrieved patients (page {page}):")
            print(data)
        else:
            print(f"❌ Failed to fetch patients: {response.status_code} - {response.text}")
    except Exception as e:
        print(f"❌ Error fetching patients: {str(e)}")


def fetch_patient_by_id(patient_id):
    """Fetch a specific patient by ID."""
    try:
        response = requests.get(f"{BASE_URL}/{patient_id}")
        if response.status_code == 200:
            print(f"✅ Retrieved patient by ID '{patient_id}':")
            print(response.json())
        elif response.status_code == 404:
            print(f"❌ Patient not found: {patient_id}")
        else:
            print(f"❌ Failed to fetch patient: {response.status_code} - {response.text}")
    except Exception as e:
        print(f"❌ Error fetching patient by ID '{patient_id}': {str(e)}")


if __name__ == "__main__":
    import argparse

    parser = argparse.ArgumentParser(description="Fetch patient data from the backend for testing and debugging.")
    parser.add_argument(
        "--all",
        action="store_true",
        help="Fetch a paginated list of all patients."
    )
    parser.add_argument(
        "--id",
        type=str,
        help="Fetch a single patient by their unique ID."
    )
    parser.add_argument(
        "--page",
        type=int,
        default=1,
        help="Page number for paginated results (default: 1)."
    )
    parser.add_argument(
        "--pageSize",
        type=int,
        default=10,
        help="Number of patients per page (default: 10)."
    )
    args = parser.parse_args()

    if args.all:
        fetch_all_patients(args.page, args.pageSize)
    elif args.id:
        fetch_patient_by_id(args.id)
    else:
        print("❌ You must specify either --all or --id.")
