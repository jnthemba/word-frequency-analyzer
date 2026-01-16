package com.anva.tech.word_frequency_analyzer.controller;

import com.anva.tech.word_frequency_analyzer.domain.WordFrequency;
import com.anva.tech.word_frequency_analyzer.domain.request.HighestFrequencyRequest;
import com.anva.tech.word_frequency_analyzer.domain.request.MostFrequentRequest;
import com.anva.tech.word_frequency_analyzer.domain.request.WordFrequencyRequest;
import com.anva.tech.word_frequency_analyzer.domain.response.ApiResponse;
import com.anva.tech.word_frequency_analyzer.domain.response.ErrorResponse;
import com.anva.tech.word_frequency_analyzer.service.WordFrequencyAnalyzer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Word frequency", description = "Analyze words and return frequencies")
public class WordFrequencyAnalyzerController {

    private final WordFrequencyAnalyzer analyzer;

    @PostMapping("/highest")
    @Operation(summary = "Get highest frequency", description = "Return the highest frequency of any word in the provided text")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successfully retrieved highest frequency",
                    content = @Content(schema = @Schema(implementation = com.anva.tech.word_frequency_analyzer.domain.response.ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request - validation error or malformed JSON",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<ApiResponse<Integer>> getHighestFrequency(
           @Valid @RequestBody HighestFrequencyRequest request) {
        int frequency = analyzer.calculateHighestFrequency(request.text());
        return ResponseEntity.ok(new ApiResponse<>(frequency));
    }

    @PostMapping("/word")
    @Operation(summary = "Get word frequency", description = "Return the frequency of a specific word in the provided text")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successfully retrieved word frequency",
                    content = @Content(schema = @Schema(implementation = com.anva.tech.word_frequency_analyzer.domain.response.ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request - validation error or malformed JSON",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<ApiResponse<Integer>> getWordFrequency(
            @Valid @RequestBody WordFrequencyRequest request) {

        int frequency = analyzer.calculateFrequencyForWord(request.text(), request.word());
        return ResponseEntity.ok(new ApiResponse<>(frequency));
    }


    @PostMapping("/top-words")
    @Operation(summary = "Get most frequent N words", description = "Return the top N most frequently occurring words in the provided text. The value of N (topCount) must not exceed text length.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successfully retrieved top N most frequent words",
                    content = @Content(schema = @Schema(implementation = com.anva.tech.word_frequency_analyzer.domain.response.ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request - validation error, malformed JSON, or N exceeds text length",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.BadRequestError.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.InternalServerError.class)))
    })
    public ResponseEntity<ApiResponse<List<WordFrequency>>> getMostFrequentWords(
            @Valid @RequestBody MostFrequentRequest request) {

        List<WordFrequency> topWordFrequencies = analyzer.calculateMostFrequentNWords(request.text(), request.topCount());
        return ResponseEntity.ok(new ApiResponse<>(topWordFrequencies));
    }
}
