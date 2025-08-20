# MedSynth: Modular Health Data Integration Platform

**MedSynth** is a modular, high-performance system designed to ingest, validate, and process synthetic FHIR-compliant healthcare data. Its focus is on enabling seamless integration, secure in-memory handling of data, and providing tools for visualization and analytics.

This project is built as a **multi-module system** to ensure scalability, modularity, and narrative clarity, adhering to modern software design principles. Each module is developed independently, with a specific focus, and together they form a cohesive ecosystem for handling synthetic healthcare data.

---

## Project Goals

The goals of the MedSynth platform are as follows:
- Ingest and query **synthetic** FHIR data using a scalable, reusable backend API.
- Provide an interactive **React-based frontend** dashboard for data visualization and exploration.
- Enable advanced **data analytics** through a Python module for statistical and condition-based reports.
- Ensure all modules work together seamlessly, emphasizing modularity and maintainability.
- Follow modern design practices including Zally API guidelines, OpenAPI-driven development, and comprehensive CI pipelines.

[Read the detailed design overview here.](medsynth-design.md)

---

## System Architecture

The MedSynth platform is composed of three core modules. **Note**: The **frontend** and **analytics** modules are currently placeholders, while the **backend** module is functional but still a work in progress.

### 1. **Backend**
A Java-based backend built using **Spring Boot** and **Gradle** to process and expose RESTful APIs for FHIR-compliant synthetic data. It serves as the core engine for ingestion, validation, and retrieval of patient and transaction data.

📘 [Read the Backend README for details.](./backend/README.md)

---

### 2. **Frontend**
A **React**-powered frontend application designed to provide a user-friendly interface for interacting with data. It will include features such as:
- A dashboard for data insights.
- Search functionality with filtering capabilities.
- Detailed patient views.

📘 _[Read the Frontend README for details.](./frontend/README.md)_  
_**Note:** The frontend is currently a stubbed placeholder and not yet implemented._

---

### 3. **Analytics Module**
A **Python-based analytics module** to provide statistical summaries and deeper insights into the patient data. It computes:
- Metrics such as age and gender distributions.
- Condition frequencies.
- Vital trends and anomalies.

📘 _[Read the Analytics Module README for details.](./analytics/README.md)_  
_**Note:** The analytics module is currently a stubbed placeholder and not yet implemented._

---

## Features

- **FHIR Compliance**: Complete support for FHIR R4 standards to ensure interoperability.
- **End-to-End Modularity**: Each module is independently deployable and testable, ensuring high flexibility.
- **Zally API Compliance**: RESTful API designed following Zalando's guidelines for scalability and reusability.
- **Ephemeral and Synthetic Data**: Data is synthetic and stored only temporarily in memory, ensuring no persistence of PHI.
- **Seamless Integration of Modules**: Backend, frontend, and analytics modules are cohesive yet loosely coupled for easy extensibility.
- **Extensible Design**: Modular architecture allows for additional plug-ins (e.g., future database support, new UI components, analytics pipelines).

---

## Technology Stack

Each module in the project utilizes the best available tools and frameworks for its intended purpose:

| Module          | Technology Stack                                                                 |
|------------------|---------------------------------------------------------------------------------|
| Backend (API)    | Java 24, Spring Boot, Gradle, OpenAPI, JUnit 5, Mockito, HAPI-FHIR             |
| Frontend (UI)    | React (Vite, React Query), Chart.js, Bootstrap, TypeScript                     |
| Analytics (CLI)  | Python 3, Pandas, Matplotlib, CLI-based or callable APIs                       |
| DevOps           | GitHub Actions, Docker, Zally API Linter                                       |

---

## Development and Design Overview

The design philosophy of MedSynth emphasizes adherence to standards, modular solutions, and simplicity through the following key practices:
1. **OpenAPI-Driven Backend Design**: The backend API is developed following OpenAPI specifications and validated against Zally rules to ensure best RESTful practices.
2. **React Componentization**: A highly componentized UI design allows easy extension of features in the frontend module.
3. **Python Analytics Module**: Lightweight, scriptable, and callable for performing advanced analytics and feeding back structured insights.

For a detailed explanation of the system's architecture and design, refer to the [MedSynth Design overview](./docs/medsynth-design.md).

---

## Installation and Usage

The project is divided into three modules that can be built and run independently. Here's a high-level guide on setting up the system:

### Prerequisites
- **Java 24**, **Node.js 18+**, and **Python 3.9+** installed on your development environment.
- **Gradle** and **npm** for dependency management.
- **Docker** (optional) for containerized deployment.

### Backend Setup
1. Navigate to the backend module:
   ```bash
   cd backend
   ```
2. Build and run the backend:
   ```bash
   ./gradlew bootRun
   ```
3. The backend will run at `http://localhost:8080`.

📘 [Backend README for more details.](./backend/README.md)

---

### Frontend Setup
The **frontend** module is still a placeholder, but here is how you can set up the environment for future development:

1. Navigate to the frontend module:
   ```bash
   cd frontend
   ```
2. Install dependencies:
   ```bash
   npm install
   ```
3. Run the frontend locally (when implemented):
   ```bash
   npm run dev
   ```
4. The frontend will be accessible at `http://localhost:5173`.

📘 [Frontend README for more details.](./frontend/README.md)

---

### Analytics Module Setup
The **analytics** module is currently a placeholder. Once implemented, it will function with the following general setup:
1. Navigate to the Python analytics module:
   ```bash
   cd analytics
   ```
2. Create and activate a virtual environment:
   ```bash
   python -m venv venv
   source venv/bin/activate  # On Windows: venv\Scripts\activate
   ```
3. Install dependencies:
   ```bash
   pip install -r requirements.txt
   ```

📘 [Analytics Module README for more details.](./analytics/README.md)

---

## Contribution Guidelines

We encourage contributions to make MedSynth even better! Please follow these steps when contributing:
1. Fork the repository and create a new branch for your feature or bugfix.
2. Implement your changes and ensure they comply with project standards.
3. Submit a pull request for review.

---

## License

MedSynth is released under the [MIT License](./LICENSE). Feel free to use, extend, and distribute this project as per the license terms.

---

## Contact and Support

For inquiries, feature requests, or collaboration opportunities, please contact **[gilman.sean@gmail.com](mailto:gilman.sean@gmail.com)**.

---

This README serves as a high-level overview of the MedSynth platform. Please visit the linked module-specific README files for detailed instructions and information about each module. Together, we aim to build a scalable, robust, and modular platform for FHIR-compliant health data integration!