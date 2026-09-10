package com.chunyuw.eventbus.config;

import com.chunyuw.eventbus.core.EventBus;
import com.chunyuw.eventbus.core.EventDispatcher;
import com.chunyuw.eventbus.core.EventHandler;
import com.chunyuw.eventbus.core.DistributedEventPublisher;
import com.chunyuw.eventbus.core.SpringEventBus;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;

/**
 * Spring 进程内事件自动配置。
 *
 * @author reagan
 * @since 1.0.0
 */
@AutoConfiguration
@EnableConfigurationProperties(EventBusProperties.class)
public class EventBusAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "app.eventbus", name = "enabled", havingValue = "true", matchIfMissing = true)
    public EventDispatcher eventDispatcher(ApplicationContext context) {
        return new EventDispatcher(context.getBeansOfType(EventHandler.class).values().stream()
                .map(handler -> (EventHandler<?>) handler).toList());
    }

    @Bean
    @ConditionalOnMissingBean(EventBus.class)
    @ConditionalOnProperty(prefix = "app.eventbus", name = "enabled", havingValue = "true", matchIfMissing = true)
    public EventBus eventBus(ApplicationEventPublisher publisher, java.util.List<DistributedEventPublisher> distributedPublishers) {
        return new SpringEventBus(publisher, distributedPublishers);
    }
}
