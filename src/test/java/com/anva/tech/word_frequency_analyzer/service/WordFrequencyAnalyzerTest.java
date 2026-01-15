package com.anva.tech.word_frequency_analyzer.service;


import com.anva.tech.word_frequency_analyzer.domain.WordFrequency;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class WordFrequencyAnalyzerTest {

    private WordFrequencyAnalyzer wordFrequencyAnalyzer;

    @BeforeEach
    void setUp() {
        wordFrequencyAnalyzer = new WordFrequencyAnalyzerImpl();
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

        assertThat(wordFrequency).isEqualTo(1);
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
    void testCalculateMostFrequentNWords_sameNumberOfFrequencys() {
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

        List<WordFrequency> wordFrequency = wordFrequencyAnalyzer.calculateMostFrequentNWords(text, n);

        assertThat(wordFrequency).hasSize(6);
        System.out.println(wordFrequency);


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

        List<WordFrequency> wordFrequency = wordFrequencyAnalyzer.calculateMostFrequentNWords(text, n);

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
