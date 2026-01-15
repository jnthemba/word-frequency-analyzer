package com.anva.tech.word_frequency_analyzer.service;

import com.anva.tech.word_frequency_analyzer.domain.WordFrequency;

import java.util.List;

/**
 * Service interface for analyzing word frequencies in text.
 */
public interface WordFrequencyAnalyzer {

    /**
     * Calculates the highest frequency in the text.
     * Multiple words may have this frequency.
     *
     * @param text the input text to analyze
     * @return the highest frequency count, or 0 if text is null/empty
     */
    int calculateHighestFrequency(String text);

    /**
     * Calculates the frequency for a specific word in the text.
     * Case-insensitive matching.
     *
     * @param text the input text to analyze
     * @param word the word to find
     * @return the frequency count for the word, or 0 if not found
     */
    int calculateFrequencyForWord(String text, String word);

    /**
     * Calculates the most frequent N words in the text.
     * All words are returned in lowercase.
     * If multiple words have the same frequency, they are sorted alphabetically.
     *
     * @param text the input text to analyze
     * @param n the number of top words to return
     * @return list of WordFrequency objects, sorted by frequency (desc) then alphabetically (asc)
     */
    List<WordFrequency> calculateMostFrequentNWords(String text, int n);
}
