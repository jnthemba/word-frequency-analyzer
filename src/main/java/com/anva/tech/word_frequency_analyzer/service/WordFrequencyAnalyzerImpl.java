package com.anva.tech.word_frequency_analyzer.service;

import com.anva.tech.word_frequency_analyzer.config.RegexProvider;
import com.anva.tech.word_frequency_analyzer.domain.WordFrequency;
import com.anva.tech.word_frequency_analyzer.domain.WordFrequencyRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
@RequiredArgsConstructor
public class WordFrequencyAnalyzerImpl implements WordFrequencyAnalyzer {

    private final RegexProvider properties;

    @Override
    public int calculateHighestFrequency(String text) {
        log.debug("Calculating highest frequency for text of length: {}",
                text != null ? text.length() : 0);

        Map<String, Integer> frequencies = countWordFrequencies(text);

        return frequencies.values().stream()
                .max(Integer::compareTo)
                .orElse(0);
    }

    @Override
    public int calculateFrequencyForWord(String text, String word) {
        log.debug("Calculating frequency for word '{}' in text of length: {}",
                word, text != null ? text.length() : 0);

        Map<String, Integer> frequencies = countWordFrequencies(text);
        return frequencies.getOrDefault(word.toLowerCase().trim(), 0);
    }

    @Override
    public List<WordFrequency> calculateMostFrequentNWords(String text, int topCount) {
        int textLength = text != null ? text.length() : 0;
        log.debug("Calculating top {} most frequent words for text of length: {}",
                topCount, textLength);

        if (topCount > textLength) {
            throw new IllegalArgumentException("topCount cannot be greater than text length");
        }

        Map<String, Integer> frequencies = countWordFrequencies(text);

        // Use min-heap to keep only top topCount elements
        PriorityQueue<Map.Entry<String, Integer>> minHeap = new PriorityQueue<>(
                Comparator.comparingInt(Map.Entry<String, Integer>::getValue)
                        .thenComparing(Map.Entry::getKey, Comparator.reverseOrder())
        );

        for (Map.Entry<String, Integer> entry : frequencies.entrySet()) {
            minHeap.offer(entry);
            if (minHeap.size() > topCount) {
                minHeap.poll();
            }
        }

        // Extract from heap and reverse to get descending order
        List<WordFrequency> result = new ArrayList<>(minHeap.size());
        while (!minHeap.isEmpty()) {
            Map.Entry<String, Integer> entry = minHeap.poll();
            result.add(new WordFrequencyRecord(entry.getKey(), entry.getValue()));
        }

        Collections.reverse(result);
        return result;
    }


    /**
     * Counts the frequency of each word in the text.
     *
     * @param text the input text
     * @return map of word to frequency count
     */
    private Map<String, Integer> countWordFrequencies(String text) {

        Map<String, Integer> frequencies = new HashMap<>();

        Pattern wordPattern = Pattern.compile(properties.getWordPattern());
        Matcher matcher = wordPattern.matcher(text);

        while (matcher.find()) {
            String word = matcher.group().toLowerCase();
            frequencies.merge(word, 1, Integer::sum);
        }

        log.debug("Counted {} unique words", frequencies.size());
        return frequencies;
    }

}
