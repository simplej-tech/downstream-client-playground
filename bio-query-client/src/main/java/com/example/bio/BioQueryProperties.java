package com.example.bio;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("app.bio")
public record BioQueryProperties(String host, Integer port, @DefaultValue("http") String scheme) {}
