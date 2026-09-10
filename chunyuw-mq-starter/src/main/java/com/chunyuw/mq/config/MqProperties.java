package com.chunyuw.mq.config;

import jakarta.annotation.PostConstruct;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * MQ 消息配置属性。
 *
 * @author reagan
 * @since 1.0.0
 */
@ConfigurationProperties(prefix = "app.mq")
public class MqProperties {

    private final Kafka kafka = new Kafka();
    private final Rocket rocket = new Rocket();
    private boolean enabled;
    private String transport;
    private String eventbusTopic = "app.event.topic";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getTransport() {
        return transport;
    }

    public void setTransport(String transport) {
        this.transport = transport;
    }

    public Kafka getKafka() {
        return kafka;
    }

    public Rocket getRocket() {
        return rocket;
    }

    public String getEventbusTopic() {
        return eventbusTopic;
    }

    public void setEventbusTopic(String eventbusTopic) {
        this.eventbusTopic = eventbusTopic;
    }

    /**
     * 校验 MQ 传输类型，避免旧配置静默失效。
     */
    @PostConstruct
    public void validateTransport() {
        if (transport != null && !transport.isBlank()
                && !"kafka".equalsIgnoreCase(transport)
                && !"rocketmq".equalsIgnoreCase(transport)) {
            throw new IllegalStateException("不支持的 MQ 消息传输类型: " + transport + "，请使用 kafka 或 rocketmq");
        }
    }

    public static class Kafka {
        private String topic = "app.mq.topic";
        private String consumerGroup = "app-mq-consumer";

        public String getTopic() {
            return topic;
        }

        public void setTopic(String topic) {
            this.topic = topic;
        }

        public String getConsumerGroup() {
            return consumerGroup;
        }

        public void setConsumerGroup(String consumerGroup) {
            this.consumerGroup = consumerGroup;
        }
    }

    public static class Rocket {
        private String topic = "app_event_topic";
        private String consumerGroup = "app_event_consumer";
        private String tag = "*";

        public String getTopic() {
            return topic;
        }

        public void setTopic(String topic) {
            this.topic = topic;
        }

        public String getConsumerGroup() {
            return consumerGroup;
        }

        public void setConsumerGroup(String consumerGroup) {
            this.consumerGroup = consumerGroup;
        }

        public String getTag() {
            return tag;
        }

        public void setTag(String tag) {
            this.tag = tag;
        }
    }
}
