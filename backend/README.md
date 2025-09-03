# MedSynth Backend Module

**Status**: ✅ *Functional and actively in development*  
The backend module is the core engine of the **MedSynth** platform. Built with **Java (Spring Boot)**, it provides
RESTful APIs that handle the ingestion, processing, and querying of synthetic FHIR (Fast Healthcare Interoperability
Resources) data. This module adheres to modern RESTful standards and includes a detailed OpenAPI specification.

---

## Overview

The backend is responsible for managing and processing synthetic healthcare data. It ensures interoperability with
FHIR-compliant applications and focuses on modularity, scalability, and API-first principles.

Key responsibilities of the backend include:

- Managing **patient records** dynamically in an in-memory datastore.
- Exposing **API endpoints** for CRUD operations (Create, Read, Update, Delete) on patient data.
- **Integrating analytics results** from the Python analytics module for additional reporting.
- **Following RESTful best practices** via OpenAPI-driven development and Zally-compliant design guidelines.

### Notable Endpoints

| Endpoint                    | Method | Description                                     |
|-----------------------------|--------|-------------------------------------------------|
| `/v1/patients`              | `GET`  | Retrieve a list of patients.                    |
| `/v1/patients/{patient-id}` | `GET`  | Get details of a specific patient.              |
| `/v1/stats/summary`         | `GET`  | Fetch analytics data from the analytics module. |

📄 [View the full OpenAPI Specification](./src/docs/openapi/medSynthOpenApi.json)

---

## Technology Stack

- **Language**: Java 24
- **Framework**: Spring Boot
- **Build Tool**: Gradle
- **API Documentation**: OpenAPI 3.1
- **Testing**: JUnit 5, Mockito
- **FHIR Processing**: HAPI FHIR library

---

## Installation and Setup

Follow these steps to build and run the backend module. Ensure you have **Java 24** and **Gradle** installed.

### Build and Run

1. Clone the repository and navigate to the `backend` module:
   ```bash
   git clone https://github.com/your-repo/medsynth.git
   cd medsynth/backend
   ```

2. Build the project:
   ```bash
   ./gradlew build
   ```

3. Run the backend server:
   ```bash
   ./gradlew bootRun
   ```

4. Access the server at:
   ```
   http://localhost:8080
   ```

---

## Key Features

### 1. **OpenAPI Specification**

The backend module includes a detailed OpenAPI specification (`docs/medSynthOpenApi.json`) that defines all API
endpoints, request/response structures, and error handling. This ensures:

- **API-first design** principles are followed.
- **Client integration** is simplified with auto-generated API clients.

📄 [Explore the OpenAPI Specification](./src/docs/openapi/medSynthOpenApi.json)

---

### 2. **JavaDocs**

The backend module includes comprehensive JavaDocs that provide details about the codebase, including class
descriptions, methods, and their usage.

These JavaDocs are especially useful for developers working with or extending the backend module. They document methods,
parameters, return types, and provide insights into the internal structure and functionality of the application.

After building the project, the JavaDocs can be found at:

📄 [Access the JavaDocs](./src/docs/javadocs/index.html)

**How to Generate JavaDocs**:

1. Build the project:
   ```bash
   ./gradlew build
   ```
2. JavaDocs will be generated automatically and copied to:
   ```
   src/docs/javadocs/
   ```

**Usage**:

- Open the `index.html` file in a web browser to explore the documentation.
- Use them as a reference for understanding or extending the backend module codebase.

---

### 3. **In-Memory Data Management**

To ensure no persistence of Protected Health Information (PHI) and to maintain performance, the backend uses an *
*in-memory datastore**:

- Data is ephemerally stored in memory during runtime.
- No data is written to disk or permanent storage.

This design supports security, scalability, and compliance with synthetic data requirements.

---

### 4. **Endpoints and Functionality**

The backend is designed with RESTful principles and includes the following notable endpoints:

- **GET /v1/patients/{patient-id}**  
  Retrieve details of a specific patient using their unique ID.
    - Returns a `200` status with patient details if successful.
    - Handles errors with `404` (patient not found) and `500` (internal server error).

- **PUT /v1/patients/{patient-id}**  
  Update patient information by providing a valid `patient-id` and a well-formed JSON payload.

- **DELETE /v1/patients/{patient-id}**  
  Deletes a patient record from the system.

- **GET /v1/stats/summary**  
  Connects to the analytics module to fetch and return statistical summaries and computed metrics.

Refer to the complete [OpenAPI Specification](./src/docs/openapi/medSynthOpenApi.json) for more endpoint details.

---

### 5. **Zally Compliance**

The backend APIs are developed following Zally's RESTful API guidelines:

- Consistent naming (`kebab-case` for paths, `camelCase` for properties).
- Proper error handling (`Problem+JSON` format).
- Adequate documentation for all paths, parameters, and responses.

---

### 6. **Testing and CI**

- Unit test cases are written using **JUnit 5** and **Mockito** for robust testing.
- APIs are tested against the OpenAPI spec using automated tools.
- CI pipelines, run via **GitHub Actions**, validate builds and test coverage.

---

## Next Steps for Development

Though functional, the backend module is still being actively developed. Below are the planned improvements:

- **Advanced Validation**: Expand validation rules for patient data using the HAPI FHIR library.
- **Pagination and Filtering**: Enhance `/v1/patients` to support pagination and query parameters like `age`, `gender`,
  etc.
- **Expanded Analytics Integration**: Improve communication with the analytics module to include more detailed metric
  reports.

---

## Contribution Guidelines

Contributions are welcome to further extend and enhance the backend module. Please follow these steps to contribute:

1. Fork the repository and create a feature branch:
   ```bash
   git checkout -b feature/your-feature-name
   ```
2. Implement your changes and write appropriate tests.
3. Commit your changes:
   ```bash
   git commit -m "Add your change description"
   ```
4. Push your branch:
   ```bash
   git push origin feature/your-feature-name
   ```
5. Submit a pull request for review.

---

## License

This module is released under the [MIT License](../LICENSE). You are free to use, extend, and distribute this software
in accordance with the license.

---

## Contact and Support

For inquiries or feature requests, contact **[gilman.sean@gmail.com](mailto:gilman.sean@gmail.com)**.

---

This backend module is part of the larger **MedSynth** project. For further context and details about the platform,
refer to the [main project README](../README.md).