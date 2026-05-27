package com.zebvo.scraper.repository;

import com.zebvo.scraper.model.SocialPost;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SocialPostRepository extends JpaRepository<SocialPost, Long>, JpaSpecificationExecutor<SocialPost> {
    Optional<SocialPost> findByExternalId(String externalId);

    long countByCreatedAtAfter(Instant createdAt);
}
