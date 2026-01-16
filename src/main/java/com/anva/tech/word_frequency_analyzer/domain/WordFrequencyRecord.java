package com.anva.tech.word_frequency_analyzer.domain;

public record WordFrequencyRecord(String word, int frequency) implements WordFrequency {
    @Override
    public String getWord() {
        return word;
    }

    @Override
    public int getFrequency() {
        return frequency;
    }
}
