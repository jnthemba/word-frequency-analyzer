package com.anva.tech.word_frequency_analyzer.service;

import com.anva.tech.word_frequency_analyzer.domain.WordFrequency;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WordFrequencyAnalyzerImpl implements WordFrequencyAnalyzer{
    @Override
    public int calculateHighestFrequency(String text) {
        return 0;
    }

    @Override
    public int calculateFrequencyForWord(String text, String word) {
        return 0;
    }

    @Override
    public List<WordFrequency> calculateMostFrequentNWords(String text, int n) {
        return List.of();
    }
}
