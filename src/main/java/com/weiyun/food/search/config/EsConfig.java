package com.weiyun.food.search.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/** ES REST 客户端：用 Spring 6 的 RestClient 直连，兼容 ES 7.x。 */
@Configuration
@RequiredArgsConstructor
public class EsConfig {

    private final SearchProperties properties;

    @Bean
    public RestClient esRestClient() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(properties.getEs().getConnectTimeoutMs());
        factory.setReadTimeout(properties.getEs().getReadTimeoutMs());
        return RestClient.builder()
                .baseUrl(properties.getEs().getUris())
                .requestFactory(factory)
                .build();
    }
}
