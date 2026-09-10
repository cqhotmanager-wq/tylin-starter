package com.chunyuw.eventbus.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Spring 进程内事件配置属性。
 *
 * @author reagan
 * @since 1.0.0
 */
@ConfigurationProperties(prefix = "app.eventbus")
public class EventBusProperties {

    private boolean enabled = true;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
