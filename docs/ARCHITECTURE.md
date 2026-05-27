# Architecture Overview

## Backend

The Spring Boot backend follows a layered structure:

- `controller`: REST API endpoints and request parameter binding.
- `service`: application logic for ingestion, NLP, translation, filtering, clustering, export, and seeding.
- `repository`: Spring Data JPA persistence.
- `model`: database entity and enums.
- `dto`: response and request contracts.
- `exception`: centralized API error handling.
- `config`: CORS, Swagger/OpenAPI, WebSocket, and application configuration.

Mock provider ingestion is isolated in `MockCollectorService`, so real X, Reddit, YouTube, or news integrations can be added behind the same shape without changing controllers.

## Frontend

The React app uses functional components and hooks:

- `App.jsx`: dashboard state, polling, WebSocket subscription, and API orchestration.
- `components/FilterPanel.jsx`: platform, language, category, sentiment, country, and engagement filters.
- `components/Toolbar.jsx`: search, sorting, view toggle, refresh, and export actions.
- `components/PostCard.jsx`: reusable post display with translation control.
- `components/ClusterView.jsx`: grouped cluster display.
- `api/client.js`: API client helpers.

## Data Flow

1. `POST /api/posts/ingest` calls the collector.
2. Raw mock posts are filtered for passport relevance and gibberish/spam.
3. NLP service assigns category, summary, sentiment, and cluster id.
4. Clean posts are saved in MySQL through JPA.
5. The API publishes a WebSocket notification on `/topic/posts`.
6. React refreshes posts and clusters through REST.
7. Users filter, search, sort, translate, and export results locally.

## Local-Only Boundaries

The project intentionally contains no cloud deployment configuration. API keys are not required for the mock providers. To add real integrations later, place provider credentials in local environment variables or an uncommitted local config file.
