import os

import requests

# API Endpoint for HL7 Message ingestion
HL7_API_URL = os.getenv("API_HL7_URL", "http://localhost:8080/v1/message")


def upload_hl7_message(file_path):
    """Upload an HL7 message to the configured endpoint."""
    try:
        with open(file_path, "r") as f:
            hl7_message = f.read()  # Read the entire content of the HL7 message file as plaintext

        headers = {"Content-Type": "text/plain"}
        response = requests.post(HL7_API_URL, headers=headers, data=hl7_message)

        if response.status_code == 201:
            print(f"✅ Successfully ingested HL7 message from '{file_path}'.")
        else:
            print(f"❌ Failed to ingest HL7 message: {response.status_code} - {response.text}")
    except FileNotFoundError:
        print(f"❌ File not found: {file_path}")
    except Exception as e:
        print(f"❌ Unexpected error: {str(e)}")


if __name__ == "__main__":
    import argparse

    parser = argparse.ArgumentParser(description="Upload an HL7 message to the backend.")
    parser.add_argument(
        "--file",
        required=True,
        help="Path to the HL7 message text file to be uploaded."
    )
    args = parser.parse_args()

    upload_hl7_message(args.file)
