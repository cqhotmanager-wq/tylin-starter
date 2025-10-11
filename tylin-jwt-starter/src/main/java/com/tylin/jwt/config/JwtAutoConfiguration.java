package com.tylin.jwt.config;

import com.tylin.jwt.filters.JwtAuthenticationFilter;
import com.tylin.jwt.properties.JwtProperties;
import com.tylin.jwt.util.JwtTokenProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(JwtProperties.class)
@ConditionalOnProperty(prefix = "app.jwt", name = "enabled", havingValue = "true", matchIfMissing = true)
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
