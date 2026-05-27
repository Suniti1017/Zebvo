package com.zebvo.scraper.controller;

import com.zebvo.scraper.dto.ClusterResponse;
import com.zebvo.scraper.dto.IngestionResponse;
import com.zebvo.scraper.dto.PostResponse;
import com.zebvo.scraper.model.Platform;
import com.zebvo.scraper.model.PostCategory;
import com.zebvo.scraper.model.Sentiment;
import com.zebvo.scraper.service.ExportService;
import com.zebvo.scraper.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import java.time.Instant;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/posts")
public class PostController {
    private final PostService postService;
    private final ExportService exportService;

    public PostController(PostService postService, ExportService exportService) {
        this.postService = postService;
        this.exportService = exportService;
    }

    @GetMapping
    @Operation(summary = "Fetch passport-related posts with filtering and sorting")
    public List<PostResponse> posts(
            @RequestParam(required = false) Platform platform,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) PostCategory category,
            @RequestParam(required = false) Sentiment sentiment,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(required = false) Integer minEngagement,
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "time") String sort
    ) {
        return postService.search(platform, country, language, category, sentiment, from, to, minEngagement, query, sort);
    }

    @GetMapping("/clusters")
    @Operation(summary = "Return clustered posts grouped by semantic signature")
    public List<ClusterResponse> clusters(
            @RequestParam(required = false) Platform platform,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) PostCategory category,
            @RequestParam(required = false) Sentiment sentiment,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(required = false) Integer minEngagement,
            @RequestParam(required = false) String query
    ) {
        return postService.clusters(platform, country, language, category, sentiment, from, to, minEngagement, query);
    }

    @PostMapping("/ingest")
    @Operation(summary = "Fetch latest mock provider posts and process them")
    public IngestionResponse ingest() {
        return postService.ingestLatest();
    }

    @GetMapping("/export")
    @Operation(summary = "Export filtered results as CSV or PDF")
    public ResponseEntity<byte[]> export(
            @RequestParam(defaultValue = "csv") String format,
            @RequestParam(required = false) Platform platform,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) PostCategory category,
            @RequestParam(required = false) Sentiment sentiment,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(required = false) Integer minEngagement,
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "time") String sort
    ) {
        List<PostResponse> posts = postService.search(platform, country, language, category, sentiment, from, to, minEngagement, query, sort);
        boolean pdf = "pdf".equalsIgnoreCase(format);
        byte[] body = pdf ? exportService.toPdf(posts) : exportService.toCsv(posts);
        MediaType mediaType = pdf ? MediaType.APPLICATION_PDF : new MediaType("text", "csv");
        String filename = "passport-posts." + (pdf ? "pdf" : "csv");
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(filename).build().toString())
                .body(body);
    }
}
