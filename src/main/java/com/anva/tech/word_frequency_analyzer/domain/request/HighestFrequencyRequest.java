package com.anva.tech.word_frequency_analyzer.domain.request;

import jakarta.validation.constraints.NotBlank;

public record HighestFrequencyRequest(
        @NotBlank(message = "Text cannot be blank")
        String text
) {
}
