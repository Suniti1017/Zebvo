package com.zebvo.scraper.controller;

import com.zebvo.scraper.dto.TranslationRequest;
import com.zebvo.scraper.dto.TranslationResponse;
import com.zebvo.scraper.service.TranslationService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/translation")
public class TranslationController {
    private final TranslationService translationService;

    public TranslationController(TranslationService translationService) {
        this.translationService = translationService;
    }

    @GetMapping("/languages")
    public Map<String, String> languages() {
        return translationService.supportedLanguages();
    }

    @PostMapping
    public TranslationResponse translate(@Valid @RequestBody TranslationRequest request) {
        return translationService.translate(request.postId(), request.targetLanguage());
    }
}
