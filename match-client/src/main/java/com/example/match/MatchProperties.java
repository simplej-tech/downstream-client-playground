package com.example.match;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.match")
public record MatchProperties(String baseUrl) {}
