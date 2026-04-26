package com.teamvox.teamvoxclient.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@ComponentScan(basePackages = "com.teamvox.teamvoxclient")
public class WebConfig {

    @Value("${app.mainService}")
    private String url;

    @Bean
    public RestClient restClient() {
        return RestClient.create(url);
    }

}
