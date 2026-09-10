package com.chunyuw.mq.config;

import com.chunyuw.eventbus.core.DistributedEventPublisher;
import com.chunyuw.common.json.JSON;
import com.chunyuw.mq.broker.KafkaMqMessagePublisher;
import com.chunyuw.mq.broker.RocketMqMessagePublisher;
import com.chunyuw.mq.core.MqMessageDispatcher;
import com.chunyuw.mq.core.MqMessageEnvelope;
import com.chunyuw.mq.core.MqMessageHandler;
import com.chunyuw.mq.core.MqMessagePublisher;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.core.KafkaTemplate;

/**
 * Kafka 与 RocketMQ 消息自动配置。
 *
 * @author reagan
 * @since 1.0.0
 */
@AutoConfiguration
@EnableConfigurationProperties(MqProperties.class)
@ConditionalOnProperty(prefix = "app.mq", name = "enabled", havingValue = "true")
public class MqAutoConfiguration {

    @Bean(name = "mqKafkaTopic")
    @ConditionalOnProperty(prefix = "app.mq", name = "transport", havingValue = "kafka")
    String kafkaTopic(MqProperties properties) {
        return properties.getKafka().getTopic();
    }

    @Bean(name = "mqKafkaConsumerGroup")
    @ConditionalOnProperty(prefix = "app.mq", name = "transport", havingValue = "kafka")
    String kafkaConsumerGroup(MqProperties properties) {
        return properties.getKafka().getConsumerGroup();
    }

    @Bean
    @ConditionalOnProperty(prefix = "app.mq", name = "transport", havingValue = "kafka")
    @ConditionalOnBean(KafkaTemplate.class)
    @ConditionalOnMissingBean(MqMessagePublisher.class)
    MqMessagePublisher kafkaMessagePublisher(KafkaTemplate<String, Object> template, MqProperties properties,
                                             MqMessageDispatcher dispatcher) {
        return new KafkaMqMessagePublisher(template, properties, dispatcher);
    }

    @Bean(name = "mqRocketTopic")
    @ConditionalOnProperty(prefix = "app.mq", name = "transport", havingValue = "rocketmq")
    String rocketTopic(MqProperties properties) {
        return properties.getRocket().getTopic();
    }

    @Bean(name = "mqRocketConsumerGroup")
    @ConditionalOnProperty(prefix = "app.mq", name = "transport", havingValue = "rocketmq")
    String rocketConsumerGroup(MqProperties properties) {
        return properties.getRocket().getConsumerGroup();
    }

    @Bean
    @ConditionalOnProperty(prefix = "app.mq", name = "transport", havingValue = "rocketmq")
    @ConditionalOnBean(RocketMQTemplate.class)
    @ConditionalOnMissingBean(MqMessagePublisher.class)
    MqMessagePublisher rocketMessagePublisher(RocketMQTemplate template, MqProperties properties,
                                              MqMessageDispatcher dispatcher) {
        return new RocketMqMessagePublisher(template, properties, dispatcher);
    }

    @Bean
    @ConditionalOnMissingBean
    MqMessageDispatcher mqMessageDispatcher(java.util.List<MqMessageHandler<?>> handlers) {
        return new MqMessageDispatcher(handlers);
    }

    @Bean
    @ConditionalOnBean(MqMessagePublisher.class)
    @ConditionalOnMissingBean(DistributedEventPublisher.class)
    DistributedEventPublisher distributedEventPublisher(MqMessagePublisher publisher, MqProperties properties) {
        return event -> {
            try {
                publisher.publish(new MqMessageEnvelope<>(
                        properties.getEventbusTopic(),
                        event.getType(),
                        null,
                        JSON.marshal(event),
                        java.util.Map.of("eventType", event.getType()),
                        java.util.Map.of()
                ));
            } catch (Exception e) {
                throw new IllegalStateException("分布式事件转换为 MQ 消息失败", e);
            }
        };
    }

}
