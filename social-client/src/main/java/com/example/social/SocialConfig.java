package com.example.social;

import com.example.social.api.SocialApi;
import com.example.social.invoker.ApiClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(SocialProperties.class)
@ConditionalOnProperty("app.social.base-url")
public class SocialConfig {

    @Autowired
    private SocialProperties props;

    @Bean
    @ConditionalOnMissingBean(name = "socialApiClient")
    public ApiClient socialApiClient() {
        return new ApiClient().setBasePath(props.baseUrl());
    }

    @Bean
    @ConditionalOnMissingBean
    public SocialApi socialApi(ApiClient socialApiClient) {
        return new SocialApi(socialApiClient);
    }

    @Bean
    @ConditionalOnMissingBean
    public SocialClient socialClient(SocialApi socialApi) {
        return new SocialClientImpl(socialApi);
    }
}
