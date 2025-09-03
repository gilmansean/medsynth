# MedSynth Frontend (Under Construction)

**Status**: 🚧 *Under Construction*  
The MedSynth frontend module is currently in its **early design and development phase**. This module will serve as the
dashboard and visualization layer for the MedSynth platform, providing healthcare professionals with an intuitive
interface to interact with synthetic FHIR data.

---

## Overview

This module is intended to be a **single-page application (SPA)** built with **React**, leveraging modern web
development tools such as **Vite**, **TypeScript**, and **React Query**, with a focus on scalability and modularity. Its
primary purpose is to display and interact with FHIR patient data processed by the backend API.

The frontend module will feature:

- A **dashboard view** for high-level data insights.
- A **patient search page** with filters and search capabilities.
- A **patient detail view** with timeline-based visualizations.
- Integration with the **Python analytics module** for summary statistics.

---

## Planned Features

The following features are intended to be included in the frontend module:

1. **Dashboard View**:
    - Overview of total patients, demographic charts (gender, age, etc.).
    - Summary metrics fetched from the backend and Python analytics module.

2. **Patient Search**:
    - Search functionality for patient records.
    - Filters for gender, age range, and other properties.
    - Paginated lists of patient data.

3. **Patient Detail View**:
    - A detailed view of an individual patient's record.
    - Charts for timelines of conditions, medications, and vitals.
    - Dynamic rendering of patient info from FHIR-compatible backend responses.

4. **Error Handling and Loading States**:
    - Clear, user-friendly error messages for failed API requests.
    - Loading spinners or skeleton components for data fetching.

---

## Projected Technology Stack

- **Framework**: React (with Vite for faster builds and development).
- **Language**: TypeScript for type safety and scalability.
- **State Management**: React Query and Context API for managing API-driven states.
- **Styling**: CSS-in-JS or component library integrations (e.g., Bootstrap, Material UI, or Tailwind CSS).
- **Visualization**: Chart.js or similar libraries for creating dynamic data visualizations.
- **API Integration**: Fetching JSON data from the backend using RESTful APIs.

---

## Installation and Setup (Projected)

The following setup reflects the anticipated structure and usage once the module is complete. Details may change as we
progress further in development.

### Prerequisites

Ensure the following are installed:

- **Node.js** (18+)
- **npm** or **yarn** (npm is used in examples below)

### Steps to Run the Project

1. Clone the repository and navigate to the `frontend` module:
   ```bash
   git clone https://github.com/your-repo/medsynth.git
   cd medsynth/frontend
   ```

2. Install dependencies:
   ```bash
   npm install
   ```

3. Start the development server:
   ```bash
   npm run dev
   ```

4. Open your browser and navigate to:
   ```
   http://localhost:5173
   ```

### Scripts

The following npm scripts are planned for ease of use:

- `npm run dev`: Start the development server.
- `npm run build`: Build the app for production.
- `npm run preview`: Serve the production build locally for testing.

---

## Development Status and Roadmap

### Current Status

As of now, the frontend module is still in the **design and construction phase**, and feature development is ongoing.
While the structure and dependencies are being scaffolded, critical features like the dashboard, patient search, and
detail view are yet to be developed.

### Roadmap

1. **Scaffolding and Setup (Ongoing)**:
    - Configure Vite, TypeScript, and React Query.
    - Define folder structure for components, pages, and utilities.

2. **API Integration (Upcoming)**:
    - Connect to the backend APIs for FHIR patient data.
    - Test API interactions for fetching, searching, and retrieving data.

3. **Feature Development**:
    - Build reusable components for the dashboard, search, and details view.
    - Add interactive visualizations using Chart.js or similar libraries.

4. **Styling and UX**:
    - Implement responsive and accessible styling.
    - Ensure seamless user experience across all pages.

---

## Planned Folder Structure

A tentative folder structure for the frontend module is as follows:
