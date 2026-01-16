package com.anva.tech.word_frequency_analyzer.config;


import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "word.analyzer")
@Getter
@Setter
public class RegexProvider {

    /**
     * Regex pattern to identify words in the text.
     * default [a-zA-Z]+ matches any kind of word, however only limiting to English alphabets.
     * this can be customized via application properties.
     */
    private String wordPattern = "[a-zA-Z]+";
}