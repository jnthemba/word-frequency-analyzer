package com.anva.tech.word_frequency_analyzer.controller;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DisplayName("Word Frequency Analyzer - Unicode Pattern Integration Tests")
public class WordFrequencyAnalyzerUnicodePatternITest {

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void registerUnicodeProperties(DynamicPropertyRegistry registry) {
        registry.add("word.analyzer.word-pattern", () -> "\\p{L}+");
    }

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        RestAssured.basePath = "/api/word-frequency";
    }

    @Test
    @DisplayName("Calculate highest frequency with Swedish letters (å, ä, ö)")
    void getHighestFrequency_withSwedishLetters_shouldCountCorrectly() {
        String requestBody = """
                {
                    "text": "Björn åker till sjön. Björn träffar Åsa vid sjön. Björn och Åsa simmar."
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/highest")
                .then()
                .statusCode(200)
                .body("data", equalTo(3))
                .body("message", equalTo("Success"));
    }

    @Test
    @DisplayName("Calculate frequency for specific Swedish word 'björn'")
    void getWordFrequency_forBjörn_shouldReturn3() {
        String requestBody = """
                {
                    "text": "Björn åker till sjön. Björn träffar Åsa vid sjön. Björn och Åsa simmar.",
                    "word": "björn"
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/word")
                .then()
                .statusCode(200)
                .body("data", equalTo(3))
                .body("message", equalTo("Success"));
    }

    @Test
    @DisplayName("Calculate frequency for specific Swedish word 'åsa'")
    void getWordFrequency_forÅsa_shouldReturn2() {
        String requestBody = """
                {
                    "text": "Björn åker till sjön. Björn träffar Åsa vid sjön. Björn och Åsa simmar.",
                    "word": "åsa"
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

    @Test
    @DisplayName("Calculate frequency for specific Swedish word 'sjön'")
    void getWordFrequency_forSjön_shouldReturn2() {
        String requestBody = """
                {
                    "text": "Björn åker till sjön. Björn träffar Åsa vid sjön. Björn och Åsa simmar.",
                    "word": "sjön"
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

    @Test
    @DisplayName("Get most frequent words with Swedish letters")
    void getMostFrequentWords_withSwedishLetters_shouldReturnTopWords() {
        String requestBody = """
                {
                    "text": "Björn åker till sjön. Björn träffar Åsa vid sjön. Björn och Åsa simmar.",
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
                .body("data[0].word", equalTo("björn"))
                .body("data[0].frequency", equalTo(3))
                .body("data[1].word", equalTo("sjön"))
                .body("data[1].frequency", equalTo(2))
                .body("data[2].word", equalTo("åsa"))
                .body("data[2].frequency", equalTo(2))
                .body("message", equalTo("Success"));
    }

    @Test
    @DisplayName("Handle mixed Swedish and English text")
    void getHighestFrequency_withMixedSwedishEnglish_shouldCountCorrectly() {
        String requestBody = """
                {
                    "text": "Hello Björn! Welcome to Sweden. Björn says hej."
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/highest")
                .then()
                .statusCode(200)
                .body("data", equalTo(2))
                .body("message", equalTo("Success"));
    }

    @Test
    @DisplayName("Handle German umlauts (ä, ö, ü, ß)")
    void getWordFrequency_withGermanUmlauts_shouldRecognizeCorrectly() {
        String requestBody = """
                {
                    "text": "Der Bär läuft über die Straße. Der Bär ist groß.",
                    "word": "bär"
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

    @Test
    @DisplayName("Handle French accented characters (é, è, ê, ç)")
    void getWordFrequency_withFrenchAccents_shouldRecognizeCorrectly() {
        String requestBody = """
                {
                    "text": "Le café est très délicieux. J'aime le café.",
                    "word": "café"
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

    @Test
    @DisplayName("Handle Spanish ñ character")
    void getWordFrequency_withSpanishÑ_shouldRecognizeCorrectly() {
        String requestBody = """
                {
                    "text": "Mañana es español. Mañana viene pronto.",
                    "word": "mañana"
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

    @Test
    @DisplayName("Case insensitive matching with Unicode characters")
    void getWordFrequency_caseInsensitiveUnicode_shouldMatchCorrectly() {
        String requestBody = """
                {
                    "text": "BJÖRN björn Björn bJöRn",
                    "word": "björn"
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/word")
                .then()
                .statusCode(200)
                .body("data", equalTo(4))
                .body("message", equalTo("Success"));
    }
}
