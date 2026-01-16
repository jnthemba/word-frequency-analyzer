package com.anva.tech.word_frequency_analyzer.service;

import com.anva.tech.word_frequency_analyzer.config.RegexProvider;
import com.anva.tech.word_frequency_analyzer.domain.WordFrequency;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class WordFrequencyAnalyzerTest {

    @Mock
    RegexProvider regexProvider;

    private WordFrequencyAnalyzer wordFrequencyAnalyzer;

    @BeforeEach
    void setUp() {
        lenient().when(regexProvider.getWordPattern()).thenReturn("\\p{L}+");
        wordFrequencyAnalyzer = new WordFrequencyAnalyzerImpl(regexProvider);
    }

    // ========== Method Sources for Parameterized Tests ==========

    private static Stream<Arguments> provideRegexPatternsForHighestFrequency() {
        return Stream.of(
                Arguments.of("\\p{L}+", "The Pin ball has a pin and a PIN.", 3, "Unicode letters pattern"),
                Arguments.of("[a-zA-Z]+", "The Pin ball has a pin and a PIN.", 3, "ASCII letters pattern"),
                Arguments.of("[\\w]+", "The Pin ball has a pin and a PIN.", 3, "Word characters pattern"),
                Arguments.of("\\p{L}+", "björn åsa björn", 2, "Unicode with Swedish characters"),
                Arguments.of("[a-zA-Z]+", "test123test", 2, "ASCII pattern treats digits as separators")
        );
    }

    private static Stream<Arguments> provideRegexPatternsForFrequencyForWord() {
        return Stream.of(
                Arguments.of("\\p{L}+", "The Pin ball has a pin and a PIN.", "pin", 3, "Unicode letters pattern"),
                Arguments.of("[a-zA-Z]+", "The Pin ball has a pin and a PIN.", "pin", 3, "ASCII letters pattern"),
                Arguments.of("[\\w]+", "The Pin ball has a pin and a PIN.", "pin", 3, "Word characters pattern"),
                Arguments.of("\\p{L}+", "björn åsa björn", "björn", 2, "Unicode with Swedish characters"),
                Arguments.of("[a-zA-Z]+", "björn åsa björn", "björn", 0, "ASCII fails on Swedish characters"),
                Arguments.of("\\p{L}+", "The Spin ball has a pin.", "pin", 1, "Does not count subwords")
        );
    }

    private static Stream<Arguments> provideRegexPatternsForMostFrequentNWords() {
        return Stream.of(
                Arguments.of("\\p{L}+", "pin ball pin ball pin", 2, "Unicode letters pattern"),
                Arguments.of("[a-zA-Z]+", "pin ball pin ball pin", 2, "ASCII letters pattern"),
                Arguments.of("[\\w]+", "pin ball pin ball pin", 2, "Word characters pattern"),
                Arguments.of("\\p{L}+", "björn åsa björn åsa björn", 2, "Unicode with Swedish characters"),
                Arguments.of("[a-zA-Z]+", "test data test data test", 2, "ASCII pattern")
        );
    }

    // ========== Parameterized Tests for calculateHighestFrequency ==========

    @ParameterizedTest(name = "[{index}] {3}: pattern={0}, text={1}, expected={2}")
    @MethodSource("provideRegexPatternsForHighestFrequency")
    @DisplayName("calculateHighestFrequency with different regex patterns")
    void testCalculateHighestFrequency_withDifferentPatterns(String pattern, String text, int expectedFrequency, String description) {
        Mockito.when(regexProvider.getWordPattern()).thenReturn(pattern);
        wordFrequencyAnalyzer = new WordFrequencyAnalyzerImpl(regexProvider);

        int wordFrequency = wordFrequencyAnalyzer.calculateHighestFrequency(text);

        assertThat(wordFrequency).isEqualTo(expectedFrequency);
    }

    // ========== Parameterized Tests for calculateFrequencyForWord ==========

    @ParameterizedTest(name = "[{index}] {4}: pattern={0}, word={2}, expected={3}")
    @MethodSource("provideRegexPatternsForFrequencyForWord")
    @DisplayName("calculateFrequencyForWord with different regex patterns")
    void testCalculateFrequencyForWord_withDifferentPatterns(String pattern, String text, String word, int expectedFrequency, String description) {
        Mockito.when(regexProvider.getWordPattern()).thenReturn(pattern);
        wordFrequencyAnalyzer = new WordFrequencyAnalyzerImpl(regexProvider);

        int wordFrequency = wordFrequencyAnalyzer.calculateFrequencyForWord(text, word);

        assertThat(wordFrequency).isEqualTo(expectedFrequency);
    }

    // ========== Parameterized Tests for calculateMostFrequentNWords ==========

    @ParameterizedTest(name = "[{index}] {3}: pattern={0}, topCount={2}")
    @MethodSource("provideRegexPatternsForMostFrequentNWords")
    @DisplayName("calculateMostFrequentNWords with different regex patterns")
    void testCalculateMostFrequentNWords_withDifferentPatterns(String pattern, String text, int n, String description) {
        Mockito.when(regexProvider.getWordPattern()).thenReturn(pattern);
        wordFrequencyAnalyzer = new WordFrequencyAnalyzerImpl(regexProvider);

        List<WordFrequency> wordFrequency = wordFrequencyAnalyzer.calculateMostFrequentNWords(text, n);

        assertThat(wordFrequency).hasSizeGreaterThanOrEqualTo(1);
        assertThat(wordFrequency.size()).isLessThanOrEqualTo(n);
    }

    // ========== calculateHighestFrequency Tests ==========

    @Test
    void testCalculateHighestFrequency_ignoresCase() {

        String text = "The Pin ball has a pin and a PIN.";
        int expectedFrequency = 3;
        int wordFrequency = wordFrequencyAnalyzer.calculateHighestFrequency(text);

        assertThat(wordFrequency).isEqualTo(expectedFrequency);
    }

    @Test
    void testCalculateHighestFrequency_multipleWordsSameFrequency() {

        String text = "The pin ball has a pin and the ball.";
        int expectedFrequency = 2;
        int wordFrequency = wordFrequencyAnalyzer.calculateHighestFrequency(text);

        assertThat(wordFrequency).isEqualTo(expectedFrequency);
    }

    @Test
    void testCalculateHighestFrequency_wordsSeparatedBySpecialCharacters() {

        String text = "The Pin-ball has a pin.";
        int expectedFrequency = 2;
        int wordFrequency = wordFrequencyAnalyzer.calculateHighestFrequency(text);

        assertThat(wordFrequency).isEqualTo(expectedFrequency);
    }

    @Test
    void testCalculateHighestFrequency_wordsSeparatedByDigits() {

        String text = "The Pin8ball has a pin.";
        int expectedFrequency = 2;
        int wordFrequency = wordFrequencyAnalyzer.calculateHighestFrequency(text);

        assertThat(wordFrequency).isEqualTo(expectedFrequency);
    }

    @Test
    void testCalculateHighestFrequency_doesNotCountSubWords() {

        String text = "The Spin ball has a pin.";
        int expectedFrequency = 1;
        int wordFrequency = wordFrequencyAnalyzer.calculateHighestFrequency(text);

        assertThat(wordFrequency).isEqualTo(expectedFrequency);
    }

    @Test
    void testCalculateHighestFrequency_doesNotCountSpecialCharactersSeparatingWords() {
        String text = "The Pin ball-park has a pin-ball that is yellow-stripped";
        int expectedFrequency = 2;
        int wordFrequency = wordFrequencyAnalyzer.calculateHighestFrequency(text);
        assertThat(wordFrequency).isEqualTo(expectedFrequency);
    }


    // ========== calculateFrequencyForWord Tests ==========

    @Test
    void testCalculateFrequencyForWord_ignoresCase() {
        String text = "The Pin ball has a pin and a PIN.";
        String word = "pin";
        int expectedFrequency = 3;
        int wordFrequency = wordFrequencyAnalyzer.calculateFrequencyForWord(text, word);

        assertThat(wordFrequency).isEqualTo(expectedFrequency);
    }

    @Test
    void testCalculateFrequencyForWord_wordNotInText() {
        String text = "The Pin-ball has a pin.";
        String word = "pot";
        int expectedFrequency = 0;
        int wordFrequency = wordFrequencyAnalyzer.calculateFrequencyForWord(text, word);

        assertThat(wordFrequency).isEqualTo(expectedFrequency);
    }

    @Test
    void testCalculateFrequencyForWord_doesNotCountSubWords() {
        String text = "The Spin ball has a pin.";
        String word = "pin";
        int expectedFrequency = 1;
        int wordFrequency = wordFrequencyAnalyzer.calculateFrequencyForWord(text, word);

        assertThat(wordFrequency).isEqualTo(expectedFrequency);
    }

    @Test
    void testCalculateFrequencyForWord_wordSeparatedBySpecialCharacter() {
        String text = "The Pin-ball has a pin.";
        String word = "pin";
        int expectedFrequency = 2;
        int wordFrequency = wordFrequencyAnalyzer.calculateFrequencyForWord(text, word);
        assertThat(wordFrequency).isEqualTo(expectedFrequency);
    }

    // ========== calculateMostFrequentNWords Tests ==========

    @Test
    void testCalculateMostFrequentNWords_returnsCorrectFrequenciesAndOrder() {
        String text = "björn pin-Ball has a pin and björn PIN. björn Ball is red. björn Ball is round.";
        int n = 3;

        List<WordFrequency> wordFrequency = wordFrequencyAnalyzer.calculateMostFrequentNWords(text, n);

        assertThat(wordFrequency).hasSize(3);
        assertThat(wordFrequency.get(0).getWord()).isEqualTo("björn");
        assertThat(wordFrequency.get(0).getFrequency()).isEqualTo(4);
        assertThat(wordFrequency.get(1).getWord()).isEqualTo("ball");
        assertThat(wordFrequency.get(1).getFrequency()).isEqualTo(3);
        assertThat(wordFrequency.get(2).getWord()).isEqualTo("pin");
        assertThat(wordFrequency.get(2).getFrequency()).isEqualTo(3);

    }

    @Test
    void testCalculateMostFrequentNWords_textHasLessThanNWords() {
        String text = "Spin the ball .";
        int n = 4;

        List<WordFrequency> wordFrequency = wordFrequencyAnalyzer.calculateMostFrequentNWords(text, n);

        assertThat(wordFrequency).hasSize(3);
    }

    @Test
    void testCalculateMostFrequentNWords_handlesTiesAlphabetically() {
        String text = "The cat walks over the staircase";
        int n = 3;

        List<WordFrequency> wordFrequency = wordFrequencyAnalyzer.calculateMostFrequentNWords(text, n);

        assertThat(wordFrequency).hasSize(3);
        assertThat(wordFrequency.get(0).getWord()).isEqualTo("the");
        assertThat(wordFrequency.get(0).getFrequency()).isEqualTo(2);
        assertThat(wordFrequency.get(1).getWord()).isEqualTo("cat");
        assertThat(wordFrequency.get(1).getFrequency()).isEqualTo(1);
        assertThat(wordFrequency.get(2).getWord()).isEqualTo("over");
        assertThat(wordFrequency.get(2).getFrequency()).isEqualTo(1);
    }

    @Test
    void testCalculateMostFrequentNWords_sameNumberOfFrequencies() {
        String text = "Pitch the ball towards the ball pitch";
        int n = 2;

        List<WordFrequency> wordFrequency = wordFrequencyAnalyzer.calculateMostFrequentNWords(text, n);

        assertThat(wordFrequency).hasSize(2);
        assertThat(wordFrequency.get(0).getWord()).isEqualTo("ball");
        assertThat(wordFrequency.get(0).getFrequency()).isEqualTo(2);
        assertThat(wordFrequency.get(1).getWord()).isEqualTo("pitch");
        assertThat(wordFrequency.get(1).getFrequency()).isEqualTo(2);
    }

    @Test
    void testCalculateMostFrequentNWords_topCountGreaterThanTextLength() {
        String text = "Pitch the ball towards the ball pitch";
        int n = 100;

        assertThatThrownBy(() -> wordFrequencyAnalyzer.calculateMostFrequentNWords(text, n))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("topCount cannot be greater than text length");
    }

    @Test
    void testCalculateMostFrequentNWords_handlesVeryLongTextWithMixedCharacters() {
        // Generate a large text with ~1 million words containing various characters
        StringBuilder textBuilder = new StringBuilder();
        String[] words = {"hello", "world", "test", "data", "processing", "system"};
        String[] delimiters = {" ", ", ", ". ", "! ", "? ", "; ", "\n", "\t", "123", "---", "..."};

        for (int i = 0; i < 10_000_000; i++) {
            textBuilder.append(words[i % words.length]);
            textBuilder.append(delimiters[i % delimiters.length]);
        }

        String text = textBuilder.toString();
        int n = 6;

        long startTime = System.nanoTime();
        List<WordFrequency> wordFrequency = wordFrequencyAnalyzer.calculateMostFrequentNWords(text, n);
        long durationMs = (System.nanoTime() - startTime) / 1_000_000;

        assertThat(durationMs).isLessThan(5000);
        assertThat(wordFrequency).hasSize(6);

        // Each word should appear approximately 1,000,000 / 6 times
        assertThat(wordFrequency.getFirst().getFrequency()).isGreaterThan(150_000);
        // Verify all expected words are present
        assertThat(wordFrequency)
                .extracting(WordFrequency::getWord)
                .containsExactlyInAnyOrder("hello", "world", "test", "data", "processing", "system");
    }


    @Test
    void testCalculateMostFrequentNWords_largeTextWithSameFrequencyAndNonWordCharactersReturnedAlphabetically() {
        // Generate large text where all words appear exactly the same number of times
        StringBuilder textBuilder = new StringBuilder();
        String[] words = {"zebra", "apple", "mango", "banana", "cherry", "date", "elderberry", "fig"};
        String[] delimiters = {" ", ", ", "... ", "! ", "? ", "; ", "\n", "\t", "---", "123", "!!!"};
        int repetitionsPerWord = 50_000; // Each word appears 50k times

        // Add each word the same number of times with various delimiters
        for (int i = 0; i < repetitionsPerWord; i++) {
            for (String word : words) {
                textBuilder.append(word).append(delimiters[i % delimiters.length]);
            }
        }

        String text = textBuilder.toString();
        int n = 8;

        long startTime = System.nanoTime();
        List<WordFrequency> wordFrequency = wordFrequencyAnalyzer.calculateMostFrequentNWords(text, n);
        long durationMs = (System.nanoTime() - startTime) / 1_000_000;

        assertThat(durationMs).isLessThan(5000);
        assertThat(wordFrequency).hasSize(8);

        // All words appear exactly 50,000 times, so they should be sorted alphabetically
        assertThat(wordFrequency)
                .extracting(WordFrequency::getWord)
                .containsExactly("apple", "banana", "cherry", "date", "elderberry", "fig", "mango", "zebra");

        // Verify all frequencies are equal
        assertThat(wordFrequency)
                .extracting(WordFrequency::getFrequency)
                .containsOnly(50_000);
    }

    @Test
    @DisplayName("Swedish letters (å, ä, ö)")
    void testSwedishLetters() {
        String text = "Björn åker till sjön. Björn träffar Åsa vid sjön. Björn och Åsa simmar.";

        List<WordFrequency> result = wordFrequencyAnalyzer.calculateMostFrequentNWords(text, 10);

        assertThat(result).hasSizeGreaterThan(0);

        // Verify ö is recognized
        int björnFrequency = wordFrequencyAnalyzer.calculateFrequencyForWord(text, "björn");
        assertThat(björnFrequency).isEqualTo(3);

        // Verify å is recognized
        int åsaFrequency = wordFrequencyAnalyzer.calculateFrequencyForWord(text, "åsa");
        assertThat(åsaFrequency).isEqualTo(2);

        // Verify ö in different word
        int sjönFrequency = wordFrequencyAnalyzer.calculateFrequencyForWord(text, "sjön");
        assertThat(sjönFrequency).isEqualTo(2);
    }
}
