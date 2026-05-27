package com.zebvo.scraper.service;

import com.zebvo.scraper.dto.PostResponse;
import com.zebvo.scraper.model.SocialPost;
import org.springframework.stereotype.Component;

@Component
public class PostMapper {
    public PostResponse toResponse(SocialPost post) {
        return new PostResponse(
                post.getId(),
                post.getPlatform(),
                post.getAuthor(),
                post.getTitle(),
                post.getContent(),
                post.getSummary(),
                post.getCategory(),
                post.getSentiment(),
                post.getCountry(),
                post.getLanguage(),
                post.getEngagementScore(),
                post.getCreatedAt(),
                post.getClusterId(),
                post.getSourceUrl()
        );
    }
}
