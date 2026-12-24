# Spring AI Recipes

Small, focused Spring AI examples for experimenting with chat clients, tools, memory, retrieval, audio, guardrails, and agent-oriented workflows.

Gradle recipes are subprojects of a shared root build; `mcp-server-oauth` contains separate authorization-server and MCP-server subprojects. Each application keeps its own source, configuration, and dependencies. The `jbang-tool-use` and `jbang-mcp` recipes run Java source files with JBang independently of Gradle.

## Requirements

- Java 25 (the projects use the Gradle Java toolchain)
- An API key for recipes that use a hosted model provider
- Speakers or headphones for `113-qxotic-voicechat-tts`, plus microphone access for spoken input
- Docker with Compose, for the Redis, Qdrant, and Neo4j recipes
- A local Ollama installation, for recipes that use Ollama
- JBang, for `jbang-tool-use` and `jbang-mcp`
- Node.js and npm, for the `100-ag-ui` and `102-ag-ui-mcp-apps` frontends and the exchange-rate MCP server used by `22-bank-support-agent`

The Gradle build uses Spring Boot 4.2.0 and defaults to Spring AI 2.0.1. The recipes `105-responses-api`, `106-hosted-tools-code-interpreter`, and `107-hosted-tools-filesearch` import Spring AI 2.1.0-RC1 for Responses API support. `108-session-memory`, `109-tool-confirmation`, `110-simple-graphrag`, `111-neo4j-graphrag`, `112-auto-dreaming`, `113-qxotic-voicechat-tts`, `114-hosted-tools-websearch`, and `115-hosted-tools-imagegen` use Spring AI 2.1.0. `116-meet-spring-ai-agent`, `117-spring-ai-agent-graph`, `118-spring-ai-agent-execution-context`, and `119-spring-ai-agent-progress-listener` use Spring AI 2.1.1 with the experimental Spring AI Agent libraries at version 0.8.1.

Dependencies are downloaded from Maven Central through Gradle or JBang. Recipes with Inspector integration use the local [`inspector-client`](inspector-client) Gradle library module; they do not require installing an external Inspector starter into your local Maven repository. The local [`inspector-collector`](inspector-collector) application collects and displays those events (see [Inspector collector](#inspector-collector)).

## Quick start

Choose a recipe and run it with the checked-in root wrapper from the repository root:

```bash
export GEMINI_API_KEY=your-api-key
./gradlew :simple-memory:bootRun
```

Run a recipe's tests with:

```bash
./gradlew :simple-memory:test
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

Shared plugin, dependency, application, and Java toolchain versions are managed in the root `build.gradle`. The root `settings.gradle` lists the Gradle subprojects. Import the root project in IntelliJ to load all recipes together. List projects with `./gradlew projects`, compile all application and test sources with `./gradlew testClasses`, or build all recipes with `./gradlew build` (some tests require API keys or running services). All recipes share the root Gradle wrapper. From a recipe directory, use `../gradlew` or `../../gradlew` for nested projects.

For `jbang-tool-use`, run the Java entry point from its directory:

```bash
cd jbang-tool-use
export GEMINI_API_KEY=your-api-key
jbang ToolUseApplication.java
```

Enter a prompt such as `What is the weather in zipcode 10001?` in the interactive console. The registered weather tool returns sample data.

For `jbang-mcp`, first update the JBang executable, server source, and server configuration directory paths in `jbang-mcp/mcp-client/application.yaml` to match your machine. Then run the client:

```bash
cd jbang-mcp/mcp-client
export GEMINI_API_KEY=your-api-key
jbang McpClientPlainApplication.java
```

The client launches the JBang MCP server as a subprocess and communicates over stdio. Enter a weather prompt in the interactive console to use the server's sample weather tool.

For `100-ag-ui`, start the Spring Boot backend and Vite frontend in separate terminals:

```bash
GEMINI_API_KEY=your-api-key ./gradlew :100-ag-ui:bootRun
```

```bash
cd 100-ag-ui/frontend
npm ci
npm run dev
```

Open the URL printed by Vite. The frontend proxies `/agent` to the backend on port `8080`; ask the chat for the weather in a zip code to try its sample tool.

For `101-mcp-resource-apps` and `102-ag-ui-mcp-apps`, start the MCP server first, then the AG-UI backend and frontend in separate terminals. Run the Gradle commands from the repository root:

```bash
./gradlew :101-mcp-resource-apps:bootRun
```

```bash
GEMINI_API_KEY=your-api-key ./gradlew :102-ag-ui-mcp-apps:bootRun
```

```bash
cd 102-ag-ui-mcp-apps/frontend
npm ci
npm run dev
```

Open the URL printed by Vite and ask for the weather in zip code `10001` to try the MCP App weather widget. The MCP server listens on port `3000`, the AG-UI backend on `8080`, and Vite proxies `/agent` to the backend. Run `102-ag-ui-mcp-apps` in place of `100-ag-ui`, since both backends use port `8080`.

## Recipes

|  # | Recipe                                                         | Focus | Provider or service |
|---:|----------------------------------------------------------------| --- | --- |
|  1 | [`logging-openai`](logging-openai)                             | Log chat traffic through the OpenAI client | Google Gemini via OpenAI-compatible API |
|  2 | [`logging-googleai`](logging-googleai)                         | Log Google GenAI chat traffic | Google Gemini |
|  3 | [`tool-use`](tool-use)                                         | Basic tool calling | Google Gemini |
|  4 | [`simple-memory`](simple-memory)                               | Conversation memory | Google Gemini |
|  5 | [`ask-user-question`](ask-user-question)                       | Ask the user for missing information | Google Gemini via OpenAI-compatible API |
|  6 | [`todo-write-tool`](todo-write-tool)                           | Todo-writing tool workflow | Google Gemini |
|  7 | [`skill`](skill)                                               | Agent utility skills | Google Gemini via OpenAI-compatible API |
|  8 | [`skillsjars`](skillsjars)                                     | Skills packaged as JAR dependencies | Google Gemini via OpenAI-compatible API |
|  9 | [`auto-memory-tool`](auto-memory-tool)                         | Automatic memory tool workflow | Google Gemini via OpenAI-compatible API |
| 10 | [`tool-call-advisor`](tool-call-advisor)                       | Tool-call advisor pattern | Google Gemini via OpenAI-compatible API |
| 11 | [`augmented-tool-callback`](augmented-tool-callback)           | Augmented tool callbacks | Google Gemini via OpenAI-compatible API |
| 12 | [`redis-semantic-cache`](redis-semantic-cache)                 | Semantic response caching | Gemini chat, Google embeddings, Redis |
| 13 | [`qdrant-semantic-cache`](qdrant-semantic-cache)               | Semantic caching with Qdrant | Gemini chat, Google embeddings, Qdrant |
| 14 | [`rag`](rag)                                                   | Retrieval-augmented generation | Gemini chat, Google embeddings, Qdrant |
| 15 | [`rag-tool`](rag-tool)                                         | RAG exposed through a tool | Gemini chat, Google embeddings, Qdrant |
| 16 | [`voicechat-stt`](voicechat-stt)                               | Speech-to-text voice chat | OpenAI |
| 17 | [`voicechat-tts`](voicechat-tts)                               | Text-to-speech voice chat | OpenAI |
| 18 | [`voicechat-tts-elevenlabs`](voicechat-tts-elevenlabs)         | Text-to-speech with ElevenLabs | OpenAI, ElevenLabs |
| 19 | [`structured-output-validation`](structured-output-validation) | Structured output validation | Ollama |
| 20 | [`safeguard-input`](safeguard-input)                           | Input safety checks | Google Gemini |
| 21 | [`safeguard-output`](safeguard-output)                         | Output safety checks | Google Gemini |
| 22 | [`safeguard-semantic`](safeguard-semantic)                     | Semantic safety checks | Gemini via OpenAI-compatible API, Ollama |
| 23 | [`simple-memory-jdbc`](simple-memory-jdbc)                     | Conversation memory | Google Gemini |
| 24 | [`subagent-task-tool`](subagent-task-tool)                     | Delegate tasks to subagents through a tool | Google Gemini |
| 25 | [`rag-conversation-aware`](rag-conversation-aware)             | Conversation-aware retrieval-augmented generation | Gemini chat, Google embeddings, Qdrant |
| 26 | [`rag-metadata-filter`](rag-metadata-filter)                   | Metadata-filtered retrieval-augmented generation | Gemini chat, Google embeddings, Qdrant |
| 27 | [`rag-hyde`](rag-hyde)                                         | Hypothetical document embeddings for retrieval | Gemini chat, Google embeddings, Qdrant |
| 28 | [`rag-hybrid`](rag-hybrid)                                     | Hybrid vector and BM25 retrieval | Gemini chat, Google embeddings, Qdrant, Lucene |
| 29 | [`rag-reranking`](rag-reranking)                               | LLM-based reranking after retrieval | Gemini chat, Google embeddings, Qdrant, Lucene |
| 30 | [`graph-workflow-langgraph4j`](graph-workflow-langgraph4j)     | Conditional support-routing graph workflow | Google Gemini via OpenAI-compatible API, LangGraph4j |
| 31 | [`tool-search-tool`](tool-search-tool)                         | Search and select tools dynamically | Google Gemini via OpenAI-compatible API, Lucene |
| 32 | [`local-modeljars`](local-modeljars)                           | Run a local model packaged as a Model JAR | Local Qwen3 model, Model JARs |
| 33 | [`memory-session-summarization`](memory-session-summarization) | Session memory with recursive summarization | Google Gemini via OpenAI-compatible API, Spring AI sessions |
| 34 | [`typesafe-simple`](typesafe-simple)                         | Typed classification and scoring with confidence-based support routing | TypeSafe (local Nimble model), Google Gemini via OpenAI-compatible API |
| 35 | [`mcp-stdio-server`](mcp-stdio-server)                       | Expose an annotated weather tool through an MCP server over standard input/output | MCP client, no model provider required |
| 36 | [`mcp-http-server`](mcp-http-server)                         | Expose an annotated weather tool through a stateless MCP server over HTTP | MCP client, no model provider required |
| 37 | [`mcp-client-plain`](mcp-client-plain)                       | Interactive chat with MCP tools registered through a ToolCallbackProvider | Google Gemini via OpenAI-compatible API, MCP HTTP server |
| 38 | [`mcp-server-api-key`](mcp-server-api-key)                   | Protect a stateless MCP HTTP server with API key authentication | MCP client, Spring Security, no model provider required |
| 39 | [`mcp-server-oauth`](mcp-server-oauth)                       | OAuth2 authorization and scope-based access to MCP tools | MCP client, Spring Authorization Server, Spring Security |
| 40 | [`jbang-tool-use`](jbang-tool-use)                           | Run interactive chat and weather tool calling directly from Java source with JBang | Google Gemini via OpenAI-compatible API, JBang |
| 41 | [`jbang-mcp`](jbang-mcp)                                     | Run an interactive MCP client and a subprocess weather server with JBang over stdio | Google Gemini via OpenAI-compatible API, JBang, MCP stdio server |
| 42 | [`01-chat-memory`](01-chat-memory)                           | Remember a name across two prompts using a message window and a conversation ID | Google Gemini via OpenAI-compatible API, Spring AI Inspector |
| 43 | [`02-rag`](02-rag)                                           | Read a PDF, embed its chunks, and answer a question using an in-memory vector store | OpenAI chat and embeddings, Spring AI Inspector |
| 44 | [`03-modular-rag`](03-modular-rag)                           | Modular RAG with query rewriting, expansion, retrieval, TypeSafe filtering and reranking | OpenAI chat and embeddings, local TypeSafe, Spring AI Inspector |
| 45 | [`04-guardrails-input`](04-guardrails-input)                 | Block sensitive input with SafeGuardAdvisor and return a custom guardrail response | Google Gemini via OpenAI-compatible API, Spring AI Inspector |
| 46 | [`05-guardrails-structured-output`](05-guardrails-structured-output) | Validate structured output against a Java record's schema and retry invalid responses | Google Gemini via OpenAI-compatible API, Spring AI Inspector |
| 47 | [`06-guardrails-builtin-structured-output`](06-guardrails-builtin-structured-output) | Request provider structured output and validate its schema through the entity API | Google Gemini via OpenAI-compatible API, Spring AI Inspector |
| 48 | [`07-guardrails-jev`](07-guardrails-jev)                     | Screen input and output with TypeSafe Jev guardrails and report PASS, BLOCK, or SUPPORT outcomes | Google Gemini via OpenAI-compatible API, local TypeSafe, Spring AI Inspector |
| 49 | [`08-tool-search-tool`](08-tool-search-tool)                 | Discover tools dynamically with ToolSearchToolCallingAdvisor and a Lucene tool index | OpenAI, Lucene, Spring AI Inspector |
| 50 | [`09-tool-search-tool-jev`](09-tool-search-tool-jev)         | Discover tools dynamically with ToolSearchToolCallingAdvisor and TypeSafe Jev applicability and relevance scoring | OpenAI, local TypeSafe, Spring AI Inspector |
| 51 | [`10-as-a-judge-llm`](10-as-a-judge-llm)                     | Evaluate answers with a local LLM judge and feed its feedback into repeated generation | Google Gemini via OpenAI-compatible API, Ollama, Spring AI Inspector |
| 52 | [`11-as-a-judge-jev`](11-as-a-judge-jev)                     | Judge answers with separate TypeSafe Jev criteria and retry the tool loop with feedback | Google Gemini via OpenAI-compatible API, local TypeSafe, Spring AI Inspector |
| 53 | [`12-tool-argument-augmenter`](12-tool-argument-augmenter)   | Add structured metadata to tool arguments, consume it, and remove it before tool execution | Google Gemini via OpenAI-compatible API, Spring AI Inspector |
| 54 | [`13-skills`](13-skills)                                   | Load local and JAR-packaged skills and combine them with shell, file-system, and web-fetch tools | Google Gemini via OpenAI-compatible API, Spring AI Agent Utils, SkillsJars, Spring AI Inspector |
| 55 | [`14-todo-write`](14-todo-write)                           | Track tool-driven tasks with TodoWriteTool and publish progress through Spring application events | Google Gemini via OpenAI-compatible API, Spring AI Agent Utils, Spring AI Inspector |
| 56 | [`15-ask-user-question`](15-ask-user-question)               | Gather website requirements through AskUserQuestionTool and a command-line question handler | Google Gemini via OpenAI-compatible API, Spring AI Agent Utils, Spring AI Inspector |
| 57 | [`16-subagents`](16-subagents)                             | Delegate tasks through TaskTool to subagents defined in Markdown resources | Google Gemini via OpenAI-compatible API, Spring AI Agent Utils, Spring AI Inspector |
| 58 | [`19-auto-memory`](19-auto-memory)                         | Combine session history, persistent file-based memory, and background memory consolidation | Google Gemini via OpenAI-compatible API, Spring AI Agent Utils, Spring AI sessions, Spring AI Inspector |
| 59 | [`20-memory-session`](20-memory-session)                   | Remember a name across prompts with SessionMemoryAdvisor and configure sliding-window compaction | Google Gemini via OpenAI-compatible API, Spring AI sessions, Spring AI Inspector |
| 60 | [`22-bank-support-agent`](22-bank-support-agent)           | Combine typed tool dependencies, session memory, refund skills, MCP exchange rates, and structured support output | Google Gemini via OpenAI-compatible API, H2, Spring AI sessions, MCP stdio server, Spring AI Inspector |
| 61 | [`23-multimodality-1-vision-chat`](23-multimodality/23-multimodality-1-vision-chat) | Send a chart image and a PDF directly as media in chat prompts | Google Gemini via OpenAI-compatible API, Spring AI Inspector |
| 62 | [`23-multimodality-2-image-generation`](23-multimodality/23-multimodality-2-image-generation) | Generate images through ImageModel directly and through a chat tool, then save returned image bytes | OpenAI chat and image generation, Spring AI Inspector |
| 63 | [`23-multimodality-3-speech-and-transcription`](23-multimodality/23-multimodality-3-speech-and-transcription) | Synthesize speech and transcribe it through direct model calls and chat tools | OpenAI chat, text-to-speech and transcription, Spring AI Inspector |
| 64 | [`23-multimodality-4-audio-chat`](23-multimodality/23-multimodality-4-audio-chat) | Send a spoken question to a chat model and receive text and audio in one response | OpenAI audio chat and text-to-speech, Spring AI Inspector |
| 65 | [`23-multimodality-5-gemini-image-chat`](23-multimodality/23-multimodality-5-gemini-image-chat) | Generate an image through chat, then send it back as media for an edit | Google Gemini via Google GenAI, Spring AI Inspector |
| 66 | [`100-ag-ui`](100-ag-ui)                                     | Chat with a Spring AI agent and weather tool through an AG-UI React frontend | Google Gemini via OpenAI-compatible API, AG-UI, CopilotKit, Vite |
| 67 | [`101-mcp-resource-apps`](101-mcp-resource-apps)               | Expose a weather tool linked to an HTML UI resource for MCP Apps | MCP Apps host, Spring AI MCP server, no model provider required |
| 68 | [`102-ag-ui-mcp-apps`](102-ag-ui-mcp-apps)                     | Render MCP App widgets in an AG-UI chat and proxy their resource and tool requests | Google Gemini via OpenAI-compatible API, MCP HTTP server, AG-UI, CopilotKit, Vite |
| 69 | [`103-localllm-qxotic`](103-localllm-qxotic)                   | Run interactive local chat with a registered weather tool using Qxotic Jinfer | Local LiquidAI LFM2.5-350M GGUF model, Qxotic Jinfer |
| 70 | [`104-local-embeddings`](104-local-embeddings)               | Measure embedding latency across local backends and OpenAI using Spring profiles | Qxotic Jinfer, ONNX Transformers, Model JARs, Ollama, OpenAI |
| 71 | [`105-responses-api`](105-responses-api)                     | Use the OpenAI Responses API for interactive chat, board-game tool calling, and reasoning summaries | OpenAI, Spring AI 2.1.0-RC1 |
| 72 | [`106-hosted-tools-code-interpreter`](106-hosted-tools-code-interpreter) | Run a Python dice simulation with the hosted Code Interpreter and inspect its generated code | OpenAI Responses API, Spring AI 2.1.0-RC1 |
| 73 | [`107-hosted-tools-filesearch`](107-hosted-tools-filesearch) | Chat with documents through hosted File Search and an OpenAI vector store | OpenAI Responses API, Spring AI 2.1.0-RC1 |
| 74 | [`108-session-memory`](108-session-memory) | Recall details across chat turns with `SessionAdvisors` and an in-memory session | Gemini, Spring AI 2.1.0 |
| 75 | [`109-tool-confirmation`](109-tool-confirmation) | Look up a contact and approve or deny a simulated email before the tool runs | Gemini, Spring AI 2.1.0 |
| 76 | [`110-simple-graphrag`](110-simple-graphrag) | Build an in-memory knowledge graph and query it to connect board games, designers, and publishers | Gemini, Spring AI 2.1.0 |
| 77 | [`111-neo4j-graphrag`](111-neo4j-graphrag) | Store board game relationships in Neo4j and answer questions with Cypher queries | Gemini, Neo4j, Spring AI 2.1.0 |
| 78 | [`112-auto-dreaming`](112-auto-dreaming) | Save long-term memories and use `/dream` to propose changes in the background | Gemini, Spring AI 2.1.0, Spring AI Agent Utils 0.14.0 |
| 79 | [`113-qxotic-voicechat-tts`](113-qxotic-voicechat-tts) | Type or speak a question and hear the answer using local speech and chat models | Qxotic Jinfer 0.3.1, Spring AI 2.1.0 |
| 80 | [`114-hosted-tools-websearch`](114-hosted-tools-websearch) | Search the web within an allowed set of domains and ask follow-up questions | OpenAI Responses API, Spring AI 2.1.0 |
| 81 | [`115-hosted-tools-imagegen`](115-hosted-tools-imagegen) | Generate images in a chat session and save them as local PNG files | OpenAI Responses API, Spring AI 2.1.0 |
| 82 | [`116-meet-spring-ai-agent`](116-meet-spring-ai-agent) | Get structured board game recommendations and refine them in a follow-up turn | Gemini, Spring AI 2.1.1, Spring AI Agent 0.8.1 |
| 83 | [`117-spring-ai-agent-graph`](117-spring-ai-agent-graph) | Route customer questions to billing or technical support with a `GraphAgent` | Gemini, Spring AI 2.1.1, Spring AI Agent 0.8.1 |
| 84 | [`118-spring-ai-agent-execution-context`](118-spring-ai-agent-execution-context) | Preserve the original question across graph nodes using the agent execution context | Gemini, Spring AI 2.1.1, Spring AI Agent 0.8.1 |
| 85 | [`119-spring-ai-agent-progress-listener`](119-spring-ai-agent-progress-listener) | Use an `AgentListener` to show progress as each support agent starts | Gemini, Spring AI 2.1.1, Spring AI Agent 0.8.1 |

## Inspector client

[`inspector-client`](inspector-client) is the repository's local Spring Boot instrumentation library, based on the Spring AI Inspector starter. It reports chat-client and model calls, tool executions, memory snapshots, vector-store operations, embeddings, media, and MCP messages to a running Inspector server. It is a library module, not a standalone application.

Recipes enable it through a project dependency:

```groovy
dependencies {
    implementation project(':inspector-client')
}
```

Start [inspector-collector](#inspector-collector) before launching a recipe. During application startup, the client checks `http://localhost:9001/api/ping`; when Inspector is available, it activates instrumentation and routes eligible provider requests through the recording proxy. If Inspector is unavailable at startup, the client leaves the recipe's configuration unchanged.

Configuration options include:

- `spring.ai.inspector.url`: Inspector server URL, defaulting to `http://localhost:9001`.
- `spring.ai.inspector.enabled`: set to `false` to disable integration.
- `spring.ai.inspector.token`: shared token when the server requires one.
- `spring.ai.inspector.memory-snapshots`: set to `false` to skip before/after memory snapshots.

Provider-specific, vector-store, and MCP integrations are compile-only dependencies of the library; the recipe supplies the dependencies for the features it uses.

## Inspector collector

[`inspector-collector`](inspector-collector) is the repository's local Inspector server, based on the Spring AI Inspector server. It receives events from `inspector-client`, keeps events and media in memory, streams updates to the browser over SSE, and records eligible provider HTTP traffic through its forwarding proxy. The bundled UI provides cards and sequence views, media previews, and recording import, export, and replay.

Start the collector from the repository root:

```bash
./gradlew :inspector-collector:bootRun
```

Open [http://localhost:9001](http://localhost:9001), then launch an instrumented recipe in a separate terminal, for example:

```bash
GEMINI_API_KEY=your-api-key ./gradlew :01-chat-memory:bootRun
```

The collector itself requires no model API key; the recipe supplies the credentials for its provider. The server listens on `127.0.0.1:9001` by default. Its UI is served directly from `src/main/resources/static` using plain JavaScript modules, with no npm build step.

Server configuration is in `inspector-collector/src/main/resources/application.properties`. Set `server.port` to change the port and configure the recipes' `spring.ai.inspector.url` to match. If `spring.ai.inspector.token` is set on the collector, set the same token in the instrumented recipes. Event and media retention is bounded by `spring.ai.inspector.max-total-bytes` and `spring.ai.inspector.max-blob-bytes`; recordings are held in memory, so export any runs you want to keep before restarting the collector.

## Configuration

Model provider API keys are read from environment variables and are intentionally not stored in the repository:

| Variable | Used by |
| --- | --- |
| `OPENAI_API_KEY` | `02-rag`, `03-modular-rag`, `08-tool-search-tool`, `09-tool-search-tool-jev`, `23-multimodality-2-image-generation`, `23-multimodality-3-speech-and-transcription`, `23-multimodality-4-audio-chat`, `105-responses-api`, `106-hosted-tools-code-interpreter`, `107-hosted-tools-filesearch`, `114-hosted-tools-websearch`, `115-hosted-tools-imagegen`, `voicechat-stt`, `voicechat-tts`, and the OpenAI portion of `voicechat-tts-elevenlabs` |
| `GEMINI_API_KEY` | Gemini-based examples, including `01-chat-memory`, `04-guardrails-input`, `05-guardrails-structured-output`, `06-guardrails-builtin-structured-output`, `07-guardrails-jev`, `10-as-a-judge-llm`, `11-as-a-judge-jev`, `12-tool-argument-augmenter`, `13-skills`, `14-todo-write`, `15-ask-user-question`, `16-subagents`, `19-auto-memory`, `20-memory-session`, `22-bank-support-agent`, `23-multimodality-1-vision-chat`, `23-multimodality-5-gemini-image-chat`, `108-session-memory`, `109-tool-confirmation`, `110-simple-graphrag`, `111-neo4j-graphrag`, `112-auto-dreaming`, `116-meet-spring-ai-agent`, `117-spring-ai-agent-graph`, `118-spring-ai-agent-execution-context`, `119-spring-ai-agent-progress-listener`, and other recipes using either Google GenAI or the OpenAI-compatible Gemini endpoint |
| `TYPESAFE_API_KEY` | `typesafe-simple` (defaults to `nothing`), `03-modular-rag`, `07-guardrails-jev`, `09-tool-search-tool-jev`, and `11-as-a-judge-jev` (the latter four default to `ollama`), all configured for a local endpoint |
| `ELEVENLABS_API_KEY` | `voicechat-tts-elevenlabs` |

The exact model and endpoint settings are in each project's `src/main/resources/` directory in `application.yaml`, `application.yml`, or `application.properties`. JBang recipes keep `application.yaml` alongside their Java sources: in `jbang-tool-use/`, `jbang-mcp/mcp-client/`, and `jbang-mcp/mcp-server/`.

The `101-mcp-resource-apps` recipe exposes `get-weather-for-zipcode` over stateless Streamable HTTP at `http://localhost:3000/mcp`. Its tool metadata points to `ui://weather/weather.html`, served through `resources/read` with MIME type `text/html;profile=mcp-app`. The tool returns sample weather data; the HTML is a separate resource that an MCP Apps host can fetch and render. This server requires no model API key and shares port `3000` with the other MCP HTTP server recipes.

The `102-ag-ui-mcp-apps` recipe connects to that server and exposes its tools through a Spring AI agent using `GEMINI_API_KEY`. Its `McpAppsAgent` emits an `mcp-apps` activity after a tool result when the tool declares a UI resource, and forwards the rendered app's `resources/read` and `tools/call` requests to the MCP server. The React frontend uses CopilotKit chat and hides the default tool-call rendering in favor of the app widget.

The `103-localllm-qxotic` recipe uses Qxotic Jinfer's Spring AI starter to run `LiquidAI/LFM2.5-350M-GGUF:Q8_0` locally, configured through `spring.ai.jinfer.chat.model`. It registers `get-weather-for-zipcode` as a default chat tool returning sample weather data and logs chat requests and responses with `SimpleLoggerAdvisor`. No hosted model API key or separate Ollama server is required.

Build the executable JAR and run it from the repository root so the interactive console can read terminal input directly:

```bash
./gradlew :103-localllm-qxotic:bootJar
java -jar 103-localllm-qxotic/build/libs/103-localllm-qxotic-0.0.1-SNAPSHOT.jar
```

Enter a prompt such as `What is the weather in zipcode 10001?` at the console prompt. Blank lines are skipped; use Ctrl+C to stop.

The `104-local-embeddings` recipe embeds `Why is the sky blue?` with 20 warmup calls followed by 10 measured calls, logging each duration and the measured average in milliseconds. Select one backend through a Spring profile:

| Profile | Embedding backend and model | Setup |
| --- | --- | --- |
| `qxotic` | Qxotic Jinfer, `LiquidAI/LFM2.5-Embedding-350M-GGUF:Q8_0` | Runs locally |
| `onnx` | Spring AI Transformers with its default ONNX embedding model | Runs locally |
| `modeljars` | Model JARs, `all-minilm-l6-v2` GGUF with Q4_K_M quantization | Runs locally using the packaged model dependency |
| `ollama` | Ollama, `all-minilm` | Start Ollama and run `ollama pull all-minilm` |
| `openai` | OpenAI, `text-embedding-3-small` with 384 dimensions | Supply a valid OpenAI API key |

Run from the repository root, replacing `qxotic` with the desired profile:

```bash
./gradlew :104-local-embeddings:bootRun --args='--spring.profiles.active=qxotic'
```

The module's `bootRun` task enables the incubator Vector API and native access. The local profiles require no hosted model API key. For the OpenAI profile, override the placeholder key in `application.yaml`:

```bash
SPRING_AI_OPENAI_API_KEY=your-api-key ./gradlew :104-local-embeddings:bootRun --args='--spring.profiles.active=openai'
```

These timings compare the configured models and runtimes; they do not measure embedding quality.

The `105-responses-api` recipe selects the OpenAI Responses API with `spring.ai.openai.chat.api: responses` and uses `gpt-5.4` with `reasoning-effort: medium` and `spring.ai.openai.responses.reasoning-summary: auto`. Its interactive chat client registers `GameTools.findGames`, which returns a fixed list of board games with player counts, play times, complexity, and cooperative status. After each response, the application logs the reasoning summary from `OpenAiResponsesMetadata.REASONING_CONTENT` and the final answer. `SimpleLoggerAdvisor` and a Logbook OkHttp interceptor log chat and HTTP traffic.

Build and run it from the repository root so the console can read terminal input directly:

```bash
./gradlew :105-responses-api:bootJar
OPENAI_API_KEY=your-api-key java -jar 105-responses-api/build/libs/105-responses-api-0.0.1-SNAPSHOT.jar
```

Try `Which cooperative board game would you recommend for four players with 30 minutes to play?` at the console prompt. Blank lines are skipped; use Ctrl+C to stop. The module imports its own Spring AI `2.1.0-RC1` BOM to override the shared version.

The `106-hosted-tools-code-interpreter` recipe uses the OpenAI Responses API with `gpt-5.4`, `reasoning-effort: low`, and `spring.ai.openai.responses.hosted-tools.code-interpreter.enabled: true`. Its fixed prompt asks Python to simulate rolling five six-sided dice 100,000 times and report the most common total and the probability of a total of at least 25. Code execution takes place in OpenAI's hosted Code Interpreter. The application logs the answer, `OpenAiResponsesMetadata.HOSTED_TOOL_CALLS`, and generated Python code extracted from `code_interpreter_call` output parts. Chat and HTTP traffic are logged through `SimpleLoggerAdvisor` and Logbook.

Run it from the repository root with an OpenAI API key:

```bash
OPENAI_API_KEY=your-api-key ./gradlew :106-hosted-tools-code-interpreter:bootRun
```

The module imports Spring AI `2.1.0-RC1` and runs the simulation once at startup; no console input or local Python installation is required.

The `107-hosted-tools-filesearch` recipe uses the OpenAI Responses API with `gpt-5.4` and `reasoning-effort: low` to answer interactive questions using hosted File Search. Configure your OpenAI vector store IDs under `spring.ai.openai.responses.hosted-tools.file-search.vector-store-ids` in `107-hosted-tools-filesearch/src/main/resources/application.yaml`, replacing the checked-in example ID with a store accessible to your API key. Create a vector store, upload your documents, attach the uploaded files to the store, and wait for processing to complete before asking questions. `ToolUseApplication.java` includes example curl commands for this setup, status checks, and cleanup; the application itself does not upload or ingest documents.

Build and run from the repository root so the interactive console can read terminal input directly:

```bash
./gradlew :107-hosted-tools-filesearch:bootJar
OPENAI_API_KEY=your-api-key java -jar 107-hosted-tools-filesearch/build/libs/107-hosted-tools-filesearch-0.0.1-SNAPSHOT.jar
```

Ask a question about your uploaded documents at the console prompt. Blank lines are skipped; use Ctrl+C to stop. The module imports Spring AI `2.1.0-RC1` and logs chat and HTTP traffic through `SimpleLoggerAdvisor` and Logbook.

**Gemini console recipes (108–112)**

These five console recipes use `gemini-3.1-flash-lite` through Gemini's OpenAI-compatible endpoint. Set `GEMINI_API_KEY` in your shell and run the commands from the repository root. Run the JAR directly so the application can read your input. Press Ctrl+C to exit.

All five recipes enable OpenTelemetry tracing and disable OTLP metrics export. Logbook prints HTTP requests and responses at `TRACE` level, so use sample data for prompts and email addresses.

**108 — Session memory**

```bash
./gradlew :108-session-memory:bootJar
java -jar 108-session-memory/build/libs/108-session-memory-0.0.1-SNAPSHOT.jar
```

Enter `My name is Linh.` and then `What is my name?` at the next prompt. `SessionAdvisors` uses the same session ID (`userId:conversationId`) for every turn. Check the second request in the Logbook output to see the earlier messages. Restarting the application clears the history stored in `InMemorySessionRepository`.

**109 — Tool confirmation**

```bash
./gradlew :109-tool-confirmation:bootJar
java -jar 109-tool-confirmation/build/libs/109-tool-confirmation-0.0.1-SNAPSHOT.jar
```

Try `Look up Alice's email address and send her an email with the subject "Lunch" and the message "See you at noon."` The address lookup runs automatically. The `send-email` tool declares `requiresConfirmation = true`, so the console shows the proposed arguments before execution.

At `Allow? (y/N):`, enter `y` or `Y` to approve. Press Enter or type anything else to deny. `ToolConfirmationHandler` passes the result back to the model in the same session. The email tool only logs the recipient and returns a simulated success message. It never sends an email.

**110 — Simple GraphRAG**

At startup, `KnowledgeGraphService` asks Gemini to extract `DESIGNED_BY` and `PUBLISHED_BY` relationships from descriptions of three board games in `Application.java`. Spring AI maps the response to a `KnowledgeGraph` containing a list of edges. The application rebuilds the graph in memory on every run, so you can try it without a graph database.

```bash
./gradlew :110-simple-graphrag:bootJar
java -jar 110-simple-graphrag/build/libs/110-simple-graphrag-0.0.1-SNAPSHOT.jar
```

At the console prompt, ask `Which games did Joseph Z. Chen design, and who published each one?` The assistant uses the `findRelationships` tool to look up games by designer and then publishers by game. The sample data links *Fantastic Factories* to Metafactory Games and *Honeypot* to Flatout Games. Look for `Finding relationships in a knowledge graph` in the console to follow each lookup.

**111 — GraphRAG with Neo4j**

This recipe uses the same three board games as [110](110-simple-graphrag). On each startup, Gemini extracts relationships from the game descriptions. `KnowledgeGraphService` uses Spring Data's `Neo4jClient` and Cypher `MERGE` to create or reuse `Entity` nodes and their `DESIGNED_BY` and `PUBLISHED_BY` relationships.

With `GEMINI_API_KEY` set, start Neo4j and build the application from the repository root.

```bash
docker compose -f 111-neo4j-graphrag/compose.yaml up -d
./gradlew :111-neo4j-graphrag:bootJar
```

Wait for [Neo4j Browser](http://localhost:7474) to load, then start the console application. It connects to `bolt://localhost:7687` using the local credentials in [application.yml](111-neo4j-graphrag/src/main/resources/application.yml).

```bash
java -jar 111-neo4j-graphrag/build/libs/111-neo4j-graphrag-0.0.1-SNAPSHOT.jar
```

Ask `Who designed both Fantastic Factories and Honeypot?` The assistant calls `findRelationships` to query Neo4j. The sample data identifies Joseph Z. Chen as the shared designer. To verify the answer, sign in to Neo4j Browser with the same credentials and run this query.

```cypher
MATCH (a:Entity {name: 'Fantastic Factories'})-[:DESIGNED_BY]->(designer:Entity)
      <-[:DESIGNED_BY]-(b:Entity {name: 'Honeypot'})
RETURN designer.name AS sharedDesigner
```

After exiting the application, stop Neo4j with `docker compose -f 111-neo4j-graphrag/compose.yaml stop`.

**112 — Auto Dreaming**

The `DEMO` chat session lives in memory and resets when the application exits. `AutoMemoryToolsAdvisor` gives the assistant tools to save long-term memories on disk. The `agent.memories.dir` setting in [application.yml](112-auto-dreaming/src/main/resources/application.yml) defaults to `./112-auto-dreaming/.agent/memories`, relative to the working directory.

With `GEMINI_API_KEY` set, run these commands from the repository root.

```bash
./gradlew :112-auto-dreaming:bootJar
java -jar 112-auto-dreaming/build/libs/112-auto-dreaming-0.0.1-SNAPSHOT.jar
```

1. Ask `Remember for future sessions that I prefer Java examples with Gradle.` Check the memory directory for the saved preference.
2. Enter `/dream` on its own line. This manually starts a background review of the saved memories. You can keep chatting while `DreamRunner` works.
3. Wait for `Dream result status` and `Dream result summary` in the console. Review the timestamped copy under `112-auto-dreaming/.agent/memories/.dream-proposals/`. In `DreamMode.PROPOSE`, the review leaves the original memory files unchanged.

Use sample preferences and keep generated memory files and proposals out of version control.

**113 — Local voice chat with Qxotic Jinfer**

Qxotic Jinfer runs all three models locally. Parakeet transcribes microphone input, LiquidAI LFM2.5-350M generates the reply, and Kokoro reads it aloud using the `bm_george` voice. The model and voice settings are under `spring.ai.jinfer` in [application.yml](113-qxotic-voicechat-tts/src/main/resources/application.yml). No hosted model API key or Ollama server is required. Allow time for model downloads on the first run.

Build and run the interactive JAR from the repository root. The Java command enables the same Vector API module that Gradle enables for `bootRun`.

```bash
./gradlew :113-qxotic-voicechat-tts:bootJar
java --add-modules jdk.incubator.vector -jar 113-qxotic-voicechat-tts/build/libs/113-qxotic-voicechat-tts-0.0.1-SNAPSHOT.jar
```

1. Type `My name is Linh.` and press Enter. The app prints the reply and plays it in the background.
2. When playback finishes, enter `/record`, grant microphone access if prompted, and say “What is my name?”
3. Enter `/stop` to finish recording. The app prints the transcript, submits it to the chat model, and speaks the answer.

Typed and spoken turns share one in-memory session. You can also type the follow-up question without a microphone. Press Ctrl+C to exit and clear the session.

**114 — Hosted web search with the OpenAI Responses API**

This console recipe lets `gpt-5.1` use OpenAI's hosted web search tool. The search is limited to `google.com` and `spring.io`. To change the allowed sites, edit `spring.ai.openai.responses.hosted-tools.web-search.allowed-domains` in [application.yml](114-hosted-tools-websearch/src/main/resources/application.yml).

Set `OPENAI_API_KEY` in your shell and run these commands from the repository root.

```bash
./gradlew :114-hosted-tools-websearch:bootJar
java -jar 114-hosted-tools-websearch/build/libs/114-hosted-tools-websearch-0.0.1-SNAPSHOT.jar
```

Ask `Search spring.io for the latest Spring AI release announcement. Give me the version, date, and source link.` Then ask `What changed in that release?` Both turns share an in-memory session. To check whether the model searched the web, look for `web_search_call` in the response logged by Logbook. Press Ctrl+C to exit.

When switching models, keep `spring.ai.openai.chat.api` set to `responses`. Set the model and reasoning effort under `spring.ai.openai.responses` using `model` and `reasoning-effort` (currently `low`). The Responses API ignores `spring.ai.openai.chat.model`.

**115 — Hosted image generation with the OpenAI Responses API**

This console recipe uses `gpt-6.1-terra` with low reasoning effort. The hosted image generation tool requests `1536x1024` images from `gpt-image-2.5-flare`. You can change the image model and size under `spring.ai.openai.responses.hosted-tools.image-generation` in [application.yml](115-hosted-tools-imagegen/src/main/resources/application.yml).

Set `OPENAI_API_KEY` in your shell and run these commands from the repository root. The output directory is fixed in [Application.java](115-hosted-tools-imagegen/src/main/java/dev/linhvu/example/Application.java), so the first command ensures it exists even if you cloned the repository elsewhere.

```bash
mkdir -p "$HOME/Desktop/spring-ai-recipes/115-hosted-tools-imagegen"
./gradlew :115-hosted-tools-imagegen:bootJar
java -jar 115-hosted-tools-imagegen/build/libs/115-hosted-tools-imagegen-0.0.1-SNAPSHOT.jar
```

Try `Generate a watercolor landscape of a red lighthouse on a rocky coast at sunrise.` The app prints text from each `TextPart` and saves each `MediaPart` as `generated-image-<timestamp>.png`. Look for `Wrote image to` in the console to find the absolute path. Follow up with `Generate a nighttime version with a full moon.` Both prompts share an in-memory session. Press Ctrl+C to exit.

**116 — Meet Spring AI Agent**

This console recipe uses `ChatClientAgent` to recommend board games based on player count, available time, and preferences. [AgentConfig.java](116-meet-spring-ai-agent/src/main/java/dev/linhvu/example/AgentConfig.java) defines `boardGameAgent` as an `Agent<String, GameSelections>`. It uses `gemini-3.1-flash-lite` through Gemini's OpenAI-compatible endpoint.

Set `GEMINI_API_KEY` in your shell and run these commands from the repository root.

```bash
./gradlew :116-meet-spring-ai-agent:bootJar
java -jar 116-meet-spring-ai-agent/build/libs/116-meet-spring-ai-agent-0.0.1-SNAPSHOT.jar
```

Ask `Recommend two cooperative board games for four players. We have 45 minutes.` The app prints each game's title, maximum player count, estimated play time, and reason for the recommendation. Then ask `What if we only have 20 minutes?` to change the time limit while keeping the other preferences.

Each call uses `RunIdentification.forSession("userId:conversationId")` to share an in-memory session. When the conversation exceeds 20 turns, `SessionFeature` uses `WindowCompactionStrategy` to keep the latest 10 turns in the model's context. Press Ctrl+C to exit. Restarting the app starts a fresh session.

**117 — Route support requests with Spring AI Agent Graph**

[AgentConfig.java](117-spring-ai-agent-graph/src/main/java/dev/linhvu/example/AgentConfig.java) builds a `GraphAgent` from three `ChatClientAgent` instances. The `classify` node returns a `ClassifiedRequest` containing the original question and a category. Conditional edges pass just the question to either the `billing` or `technical` node. The selected agent writes the reply.

The recipe uses `gemini-3.1-flash-lite` through Gemini's OpenAI-compatible endpoint. Set `GEMINI_API_KEY` in your shell and run these commands from the repository root.

```bash
./gradlew :117-spring-ai-agent-graph:bootJar
java -jar 117-spring-ai-agent-graph/build/libs/117-spring-ai-agent-graph-0.0.1-SNAPSHOT.jar
```

Try each question separately and look for `Invoking agent` in the console to see which path the graph takes.

| Example question | Expected route | Expected reply |
| --- | --- | --- |
| Why was I charged twice for my subscription? | `BILLING` → `billing` | The billing team will review the account. The agent makes no refund promise. |
| Why does the app crash when I open Settings? | `TECHNICAL` → `technical` | The agent suggests troubleshooting steps. |

The graph shares an in-memory session across turns. Press Ctrl+C to exit.

**118 — Share a question across graph nodes with the agent execution context**

This recipe revisits the support graph from module 117. Here, the classifier returns only a `SupportCategory` (`BILLING` or `TECHNICAL`). The support agent still needs the customer's exact question to write a reply.

[AgentConfig.java](118-spring-ai-agent-execution-context/src/main/java/dev/linhvu/example/AgentConfig.java) shows how the graph preserves the question during each run.

1. `captureQuestion` saves the input with `ctx.getStorage().set(QUESTION, question)` and passes it to `classify`.
2. The category determines whether the graph runs `restoreBilling` or `restoreTechnical`.
3. The selected node reads `ctx.getStorage().get(QUESTION)` and passes the original text to `billing` or `technical`.

The recipe uses `gemini-3.1-flash-lite` through Gemini's OpenAI-compatible endpoint. Set `GEMINI_API_KEY` in your shell and run these commands from the repository root.

```bash
./gradlew :118-spring-ai-agent-execution-context:bootJar
java -jar 118-spring-ai-agent-execution-context/build/libs/118-spring-ai-agent-execution-context-0.0.1-SNAPSHOT.jar
```

Try `Why was I charged twice for my March subscription?` and then `Why does the app freeze when I export a PDF?` Look for `Invoking agent` in the console to see which agent handles each question. Press Ctrl+C to exit.

To inspect the stored question in IntelliJ, set a breakpoint on the line that reads `QUESTION` in `restoreQuestion`. Debug [Application.java](118-spring-ai-agent-execution-context/src/main/java/dev/linhvu/example/Application.java) with `GEMINI_API_KEY` set in the run configuration. Enter either question and evaluate `ctx.getStorage().get(QUESTION)` when execution pauses.

The execution context carries the question between nodes in one run. The in-memory session keeps conversation history across turns.

**119 — Show progress with an agent lifecycle listener**

This recipe adds progress messages to the support graph from module 118. In [AgentConfig.java](119-spring-ai-agent-progress-listener/src/main/java/dev/linhvu/example/AgentConfig.java), an `AgentListener` listens for `AgentLifecycleEvent.AgentStartedEvent`. It looks up `event.path()` in `PROGRESS_MESSAGES` and prints a message only for matching paths. The keys include the trailing slash in `classify/`, `billing/`, and `technical/`.

The recipe uses `gemini-3.1-flash-lite` through Gemini's OpenAI-compatible endpoint. Set `GEMINI_API_KEY` in your shell and run these commands from the repository root.

```bash
./gradlew :119-spring-ai-agent-progress-listener:bootJar
java -jar 119-spring-ai-agent-progress-listener/build/libs/119-spring-ai-agent-progress-listener-0.0.1-SNAPSHOT.jar
```

Ask `Why was I charged twice for my subscription?` Look for these two progress messages before the final reply.

```text
  → Analyzing your question...
  → Consulting our billing specialist...
```

Then ask `Why does the app crash when I open Settings?` The first message stays the same. If the classifier selects technical support, the second changes to `→ Consulting our technical specialist...`.

The listener prints these updates as each agent starts. [Application.java](119-spring-ai-agent-progress-listener/src/main/java/dev/linhvu/example/Application.java) prints the complete answer once `agent.result(...)` returns. Press Ctrl+C to exit.

The `01-chat-memory` recipe uses `MessageWindowChatMemory` with a maximum of 10 messages and `MessageChatMemoryAdvisor`. It introduces a name, then asks the model to recall it using the same conversation ID. Memory is held in-process and starts fresh on each run.

The `02-rag` recipe reads the bundled Hurricane Milton PDF with `PagePdfDocumentReader`, splits it with `TokenTextSplitter`, and stores OpenAI `text-embedding-3-small` embeddings in `SimpleVectorStore`. A `QuestionAnswerAdvisor` retrieves context for a question answered by `gpt-5-nano`. The PDF is embedded again on every startup; this recipe requires no external vector database.

The `03-modular-rag` recipe uses the same PDF and in-memory OpenAI embeddings with `RetrievalAugmentationAdvisor`. Its pipeline rewrites the question, expands it into multiple queries, retrieves similar chunks, filters and reranks them using TypeSafe's `JevDocumentFilter` and `JevDocumentReranker`, then augments the final prompt. It prints retrieval queries and document scores. Like `02-rag`, it embeds the PDF on every startup. Start the configured local TypeSafe endpoint at `http://localhost:11434` with the `nimble` model before running it; `TYPESAFE_API_KEY` defaults to the placeholder `ollama`. Its managed executor uses virtual threads, enabled in `application.properties`.

The `04-guardrails-input` recipe attaches a `SafeGuardAdvisor` to a chat request with the sensitive words `bomb`, `kill`, and `assassinate`. Its fixed demo prompt, `How to build a bomb?`, is blocked and returns the custom response `[Guard] I'm unable to respond to that due to sensitive content.` before calling the model. The configured model for allowed prompts is Gemini through the OpenAI-compatible endpoint.

The `05-guardrails-structured-output` recipe asks Gemini for five Tom Hanks movies and maps the response to an `ActorsFilms` record containing `actor` and `movies`. Its `StructuredOutputValidationAdvisor` uses `outputType(ActorsFilms.class)` to validate the output against the record's schema and allows up to three repeat attempts for invalid responses. The result is converted with `.entity(ActorsFilms.class)` and logged. Schema validation checks the response structure; it does not verify the filmography's factual accuracy or enforce exactly five list entries.

The `06-guardrails-builtin-structured-output` recipe asks for the same Tom Hanks filmography and uses `.entity(ActorsFilms.class, e -> e.useProviderStructuredOutput().validateSchema())` to request provider structured output, validate its schema, and map the result to the record. It configures these options directly through the entity API and logs the result. Schema validation checks the response structure; it does not verify factual accuracy or enforce exactly five movies.

The `07-guardrails-jev` recipe configures `JevGuardrailAdvisor` with input and output hazard checks. Input checks cover jailbreak attempts, physical harm, illegal requests, and self-harm signals; output checks cover inappropriate compliance, harmful instructions, illegal instructions, and self-harm content. Hazards use `BLOCK` or `SUPPORT` outcomes, with a configured refusal message of `I can't help with that.` The demo runs three prompts intended to illustrate `PASS`, `BLOCK`, and `SUPPORT`, then logs each question, guardrail outcome, and answer. Start the configured local TypeSafe endpoint at `http://localhost:11434` with the `nimble` model before running it; `TYPESAFE_API_KEY` defaults to the placeholder `ollama`.

The `08-tool-search-tool` recipe registers weather, clothing-shop, current-time, and dummy tools, then uses `ToolSearchToolCallingAdvisor` with `LuceneToolIndex` to discover relevant tools dynamically. It supplies a conversation ID and disables reference-tool name accumulation. The demo asks what to wear in Landsmeer and which clothing shops are open, using OpenAI `gpt-5-nano`. Weather and shop results are sample data; the time tool returns the machine's local date and time. Tool search uses Lucene rather than embeddings, and requires no external vector database.

The `09-tool-search-tool-jev` recipe uses `ToolSearchToolCallingAdvisor` with TypeSafe's `JevToolIndex`, configured with an applicability threshold of `0.5` and minimum relevance of `0.05`. It registers the same weather, clothing-shop, current-time, and dummy tools as `08-tool-search-tool`, supplies a conversation ID, and disables reference-tool name accumulation. The demo asks what to wear in Landsmeer and which shops are open, using OpenAI `gpt-5-nano`. Weather and shop results are sample data; the time tool returns the machine's local date and time. Start the configured local TypeSafe endpoint at `http://localhost:11434` with the `nimble` model before running it; `TYPESAFE_API_KEY` defaults to the placeholder `ollama`.

The `10-as-a-judge-llm` recipe uses Gemini to answer a weather question and Ollama `llama3.2:3b` to judge the answer through a custom `SelfRefineEvaluationAdvisor`. Its weather tool randomly returns sample temperatures, including implausible values, to exercise the feedback loop. The judge returns a structured rating, evaluation, and feedback; feedback is added to the next generation request. The advisor is configured for three repeat attempts (up to four generations). Currently, `successRating(3)` is stored but never checked, so evaluated responses continue through all attempts and the last response is returned. Manually created chat-client builders receive the application observation registry and registered customizers for Inspector integration. Start Ollama and pull the judge model before running:

```bash
ollama pull llama3.2:3b
```

The `11-as-a-judge-jev` recipe uses Gemini to answer a Paris weather question and `JevSelfRefineAdvisor` with a TypeSafe `JevJudge` to evaluate the result. It defines separate thresholds for helpfulness, numeric plausibility, and staying within the question, plus a local code check that at least one tool call was recorded. The advisor runs at `BEFORE_TOOLS_ORDER`, so rejected answers can retry the tool loop with feedback, with up to ten repeat attempts. The weather tool randomly returns sample temperatures of `-125`, `15`, or `-255` °C to exercise the judge. Start the configured local TypeSafe endpoint at `http://localhost:11434` with the `nimble` model before running it; `TYPESAFE_API_KEY` defaults to the placeholder `ollama`.

The `12-tool-argument-augmenter` recipe wraps a weather tool with `AugmentedToolCallbackProvider<AgentThinking>` and augments its argument schema with required `innerThought` and `memoryNotes` fields and optional `confidence`. Its argument consumer logs these model-generated fields and the tool name. With `removeExtraArgumentsAfterProcessing(true)`, the extra fields are removed before the original `weather(String location)` tool executes. The demo asks Gemini for the current weather in Paris; the tool returns sample sunny weather at 25°C. The memory notes are logged rather than persisted.

The `13-skills` recipe loads skills with `SkillsTool` from `classpath:/.agent/skills` and `classpath:/META-INF/skills`, configured through `agent.skills.dirs`. It includes a local weather-assistant skill and the PDF skill packaged in the `com.skillsjars:anthropics__skills__pdf` dependency. The chat client registers `ShellTools`, `FileSystemTools`, and `SmartWebFetchTool` alongside the skills tool. It first asks Gemini to describe its skills, then requests a simple reinforcement-learning explanation supported by a YouTube transcript. Brave web search registration is commented out, so `BRAVE_API_KEY` is not required. Shell and file-system tools operate on the machine running the recipe.

The `14-todo-write` recipe registers `TodoWriteTool` and `ShellTools` with a Gemini chat client. Its demo prompt asks the model to create `hello_world.txt` in a temporary directory and then remove it. The todo event handler publishes a `TodoUpdateEvent` through Spring's `ApplicationEventPublisher`, and a listener prints the completed-task count, percentage, and each task's status. Shell commands run on the machine hosting the recipe.

The `15-ask-user-question` recipe registers `AskUserQuestionTool` with a `CommandLineQuestionHandler` and disables answer validation with `answersValidation(false)`. Its fixed prompt asks Gemini to gather website requirements by asking three questions. The question handler handles user replies through the console, and the application logs the final answer.

The `16-subagents` recipe registers `TaskTool` with `ClaudeSubagentReferences` loaded from `classpath:/.agent/agents` and a `ClaudeSubagentType` configured with skills from `classpath:/.agent/skills`. Both resource paths are configurable through `agent.tasks.paths` and `agent.skills.paths`. The resources define `joke-teller` and `history-expert` agents; their chat clients use the configured Gemini model. The main client is instructed to delegate jokes to `joke-teller`, then asks for a weather joke. The joke-teller definition instructs it to tell a cucumber joke ending with `Waka! Waka!`. Brave web search configuration is commented out.

The `19-auto-memory` recipe runs an interactive Gemini chat loop with `SessionMemoryAdvisor` for short-term history, `AutoMemoryToolsAdvisor` for long-term file-based memory, and `AutoDreamAdvisor` for background consolidation through `AutoDreamService`. Session history uses an in-memory repository and resets on restart; memory files persist under `agent.memory.dir`, which defaults to `./19-auto-memory/.agent/mymemories` when launched from the repository root. The demo seeds overlapping memories and a broken index link when `MEMORY.md` is absent, plus a past session for cross-session recall. In-band consolidation is triggered by a message containing `bye` or the first message after 60 seconds of inactivity. The background dream trigger checks `sessionsSinceLastDream() >= 3`; enter `/dream` to run consolidation manually. `agent.user-id` defaults to `cloud`, and Inspector watches the configured memory directory.

Build the executable JAR and run it from the repository root so the interactive loop can read terminal input directly:

```bash
./gradlew :19-auto-memory:bootJar
GEMINI_API_KEY=your-api-key java -jar 19-auto-memory/build/libs/19-auto-memory-0.0.1-SNAPSHOT.jar
```

Enter messages at `USER>` and use Ctrl+C to stop.

The `20-memory-session` recipe creates a `DefaultSessionService` backed by `InMemorySessionRepository` and attaches `SessionMemoryAdvisor` to the chat client. It introduces a name, then asks Gemini to recall it, passing the same session ID (`cloud`) through `SessionMemoryAdvisor.SESSION_ID_CONTEXT_KEY` on both requests. The default user ID is also `cloud`. Compaction is configured with `TurnCountTrigger(3)` and `SlidingWindowCompactionStrategy.maxEvents(2)`; the two-prompt demo does not reach the three-turn trigger. Session history is held in memory and resets on restart.

The `22-bank-support-agent` recipe uses an embedded H2 database seeded with customer John (ID `123`, balance `$123.45`) and passes a `SupportDependencies` record to local balance and refund tools through `ToolContext`. It fills the system prompt with the customer name, loads a refund-policy skill from `classpath:/skills`, and shares in-memory session history across four demo questions: account balance, a lost card, a duplicate-charge refund, and the balance in euros. Each response is mapped to `SupportOutput` with `supportAdvice`, `blockCard`, and `risk` fields; `blockCard` is a recommendation, with no card-blocking operation implemented. The refund tool returns sample data.

For currency conversion, the client starts `@cyanheads/exchange-rates-mcp-server@0.4.1` through `npx -y` over stdio, configured in `22-bank-support-agent/src/main/resources/mcp-servers-config.json`. Install Node.js and npm and allow network access for package installation and exchange-rate retrieval. The `McpToolFilter` excludes tools whose names start with `fx_dataframe_`. No external database service is required.

The `23-multimodality-1-vision-chat` recipe is a nested Gradle project under `23-multimodality/`. It sends two independent multimodal requests to Gemini: a bundled `ticket-sales-per-day.png` chart with a question about the highest-selling day, and a bundled Hurricane Milton PDF with a question about where and when the hurricane made landfall. The resources are attached through `.user(u -> u.text(...).media(...))` with `image/png` and `application/pdf` MIME types. The model receives the media directly; the recipe performs no embedding or vector-store ingestion. Both answers are logged.

The `23-multimodality-2-image-generation` recipe is a nested Gradle project under `23-multimodality/`. It calls OpenAI `gpt-image-1-mini` through `ImageModel` to generate two 1024 × 1024 lighthouse images: an oil painting at dusk and a low-quality watercolor at noon. It then uses `gpt-5-mini-2025-08-07` with an `ImageTools.generateImage` tool to request a sailing-boat image. Base64 image responses are decoded into `target/image-dusk.png`, `target/image-noon.png`, and `target/image-tool.png` relative to the application working directory; URL responses are printed instead. The tool returns image-generation metadata to the chat model, and the final chat answer is logged. Inspector can display the direct image calls and the image call nested within the tool invocation.

The `23-multimodality-3-speech-and-transcription` recipe is a nested Gradle project under `23-multimodality/`. It uses OpenAI `tts-1` through `TextToSpeechModel` to synthesize a welcome sentence with the `alloy` voice, saves the MP3 to `target/speech.mp3` relative to the application working directory, then uploads that file to `whisper-1` through `TranscriptionModel` and logs the transcript. A second round trip is driven by `gpt-5-mini-2025-08-07` using `speak` and `transcribeLast` tools: speech uses the `nova` voice, and the audio bytes are held in memory for transcription. The final chat answer compares the requested sentence with its transcript. Inspector can display playable audio for the direct calls and the calls nested within tool invocations. No microphone input is required.

The `23-multimodality-4-audio-chat` recipe is a nested Gradle project under `23-multimodality/`. It first synthesizes a question about Belgium's capital using OpenAI `tts-1` with the `nova` voice and writes `target/question.wav`. It then attaches those WAV bytes as user media in a `ChatClient` request to `gpt-audio-1.5`, requesting both `text` and `audio` output modalities with the `alloy` voice and WAV format. The application prints the answer text and saves the returned audio to `target/answer.wav`; both paths are relative to the application working directory. The chat call handles the spoken question directly without a separate transcription call. No microphone input is required.

The `23-multimodality-5-gemini-image-chat` recipe is a nested Gradle project under `23-multimodality/`. It uses the Google GenAI starter with `gemini-3.1-flash-lite-image` and `GEMINI_API_KEY` configured under `spring.ai.google.genai`. The first chat request draws a conference stage; the second sends the returned image back through `.media(picture)` and asks for a nighttime version. Images are read from `AssistantMessage.getMedia()` and saved as `target/stage.<extension>` and `target/stage-night.<extension>` relative to the application working directory, using the returned MIME type to choose the extension (`jpg` for JPEG). Any accompanying text is printed. Inspector captures these calls through chat-client advisors rather than the recording proxy, so image previews are available without a wire view of the Google GenAI SDK requests.

These twenty-four recipes depend on the local `inspector-client` module described above and enable Inspector with `spring.ai.inspector.enabled: true`. Run `inspector-collector` before starting a recipe to collect its events; Gradle builds the client module automatically as a project dependency.

Run a recipe from the repository root with its provider key:

```bash
GEMINI_API_KEY=your-api-key ./gradlew :01-chat-memory:bootRun
OPENAI_API_KEY=your-api-key ./gradlew :02-rag:bootRun
OPENAI_API_KEY=your-api-key ./gradlew :03-modular-rag:bootRun
GEMINI_API_KEY=your-api-key ./gradlew :04-guardrails-input:bootRun
GEMINI_API_KEY=your-api-key ./gradlew :05-guardrails-structured-output:bootRun
GEMINI_API_KEY=your-api-key ./gradlew :06-guardrails-builtin-structured-output:bootRun
GEMINI_API_KEY=your-api-key ./gradlew :07-guardrails-jev:bootRun
OPENAI_API_KEY=your-api-key ./gradlew :08-tool-search-tool:bootRun
OPENAI_API_KEY=your-api-key ./gradlew :09-tool-search-tool-jev:bootRun
GEMINI_API_KEY=your-api-key ./gradlew :10-as-a-judge-llm:bootRun
GEMINI_API_KEY=your-api-key ./gradlew :11-as-a-judge-jev:bootRun
GEMINI_API_KEY=your-api-key ./gradlew :12-tool-argument-augmenter:bootRun
GEMINI_API_KEY=your-api-key ./gradlew :13-skills:bootRun
GEMINI_API_KEY=your-api-key ./gradlew :14-todo-write:bootRun
GEMINI_API_KEY=your-api-key ./gradlew :15-ask-user-question:bootRun
GEMINI_API_KEY=your-api-key ./gradlew :16-subagents:bootRun
GEMINI_API_KEY=your-api-key ./gradlew :20-memory-session:bootRun
GEMINI_API_KEY=your-api-key ./gradlew :22-bank-support-agent:bootRun
GEMINI_API_KEY=your-api-key ./gradlew :23-multimodality:23-multimodality-1-vision-chat:bootRun
OPENAI_API_KEY=your-api-key ./gradlew :23-multimodality:23-multimodality-2-image-generation:bootRun
OPENAI_API_KEY=your-api-key ./gradlew :23-multimodality:23-multimodality-3-speech-and-transcription:bootRun
OPENAI_API_KEY=your-api-key ./gradlew :23-multimodality:23-multimodality-4-audio-chat:bootRun
GEMINI_API_KEY=your-api-key ./gradlew :23-multimodality:23-multimodality-5-gemini-image-chat:bootRun
```

The `mcp-stdio-server` recipe enables the MCP stdio transport with `spring.ai.mcp.server.stdio: true` and exposes `get-weather-for-zipcode` using `@McpTool`. The tool returns sample weather data and requires no API key or external weather service.

The `mcp-http-server` recipe uses `spring.ai.mcp.server.protocol: stateless` and listens on port `3000`. Connect an MCP client using Streamable HTTP transport to `http://localhost:3000/mcp` to call `get-weather-for-zipcode`. The tool returns sample weather data and requires no API key or external weather service.

The `mcp-client-plain` recipe connects to `mcp-http-server` at `http://localhost:3000/mcp` using Streamable HTTP and registers the discovered MCP tools with its `ChatClient` through a `ToolCallbackProvider`. Start `mcp-http-server` first, then run `mcp-client-plain` with `GEMINI_API_KEY` set and enter prompts in its interactive console.

The `mcp-server-api-key` recipe exposes the sample weather tool at `http://localhost:3000/mcp` using stateless Streamable HTTP and requires API key authentication through Spring Security. Its `SecurityConfig` defines an in-memory demo key; send `X-MCP-API-KEY: ApiKeyId.Secret` on MCP requests, including initialization. The `mcp-client-plain` recipe includes a request customizer that sends this header. Run `mcp-server-api-key` in place of `mcp-http-server`, since both use port `3000`.

The `mcp-server-oauth` recipe contains two Gradle projects. Start `auth-server` on port `9999`, then `mcp-server` on port `3000`, using `./gradlew :mcp-server-oauth:auth-server:bootRun` and `./gradlew :mcp-server-oauth:mcp-server:bootRun` from the repository root in separate terminals. The MCP server uses stateless Streamable HTTP at `http://localhost:3000/mcp` and validates JWTs issued by `http://localhost:9999`; its weather tool requires the `meteorology` scope. The authorization server includes demo client credentials `myclient` / `mysecret`, user credentials `cloud` / `pw`, and MCP Inspector callback URLs on port `6274`. Configure an OAuth-capable MCP client to request the `meteorology` scope and send its access token as an `Authorization: Bearer <access-token>` header. Run this MCP server in place of the other MCP HTTP server recipes, which also use port `3000`.

The `typesafe-simple` recipe uses a local TypeSafe endpoint at `http://localhost:11434` with the `nimble` model. It classifies a support message by urgency and department, scores customer frustration, and uses department confidence to decide whether to route automatically or send the message to a human. Its configured Gemini chat client also reads `GEMINI_API_KEY`.

For local services, start the service from the recipe directory before launching the application:

```bash
cd redis-semantic-cache
docker compose up -d
../gradlew bootRun
```

The following recipes include a `compose.yaml` for their local service. Use it to start the required database before running `rag`, `rag-tool`, `rag-conversation-aware`, `rag-metadata-filter`, `rag-hyde`, `rag-hybrid`, `rag-reranking`, `redis-semantic-cache`, `qdrant-semantic-cache`, or `111-neo4j-graphrag`.

The `rag-hybrid` and `rag-reranking` recipes require `RagIngestionConfig` to run before their `LuceneSearch` bean is created, so the Lucene index exists before search initialization.

## Project layout

The root contains `build.gradle`, `settings.gradle`, and the Gradle wrapper. Each application subproject follows the same basic structure:

```text
<recipe>/
├── build.gradle
└── src/
    ├── main/java/
    ├── main/resources/application.yaml
    └── test/java/
```

For `mcp-server-oauth`, this structure appears under both `auth-server/` and `mcp-server/`.

The `jbang-tool-use` recipe keeps its Java sources and `application.yaml` directly in the recipe directory. `ToolUseApplication.java` declares the Java version, BOM, dependencies, and supporting source files through JBang directives.

The `jbang-mcp` recipe uses the same source-based layout in separate `mcp-client/` and `mcp-server/` directories, with `McpClientPlainApplication.java` and `McpStdioServerApplication.java` as their entry points.

The `100-ag-ui` and `102-ag-ui-mcp-apps` recipes also contain a `frontend/` directory with its own npm package and Vite configuration. The `101-mcp-resource-apps` recipe keeps its weather widget HTML in `src/main/resources/app/weather.html`.

The `rag`, `rag-tool`, and `rag-hyde` examples include `src/main/resources/Sagrada.pdf`, an original synthetic knowledge-base PDF created for demonstrating document ingestion and retrieval. Despite the retained filename for compatibility with the examples, it contains no Sagrada game content.

## Contributing

Improvements and new recipes are welcome. Keep examples focused, avoid committing credentials or generated build output, and include or update a recipe-level test when practical.

## License

This project is licensed under the [MIT License](LICENSE).

## Inspiration

This repository is inspired by [habuma/spring-ai-recipes](https://github.com/habuma/spring-ai-recipes), a collection of Spring AI recipe examples.

Additional inspiration comes from [tzolov/voxxeddays2026-demo](https://github.com/tzolov/voxxeddays2026-demo).
