# API Documentation

Swagger UI is available locally after starting the backend:

`http://localhost:8080/swagger-ui.html`

## Main Endpoints

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/api/posts` | Fetch filtered, sorted posts from the last 24 hours by default. |
| `GET` | `/api/posts/clusters` | Return posts grouped by cluster id. |
| `POST` | `/api/posts/ingest` | Fetch latest mock provider data, process NLP fields, and store non-spam posts. |
| `GET` | `/api/posts/export?format=csv` | Export filtered results as CSV. |
| `GET` | `/api/posts/export?format=pdf` | Export filtered results as PDF. |
| `GET` | `/api/translation/languages` | List 10 supported target languages. |
| `POST` | `/api/translation` | Translate one post using the mock translation provider. |

## Common Query Parameters

`platform`, `country`, `language`, `category`, `sentiment`, `from`, `to`, `minEngagement`, `query`, `sort`

Enum examples:

- `platform`: `TWITTER_X`, `REDDIT`, `YOUTUBE`, `NEWS`
- `category`: `APPLICATION`, `RENEWAL`, `APPOINTMENT`, `TATKAL`, `VISA`, `TRAVEL_ISSUES`, `GOVERNMENT_ANNOUNCEMENTS`, `SCAMS`, `NEWS`, `PERSONAL_EXPERIENCES`
- `sentiment`: `POSITIVE`, `NEUTRAL`, `NEGATIVE`
- `sort`: `time`, `engagement`, `relevance`

## Example Requests

```bash
curl "http://localhost:8080/api/posts?platform=REDDIT&sentiment=POSITIVE&sort=engagement"
curl -X POST "http://localhost:8080/api/posts/ingest"
curl "http://localhost:8080/api/posts/export?format=csv&category=SCAMS" -o passport-posts.csv
curl -X POST "http://localhost:8080/api/translation" \
  -H "Content-Type: application/json" \
  -d "{\"postId\":1,\"targetLanguage\":\"hi\"}"
```
