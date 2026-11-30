# JmixPilot — Mac setup guide

One place for getting **JmixPilot** running on macOS (Apple Silicon or Intel).

Project path: `/Users/dox/Downloads/openxava/jmixpilot`

---

## 1. Install JDK 21

Jmix 3.1 needs **Java 21** (Temurin / Oracle / Amazon Corretto are fine — avoid OpenJ9).

```bash
java -version
# expect: java version "21.x.x"
```

If missing:

```bash
brew install --cask temurin@21
# or download from https://adoptium.net/
```

Point `JAVA_HOME` (add to `~/.zshrc`):

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
export PATH="$JAVA_HOME/bin:$PATH"
```

Reload:

```bash
source ~/.zshrc
```

---

## 2. Install IntelliJ IDEA + Jmix Studio

1. Install **IntelliJ IDEA** 2026.1+ (Community is OK for most work)  
   https://www.jetbrains.com/idea/download/
2. Open IntelliJ → **Settings → Plugins → Marketplace**
3. Search **Jmix** → **Install** → restart IDE
4. Docs: https://docs.jmix.io/jmix/setup.html

---

## 3. License / subscription key (required for Studio premium + commercial add-ons)

Your key looks like: `NNNNNNNNNNNN-XXXXXXXXXXXX`  
→ first part = **premiumRepoUser**, second part = **premiumRepoPass**

### A) Gradle credentials (CLI / builds / premium Maven repo) — Mac Terminal

Run once (writes to your user Gradle config, **not** the git repo):

```bash
mkdir -p ~/.gradle
# Split your key USER-PASS → premiumRepoUser / premiumRepoPass
cat >> ~/.gradle/gradle.properties <<'EOF'
# Jmix premium repository credentials (from subscription key)
premiumRepoUser=YOUR_USER
premiumRepoPass=YOUR_PASS
EOF
chmod 600 ~/.gradle/gradle.properties
```

Verify:

```bash
grep premiumRepo ~/.gradle/gradle.properties
```

Expected shape (real values stay only in your home directory):

```text
premiumRepoUser=YOUR_USER
premiumRepoPass=YOUR_PASS
```

`build.gradle` already reads these properties for the premium repository.  
On this Mac the credentials are already in `~/.gradle/gradle.properties` — do not paste them back into this file.

### B) Jmix Studio (IntelliJ UI)

1. IntelliJ → **Settings → Jmix** (or **Jmix → Subscription / Account**)
2. Sign in / paste the **full** key `USER-PASS`
3. Apply → restart IDE if asked

Studio premium designers + Marketplace commercial add-ons use this login; Gradle uses `~/.gradle/gradle.properties`.

### Security

- Prefer **~/.gradle/gradle.properties** (user home) — never commit the key into the project
- Do **not** put the key in `application.properties`, `SETUP-MAC.md`, or public git
- If this key was shared in chat/screenshots, consider rotating it with Jmix support later

---

## 4. Open the project

1. **File → Open** → select  
   `/Users/dox/Downloads/openxava/jmixpilot`
2. Trust the project when asked
3. Wait for Gradle sync (first sync downloads dependencies — can take several minutes)
4. Use JDK 21 for the project:  
   **Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JVM = 21**

---

## 5. Run the app

### From IntelliJ (recommended)

1. Open the **Jmix** tool window
2. Run **Jmixpilot Jmix Application**,  
   **or** run `com.codepapu.jmixpilot.JmixpilotApplication`

### From Terminal

```bash
cd /Users/dox/Downloads/openxava/jmixpilot
./gradlew bootRun
```

Open: **http://localhost:8080**

| | |
|---|---|
| Login | `admin` |
| Password | `admin` |

Change these before any real deployment. Remove `ui.login.defaultUsername` / `ui.login.defaultPassword` from `application.properties` for production.

---

## 6. Configure AI chat (optional but needed for AI Tools)

JmixPilot already includes the free **AI Tools** add-on + Spring AI OpenAI starter.
Default provider matches **Lyfre NVIDIA**: open-source `openai/gpt-oss-20b` via NVIDIA Build.

### Set an API key (shell)

```bash
# NVIDIA Build (default) — get a key on https://build.nvidia.com
export NVIDIA_API_KEY="nvapi-..."
# Or paste into gitignored: src/main/resources/application-local.properties
#   spring.ai.openai.api-key=nvapi-...


# Or Groq / OpenAI (OpenAI-compatible) — change base URL / model in application.properties
# export GROQ_API_KEY="gsk_..."
# export OPENAI_API_KEY="sk-..."
```

Add to `~/.zshrc` if you want it permanent (never commit keys).

### Properties

File: `src/main/resources/application.properties`

```properties
# Lyfre NVIDIA preset (Spring AI 2: base-url includes /v1; max-tokens required)
spring.ai.openai.api-key=${NVIDIA_API_KEY:${OPENAI_API_KEY:}}
spring.ai.openai.base-url=${JMIXPILOT_AI_BASE_URL:https://integrate.api.nvidia.com/v1}
spring.ai.openai.chat.options.model=${JMIXPILOT_AI_MODEL:mistralai/mistral-large-4-1t-a52b}
spring.ai.openai.chat.options.max-tokens=${JMIXPILOT_AI_MAX_TOKENS:4096}
spring.ai.model.embedding=none

# Groq example (uncomment + use GROQ_API_KEY):
# spring.ai.openai.base-url=https://api.groq.com/openai
# spring.ai.openai.api-key=${GROQ_API_KEY:}
# spring.ai.openai.chat.options.model=llama-3.3-70b-versatile
```

### Grant chat access

1. Log in as `admin`
2. Assign role **`aitools-chat-user`** to users who should use chat  
   (Admin can use Full Access; other users need this role)
3. Open the **AI → Chats** menu item after restart

Docs: https://docs.jmix.io/jmix/ai-tools/getting-started.html

Without a model key the app still starts; chat UI may show but cannot answer.

---

## 7. Useful Mac commands

```bash
# Build only
cd /Users/dox/Downloads/openxava/jmixpilot
./gradlew compileJava

# Clean build
./gradlew clean bootRun

# Stop a stuck Gradle daemon
./gradlew --stop
```

Optional local Jmix CLI (already under this workspace if you used it before):

```bash
JMIX=/Users/dox/Downloads/openxava/.tools/jmix-cli/jmix.app/Contents/MacOS/jmix
"$JMIX" --no-update new --help
```

Or install CLI system-wide:

```bash
curl -fsSL https://github.com/jmix-framework/jmix-cli/releases/latest/download/install.sh | bash
```

---

## 8. Checklist

- [ ] JDK 21 (`java -version`)
- [ ] IntelliJ + Jmix Studio plugin
- [ ] `~/.gradle/gradle.properties` has `premiumRepoUser` / `premiumRepoPass`
- [ ] Subscription key entered in Jmix Studio (not in git)
- [ ] Project opened and Gradle synced
- [ ] `./gradlew bootRun` → login works
- [ ] `./scripts/git/semgrep-gate.sh` → 0 findings (before push)
- [ ] Application → Notes list loads (seed notes present)
- [ ] `NVIDIA_API_KEY` set for AI (or Groq/OpenAI with matching props)
- [ ] AI → Chats menu visible; ask about OPEN Notes

---

## 9. Links

| Resource | URL |
|----------|-----|
| Jmix docs | https://docs.jmix.io |
| Setup | https://docs.jmix.io/jmix/setup.html |
| AI Tools | https://docs.jmix.io/jmix/ai-tools/index.html |
| Live demos | https://www.jmix.io/live-demo |
| Semgrep | `docs/SEMGREP.md` · `./scripts/git/semgrep-gate.sh` · CI workflow |
| Research notes | `/Users/dox/Downloads/openxava/JMIX-AI-PLATFORM-RESEARCH.txt` |
| Lyfre reference | `/Users/dox/Downloads/openxava/reference/lyfre` |

---

## 10. Troubleshooting (Mac)

| Problem | Fix |
|---------|-----|
| Wrong Java version | `export JAVA_HOME=$(/usr/libexec/java_home -v 21)` |
| Gradle sync forever | Check network; **File → Invalidate Caches**; `./gradlew --stop` |
| Port 8080 in use | Quit other apps on 8080, or change `server.port` in `application.properties` |
| Chat not answering | Set `NVIDIA_API_KEY`; check role `aitools-chat-user`; restart app |
| Studio add-ons greyed out | Paste full key in Studio; also set `~/.gradle/gradle.properties` |
| `premiumRepoUser` unknown | Run the license commands in §3A; reopen project / Gradle sync |
