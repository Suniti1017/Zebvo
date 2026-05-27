# Social Media Scraper Dashboard

A local full-stack dashboard for monitoring passport-related social posts from the last 24 hours. The backend uses Spring Boot, MySQL, Swagger, WebSockets, caching, mock collection providers, NLP-style categorization, sentiment, clustering, translation stubs, and CSV/PDF export. The frontend uses React, hooks, Vite, TailwindCSS, and reusable dashboard components.

No deployment or cloud configuration is included.

## Project Structure

```text
ZEBVO/
  backend/
    pom.xml
    src/main/java/com/zebvo/scraper/
      config/
      controller/
      dto/
      exception/
      model/
      repository/
      service/
    src/main/resources/application.yml
    src/test/java/com/zebvo/scraper/
  frontend/
    package.json
    index.html
    src/
      api/
      components/
      styles/
      utils/
      App.jsx
      main.jsx
  database/
    schema.sql
  docs/
    API.md
    ARCHITECTURE.md
```

## Prerequisites

- Java 17+
- Maven 3.9+
- Node.js 20+
- MySQL 8+

## Database Setup

Create the local database:

```bash
mysql -u root -p < database/schema.sql
```

The default backend config expects:

```yaml
database: passport_social_dashboard
username: root
password: password
```

Update `backend/src/main/resources/application.yml` if your local MySQL user or password is different.

## Run Backend Locally

```bash
cd backend
mvn spring-boot:run
```

The API starts on:

`http://localhost:8080`

Swagger UI:

`http://localhost:8080/swagger-ui.html`

On startup, the backend seeds mock passport-related posts if the last-24-hour table is empty.

## Run Frontend Locally

```bash
cd frontend
npm install
npm run dev
```

Open:

`http://localhost:5173`

The Vite dev server proxies `/api` and `/ws` to the Spring Boot backend.

## Core Features

- Last-24-hour passport post ingestion from mock X, Reddit, YouTube, and news-like providers.
- Clean provider boundary for future real API integration.
- Filtering by platform, country, language, category, sentiment, time, and engagement.
- Global keyword search.
- Sorting by time, engagement, or relevance.
- Automatic categories: application, renewal, appointment, Tatkal, visa, travel issues, government announcements, scams, news, and personal experiences.
- Approximately 30-word summaries.
- Gibberish/spam filtering.
- Similar-post clustering.
- Mock translation endpoint for 10 languages.
- CSV and PDF export.
- Polling plus WebSocket notification support for near real-time refresh.
- Simple in-memory caching for repeated filtered reads.

## API Docs

See `docs/API.md` and Swagger UI after the backend starts.

## Architecture

See `docs/ARCHITECTURE.md`.

## Notes for Real Integrations

Scraping and platform APIs can be restricted by terms of service, authentication, and rate limits. This app uses local mock providers by default but keeps ingestion isolated in `MockCollectorService`, making it straightforward to add approved official APIs later.
updated by Suniti1017
