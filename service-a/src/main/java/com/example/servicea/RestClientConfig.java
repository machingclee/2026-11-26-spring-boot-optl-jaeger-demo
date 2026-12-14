package com.example.servicea;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration(proxyBeanMethods = false)
class RestClientConfig {

    @Bean
    RestClient reportClient(RestClient.Builder builder, @Value("${service.b.base-url}") String baseUrl) {
        return builder.baseUrl(baseUrl).build();
    }
}
