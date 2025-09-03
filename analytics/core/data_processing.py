import statistics
from collections import Counter


class DataProcessing:
    """Class for processing and analyzing patient data."""

    @staticmethod
    def calculate_age_distribution(patients):
        """
        Calculate age distribution stats from a list of patient records.
        :param patients: List of patient dicts containing 'age' key.
        :return: A dictionary of age statistics (min, max, mean, median, histogram).
        """
        ages = [p["age"] for p in patients if "age" in p and isinstance(p["age"], int)]

        if not ages:
            return {"error": "No valid age data found."}

        age_stats = {
            "min_age": min(ages),
            "max_age": max(ages),
            "mean_age": statistics.mean(ages),
            "median_age": statistics.median(ages),
            "histogram": Counter(ages)  # Count of each age for a histogram
        }
        return age_stats

    @staticmethod
    def calculate_gender_breakdown(patients):
        """
        Calculate the breakdown of genders in the dataset.
        :param patients: List of patient dicts containing 'gender' key.
        :return: A dictionary of gender counts and percentages.
        """
        genders = [p["gender"] for p in patients if "gender" in p]
        total = len(genders)

        if not genders:
            return {"error": "No valid gender data found."}

        gender_counts = Counter(genders)
        gender_percentages = {
            gender: count / total * 100 for gender, count in gender_counts.items()
        }

        return {
            "counts": gender_counts,
            "percentages": gender_percentages
        }

    @staticmethod
    def detect_anomalies(patients):
        """
        Detect anomalies in patient data, such as invalid/missing ages or genders.
        :param patients: List of patient dicts.
        :return: A list of patient anomalies.
        """
        anomalies = []
        for patient in patients:
            if "age" not in patient or not isinstance(patient["age"], int) or patient["age"] < 0:
                anomalies.append({"error": "Invalid age", "patient": patient})
            if "gender" not in patient or patient["gender"] not in ["male", "female", "other"]:
                anomalies.append({"error": "Invalid or missing gender", "patient": patient})

        return anomalies
