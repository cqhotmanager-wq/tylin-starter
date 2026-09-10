package com.chunyuw.jwt.config;

import com.chunyuw.jwt.filters.JwtAuthenticationFilter;
import com.chunyuw.jwt.properties.JwtProperties;
import com.chunyuw.jwt.util.JwtTokenProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class JwtAutoConfiguration {

    @Bean
    public JwtTokenProvider jwtTokenProvider(JwtProperties properties) {
        return new JwtTokenProvider(properties.getSecret(), properties.getExpiration(), properties.getRefreshExpiration());
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtTokenProvider provider) {
        return new JwtAuthenticationFilter(provider);
    }
}
