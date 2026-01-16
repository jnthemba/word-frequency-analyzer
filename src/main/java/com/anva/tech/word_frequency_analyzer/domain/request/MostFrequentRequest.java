package com.anva.tech.word_frequency_analyzer.domain.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MostFrequentRequest(
        @NotBlank(message = "Text cannot be blank")
        String text,

        @NotNull(message = "topCount cannot be null")
        @Min(value = 1, message = "topCount must be at least 1")
        Integer topCount
) {
}
