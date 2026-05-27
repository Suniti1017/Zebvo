package com.zebvo.scraper.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TranslationRequest(
        @NotNull Long postId,
        @NotBlank String targetLanguage
) {
}
