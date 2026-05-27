package com.zebvo.scraper.dto;

import com.zebvo.scraper.model.Platform;
import com.zebvo.scraper.model.PostCategory;
import com.zebvo.scraper.model.Sentiment;
import java.time.Instant;

public record PostResponse(
        Long id,
        Platform platform,
        String author,
        String title,
        String content,
        String summary,
        PostCategory category,
        Sentiment sentiment,
        String country,
        String language,
        int engagementScore,
        Instant createdAt,
        String clusterId,
        String sourceUrl
) {
}
