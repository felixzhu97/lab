# ai

`ai` is a full-stack platform for conversational AI. You can chat with
multiple LLM providers, upload documents for RAG retrieval, call tools,
and run Golden Eval regression checks against chat and RAG quality.

The backend uses Java 25, Spring Boot 4.1, and Spring AI 2.0; the
frontend uses Angular 22. Shared Agent runtime
(`:shared-llm`, `:shared-tools`, `:shared-mcp`, `:shared-agent`) is
documented in [`../shared/README.md`](../shared/README.md). A native
SwiftUI hello-world app (**AI**) lives under `ios/`. See the
[C4 model](../../docs/ai/c4-model/) and
[Glossary](../../docs/ai/Glossary.md) for boundaries and ubiquitous
language.

**Live:** [https://www.felixzhu.chat](https://www.felixzhu.chat)

## Get started

### Requirements

You need JDK 25+, Node.js 24+, pnpm 11+, and Git. For local RAG
embeddings, install [Ollama](https://ollama.com/) and run
`ollama pull qwen3-embedding:0.6b` (re-ingest documents after changing
embedding models).

### Initial install

From the lab workspace root:

```bash
git clone https://github.com/felixzhu97/lab.git
cd lab
cp Sources/ai/server/.env.example Sources/ai/server/.env
pnpm install
```

Set at least `DEEPSEEK_API_KEY` in `Sources/ai/server/.env`.

### Run your first product

```bash
pnpm dev ai
```

This starts the API on port 9000, the web app on port 4200, and Ollama
(or reuses one already listening on port 11434). The server reads
`Sources/ai/server/.env` at startup. Run `pnpm dev ai iam` when you
also need IAM sign-in.

With the backend running:

```bash
curl -X POST http://localhost:9000/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Hello"}'
```

Press `Ctrl+C` in the terminal running `pnpm dev ai` to stop. To reset
local H2 data, remove the directory configured by `H2_URL` (default
under `server/data/ai`).

### Configuration

Environment variables override defaults in
`server/src/main/resources/application.yml`. Do not commit real secrets.

- `DEEPSEEK_API_KEY` — required for the default chat and eval path
- `OPENAI_API_KEY` — optional OpenAI-compatible features
- `SERPER_API_KEY` — optional web search tool
- `H2_URL` — optional database URL override
- `APP_OAUTH_IAM_ISSUER_URI` — IAM issuer (default `http://localhost:9100`)
  for OAuth Login
- `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUERURI` — issuer whose
  `Authorization: Bearer` tokens are accepted (blank by default, which
  turns validation off; set `http://localhost:9100` locally). Also
  enables `/scim/v2/Users` with scope `write:ai_scim`.

See [`.env.example`](server/.env.example) for the full list.

## Next steps

- Browse the [C4 model](../../docs/ai/c4-model/) and
  [Glossary](../../docs/ai/Glossary.md).
- Read standards in [References](../../docs/ai/References.md) and the
  AI [Guideline](../../docs/ai/Guideline.md).
- Open the native iOS skeleton under [`ios/`](ios/) (scheme **AI**).
- Review capabilities on the
  [User Story Map](../../docs/ai/User-Story-Map.md).
- Deploy: backend on [Render](https://render.com/docs/compute-plans)
  via root [`render.yaml`](../../render.yaml); frontend on
  [Vercel](https://vercel.com) via [`web/vercel.json`](web/vercel.json).
  The production API host lives only in
  [`web/deploy-target.json`](web/deploy-target.json): change it there and run
  `pnpm run deploy:sync` in `web/` to regenerate the Vercel rewrites and the
  generated WebSocket environment. The build fails when they drift apart.

Run unit tests with `./gradlew :ai-server:test` from the workspace
root. Run end-to-end tests with `pnpm e2e` in `web/`.

## Contributing

Contributions to `ai` are welcome and encouraged. Please see
[CONTRIBUTING.md](../../CONTRIBUTING.md). Keep domain and API names
aligned with the [Glossary](../../docs/ai/Glossary.md). Participation
is governed by the [Code of Conduct](../../CODE_OF_CONDUCT.md).

Report vulnerabilities privately as described in
[SECURITY.md](../../SECURITY.md).

## Project status

`ai` is under active development. Modules, APIs, and configuration may
change before a 1.0 release.

## License

[Apache License 2.0](../../LICENSE)
