package com.zebvo.scraper.dto;

public record TranslationResponse(
        Long postId,
        String targetLanguage,
        String translatedTitle,
        String translatedContent,
        boolean mocked
) {
}
