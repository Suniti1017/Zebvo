package com.zebvo.scraper;

import com.zebvo.scraper.model.PostCategory;
import com.zebvo.scraper.model.Sentiment;
import com.zebvo.scraper.service.NlpService;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NlpServiceTest {
    private final NlpService nlpService = new NlpService();

    @Test
    void categorizesTatkalPosts() {
        assertThat(nlpService.categorize("urgent tatkal passport appointment slot"))
                .isEqualTo(PostCategory.TATKAL);
    }

    @Test
    void detectsNegativeSentiment() {
        assertThat(nlpService.sentiment("passport delayed and visa rejected"))
                .isEqualTo(Sentiment.NEGATIVE);
    }
}
