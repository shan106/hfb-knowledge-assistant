# HFB Knowledge Assistant

AI-powered document Q&A in Java, built with [LangChain4j](https://docs.langchain4j.dev).

An organisation like Humanity First Belgium (HFB) has many governance documents: statutes, rules for the Board and
the General Assembly, and policies on finances, integrity and privacy. They describe how things must be done, for
example who approves an expense, what to do with a conflict of interest or how to report a data breach. These
documents are long and formal, so finding one specific rule means reading through all of them. This console
application lets you ask questions about the governance documents in plain English. It searches the documents, answers **only** from what is written there, remembers the conversation
for follow-up questions and shows the source document below every answer.

> The documents in `documents/` are **fictional sample material** written for this student project.
> They are not official policies of Humanity First Belgium.

This project was made for the course Java (Applied Computer Science, Erasmushogeschool Brussel) as a
"Short-Burst Project": learning a new JVM technology in one week.

## Technology

| What | Used for |
|---|---|
| Java 17+ and Maven (with Maven Wrapper) | Language and build tool |
| LangChain4j 1.25.0 | AI Services, RAG, chat memory |
| `langchain4j-anthropic` | Connector to Anthropic's Claude models (default: `claude-sonnet-5-5`) |
| `langchain4j-embeddings-bge-small-en-v15-q` | Small embedding model that runs inside the JVM (no extra API) |
| In-memory embedding store | Stores the document embeddings while the app runs (no database) |
| JUnit 6 | Unit tests |

## Architecture

The application has two phases: building the knowledge base at startup, and answering questions.

```
 STARTUP (once)
 documents/*.md ──► FileSystemDocumentLoader ──► DocumentSplitter ──► embedding model ──► InMemoryEmbeddingStore
                    (5 documents)               (chunks of 500        (BGE small,          (56 chunks
                                                 characters)           runs locally)        with embeddings)

 EVERY QUESTION
 You: "Who must approve an expense of €3,000?"
        │
        ▼
 Assistant (AI Service) ──► ContentRetriever: embed the question, find the 3 most similar chunks
        │
        ▼
 Claude receives: system message + chat memory (last 10 messages) + question + retrieved chunks
        │
        ▼
 Answer + "Sources: financial-policy.md"
```

The main classes:

- **`Assistant`** – a Java interface with a `@SystemMessage`. LangChain4j's `AiServices` generates its implementation.
  It returns `Result<String>`, which contains both the answer and the chunks that were used.
- **`KnowledgeBase`** – loads the documents, splits them into chunks, creates the embeddings and builds the
  `EmbeddingStoreContentRetriever` (top 3 chunks, minimum similarity 0.78).
- **`SourceFormatter`** – turns the retrieved chunks into a list of file names without duplicates.
- **`Main`** – reads the configuration, wires everything together and runs the console loop.

## Installation

Requirements:

- Java 17 or newer (`java -version`)
- An Anthropic API key, created at [console.anthropic.com](https://console.anthropic.com) under *API Keys*
  (it starts with `sk-ant-api03-`). A Claude.ai subscription does not include API access.

Maven does not need to be installed: the project contains the Maven Wrapper (`mvnw` / `mvnw.cmd`), which downloads
the right Maven version the first time you use it.

```bash
git clone https://github.com/shan106/hfb-knowledge-assistant.git
cd hfb-knowledge-assistant
```

## Setting the API key

The API key is read from the environment variable `ANTHROPIC_API_KEY`. It is never stored in the code or in Git.

**Windows (PowerShell)** – permanently for your user account (open a new terminal afterwards):

```powershell
[Environment]::SetEnvironmentVariable('ANTHROPIC_API_KEY', 'your-api-key', 'User')
```

or only for the current terminal:

```powershell
$env:ANTHROPIC_API_KEY = "your-api-key"
```

**macOS / Linux:**

```bash
export ANTHROPIC_API_KEY="your-api-key"
```

Optional: choose another Claude model with the variable `ANTHROPIC_MODEL`, for example `claude-haiku-5-5`.

## Running the application

**Windows (PowerShell):**

```powershell
chcp 65001
.\mvnw.cmd compile exec:java
```

`chcp 65001` switches the console to UTF-8, so characters such as `€` are shown correctly.

**macOS / Linux:**

```bash
./mvnw compile exec:java
```

The first start takes a little longer because Maven downloads the dependencies. Building the knowledge base takes
a few seconds. Type `exit` to stop.

**Running the tests** (no API key or internet connection needed):

```powershell
.\mvnw.cmd test
```

or on macOS / Linux: `./mvnw test`.

## Example questions

```
=== HFB Knowledge Assistant ===
Knowledge base: 5 documents | Model: claude-sonnet-5-5
Ask a question about the HFB governance documents. Type 'exit' to quit.

You: Who must approve an expense of €3,000?
Assistant: An expense of €3,000 must be approved by both the treasurer and the chair. The HFB documents say that
expenses from €1,000 to €5,000 need approval from these two people.
- An expense may never be split into smaller parts to avoid a higher level of approval.
Sources: financial-policy.md

You: How much money did HFB raise in donations last year?
Assistant: I could not find this in the HFB documents. Please contact the secretary of the Board for this information.
```

More questions to try:

- What should a board member do when they have a conflict of interest?
- Within how many hours must a data breach be reported, and to whom?
- What majority is needed to change the statutes?
- How often must the Board meet?
  Follow-up: *And can they also decide by e-mail?*

The full list with expected answers, a test run and notes on how the retrieval settings were chosen is in
[docs/test-questions.md](docs/test-questions.md).

## Project structure

```
documents/                         fictional HFB documents (the knowledge base)
docs/test-questions.md             test questions, test run and tuning notes
src/main/java/be/hfb/assistant/
    Assistant.java                 AI Service interface with the system message
    KnowledgeBase.java             loading, splitting, embedding and retrieval
    SourceFormatter.java           formats the source file names
    Main.java                      configuration and console loop
src/test/java/be/hfb/assistant/    JUnit tests
```

## What I learned

