package com.zebvo.scraper.service;

import com.zebvo.scraper.dto.ClusterResponse;
import com.zebvo.scraper.dto.IngestionResponse;
import com.zebvo.scraper.dto.PostResponse;
import com.zebvo.scraper.exception.ResourceNotFoundException;
import com.zebvo.scraper.model.Platform;
import com.zebvo.scraper.model.PostCategory;
import com.zebvo.scraper.model.Sentiment;
import com.zebvo.scraper.model.SocialPost;
import com.zebvo.scraper.repository.SocialPostRepository;
import jakarta.persistence.criteria.Predicate;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostService {
    private static final Logger log = LoggerFactory.getLogger(PostService.class);

    private final SocialPostRepository repository;
    private final MockCollectorService collectorService;
    private final NlpService nlpService;
    private final PostMapper mapper;
    private final SimpMessagingTemplate messagingTemplate;

    public PostService(
            SocialPostRepository repository,
            MockCollectorService collectorService,
            NlpService nlpService,
            PostMapper mapper,
            SimpMessagingTemplate messagingTemplate
    ) {
        this.repository = repository;
        this.collectorService = collectorService;
        this.nlpService = nlpService;
        this.mapper = mapper;
        this.messagingTemplate = messagingTemplate;
    }

    @Transactional
    @CacheEvict(value = "posts", allEntries = true)
    public IngestionResponse ingestLatest() {
        List<SocialPost> fetched = collectorService.fetchPassportPostsFromLast24Hours();
        int stored = 0;
        int spam = 0;
        for (SocialPost post : fetched) {
            if (repository.findByExternalId(post.getExternalId()).isPresent()) {
                continue;
            }
            String text = post.getTitle() + " " + post.getContent();
            post.setSpam(nlpService.isSpamOrGibberish(text));
            if (post.isSpam()) {
                spam++;
                continue;
            }
            PostCategory category = nlpService.categorize(text);
            post.setCategory(category);
            post.setSummary(nlpService.summarize(post.getContent()));
            post.setSentiment(nlpService.sentiment(text));
            post.setClusterId(nlpService.clusterId(text, category, post.getCountry()));
            repository.save(post);
            stored++;
        }
        IngestionResponse response = new IngestionResponse(fetched.size(), stored, spam);
        log.info("Ingested posts: fetched={}, stored={}, spamFiltered={}", response.fetched(), response.stored(), response.spamFiltered());
        messagingTemplate.convertAndSend("/topic/posts", response);
        return response;
    }

    @Transactional(readOnly = true)
    @Cacheable("posts")
    public List<PostResponse> search(
            Platform platform,
            String country,
            String language,
            PostCategory category,
            Sentiment sentiment,
            Instant from,
            Instant to,
            Integer minEngagement,
            String query,
            String sort
    ) {
        Specification<SocialPost> specification = buildSpecification(platform, country, language, category, sentiment, from, to, minEngagement, query);
        return repository.findAll(specification, resolveSort(sort)).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SocialPost getEntity(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Post not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<ClusterResponse> clusters(
            Platform platform,
            String country,
            String language,
            PostCategory category,
            Sentiment sentiment,
            Instant from,
            Instant to,
            Integer minEngagement,
            String query
    ) {
        List<PostResponse> posts = search(platform, country, language, category, sentiment, from, to, minEngagement, query, "relevance");
        Map<String, List<PostResponse>> grouped = posts.stream().collect(Collectors.groupingBy(PostResponse::clusterId));
        return grouped.entrySet().stream()
                .map(entry -> {
                    List<PostResponse> clusterPosts = entry.getValue();
                    int engagement = clusterPosts.stream().mapToInt(PostResponse::engagementScore).sum();
                    String label = clusterPosts.stream()
                            .max(Comparator.comparingInt(PostResponse::engagementScore))
                            .map(PostResponse::title)
                            .orElse(entry.getKey());
                    return new ClusterResponse(entry.getKey(), label, clusterPosts.size(), engagement, clusterPosts);
                })
                .sorted(Comparator.comparingInt(ClusterResponse::totalEngagement).reversed())
                .toList();
    }

    @Transactional
    public void seedIfEmpty() {
        if (repository.countByCreatedAtAfter(Instant.now().minus(24, ChronoUnit.HOURS)) == 0) {
            ingestLatest();
        }
    }

    private Specification<SocialPost> buildSpecification(
            Platform platform,
            String country,
            String language,
            PostCategory category,
            Sentiment sentiment,
            Instant from,
            Instant to,
            Integer minEngagement,
            String query
    ) {
        return (root, criteriaQuery, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(builder.isFalse(root.get("spam")));
            predicates.add(builder.greaterThanOrEqualTo(root.get("createdAt"), from != null ? from : Instant.now().minus(24, ChronoUnit.HOURS)));
            if (to != null) {
                predicates.add(builder.lessThanOrEqualTo(root.get("createdAt"), to));
            }
            if (platform != null) {
                predicates.add(builder.equal(root.get("platform"), platform));
            }
            if (category != null) {
                predicates.add(builder.equal(root.get("category"), category));
            }
            if (sentiment != null) {
                predicates.add(builder.equal(root.get("sentiment"), sentiment));
            }
            if (country != null && !country.isBlank()) {
                predicates.add(builder.equal(builder.lower(root.get("country")), country.toLowerCase(Locale.ROOT)));
            }
            if (language != null && !language.isBlank()) {
                predicates.add(builder.equal(builder.lower(root.get("language")), language.toLowerCase(Locale.ROOT)));
            }
            if (minEngagement != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("engagementScore"), minEngagement));
            }
            if (query != null && !query.isBlank()) {
                String pattern = "%" + query.toLowerCase(Locale.ROOT) + "%";
                predicates.add(builder.or(
                        builder.like(builder.lower(root.get("title")), pattern),
                        builder.like(builder.lower(root.get("content")), pattern),
                        builder.like(builder.lower(root.get("summary")), pattern)
                ));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }

    private Sort resolveSort(String sort) {
        if ("engagement".equalsIgnoreCase(sort)) {
            return Sort.by(Sort.Direction.DESC, "engagementScore");
        }
        if ("relevance".equalsIgnoreCase(sort)) {
            return Sort.by(Sort.Direction.DESC, "engagementScore").and(Sort.by(Sort.Direction.DESC, "createdAt"));
        }
        return Sort.by(Sort.Direction.DESC, "createdAt");
    }
}
