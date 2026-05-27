package com.zebvo.scraper.dto;

import java.util.List;

public record ClusterResponse(
        String clusterId,
        String label,
        int postCount,
        int totalEngagement,
        List<PostResponse> posts
) {
}
