package com.zebvo.scraper.dto;

public record IngestionResponse(
        int fetched,
        int stored,
        int spamFiltered
) {
}
