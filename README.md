# Clinical GenAI Service

A Spring Boot (Java 17) REST service that integrates a cloud GenAI model to
structure free-text clinical notes into discrete fields (chief complaint, key
findings, suggested follow-up). Built to demonstrate integrating GenAI/ML
capabilities into a Java enterprise application.

> Disclaimer: This is a personal demo. It uses synthetic, non-PHI notes only,
> is not a medical device, and is not for clinical use.

## Architecture

The application depends only on a `GenAiClient` interface, so the backing model
is swapped by Spring profile without touching controllers or business logic -
the same provider-abstraction pattern used in DocPilot (Python).

- `StubGenAiClient` - deterministic, offline; active by default, used for tests
  and CI so no API key or network is required.
- `AnthropicGenAiClient` - integrates the Anthropic Messages API over HTTP;
  active under the `anthropic` profile when an API key is configured.

```
controller -> SummarizationService -> GenAiClient (interface)
                                         |- StubGenAiClient   (default / test)
                                         |- AnthropicGenAiClient (profile: anthropic)
```

## API

- `POST /api/v1/summarize` - body `{ "note": "..." }`, returns structured JSON.
- `GET /actuator/health` - liveness/readiness for monitoring.
- `GET /swagger-ui.html` - interactive OpenAPI documentation.

Example:

```bash
curl -s -X POST http://localhost:8080/api/v1/summarize \
  -H "content-type: application/json" \
  -d '{"note":"Patient reports chest pain on exertion. BP 148/92. Follow up in one week."}'
```

## Run

Offline (default, stub model, no key):

```bash
mvn spring-boot:run
```

With the real GenAI provider:

```bash
export ANTHROPIC_API_KEY=sk-...
mvn spring-boot:run -Dspring-boot.run.profiles=anthropic
```

## Test

```bash
mvn test
```

Includes unit tests (stub heuristics, service assembly), an integration test
(`@SpringBootTest` + MockMvc on the endpoint, valid + validation paths), and an
eval harness that runs every synthetic note through the client and asserts a
well-formed structured result.

## Stack

Java 17, Spring Boot 3.2, Spring Web, Bean Validation, Spring Boot Actuator,
springdoc OpenAPI, JUnit 5, MockMvc, Maven, Docker, GitHub Actions.
