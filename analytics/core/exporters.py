import json
import csv
from tabulate import tabulate
import os


class DataExporter:
    """Class for exporting data to various formats."""

    @staticmethod
    def export_to_json(data, file_path):
        """
        Export data to JSON format.
        :param data: The data to be saved (e.g., dict or list).
        :param file_path: The path where the JSON file will be stored.
        """
        try:
            with open(file_path, "w") as json_file:
                json.dump(data, json_file, indent=4)
            print(f"✅ Successfully exported data to JSON at: {file_path}")
        except Exception as e:
            print(f"❌ Failed to export data to JSON: {e}")

    @staticmethod
    def export_to_csv(data, file_path, fieldnames=None):
        """
        Export data to CSV format.
        :param data: The data to be saved as a list of dictionaries.
        :param file_path: The path where the CSV file will be stored.
        :param fieldnames: Optional: List of fieldnames for the CSV file header.
                           Will auto-populate if omitted and data is valid.
        """
        if not data or not isinstance(data, list):
            print("❌ Invalid data for CSV export. Must be a list of dictionaries.")
            return

        try:
            # Auto-detect fieldnames from the first data row if not provided
            fieldnames = fieldnames or list(data[0].keys())

            with open(file_path, mode="w", newline="") as csv_file:
                writer = csv.DictWriter(csv_file, fieldnames=fieldnames)
                writer.writeheader()
                writer.writerows(data)

            print(f"✅ Successfully exported data to CSV at: {file_path}")
        except Exception as e:
            print(f"❌ Failed to export data to CSV: {e}")

    @staticmethod
    def pretty_print_to_console(data, headers=None):
        """
        Print data nicely to the console in a tabular format for debugging.
        :param data: A list of dictionaries or a dictionary of stats.
        :param headers: Optional headers for tabulation.
        """
        if isinstance(data, list) and data and isinstance(data[0], dict):
            print(tabulate(data, headers=(headers or "keys"), tablefmt="grid"))
        elif isinstance(data, dict):
            print(tabulate(data.items(), headers=["Key", "Value"], tablefmt="grid"))
        else:
            print("❌ Invalid data format for pretty printing.")