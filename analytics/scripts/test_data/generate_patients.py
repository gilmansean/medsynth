import os
import random

import requests
from faker import Faker

# API Base URL
API_URL = os.getenv("API_BASE_URL", "http://localhost:8080/v1/patients")


def create_patient(name, age, gender, email, phone):
    """Send a POST request to create a patient in the backend."""
    payload = {
        "name": name,
        "age": age,
        "gender": gender,
        "email": email,
        "phone": phone
    }
    response = requests.post(API_URL, json=payload)

    if response.status_code == 201:
        print(f"✅ Successfully created patient: {name}")
    else:
        print(f"❌ Failed to create patient: {response.status_code} - {response.text}")


def generate_and_create_patients(count):
    """Generate synthetic patient data and send it to the API."""
    fake = Faker()
    for _ in range(count):
        name = fake.name()
        age = random.randint(18, 90)
        gender = random.choice(["male", "female"])
        email = fake.email()
        phone = fake.phone_number()

        create_patient(name, age, gender, email, phone)


if __name__ == "__main__":
    # Number of patients to create can be passed as an argument or default to 10
    import argparse

    parser = argparse.ArgumentParser(description="Generate and create synthetic test patients.")
    parser.add_argument(
        "--count",
        type=int,
        default=10,
        help="Number of synthetic patients to create. Default is 10."
    )
    args = parser.parse_args()

    print(f"Generating {args.count} synthetic test patients...")
    generate_and_create_patients(args.count)
