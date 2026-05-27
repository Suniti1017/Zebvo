package com.zebvo.scraper.service;

import com.zebvo.scraper.model.Platform;
import com.zebvo.scraper.model.SocialPost;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class MockCollectorService {
    public List<SocialPost> fetchPassportPostsFromLast24Hours() {
        Instant now = Instant.now();
        List<RawPost> rawPosts = List.of(
                new RawPost(Platform.TWITTER_X, "x-101", "passport_help", "Tatkal slot opened in Delhi", "Tatkal passport appointment slots opened briefly in Delhi today. People report the payment page is slow but confirmations are arriving after retry.", "India", "en", 920, now.minus(45, ChronoUnit.MINUTES), "https://x.example/posts/101"),
                new RawPost(Platform.REDDIT, "rd-201", "u/travelready", "Renewal timeline", "My passport renewal moved from police verification to print in two days. Smooth experience after uploading address proof and old passport scans.", "India", "en", 340, now.minus(3, ChronoUnit.HOURS), "https://reddit.example/r/passport/201"),
                new RawPost(Platform.YOUTUBE, "yt-301", "VisaDesk", "Passport renewal documents", "New explainer video covers passport renewal documents, appointment booking, and common mistakes that delay application verification.", "United States", "en", 730, now.minus(5, ChronoUnit.HOURS), "https://youtube.example/watch?v=301"),
                new RawPost(Platform.TWITTER_X, "x-102", "consular_watch", "Fake passport agents", "Scam alert: fake agents are sharing guaranteed passport appointment payment links. Use only official government portals and report fraud immediately.", "India", "en", 1290, now.minus(6, ChronoUnit.HOURS), "https://x.example/posts/102"),
                new RawPost(Platform.NEWS, "nw-401", "Daily Bulletin", "Passport office advisory", "Government advisory says regional passport offices will add extra appointment counters this week due to high seasonal travel demand.", "India", "en", 860, now.minus(8, ChronoUnit.HOURS), "https://news.example/passport-advisory"),
                new RawPost(Platform.REDDIT, "rd-202", "u/airportpanic", "Travel issue at immigration", "Boarding was delayed because my renewed passport number was not updated in the visa record. Airline staff helped after consulate confirmation.", "United Kingdom", "en", 210, now.minus(12, ChronoUnit.HOURS), "https://reddit.example/r/travel/202"),
                new RawPost(Platform.TWITTER_X, "x-103", "maria_docs", "Cita para pasaporte", "La cita para pasaporte fue reprogramada y el portal oficial envio confirmacion. El proceso fue lento pero finalmente aprobado.", "Mexico", "es", 180, now.minus(15, ChronoUnit.HOURS), "https://x.example/posts/103"),
                new RawPost(Platform.YOUTUBE, "yt-302", "TravelLegal", "Visa stamping and passport validity", "Visa applicants should check passport validity before embassy appointments. Several rejected cases involved passports expiring within six months.", "Canada", "en", 610, now.minus(18, ChronoUnit.HOURS), "https://youtube.example/watch?v=302"),
                new RawPost(Platform.REDDIT, "rd-203", "u/noise", "asdf qqqqqq", "zzzzzz qqqqqq xxxxx click here guaranteed passport visa winner", "India", "en", 4, now.minus(20, ChronoUnit.HOURS), "https://reddit.example/r/spam/203"),
                new RawPost(Platform.TWITTER_X, "x-104", "slot_tracker", "Appointment demand update", "Passport appointment demand remains high in Mumbai and Pune. Users report better availability shortly after midnight refresh.", "India", "en", 480, now.minus(22, ChronoUnit.HOURS), "https://x.example/posts/104")
        );

        List<SocialPost> posts = new ArrayList<>();
        for (RawPost raw : rawPosts) {
            SocialPost post = new SocialPost();
            post.setPlatform(raw.platform());
            post.setExternalId(raw.externalId());
            post.setAuthor(raw.author());
            post.setTitle(raw.title());
            post.setContent(raw.content());
            post.setCountry(raw.country());
            post.setLanguage(raw.language());
            post.setEngagementScore(raw.engagementScore());
            post.setCreatedAt(raw.createdAt());
            post.setSourceUrl(raw.sourceUrl());
            posts.add(post);
        }
        return posts;
    }

    private record RawPost(
            Platform platform,
            String externalId,
            String author,
            String title,
            String content,
            String country,
            String language,
            int engagementScore,
            Instant createdAt,
            String sourceUrl
    ) {
    }
}
