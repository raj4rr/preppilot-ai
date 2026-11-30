# PrepPilot AI

AI-powered learning and mock examination starter platform for **IELTS** and **UPSC**, built with React, Java, Spring Boot, Spring AI, Ollama, PostgreSQL and pgvector.

> This repository is a runnable MVP / developer starter, not a finished commercial examination service. It includes the main student workflows and persistence. Before exposing it publicly, add authentication, user ownership and authorization, abuse controls, audit logging, backups, accessibility review, and human quality review for published question sets.

## What is included

- **IELTS module:** lesson generation, practice MCQ tests, writing-response feedback with indicative band guidance, and a tutor focused on the four IELTS skills.
- **UPSC module:** syllabus-topic lessons, original practice MCQs, mains / essay / ethics answer feedback, and a tutor for conceptual learning.
- **Mock exam engine:** create tests, retrieve questions, submit answers, auto-mark MCQs, save attempts and return answer explanations.
- **AI lesson studio:** saves lessons to PostgreSQL and identifies whether Ollama generated the response or built-in starter content was used.
- **AI writing coach:** sends IELTS or UPSC responses to the local model for structured coaching feedback. Feedback is explicitly non-official.
- **RAG study library:** paste material into the vector index; the tutor and writing coach can retrieve relevant chunks using Ollama embeddings and PostgreSQL pgvector.
- **Local-first model setup:** no OpenAI or other hosted model API key is required.
- **Responsive React UI:** Overview, AI lessons, Mock exams, Writing coach, AI tutor and Study library.

## Architecture

```text
React + Vite (http://localhost:5173)
        |
        | /api/*
        v
Spring Boot REST API (http://localhost:8080)
  |           |                |
  |           |                +--> Spring AI ChatClient --> Ollama chat model
  |           |
  |           +--> Spring AI VectorStore --> Ollama embedding model
  |                                      |
  +--> Spring Data JPA ------------------+
             |
             v
     PostgreSQL + pgvector
     - tutorials
     - mock_tests
     - test_questions
     - test_attempts
     - vector_store
```

The code is modular by feature (`tutorial`, `exam`, `evaluation`, `chat`, `resource`) and shares the exam discriminator `IELTS` / `UPSC`.

## Technology versions

- Java 21+
- Spring Boot 4.2.0
- Spring AI 2.1.0
- Maven 3.9+
- PostgreSQL 17 with pgvector
- Ollama (local model runtime)
- React 19, Vite 6, Node.js 20+

Spring AI 2.1.0 is aligned with Spring Boot 4.2.0. For framework upgrade details, see the official Spring AI release announcement and reference docs:

- https://spring.io/blog/2026/11/20/spring-ai-2-1-0-GA-available-now/
- https://docs.spring.io/spring-ai/reference/api/chat/ollama-chat.html
- https://docs.spring.io/spring-ai/reference/api/embeddings/ollama-embeddings.html
- https://docs.spring.io/spring-ai/reference/api/vectordbs/pgvector.html

## Quick start — Docker Compose (recommended)

### Prerequisites

- Docker Desktop or Docker Engine with the Compose plugin.
- Enough memory and disk space for your chosen local LLM. The `qwen2.5:1.5b` chat model can be replaced with a smaller Ollama model if your computer has limited resources.

### 1. Start PostgreSQL and Ollama

From the repository root:

```bash
docker compose up -d postgres ollama
```

### 2. Download the models into Ollama

```bash
docker compose exec ollama ollama pull qwen2.5:1.5b
docker compose exec ollama ollama pull nomic-embed-text
```

`qwen2.5:1.5b` is used for chat / tutorial / assessment generation. `nomic-embed-text` is used for vector embeddings. Pulling is a one-time download for the persistent Ollama volume.

You can also run:

```bash
./scripts/pull-models.sh
```

### 3. Build and start the API and web application

```bash
docker compose up -d --build api web
```

### 4. Open PrepPilot

- Web application: http://localhost:5173
- API health: http://localhost:8080/actuator/health
- API configuration: http://localhost:8080/api/system/config

To stop the stack:

```bash
docker compose down
```

To stop and delete database / model data (destructive):

```bash
docker compose down -v
```

### One-command helper

On macOS / Linux:

```bash
./scripts/start-local.sh
```

The helper starts the databases, pulls the configured models and builds the web and API containers.

## Run locally without containerizing the API or web UI

1. Start PostgreSQL and Ollama. You can use only the supplied Compose services:

   ```bash
   docker compose up -d postgres ollama
   docker compose exec ollama ollama pull qwen2.5:1.5b
   docker compose exec ollama ollama pull nomic-embed-text
   ```

2. In a separate terminal, start the backend (Java 21 and Maven 3.9+ required):

   ```bash
   cd backend
   mvn spring-boot:run
   ```

3. In another terminal, start the frontend (Node.js 20+):

   ```bash
   cd frontend
   npm install
   npm run dev
   ```

4. Open http://localhost:5173. Vite proxies `/api` calls to `http://localhost:8080`.

Default backend connection values are in `backend/src/main/resources/application.yml`. Environment variables can override them:

| Variable | Default |
|---|---|
| `DATABASE_URL` | `jdbc:postgresql://localhost:5432/preppilot` |
| `DATABASE_USERNAME` | `preppilot` |
| `DATABASE_PASSWORD` | `preppilot` |
| `OLLAMA_BASE_URL` | `http://localhost:11434` |
| `OLLAMA_CHAT_MODEL` | `qwen2.5:1.5b` |
| `OLLAMA_EMBEDDING_MODEL` | `nomic-embed-text` |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173,http://127.0.0.1:5173` |

## API reference

All endpoints use JSON unless stated otherwise.

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/system/config` | Configured local models |
| `GET` | `/api/dashboard?examType=IELTS` | Dashboard counters |
| `POST` | `/api/tutorials/generate` | Generate and save a lesson |
| `GET` | `/api/tutorials?examType=UPSC` | List saved lessons for a module |
| `GET` | `/api/tutorials/{id}` | Retrieve a saved lesson |
| `POST` | `/api/tests/generate` | Generate a mock test |
| `GET` | `/api/tests?examType=IELTS` | List tests |
| `GET` | `/api/tests/{id}` | Retrieve a test without answer keys |
| `POST` | `/api/tests/{id}/submit` | Score answers and save an attempt |
| `POST` | `/api/evaluations` | Evaluate a written response |
| `POST` | `/api/chat` | Ask the module-specific tutor |
| `POST` | `/api/resources/ingest` | Add study text to the pgvector RAG index |

### Generate an IELTS tutorial

```bash
curl -X POST http://localhost:8080/api/tutorials/generate \
  -H 'Content-Type: application/json' \
  -d '{
    "examType": "IELTS",
    "topic": "Writing Task 2 opinion essays",
    "level": "Band 6 to 7",
    "language": "English"
  }'
```

### Generate a UPSC mock test

```bash
curl -X POST http://localhost:8080/api/tests/generate \
  -H 'Content-Type: application/json' \
  -d '{
    "examType": "UPSC",
    "topic": "Indian Polity - Fundamental Rights",
    "difficulty": "Intermediate",
    "numberOfQuestions": 10,
    "durationMinutes": 20
  }'
```

### Submit a test

Use the question IDs returned by `GET /api/tests/{id}`. Answers must use option letters `A`, `B`, `C` or `D`.

```bash
curl -X POST http://localhost:8080/api/tests/1/submit \
  -H 'Content-Type: application/json' \
  -d '{
    "candidateName": "Student",
    "answers": {"1": "B", "2": "A", "3": "D"}
  }'
```

The response contains the score, percentage, selected answers, correct options and explanations. Missing answers are marked incorrect.

### Add UPSC source material to RAG

```bash
curl -X POST http://localhost:8080/api/resources/ingest \
  -H 'Content-Type: application/json' \
  -d '{
    "examType": "UPSC",
    "title": "Polity notes - Fundamental Rights",
    "source": "Personal study notes",
    "sourceDate": "2026-11-30",
    "content": "Paste the study text here. Keep it factual and include source details when available."
  }'
```

RAG uses similarity search to find reference documents. The current MVP ingests pasted text as a single document per request. PDF upload, text extraction, chunking, deduplication, source lifecycle management and per-user document permissions are not implemented yet.

## Model configuration

The defaults are configured in `backend/src/main/resources/application.yml`:

- Chat: `qwen2.5:1.5b`
- Embeddings: `nomic-embed-text`
- pgvector dimensions: `768` (matches `nomic-embed-text`)

To change the embedding model, also confirm its vector dimension and update `spring.ai.vectorstore.pgvector.dimensions`. If a populated vector store already exists, changing embedding dimensions requires a migration / re-index, not just a config edit.

If Ollama is temporarily unavailable, the application falls back to built-in starter lesson text and sample MCQs so the basic lesson/test flow can still be exercised. AI tutor and answer evaluation return a message explaining that the model is unavailable. A result marked `BUILT_IN_FALLBACK` is not an Ollama-generated response.

## Important quality and safety notes

- AI-created questions can contain errors. Review questions, answer keys and explanations before using them in a real paid course or high-stakes exam simulation.
- IELTS evaluations are coaching estimates only. They are not official IELTS scores or examiner decisions.
- UPSC answer feedback is practice guidance, not an official UPSC evaluation or prediction.
- Do not treat model output as an authoritative source for current affairs, laws, constitutional amendments, statistics or policy updates. Ingest dated and verified reference material and show the source to students.
- The initial version does not crawl the web or autonomously fetch current affairs.
- No authentication or user data isolation is included yet. The sample Compose credentials are for local development only. Do not deploy this configuration as-is to the public internet.

## Suggested next engineering milestones

1. Add Spring Security, JWT / OAuth login, roles and per-user ownership.
2. Add syllabus administration and versioned IELTS / UPSC blueprints.
3. Add validated question banks with human review / publish states.
4. Add PDF / DOCX ingestion, text chunking, metadata filters and source citations in RAG answers.
5. Add IELTS listening audio, speaking recording / transcription and rubric-based speaking practice.
6. Add UPSC daily current-affairs pipeline with trusted feeds, publication dates, deduplication and citation checks.
7. Add subscriptions, payment integration, admin analytics and usage quotas.

## License

MIT — see `LICENSE`.
