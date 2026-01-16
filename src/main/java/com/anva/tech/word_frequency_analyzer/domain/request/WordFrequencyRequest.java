package com.anva.tech.word_frequency_analyzer.domain.request;

import jakarta.validation.constraints.NotBlank;

public record WordFrequencyRequest(
        @NotBlank(message = "Text cannot be blank")
        String text,

        @NotBlank(message = "Word cannot be blank")
        String word
) {
}
