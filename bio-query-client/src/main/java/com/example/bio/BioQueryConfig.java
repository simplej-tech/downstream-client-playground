package com.example.bio;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.HttpHost;
import org.elasticsearch.client.RestClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(BioQueryProperties.class)
@ConditionalOnProperty("app.bio.host")
public class BioQueryConfig {

    @Autowired
    private BioQueryProperties props;

    @Autowired
    private ObjectMapper objectMapper;

    @Bean
    @ConditionalOnMissingBean(name = "bioRestClient")
    public RestClient bioRestClient() {
        return RestClient.builder(new HttpHost(props.host(), props.port(), props.scheme())).build();
    }

    @Bean
    @ConditionalOnMissingBean
    public BioQueryClient bioQueryClient(RestClient bioRestClient) {
        return new BioQueryClientImpl(bioRestClient, objectMapper);
    }
}
