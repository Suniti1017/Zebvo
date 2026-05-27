CREATE DATABASE IF NOT EXISTS passport_social_dashboard;
USE passport_social_dashboard;

CREATE TABLE IF NOT EXISTS social_posts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    platform VARCHAR(40) NOT NULL,
    external_id VARCHAR(255) NOT NULL UNIQUE,
    author VARCHAR(255) NOT NULL,
    title VARCHAR(120) NOT NULL,
    content VARCHAR(4000) NOT NULL,
    summary VARCHAR(500),
    category VARCHAR(60) NOT NULL,
    sentiment VARCHAR(30) NOT NULL,
    country VARCHAR(120) NOT NULL,
    language VARCHAR(20) NOT NULL,
    engagement_score INT NOT NULL,
    created_at TIMESTAMP NOT NULL,
    spam BIT NOT NULL,
    cluster_id VARCHAR(255) NOT NULL,
    source_url VARCHAR(255),
    INDEX idx_post_platform (platform),
    INDEX idx_post_category (category),
    INDEX idx_post_created_at (created_at),
    INDEX idx_post_cluster (cluster_id)
);
