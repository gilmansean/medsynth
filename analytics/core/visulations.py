import matplotlib.pyplot as plt


class DataVisualization:
    """Class for creating data visualizations."""

    @staticmethod
    def plot_age_distribution(age_stats, output_file=None):
        """
        Plot a histogram of age distribution from age statistics.
        :param age_stats: A dictionary containing an 'histogram' field (e.g., output of calculate_age_distribution).
        :param output_file: Optional path to save the plot as a file instead of displaying it.
        """
        if "histogram" not in age_stats:
            print("❌ Error: Missing 'histogram' field in age_stats.")
            return

        # Unpack histogram data
        age_data = age_stats["histogram"]
        ages = list(age_data.keys())
        frequencies = list(age_data.values())

        plt.figure(figsize=(10, 6))
        plt.bar(ages, frequencies, color='skyblue', edgecolor='black')
        plt.title("Age Distribution")
        plt.xlabel("Ages")
        plt.ylabel("Frequency")
        plt.grid(axis="y", linestyle="--", alpha=0.7)
        plt.xticks(ages)

        if output_file:
            plt.savefig(output_file)
            print(f"✅ Age distribution plot saved to {output_file}")
        else:
            plt.show()

    @staticmethod
    def plot_gender_breakdown(gender_stats, output_file=None, chart_type="pie"):
        """
        Plot a gender breakdown chart (Pie or Bar).
        :param gender_stats: A dictionary containing gender counts (e.g., output of calculate_gender_breakdown).
        :param output_file: Optional path to save the plot as a file instead of displaying it.
        :param chart_type: Type of chart to plot ('pie' or 'bar'). Defaults to 'pie'.
        """
        if "counts" not in gender_stats:
            print("❌ Error: Missing 'counts' field in gender_stats.")
            return

        # Unpack gender data
        gender_data = gender_stats["counts"]
        labels = list(gender_data.keys())
        values = list(gender_data.values())

        if chart_type == "pie":
            plt.figure(figsize=(8, 8))
            plt.pie(values, labels=labels, autopct="%1.1f%%", startangle=140, colors=["#ff9999", "#66b3ff", "#99ff99"])
            plt.title("Gender Breakdown (Pie Chart)")

        elif chart_type == "bar":
            plt.figure(figsize=(10, 6))
            plt.bar(labels, values, color=["#ff9999", "#66b3ff", "#99ff99"], edgecolor="black")
            plt.title("Gender Breakdown (Bar Chart)")
            plt.xlabel("Gender")
            plt.ylabel("Count")
            plt.grid(axis="y", linestyle="--", alpha=0.7)

        else:
            print("❌ Invalid chart type. Please use 'pie' or 'bar'.")
            return

        if output_file:
            plt.savefig(output_file)
            print(f"✅ Gender breakdown plot saved to {output_file}")
        else:
            plt.show()

    @staticmethod
    def debug_plot(data, title="Debug Plot", output_file=None):
        """
        General debugging plot that simply plots data as a bar chart.
        :param data: A dictionary with keys and values to be plotted.
        :param title: Title for the plot.
        :param output_file: Optional path to save the plot as a file instead of displaying it.
        """
        if not isinstance(data, dict):
            print("❌ Error: Data for debug plot must be a dictionary.")
            return

        keys = list(data.keys())
        values = list(data.values())

        plt.figure(figsize=(10, 6))
        plt.bar(keys, values, color="orange", edgecolor="black")
        plt.title(title)
        plt.xlabel("Keys")
        plt.ylabel("Values")
        plt.xticks(rotation=45, ha="right")
        plt.grid(axis="y", linestyle="--", alpha=0.7)

        if output_file:
            plt.savefig(output_file)
            print(f"✅ Debug plot saved to {output_file}")
        else:
            plt.show()
