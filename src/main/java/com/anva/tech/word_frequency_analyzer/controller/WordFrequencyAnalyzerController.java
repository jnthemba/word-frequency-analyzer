package com.anva.tech.word_frequency_analyzer.controller;

import com.anva.tech.word_frequency_analyzer.domain.WordFrequency;
import com.anva.tech.word_frequency_analyzer.domain.request.HighestFrequencyRequest;
import com.anva.tech.word_frequency_analyzer.domain.request.MostFrequentRequest;
import com.anva.tech.word_frequency_analyzer.domain.request.WordFrequencyRequest;
import com.anva.tech.word_frequency_analyzer.domain.response.ApiResponse;
import com.anva.tech.word_frequency_analyzer.service.WordFrequencyAnalyzer;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/word-frequency")
@RequiredArgsConstructor
public class WordFrequencyAnalyzerController {

    private final WordFrequencyAnalyzer analyzer;

    @PostMapping("/highest")
    public ResponseEntity<ApiResponse<Integer>> getHighestFrequency(
           @Valid @RequestBody HighestFrequencyRequest request) {
        int frequency = analyzer.calculateHighestFrequency(request.text());
        return ResponseEntity.ok(new ApiResponse<>(frequency));
    }

    @PostMapping("/word")
    public ResponseEntity<ApiResponse<Integer>>getWordFrequency(
            @Valid @RequestBody WordFrequencyRequest request) {

        int frequency = analyzer.calculateFrequencyForWord(request.text(), request.word());
        return ResponseEntity.ok(new ApiResponse<>(frequency));
    }


    @PostMapping("/top-words")
    public ResponseEntity<ApiResponse<List<WordFrequency>>> getMostFrequentWords(
            @Valid @RequestBody MostFrequentRequest request) {

        List<WordFrequency> topWordFrequencies = analyzer.calculateMostFrequentNWords(request.text(), request.topCount());
        return ResponseEntity.ok(new ApiResponse<>(topWordFrequencies));
    }
}
