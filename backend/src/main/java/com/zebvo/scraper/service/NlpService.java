package com.zebvo.scraper.service;

import com.zebvo.scraper.model.PostCategory;
import com.zebvo.scraper.model.Sentiment;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class NlpService {
    private static final Map<PostCategory, Set<String>> CATEGORY_KEYWORDS = Map.of(
            PostCategory.APPLICATION, Set.of("apply", "application", "new passport", "form", "documents"),
            PostCategory.RENEWAL, Set.of("renew", "renewal", "expired", "expiry"),
            PostCategory.APPOINTMENT, Set.of("appointment", "slot", "schedule", "reschedule"),
            PostCategory.TATKAL, Set.of("tatkal", "urgent", "express"),
            PostCategory.VISA, Set.of("visa", "embassy", "consulate"),
            PostCategory.TRAVEL_ISSUES, Set.of("travel", "flight", "airport", "boarding", "immigration"),
            PostCategory.GOVERNMENT_ANNOUNCEMENTS, Set.of("ministry", "government", "official", "advisory"),
            PostCategory.SCAMS, Set.of("scam", "fraud", "agent", "fake", "payment link"),
            PostCategory.NEWS, Set.of("news", "reported", "update", "headline"),
            PostCategory.PERSONAL_EXPERIENCES, Set.of("my passport", "experience", "visited", "finally")
    );

    public PostCategory categorize(String text) {
        String normalized = normalize(text);
        if (normalized.contains("tatkal")) {
            return PostCategory.TATKAL;
        }
        return CATEGORY_KEYWORDS.entrySet().stream()
                .max((left, right) -> Integer.compare(score(normalized, left.getValue()), score(normalized, right.getValue())))
                .filter(entry -> score(normalized, entry.getValue()) > 0)
                .map(Map.Entry::getKey)
                .orElse(PostCategory.PERSONAL_EXPERIENCES);
    }

    public String summarize(String text) {
        String[] words = text.replaceAll("\\s+", " ").trim().split(" ");
        if (words.length <= 30) {
            return text.trim();
        }
        return Arrays.stream(words).limit(30).collect(Collectors.joining(" ")) + "...";
    }

    public boolean isSpamOrGibberish(String text) {
        String normalized = normalize(text);
        long letters = normalized.chars().filter(Character::isLetter).count();
        long vowels = normalized.chars().filter(ch -> "aeiou".indexOf(ch) >= 0).count();
        boolean hasPassportContext = normalized.contains("passport") || normalized.contains("visa") || normalized.contains("tatkal");
        boolean tooManyRepeats = normalized.matches(".*(.)\\1{5,}.*");
        boolean linkFarm = normalized.contains("click here") && normalized.contains("guaranteed");
        return text.length() < 20 || letters < 10 || (vowels == 0 && letters > 15) || tooManyRepeats || linkFarm || !hasPassportContext;
    }

    public Sentiment sentiment(String text) {
        String normalized = normalize(text);
        int positive = score(normalized, Set.of("approved", "smooth", "helpful", "finally", "resolved", "easy", "thanks"));
        int negative = score(normalized, Set.of("delayed", "stuck", "scam", "fraud", "rejected", "problem", "cancelled", "angry"));
        if (positive > negative) {
            return Sentiment.POSITIVE;
        }
        if (negative > positive) {
            return Sentiment.NEGATIVE;
        }
        return Sentiment.NEUTRAL;
    }

    public String clusterId(String text, PostCategory category, String country) {
        Set<String> tokens = Arrays.stream(normalize(text).split("\\W+"))
                .filter(token -> token.length() > 4)
                .filter(token -> !Set.of("passport", "application", "people", "today").contains(token))
                .limit(3)
                .collect(Collectors.toSet());
        String signature = tokens.isEmpty() ? category.name() : String.join("-", tokens);
        return country.toLowerCase(Locale.ROOT) + "-" + category.name().toLowerCase(Locale.ROOT) + "-" + Math.abs(signature.hashCode() % 1000);
    }

    private int score(String normalized, Set<String> keywords) {
        return (int) keywords.stream().filter(normalized::contains).count();
    }

    private String normalize(String text) {
        return text == null ? "" : text.toLowerCase(Locale.ROOT);
    }
}
