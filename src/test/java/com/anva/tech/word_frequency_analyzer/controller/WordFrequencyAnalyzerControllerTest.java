package com.anva.tech.word_frequency_analyzer.controller;

import com.anva.tech.word_frequency_analyzer.domain.WordFrequency;
import com.anva.tech.word_frequency_analyzer.service.WordFrequencyAnalyzer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {WordFrequencyAnalyzerController.class, GlobalExceptionHandler.class})
class WordFrequencyAnalyzerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WordFrequencyAnalyzer wordFrequencyAnalyzer;

    private static final String TEXT = "The sun shines over the lake";
    private static final String WORD = "the";

    @Test
    void getHighestFrequency_withValidRequest_shouldReturnHighestFrequency() throws Exception {
        int expectedFrequency = 2;
        when(wordFrequencyAnalyzer.calculateHighestFrequency(anyString()))
                .thenReturn(expectedFrequency);

        String requestBody = """
                {
                    "text": "%s"
                }
                """.formatted(TEXT);

        mockMvc.perform(post("/api/word-frequency/highest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.data").value(expectedFrequency))
                .andExpect(jsonPath("$.message").value("Success"));

        verify(wordFrequencyAnalyzer, times(1)).calculateHighestFrequency(eq(TEXT));
    }

    @Test
    void getHighestFrequency_withBlankText_shouldReturnBadRequest() throws Exception {
        String requestBody = """
                {
                    "text": ""
                }
                """;

        mockMvc.perform(post("/api/word-frequency/highest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.status").value(400));

        verify(wordFrequencyAnalyzer, never()).calculateHighestFrequency(anyString());
    }

    @Test
    void getHighestFrequency_withNullText_shouldReturnBadRequest() throws Exception {
        String requestBody = """
                {
                    "text": null
                }
                """;

        mockMvc.perform(post("/api/word-frequency/highest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.status").value(400));

        verify(wordFrequencyAnalyzer, never()).calculateHighestFrequency(anyString());
    }

    @Test
    void getHighestFrequency_withMissingText_shouldReturnBadRequest() throws Exception {
        String requestBody = """
                {
                }
                """;

        mockMvc.perform(post("/api/word-frequency/highest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

        verify(wordFrequencyAnalyzer, never()).calculateHighestFrequency(anyString());
    }

    @Test
    void getWordFrequency_withValidRequest_shouldReturnWordFrequency() throws Exception {
        int expectedFrequency = 2;
        when(wordFrequencyAnalyzer.calculateFrequencyForWord(eq(TEXT), eq(WORD)))
                .thenReturn(expectedFrequency);

        String requestBody = """
                {
                    "text": "%s",
                    "word": "%s"
                }
                """.formatted(TEXT, WORD);

        mockMvc.perform(post("/api/word-frequency/word")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.data").value(expectedFrequency))
                .andExpect(jsonPath("$.message").value("Success"));

        verify(wordFrequencyAnalyzer, times(1)).calculateFrequencyForWord(anyString(),anyString());
    }

    @Test
    void getWordFrequency_withBlankText_shouldReturnBadRequest() throws Exception {
        String requestBody = """
                {
                    "text": "",
                    "word": "test"
                }
                """;

        mockMvc.perform(post("/api/word-frequency/word")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.status").value(400));

        verify(wordFrequencyAnalyzer, never()).calculateFrequencyForWord(anyString(),anyString());

    }

    @Test
    void getWordFrequency_withBlankWord_shouldReturnBadRequest() throws Exception {
        String requestBody = """
                {
                    "text": "some text",
                    "word": ""
                }
                """;

        mockMvc.perform(post("/api/word-frequency/word")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.status").value(400));

        verify(wordFrequencyAnalyzer, never()).calculateFrequencyForWord(anyString(),anyString());

    }

    @Test
    void getWordFrequency_withMissingWord_shouldReturnBadRequest() throws Exception {
        String requestBody = """
                {
                    "text": "some text"
                }
                """;

        mockMvc.perform(post("/api/word-frequency/word")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

        verify(wordFrequencyAnalyzer, never()).calculateFrequencyForWord(anyString(),anyString());
    }

    @Test
    void getMostFrequentWords_withValidRequest_shouldReturnTopWords() throws Exception {
        List<WordFrequency> expectedWords = List.of(
                new TestWordFrequency("the", 2),
                new TestWordFrequency("sun", 1),
                new TestWordFrequency("lake", 1)
        );

        when(wordFrequencyAnalyzer.calculateMostFrequentNWords(eq(TEXT), eq(3)))
                .thenReturn(expectedWords);

        String requestBody = """
                {
                    "text": "%s",
                    "topCount": 3
                }
                """.formatted(TEXT);

        mockMvc.perform(post("/api/word-frequency/top-words")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data", hasSize(3)))
                .andExpect(jsonPath("$.data[0].word").value("the"))
                .andExpect(jsonPath("$.data[0].frequency").value(2))
                .andExpect(jsonPath("$.data[1].word").value("sun"))
                .andExpect(jsonPath("$.data[1].frequency").value(1))
                .andExpect(jsonPath("$.message").value("Success"));

        verify(wordFrequencyAnalyzer, times(1)).calculateMostFrequentNWords(anyString(), anyInt());
    }

    @Test
    void getMostFrequentWords_withBlankText_shouldReturnBadRequest() throws Exception {
        String requestBody = """
                {
                    "text": "",
                    "n": 3
                }
                """;

        mockMvc.perform(post("/api/word-frequency/top-words")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.status").value(400));

        verify(wordFrequencyAnalyzer, never()).calculateMostFrequentNWords(anyString(), anyInt());

    }

    @Test
    void getMostFrequentWords_withNullN_shouldReturnBadRequest() throws Exception {
        String requestBody = """
                {
                    "text": "some text",
                    "n": null
                }
                """;

        mockMvc.perform(post("/api/word-frequency/top-words")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.status").value(400));

        verify(wordFrequencyAnalyzer, never()).calculateMostFrequentNWords(anyString(), anyInt());
    }

    @Test
    void getMostFrequentWords_withZeroN_shouldReturnBadRequest() throws Exception {
        String requestBody = """
                {
                    "text": "some text",
                    "n": 0
                }
                """;

        mockMvc.perform(post("/api/word-frequency/top-words")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.status").value(400));

        verify(wordFrequencyAnalyzer, never()).calculateMostFrequentNWords(anyString(), anyInt());
    }

    @Test
    void getMostFrequentWords_withNegativeN_shouldReturnBadRequest() throws Exception {
        String requestBody = """
                {
                    "text": "some text",
                    "n": -1
                }
                """;

        mockMvc.perform(post("/api/word-frequency/top-words")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.status").value(400));

        verify(wordFrequencyAnalyzer, never()).calculateMostFrequentNWords(anyString(), anyInt());
    }

    @Test
    void getMostFrequentWords_withMalformedN_shouldReturnBadRequest() throws Exception {
        String requestBody = """
                {
                    "text": "some text",
                    "n": s
                }
                """;

        mockMvc.perform(post("/api/word-frequency/top-words")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Malformed JSON"))
                .andExpect(jsonPath("$.status").value(400));

        verify(wordFrequencyAnalyzer, never()).calculateMostFrequentNWords(anyString(), anyInt());
    }

    @Test
    void getMostFrequentWords_withMissingN_shouldReturnBadRequest() throws Exception {
        String requestBody = """
                {
                    "text": "some text"
                }
                """;

        mockMvc.perform(post("/api/word-frequency/top-words")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

        verify(wordFrequencyAnalyzer, never()).calculateMostFrequentNWords(anyString(), anyInt());
    }

    @Test
    void getMostFrequentWords_withLargeN_shouldReturnAllAvailableWords() throws Exception {
        List<WordFrequency> expectedWords = List.of(
                new TestWordFrequency("the", 2),
                new TestWordFrequency("sun", 1)
        );

        when(wordFrequencyAnalyzer.calculateMostFrequentNWords(anyString(), anyInt()))
                .thenReturn(expectedWords);

        String requestBody = """
                {
                    "text": "the sun",
                    "topCount": 100
                }
                """;

        mockMvc.perform(post("/api/word-frequency/top-words")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)));

        verify(wordFrequencyAnalyzer, times(1)).calculateMostFrequentNWords(anyString(), anyInt());
    }

    @Test
    void getWordFrequency_withWordNotInText_shouldReturnZeroFrequency() throws Exception {
        when(wordFrequencyAnalyzer.calculateFrequencyForWord(anyString(), eq("nonexistent")))
                .thenReturn(0);

        String requestBody = """
                {
                    "text": "%s",
                    "word": "nonexistent"
                }
                """.formatted(TEXT);

        mockMvc.perform(post("/api/word-frequency/word")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(0));
    }

    private record TestWordFrequency(String word, int frequency) implements WordFrequency {
        @Override
        public String getWord() {
            return word;
        }

        @Override
        public int getFrequency() {
            return frequency;
        }
    }
}
