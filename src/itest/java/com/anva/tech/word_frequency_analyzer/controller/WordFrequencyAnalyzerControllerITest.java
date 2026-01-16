package com.anva.tech.word_frequency_analyzer.controller;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class WordFrequencyAnalyzerControllerITest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("word.analyzer.word-pattern", () -> "[A-Za-z]+");
    }

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        RestAssured.basePath = "/api/word-frequency";
    }

    // ========== Tests for /highest endpoint ==========

    @ParameterizedTest(name = "[{index}] text=''{0}'' should return frequency={1}")
    @CsvSource({
            "'The sun shines over the lake', 2",
            "'hello hello hello world world', 3",
            "'hello', 1"
    })
    void getHighestFrequency_withValidText_shouldReturnCorrectFrequency(String text, int expectedFrequency) {
        String requestBody = String.format("""
                {
                    "text": "%s"
                }
                """, text);

        given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/highest")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("data", equalTo(expectedFrequency))
                .body("message", equalTo("Success"));
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("invalidTextProvider")
    void getHighestFrequency_withInvalidText_shouldReturnValidationError(
            String requestBody, String description, String expectedErrorField) {
        given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/highest")
                .then()
                .statusCode(400)
                .body("title", equalTo("Validation Error"))
                .body("status", equalTo(400))
                .body("detail", equalTo("Request validation failed. See 'errors' for details."))
                .body("errors", notNullValue())
                .body("timestamp", notNullValue());
    }

    static Stream<Arguments> invalidTextProvider() {
        return Stream.of(
                Arguments.of("""
                        {
                            "text": ""
                        }
                        """, "blank text", "text"),
                Arguments.of("""
                        {
                            "text": null
                        }
                        """, "null text", "text"),
                Arguments.of("""
                        {
                        }
                        """, "missing text field", "text")
        );
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("specialCharactersProvider")
    void getHighestFrequency_withSpecialCharacters_shouldHandleCorrectly(String text, int expectedFrequency, String description) {
        String requestBody = String.format("""
                {
                    "text": "%s"
                }
                """, text);

        given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/highest")
                .then()
                .statusCode(200)
                .body("data", equalTo(expectedFrequency))
                .body("message", equalTo("Success"));
    }

    static Stream<Arguments> specialCharactersProvider() {
        return Stream.of(
                Arguments.of("Hello, world! Hello... world?", 2, "punctuation marks"),
                Arguments.of("word ".repeat(1000) + "test", 1000, "long text with repeated words")
        );
    }


    // ========== Tests for /word endpoint ==========

    @ParameterizedTest(name = "[{index}] text=''{0}'', word=''{1}'' should return frequency={2}")
    @CsvSource({
            "'hello world hello universe hello', 'hello', 3",
            "'The quick brown fox jumps over The lazy dog', 'the', 2",
            "'hello world', 'universe', 0"
    })
    void getWordFrequency_withValidRequest_shouldReturnCorrectFrequency(String text, String word, int expectedFrequency) {
        String requestBody = String.format("""
                {
                    "text": "%s",
                    "word": "%s"
                }
                """, text, word);

        given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/word")
                .then()
                .statusCode(200)
                .body("data", equalTo(expectedFrequency))
                .body("message", equalTo("Success"));
    }

    @Test
    void getWordFrequency_withSpecialCharactersInWord_shouldHandleCorrectly() {
        String requestBody = """
                {
                    "text": "Hello, world! Hello... world?",
                    "word": "hello"
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/word")
                .then()
                .statusCode(200)
                .body("data", equalTo(2))
                .body("message", equalTo("Success"));
    }


    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("invalidWordRequestProvider")
    void getWordFrequency_withInvalidRequest_shouldReturnValidationError(
            String requestBody, String description, String expectedErrorField) {
        given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/word")
                .then()
                .statusCode(400)
                .body("title", equalTo("Validation Error"))
                .body("status", equalTo(400))
                .body("detail", equalTo("Request validation failed. See 'errors' for details."))
                .body("errors", notNullValue())
                .body("errors." + expectedErrorField, notNullValue())
                .body("timestamp", notNullValue());
    }

    static Stream<Arguments> invalidWordRequestProvider() {
        return Stream.of(
                Arguments.of("""
                        {
                            "text": "",
                            "word": "hello"
                        }
                        """, "blank text", "text"),
                Arguments.of("""
                        {
                            "text": "hello world",
                            "word": ""
                        }
                        """, "blank word", "word"),
                Arguments.of("""
                        {
                            "text": "hello world"
                        }
                        """, "missing word field", "word")
        );
    }

    // ========== Tests for /top-words endpoint ==========

    @Test
    void getMostFrequentWords_withValidRequest_shouldReturnTopWords() {
        String requestBody = """
                {
                    "text": "the quick brown fox jumps over the lazy dog the fox was quick",
                    "topCount": 3
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/top-words")
                .then()
                .statusCode(200)
                .body("data", hasSize(3))
                .body("data[0].word", notNullValue())
                .body("data[0].frequency", notNullValue())
                .body("message", equalTo("Success"));
    }

    @Test
    void getMostFrequentWords_withTopOne_shouldReturnSingleWord() {
        String requestBody = """
                {
                    "text": "hello hello hello world world universe",
                    "topCount": 1
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/top-words")
                .then()
                .statusCode(200)
                .body("data", hasSize(1))
                .body("data[0].word", equalTo("hello"))
                .body("data[0].frequency", equalTo(3))
                .body("message", equalTo("Success"));
    }

    @Test
    void getMostFrequentWords_withLargeN_shouldThrowIllegalArgumentException() {
        String requestBody = """
                {
                    "text": "hello world",
                    "topCount": 100
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/top-words")
                .then()
                .statusCode(400)
                .body("title", equalTo("Invalid Request"))
                .body("errors", equalTo("topCount cannot be greater than text length"))
                .body("timestamp", notNullValue());
    }

    @Test
    void getMostFrequentWords_withAlphabeticalOrdering_shouldSortCorrectly() {
        String requestBody = """
                {
                    "text": "zebra apple banana apple zebra banana",
                    "topCount": 3
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/top-words")
                .then()
                .statusCode(200)
                .body("data", hasSize(3))
                .body("data[0].frequency", equalTo(2))
                .body("data[1].frequency", equalTo(2))
                .body("data[2].frequency", equalTo(2))

                .body("data[0].word", equalTo("apple"))
                .body("data[1].word", equalTo("banana"))
                .body("data[2].word", equalTo("zebra"));
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("invalidTopWordsRequestProvider")
    void getMostFrequentWords_withInvalidRequest_shouldReturnValidationError(
            String requestBody, String description, String expectedErrorField) {
        given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/top-words")
                .then()
                .statusCode(400)
                .body("title", equalTo("Validation Error"))
                .body("status", equalTo(400))
                .body("detail", equalTo("Request validation failed. See 'errors' for details."))
                .body("errors", notNullValue())
                .body("errors." + expectedErrorField, notNullValue())
                .body("timestamp", notNullValue());
    }

    static Stream<Arguments> invalidTopWordsRequestProvider() {
        return Stream.of(
                Arguments.of("""
                        {
                            "text": "",
                            "topCount": 3
                        }
                        """, "blank text", "text"),
                Arguments.of("""
                        {
                            "text": "hello world",
                            "topCount": null
                        }
                        """, "null topCount", "topCount"),
                Arguments.of("""
                        {
                            "text": "hello world",
                            "topCount": 0
                        }
                        """, "zero topCount", "topCount"),
                Arguments.of("""
                        {
                            "text": "hello world",
                            "topCount": -1
                        }
                        """, "negative topCount", "topCount"),
                Arguments.of("""
                        {
                            "text": "hello world"
                        }
                        """, "missing topCount field", "topCount")
        );
    }

    @Test
    void getMostFrequentWords_withMixedCase_shouldNormalizeCorrectly() {
        String requestBody = """
                {
                    "text": "The THE the ThE",
                    "topCount": 1
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/top-words")
                .then()
                .statusCode(200)
                .body("data", hasSize(1))
                .body("data[0].word", equalTo("the"))
                .body("data[0].frequency", equalTo(4));
    }

    // ========== Tests for Edge cases endpoint ==========

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("wordPatternEdgeCases")
    void getHighestFrequency_withWordPatternEdgeCases_shouldHandleCorrectly(
            String text, int expectedFrequency, String description) {
        Map<String, String> request = Map.of("text", text);
        String requestBody = objectMapper.writeValueAsString(request);

        given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/highest")
                .then()
                .statusCode(200)
                .body("data", equalTo(expectedFrequency));
    }

    static Stream<Arguments> wordPatternEdgeCases() {
        return Stream.of(
                Arguments.of("hello123world", 1, "numbers should separate words"),
                Arguments.of("test123", 1, "numbers at end should be ignored"),
                Arguments.of("123test", 1, "numbers at start should be ignored"),
                Arguments.of("123 456 789", 0, "only numbers - no valid words"),
                Arguments.of("!@# $%^ &*()", 0, "only special characters"),
                Arguments.of("I am a person", 1, "single character words should count"),
                Arguments.of("word\tword", 2, "tab separator"),
                Arguments.of("word\nword", 2, "newline separator"),
                Arguments.of("word  word   word", 3, "multiple consecutive spaces")
        );
    }
}
