# JmixPilot

Permission-aware AI assistant on **Jmix 3.1** — Lyfre-class features and UX,
implemented the Jmix way (`code.papu`).

| | |
|---|---|
| Package | `com.codepapu.jmixpilot` |
| Project id | `jpilot` |
| Jmix | `3.1.1` |
| Java | `21` |
| Theme | Aura |
| DB (dev) | Embedded HSQL |

## Mac setup (full guide)

See **[SETUP-MAC.md](./SETUP-MAC.md)** — JDK, IntelliJ, Jmix Studio, subscription key, run, and AI chat.

## Prerequisites (short)

1. **JDK 21**
2. **IntelliJ IDEA** + **Jmix Studio** plugin ([setup](https://docs.jmix.io/jmix/setup.html))
3. Paste your **Jmix subscription key** in Studio only  
   `IntelliJ → Settings → Jmix → Subscription`  
   Do **not** commit the key to git.
4. Optional LLM key for AI Tools chat (env var):
   ```bash
   export OPENAI_API_KEY=...   # or Groq / OpenRouter key with matching base URL
   ```

## Run

```bash
cd jmixpilot
./gradlew bootRun
```

Open http://localhost:8080

Default login: `admin` / `admin`  
Change this before any real deploy. Remove `ui.login.defaultUsername` / `ui.login.defaultPassword` for production.

## What’s included

- Standard Jmix Flow UI app (security, Data Tools, Aura theme)
- **AI Tools** starters (free) + Spring AI OpenAI model starter  
  Chat menu appears after you configure a model and assign the `aitools-chat-user` role  
  Docs: https://docs.jmix.io/jmix/ai-tools/getting-started.html

## AI model config (example)

In `src/main/resources/application.properties` (or env):

```properties
# OpenAI
spring.ai.openai.api-key=${OPENAI_API_KEY:}
spring.ai.openai.chat.options.model=gpt-4o-mini

# Or OpenAI-compatible (Groq example):
# spring.ai.openai.base-url=https://api.groq.com/openai
# spring.ai.openai.chat.options.model=llama-3.3-70b-versatile
```

## AI Tools smoke

1. `export OPENAI_API_KEY=...` (or configure Groq base URL + key)
2. `./gradlew bootRun` → http://localhost:8080 → `admin` / `admin`
3. Menu **AI → Chats** (role `aitools-chat-user` is seeded for admin)
4. Ask: *How many Notes are OPEN?* (seed data includes sample Notes)

Domain entity **Notes** is under Application → Notes.

## Roadmap (Lyfre → JmixPilot)

1. ✅ Jmix shell (`jmixpilot`)
2. ✅ Notes domain entity + AI Tools chat role seed
3. ⬜ LLM key + live chat smoke (needs `OPENAI_API_KEY`)
4. ⬜ Custom read tools + forms-first writes
5. ⬜ Separate `lyfre-ai-service` microservice (SSE chat API)
6. ⬜ Optional RAG (OpenSearch / DocAI patterns)

Reference (local workspace, not in this repo):

- Lyfre twin, jmix-docai, jmix-crm, and other clones live beside this project under `../reference/`
- Upstream: https://github.com/jmix-framework/jmix-docai · https://github.com/jmix-framework/jmix-crm

## CLI recreate

```bash
jmix new jmixpilot --non-interactive --no-update \
  --jmix-version 3.1.1 \
  --template application \
  --package com.codepapu.jmixpilot \
  --project-id jpilot \
  --theme aura \
  --locales en
```

## Semgrep (before push)

Static checks for secrets, AuthZ smells, and Java form. Docs: **[docs/SEMGREP.md](./docs/SEMGREP.md)**.

```bash
./scripts/git/semgrep-gate.sh
```

Optional pre-push hook (once per clone):

```bash
ln -sf ../../scripts/git/pre-push.sh .git/hooks/pre-push
```

CI: `.github/workflows/semgrep.yml` runs the same gate on `main` and PRs.

## Links

- Docs: https://docs.jmix.io  
- AI Tools: https://docs.jmix.io/jmix/ai-tools/index.html  
- Live demos: https://www.jmix.io/live-demo  
- Agent toolkit: https://github.com/jmix-framework/jmix-agent-toolkit  
- Semgrep: [docs/SEMGREP.md](./docs/SEMGREP.md)  
