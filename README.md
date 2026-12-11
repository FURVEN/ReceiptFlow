# ReceiptFlow

ReceiptFlow MVP local scaffolding for:
- **Backend domain service**: Java 21 + Spring Boot + PostgreSQL
- **AI/OCR service**: Python 3.11 + FastAPI + Celery + Redis (LangChain placeholder)

## Project Structure

```
backend/      # Spring Boot API (core domain)
ai-service/   # FastAPI OCR/AI service
```

## Backend (Spring Boot)

### Requirements

- Java 21 (set `JAVA_HOME` accordingly)

### Run

Set `DB_USERNAME` and `DB_PASSWORD` in your shell before running. For S3 storage also supply `S3_ACCESS_KEY` and `S3_SECRET_KEY`. See `.env.example` for variable names; the application does not automatically load that file. Rotate any previous development credentials if used outside a disposable local database.

```bash
cd backend
gradle bootRun
```

### Swagger

- http://localhost:8080/swagger-ui
- http://localhost:8080/api-docs

### Sample API

#### Receipt upload (OCR async)

```bash
curl -X POST http://localhost:8080/api/receipts/upload \
  -F file=@/path/to/receipt.jpg
```

#### Confirm receipt (검수/확정)

```bash
curl -X POST http://localhost:8080/api/receipts/{id}/confirm \
  -H "Content-Type: application/json" \
  -d '{"merchantName":"스타벅스","totalAmount":12000,"transactionDate":"2024-08-01","category":"MEAL"}'
```

#### Voucher draft update

```bash
curl -X PATCH http://localhost:8080/api/vouchers/{id} \
  -H "Content-Type: application/json" \
  -d '{"title":"회의비","amount":12000,"notes":"지출결의 검수"}'
```

#### Closing period lock

```bash
curl -X POST http://localhost:8080/api/closing-periods \
  -H "Content-Type: application/json" \
  -d '{"startDate":"2024-08-01","endDate":"2024-08-31"}'

curl -X POST http://localhost:8080/api/closing-periods/{id}/lock
```

#### Export CSV

```bash
curl -X GET http://localhost:8080/api/exports/closing-periods/{id}/csv \
  -o closing-period.csv
```

## AI/OCR Service (FastAPI)

### Install & Run

```bash
cd ai-service
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --reload --port 8000
```

### Celery Worker

```bash
cd ai-service
source .venv/bin/activate
celery -A app.celery_app worker --loglevel=info
```

### OCR Endpoints

```bash
curl -X POST http://localhost:8000/ocr \
  -H "Content-Type: application/json" \
  -d '{"image_url":"https://example.com/receipt.jpg"}'
```

```bash
curl http://localhost:8000/ocr/<task_id>
```

## Infrastructure

- PostgreSQL: configure a local database and export unique `DB_USERNAME` and `DB_PASSWORD` before startup.
- Redis: running on `localhost:6379` for Celery broker/result backend.
- Storage: local filesystem by default (`./uploads`), with optional S3-compatible storage (see `storage.*` properties).
