import os
import threading
import time
from typing import Callable

import requests

# Base API URL
BASE_URL = os.getenv("API_BASE_URL", "http://localhost:8080")


def fetch_patient_list(page, page_size):
    """Fetch a specific page of patients from the backend."""
    url = f"{BASE_URL}/v1/patients"
    params = {"page": page, "pageSize": page_size}
    try:
        response = requests.get(url, params=params)
        if response.status_code == 200:
            print(f"✅ Fetched patients for page {page}.")
        else:
            print(f"❌ Failed to fetch patients for page {page}: {response.status_code}")
    except Exception as e:
        print(f"❌ Error fetching patients for page {page}: {str(e)}")


def fetch_stats_summary():
    """Fetch statistics summary from the backend."""
    url = f"{BASE_URL}/v1/stats/summary"
    try:
        response = requests.get(url)
        if response.status_code == 200:
            print(f"✅ Retrieved stats summary: {response.json()}")
        else:
            print(f"❌ Failed to fetch stats summary: {response.status_code}")
    except Exception as e:
        print(f"❌ Error fetching stats summary: {str(e)}")


def simulate_load(target_function: Callable, thread_count: int, *args):
    """Simulate load with multiple threads hitting a specific function."""
    threads = []
    for i in range(thread_count):
        t = threading.Thread(target=target_function, args=args)
        threads.append(t)
        t.start()
        time.sleep(0.1)  # Small delay between thread starts to simulate staggered requests

    for t in threads:
        t.join()


if __name__ == "__main__":
    import argparse

    parser = argparse.ArgumentParser(description="Simulate API load for testing backend performance.")
    parser.add_argument(
        "--target",
        choices=["patients", "stats"],
        required=True,
        help="Specify the target endpoint for load simulation: 'patients' or 'stats'."
    )
    parser.add_argument(
        "--threads",
        type=int,
        default=10,
        help="Number of concurrent threads to use. Default is 10."
    )
    parser.add_argument(
        "--page",
        type=int,
        default=1,
        help="Page number to request (only for 'patients' target). Default is 1."
    )
    parser.add_argument(
        "--pageSize",
        type=int,
        default=10,
        help="Number of items per page (only for 'patients' target). Default is 10."
    )
    args = parser.parse_args()

    if args.target == "patients":
        print(f"Simulating load for the /v1/patients endpoint with {args.threads} threads...")
        simulate_load(fetch_patient_list, args.threads, args.page, args.pageSize)
    elif args.target == "stats":
        print(f"Simulating load for the /v1/stats/summary endpoint with {args.threads} threads...")
        simulate_load(fetch_stats_summary, args.threads)
