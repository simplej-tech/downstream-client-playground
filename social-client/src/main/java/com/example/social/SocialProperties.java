package com.example.social;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.social")
public record SocialProperties(String baseUrl) {}
