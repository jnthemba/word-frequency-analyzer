package com.anva.tech.word_frequency_analyzer.domain.response;

public record ApiResponse<T>(
        T data,
        String message
) {
    public ApiResponse(T data) {
        this(data, "Success");
    }
}
