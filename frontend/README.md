# MedSynth Frontend

The MedSynth frontend is a React and TypeScript application for exploring synthetic patient data exposed by the backend
API.

## Implemented views

- Dashboard with patient totals and gender distribution
- Paginated patient search with name, age, and gender filters
- Patient detail view
- Loading, empty, and API error states

## Local development

Requires Node.js 20 or newer.

```bash
npm install
npm run dev
```

The application runs at `http://localhost:5173`. During development, Vite proxies `/v1` to `http://localhost:8080`.

To configure another API base path:

```bash
cp .env.example .env.local
```

Then edit `VITE_API_BASE_URL`. Local environment files are intentionally ignored by Git.

## Verification

```bash
npm run lint
npm test
npm run test:e2e
npm run build
```

The Vitest suite covers API contract mapping and the primary dashboard and patient-search states. Playwright verifies
the dashboard-to-patient-detail browser flow.

## Stack

- React 19
- TypeScript
- Vite
- TanStack React Query
- React Router
- Bootstrap
- Chart.js
