package com.example.match;

import com.example.match.api.MatchApi;
import com.example.match.invoker.ApiClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(MatchProperties.class)
@ConditionalOnProperty("app.match.base-url")
public class MatchConfig {

    @Autowired
    private MatchProperties props;

    @Bean
    @ConditionalOnMissingBean(name = "matchApiClient")
    public ApiClient matchApiClient() {
        return new ApiClient().setBasePath(props.baseUrl());
    }

    @Bean
    @ConditionalOnMissingBean
    public MatchApi matchApi(ApiClient matchApiClient) {
        return new MatchApi(matchApiClient);
    }

    @Bean
    @ConditionalOnMissingBean
    public MatchClient matchClient(MatchApi matchApi) {
        return new MatchClientImpl(matchApi);
    }
}
