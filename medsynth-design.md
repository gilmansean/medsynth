# MedSynth — Modular Health Data Integration API

# **1\. Project Summary**

MedSynth is a modular health data integration system designed to ingest synthetic FHIR data, validate and transform it,
and expose standardized RESTful APIs. It includes a React frontend for data visualization and a Python module for
analytics. The project is aligned with Zally's RESTful API guidelines for best practices.

# **2\. Goals & Scope**

• Build a backend API to ingest and query FHIR-compliant synthetic health data.  
• Adhere to Zally API guidelines for scalable, reusable design.  
• Provide a lightweight, in-memory store for ephemeral PHI safety.  
• Build a modern React-based frontend for visualization.  
• Integrate a Python script for analytical reporting.  
• Emphasize modularity, testability, and narrative clarity.

# **3\. Architecture Overview**

Three main modules:  
1\. Java/Kotlin API Backend using Spring Boot  
2\. React Frontend for dashboard and search  
3\. Python CLI or callable analytics module  
Supporting services: Zally API Linter, OpenAPI spec-driven design, GitHub Actions CI.

# **4\. Technology Stack**

• Backend: Java/Kotlin (Spring Boot), OpenAPI, JUnit  
• Frontend: React (Vite, React Query, Chart.js)  
• Analytics: Python 3 (Pandas, Matplotlib, CLI)  
• DevOps: GitHub Actions, Docker, Zally Linter  
• Optional: HAPI FHIR for validation, Synthea for data generation

# **5\. API Endpoints (Zally-compliant)**

• POST /v1/ingest — Upload FHIR bundles  
• GET /v1/patients — List patients (filters: age\_min, gender)  
• GET /v1/patients/{patient-id} — Patient detail  
• GET /v1/stats/summary — Summary stats from Python  
Returns Problem+JSON for errors. Paths follow kebab-case, properties camelCase.

# **6\. Frontend Features**

• Dashboard view (total patients, charts)  
• Patient search list (filters)  
• Patient detail page (timeline chart)  
• Stats summary view (Python metrics)

# **7\. Python Analytics Module**

Computes:  
• Age distribution  
• Gender breakdown  
• Condition frequency  
• Vitals anomalies  
Outputs: JSON or CSV summary, optionally exposed as API.

# **8\. Security and PHI Considerations**

All data is synthetic from Synthea. No persistence used—data stored only in-memory via abstracted DataStore interface.
README will explain non-PHI guarantee and ephemeral design.

# **9\. Extensibility Plan**

• DataStore interface supports future DB plug-in  
• OpenAPI-first design supports codegen  
• Zally config can be extended  
• UI componentized for future page additions

# **10\. Development Phases**

1\. Generate sample data via Synthea  
2\. Build in-memory ingestion API  
3\. Implement GET endpoints and validations  
4\. Create Python metrics module  
5\. Scaffold frontend React UI  
6\. Add CI pipeline with Zally linting  
7\. Document, polish, and deploy

# **11\. Zally Compliance Integration**

• Author spec in OpenAPI 3.0  
• Validate with Zally CLI in GitHub Actions  
• Align endpoints, naming, and error models to Zalando rules  
• Document violations and overrides where necessary

# **12\. README Notes & Narrative Anchors**

Explain:  
• Why synthetic  
• In-memory by design  
• What was built, what can be extended  
• How this reconnects leadership to craft  
• Hiring signal: continuity of technical depth