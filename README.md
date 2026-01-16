# Word Frequency Analyzer

A Spring Boot REST API application that analyzes text and calculates word frequencies.

## Overview

The Word Frequency Analyzer is a Java-based REST API that provides endpoints to analyze text and retrieve word frequency statistics.

## Features

- **Calculate Highest Frequency**: Find the maximum occurrence count of any word in a text
- **Get Word Frequency**: Get the frequency count for a specific word
- **Top N Words**: Retrieve the N most frequently occurring words
- **Configurable Word Pattern**: Customizable regex pattern for word matching
- **Global Exception Handling**: Consistent error responses
- **Validation**: Request validation using Jakarta Bean Validation

## Technology Stack

- **Java 25**
- **Spring Boot 4.0.1**
- **Gradle** (Gradle Wrapper included)
- **Lombok** for reducing boilerplate code
- **JUnit 5** for unit testing
- **REST Assured** for integration testing

## Prerequisites

- Java 25 or higher
- Gradle (or use included Gradle Wrapper)

## Getting Started

### Build the Project

```bash
./gradlew build
```

### Run the Application

```bash
./gradlew bootRun
```

The application will start on the default port 8080.

### Run Tests

**Unit Tests:**
```bash
./gradlew test
```

**Integration Tests:**
```bash
./gradlew itest
```

**All Tests:**
```bash
./gradlew check
```

### Building for Production

To create a production-ready JAR:

```bash
./gradlew clean build
```

The JAR file will be available in `build/libs/word-frequency-analyzer-0.0.1-SNAPSHOT.jar`

Run the JAR:

```bash
java -jar build/libs/word-frequency-analyzer-0.0.1-SNAPSHOT.jar
```

## API Endpoints

### Base URL
```
http://localhost:8080/api/word-frequency
```

### Endpoints Summary

| Endpoint | Description | Request | Response Body                                          |
|----------|-------------|---------|--------------------------------------------------------|
| `POST /api/word-frequency/highest` | Calculate the highest frequency of any word in the text | `curl -X POST http://localhost:8080/api/word-frequency/highest -H "Content-Type: application/json" -d '{"text": "The sun shines over the lake"}'` | `{"data": integer}`                                    |
| `POST /api/word-frequency/word` | Get the frequency of a specific word | `curl -X POST http://localhost:8080/api/word-frequency/word -H "Content-Type: application/json" -d '{"text": "The sun shines over the lake", "word": "the"}'` | `{"data": integer}`                                    |
| `POST /api/word-frequency/top-words` | Get the N most frequently occurring words | `curl -X POST http://localhost:8080/api/word-frequency/top-words -H "Content-Type: application/json" -d '{"text": "The sun shines over the lake", "topCount": 3}'` | `{"data": [{"word": "string", "frequency": integer}]}` |

This project exposes an OpenAPI (v3) specification and a Swagger UI for interactive API exploration using springdoc.

- Swagger UI: http://localhost:8080/swagger-ui/index.html

## Error Handling

The API uses **RFC 7807 Problem Details** for consistent error responses across all endpoints. All errors are handled by a centralized `@RestControllerAdvice` exception handler that returns standardized problem detail responses.

### Error Types

| HTTP Status | Title | Description | Example                                |
|-------------|-------|-------------|----------------------------------------|
| 400 | Validation Error | Request validation failed (Bean Validation) | Missing required field, invalid format |
| 400 | Malformed JSON | Invalid JSON in request body | Syntax error in JSON                   |
| 400 | Invalid Request | Business logic validation failed | topCount exceeds text length           |
| 500 | Internal Server Error | Unexpected server error | Unhandled exception                    |


## Configuration

The application can be configured via `application.yaml`:

```yaml
word:
  analyzer:
    word-pattern: "[A-Za-z]+"
```

- **word-pattern**: Regular expression pattern used to identify words (default: `[A-Za-z]+`)

## Approach & Implementation

### Core Algorithm

The word frequency analyzer uses the following approach:

1. **Text Tokenization**: Text is split into words using a configurable regex pattern (default: `[A-Za-z]+`) with `Pattern.compile()` and `Matcher`
2. **Case-Insensitive Counting**: All words are normalized to lowercase for accurate frequency counting
3. **Efficient Data Structure**: Uses `HashMap` for O(1) word frequency lookup and counting with `merge()` operation
4. **Sorting for Top N**: Uses a **Priority Queue (min-heap)** to efficiently find top N words with O(n log k) complexity, where n is the total number of unique words and k is topCount. This approach:
    - Maintains only k elements in memory at any time (space efficient)
    - Avoids sorting all n elements (O(n log n)) when k << n
    - Processes each word in O(log k) time using `offer()` and `poll()`
    - Uses a custom comparator that sorts by frequency (ascending) then alphabetically (descending) for ties
    - Results are reversed after heap extraction to provide descending order
   
### Key Design Decisions

- **REST API Design**: POST endpoints are used instead of GET to handle potentially large text payloads
- **DTO Pattern**: Separate request/response objects for clean API contracts
- **Validation Layer**: Jakarta Bean Validation ensures request integrity before processing
- **Exception Handling**: Centralized exception handler using `@RestControllerAdvice` provides consistent error responses following RFC 7807 Problem Details specification
- **Configurable Pattern**: Regex pattern can be customized to support different languages and special characters

### Architecture

The application follows a layered architecture:
- **Controller Layer**: Handles HTTP requests/responses and validation
- **Service Layer**: Contains business logic for word frequency analysis
- **Domain Layer**: Defines data models and contracts
- **Configuration Layer**: Manages application settings and properties

For detailed design documentation including UML diagrams and architecture decisions, please refer to:
- [word-frequency-analyzer.puml](documentation/word-frequency-analyzer.puml)

## Assumptions

1. **Word Definition**: By default, a "word" is defined as a sequence of alphabetic characters (`[A-Za-z]+`). This can be customized via configuration.

2. **Text Size**: The API is designed for moderate text sizes. The limit is 2MB due to Tomcat and Spring Boot's default max HTTP POST request size (`spring.servlet.multipart.max-request-size=2MB`).

3. **Top N Validation**: For the `getMostFrequentNWords` endpoint, the value of `n` (topCount) should not be greater than the length of the text. If so, an exception is thrown.

4. **Performance**: In-memory processing is sufficient for the expected workload. No persistence layer is required.
