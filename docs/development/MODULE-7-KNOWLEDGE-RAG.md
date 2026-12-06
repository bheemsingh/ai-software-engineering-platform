# Module 7 – Knowledge Management and RAG

## Delivered

- Text/Markdown knowledge ingestion API.
- PDF, DOCX, TXT and Markdown upload with Apache Tika text extraction (base64 JSON upload, max 10 MB decoded).
- Configurable chunking (currently 1,200 characters with 150-character overlap).
- Pluggable `EmbeddingProvider` abstraction.
- 384-dimensional deterministic local hashing embedder for smoke/development use.
- PostgreSQL + pgvector storage and cosine-distance retrieval.
- Optional project-scoped search.
- Source-attributed context assembly for a future LLM answer-generation step.
- Flyway V3 schema migration and API endpoints.

## APIs

### Ingest a text or Markdown document

`POST /api/v1/knowledge/documents`

```json
{
  "projectId": null,
  "sourceName": "architecture.md",
  "sourceType": "MARKDOWN",
  "content": "# Architecture\nThe platform uses reusable agents..."
}
```

#### Upload PDF, DOCX, TXT or Markdown

`POST /api/v1/knowledge/documents/upload`

```json
{
  "projectId": null,
  "fileName": "requirements.pdf",
  "contentBase64": "<base64-encoded-file-bytes>"
}
```

The API extracts text with Apache Tika before chunking and indexing. Scanned PDFs that
contain only images need OCR, which is not included.

## Search the knowledge base

`POST /api/v1/knowledge/search`

```json
{
  "projectId": null,
  "query": "How are agent tools registered?",
  "topK": 5
}
```

The response contains ranked chunks and `retrievedContext`, with source names and chunk indexes.

## Database and deployment

The migration enables `vector` and creates `knowledge_documents` and `knowledge_chunks`.
The Postgres image in Docker Compose and Kubernetes is changed to `pgvector/pgvector:pg16`.
Existing PostgreSQL data volumes are retained. If the existing database image cannot load
the extension, recreate/upgrade the database image using a compatible pgvector image; back up
persistent data before changing database images.

## Important implementation boundary

`HashingEmbeddingProvider` is deterministic and dependency-free, but it is NOT a semantic
embedding model. It exists so ingestion, persistence and retrieval paths can be exercised
without API credentials. Replace it with a real embedding provider (for example, an embedding
model API) before evaluating retrieval quality. The 384-dimension schema and provider must
agree; changing dimensions requires a migration.

OCR for image-only/scanned PDFs, hybrid keyword/vector retrieval, reranking, access-control
filtering, background ingestion, deduplication/re-indexing, and LLM answer generation are not
implemented in this module.
`retrievedContext` is ready to pass to the LLM integration layer (Module 6).

## Security and production hardening

- Add project/tenant authorization before ingestion and search.
- Enforce document size limits at the gateway as well as request validation.
- Treat retrieved document text as untrusted data; do not follow instructions embedded in it.
- Add retention/deletion APIs and audit events.
- Use a real embedding model and benchmark recall/precision before production.
