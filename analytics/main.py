"""Supported command-line interface for MedSynth analytics and demo data."""

from __future__ import annotations

import argparse
import json
import random
from pathlib import Path
from typing import Sequence

from analytics.core.api_client import MedSynthAPI
from analytics.core.data_processing import DataProcessing
from faker import Faker


def generate_patient(fake: Faker, rng: random.Random) -> dict:
    """Create one synthetic patient compatible with the backend API."""
    return {
        "firstName": fake.first_name(),
        "lastName": fake.last_name(),
        "age": rng.randint(18, 90),
        "gender": rng.choice(["female", "male", "other", "unknown"]),
    }


def seed_patients(api: MedSynthAPI, count: int, seed: int | None = None) -> int:
    """Generate and submit synthetic patients, returning the created count."""
    if count < 1:
        raise ValueError("count must be greater than zero")

    fake = Faker()
    if seed is not None:
        Faker.seed(seed)
    rng = random.Random(seed)

    created = 0
    for _ in range(count):
        if api.create_patient(generate_patient(fake, rng)) is None:
            raise RuntimeError("The backend rejected a generated patient")
        created += 1
    return created


def analyze_file(path: Path) -> dict:
    """Calculate demographic summaries for a JSON patient array."""
    patients = json.loads(path.read_text(encoding="utf-8"))
    if not isinstance(patients, list):
        raise ValueError("input JSON must contain an array of patients")
    return {
        "ageDistribution": DataProcessing.calculate_age_distribution(patients),
        "genderBreakdown": DataProcessing.calculate_gender_breakdown(patients),
        "anomalies": DataProcessing.detect_anomalies(patients),
    }


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(description="MedSynth analytics and demo CLI")
    parser.add_argument(
        "--base-url",
        default=None,
        help="Backend base URL (defaults to API_BASE_URL or http://localhost:8080)",
    )
    commands = parser.add_subparsers(dest="command", required=True)

    seed = commands.add_parser("seed", help="Create synthetic patients through the API")
    seed.add_argument("--count", type=int, default=20)
    seed.add_argument("--seed", type=int)

    patients = commands.add_parser("patients", help="Fetch a page of patients")
    patients.add_argument("--page", type=int, default=1)
    patients.add_argument("--page-size", type=int, default=10)

    commands.add_parser("stats", help="Fetch backend summary statistics")

    analyze = commands.add_parser("analyze", help="Analyze a JSON patient array")
    analyze.add_argument("file", type=Path)
    return parser


def main(argv: Sequence[str] | None = None) -> int:
    args = build_parser().parse_args(argv)
    api = MedSynthAPI(args.base_url)

    try:
        if args.command == "seed":
            created = seed_patients(api, args.count, args.seed)
            print(json.dumps({"created": created}))
        elif args.command == "patients":
            result = api.fetch_all_patients(args.page, args.page_size)
            if result is None:
                raise RuntimeError("Unable to fetch patients")
            print(json.dumps(result, indent=2))
        elif args.command == "stats":
            result = api.fetch_stats_summary()
            if result is None:
                raise RuntimeError("Unable to fetch summary statistics")
            print(json.dumps(result, indent=2))
        elif args.command == "analyze":
            print(json.dumps(analyze_file(args.file), indent=2))
    except (OSError, ValueError, RuntimeError, json.JSONDecodeError) as error:
        print(f"error: {error}")
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
