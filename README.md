# Support Assistant

A Spring Boot support assistant API powered by OpenAI and LangChain4j. The app answers customer support questions using a small FAQ knowledge base, short-term conversation memory, and support tools for FAQ lookup and ticket creation.

## Features

- `POST /ask` endpoint for plain-text assistant responses
- OpenAI chat model integration through LangChain4j
- Retrieval-augmented generation over `src/main/resources/docs/faq.txt`
- In-memory embedding store and message-window chat memory
- Assistant tools for FAQ retrieval and support ticket creation
- Validation for blank questions
- Unit and integration tests with JaCoCo coverage checks

## Tech Stack

- Java 25
- Spring Boot 4.0.6
- Maven
- LangChain4j 1.14.0
- OpenAI chat and embedding models
- Lombok
- JUnit 5 / Spring Boot Test
- JaCoCo

## Prerequisites

- Java 25
- Maven 3.9+
- An OpenAI API key

## Configuration

The default configuration lives in `src/main/resources/application.properties`:

```properties
openai.model=gpt-5.4-nano
openai.api-key=${OPENAI_API_KEY:}
openai.temperature=0.2
openai.max-retries=2
chat.memory.max-messages=20
```

Set your OpenAI API key before running the app:

```bash
export OPENAI_API_KEY="your-api-key"
```

Optional RAG settings can be provided through properties or environment-specific Spring configuration:

```properties
rag.embedding.model=text-embedding-3-small
rag.document-path=docs/faq.txt
rag.chunk.max-segment-size=500
rag.chunk.overlap=50
rag.retriever.max-results=3
rag.retriever.min-score=0.6
```

## Run Locally

Start the application:

```bash
mvn spring-boot:run
```

By default, Spring Boot serves the API on `http://localhost:8080`.

Ask a question:

```bash
curl -X POST http://localhost:8080/ask \
  -H "Content-Type: application/json" \
  -H "Accept: text/plain" \
  -d '{"question":"How do I reset my password?"}'
```

The response body is plain text.

## API

### `POST /ask`

Consumes JSON and produces `text/plain`.

Request:

```json
{
  "question": "How do I update my email address?"
}
```

Validation:

- `question` is required
- `question` cannot be blank

Example response:

```text
Go to your account settings, click Edit next to your email address, enter the new email address, and save your changes.
```

## Knowledge Base

The bundled FAQ source is:

```text
src/main/resources/docs/faq.txt
```

At startup, the app loads this document, splits it into chunks, embeds the chunks with OpenAI embeddings, and stores them in an in-memory embedding store. To change the assistant's source material, edit `faq.txt` or point `rag.document-path` to another classpath document.

## Tests

Run the test suite:

```bash
mvn test
```

The Maven build is configured to generate a JaCoCo report and enforce at least 80% line coverage for the bundle.

After tests run, the HTML coverage report is available at:

```text
target/site/jacoco/index.html
```

## Project Structure

```text
src/main/java/freddy/sop/supportassistant
├── config        # OpenAI, chat memory, and RAG configuration
├── controller    # REST API endpoint
├── domain        # Request and chat context models
├── llm           # LLM abstraction and OpenAI-backed implementation
├── memory        # Conversation memory abstraction and implementation
├── service       # Chat orchestration
└── tool          # LangChain4j assistant tools
```

## How It Works

1. A client sends a question to `POST /ask`.
2. `ChatService` retrieves relevant FAQ context from the embedding store.
3. The service reads recent conversation history from in-memory chat memory.
4. The OpenAI-backed LLM service sends the question, history, and retrieved context to the assistant prompt.
5. The assistant may use tools to retrieve FAQ entries or create a support ticket.
6. The answer is saved to memory and returned as plain text.
