package com.tylin.eventbus.config;

import com.tylin.eventbus.broker.KafkaEventBus;
import com.tylin.eventbus.broker.RabbitEventBus;
import com.tylin.eventbus.broker.RocketEventBus;
import com.tylin.eventbus.core.EventBus;
import com.tylin.eventbus.core.EventDispatcher;
import com.tylin.eventbus.core.EventHandler;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.apache.rocketmq.spring.core.RocketMQTemplate;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 事件总线自动配置类
 * 
 * <p>Spring Boot自动配置类，负责根据配置自动创建和配置事件总线相关的Bean。
 * 支持三种消息中间件的自动配置：RabbitMQ、Kafka和RocketMQ。</p>
 * 
 * <p>该配置类的主要功能：
 * <ul>
 *   <li>自动扫描并注册EventHandler实现</li>
 *   <li>根据配置的消息中间件类型创建相应的EventBus实现</li>
 *   <li>配置消息中间件的基础设施（交换机、队列、绑定等）</li>
 *   <li>支持条件化配置，只有在启用事件总线功能时才会生效</li>
 * </ul></p>
 * 
 * <p>配置属性前缀：{@code app.eventbus}</p>
 * 
 * @author reagan
 * @since 1.0.0
 */
@Configuration
@EnableConfigurationProperties(EventBusProperties.class)
@ConditionalOnProperty(prefix = "app.eventbus", name = "enabled", havingValue = "true", matchIfMissing = true)
public class EventBusAutoConfiguration {

    /**
     * 创建事件分发器Bean
     * 
     * <p>自动扫描Spring容器中所有的EventHandler实现，并根据其支持的事件类型
     * 创建事件分发器。事件分发器负责将接收到的事件路由到相应的处理器。</p>
     * 
     * @param ctx Spring应用上下文，用于获取EventHandler Bean
     * @return 配置好的事件分发器实例
     */
    @Bean
    @ConditionalOnMissingBean
    public EventDispatcher eventDispatcher(ApplicationContext ctx) {
        Map<String, EventHandler> beans = ctx.getBeansOfType(EventHandler.class);
        List<EventHandler<?>> handlers = beans.values().stream()
                .map(e -> (EventHandler<?>) e)
                .collect(Collectors.toList());
        return new EventDispatcher(handlers);
    }

    // -------- RabbitMQ beans --------
    
    /**
     * 创建RabbitMQ事件交换机
     * 
     * <p>当配置的消息中间件类型为rabbitmq时创建。使用主题交换机模式，
     * 支持基于路由键的灵活消息路由。</p>
     * 
     * @param props 事件总线配置属性
     * @return 配置好的RabbitMQ交换机
     */
    @Bean
    @ConditionalOnProperty(prefix = "app.eventbus", name = "type", havingValue = "rabbitmq")
    public Exchange eventExchange(EventBusProperties props) {
        return ExchangeBuilder.topicExchange(props.getRabbit().getExchange()).durable(true).build();
    }

    /**
     * 创建RabbitMQ事件队列
     * 
     * <p>当配置的消息中间件类型为rabbitmq时创建。队列设置为持久化，
     * 确保在RabbitMQ重启后消息不会丢失。</p>
     * 
     * @param props 事件总线配置属性
     * @return 配置好的RabbitMQ队列
     */
    @Bean
    @ConditionalOnProperty(prefix = "app.eventbus", name = "type", havingValue = "rabbitmq")
    public Queue eventQueue(EventBusProperties props) {
        return QueueBuilder.durable(props.getRabbit().getQueue()).build();
    }

    /**
     * 创建RabbitMQ交换机和队列的绑定
     * 
     * <p>当配置的消息中间件类型为rabbitmq时创建。将队列绑定到交换机，
     * 使用配置的路由键进行消息路由。</p>
     * 
     * @param eventExchange 事件交换机
     * @param eventQueue 事件队列
     * @param props 事件总线配置属性
     * @return 配置好的绑定关系
     */
    @Bean
    @ConditionalOnProperty(prefix = "app.eventbus", name = "type", havingValue = "rabbitmq")
    public Binding eventBinding(Exchange eventExchange, Queue eventQueue, EventBusProperties props) {
        return BindingBuilder.bind(eventQueue).to(eventExchange).with(props.getRabbit().getRoutingKey()).noargs();
    }

    /**
     * 创建RabbitMQ事件总线实现
     * 
     * <p>当配置的消息中间件类型为rabbitmq时创建（默认值）。
     * 使用RabbitTemplate进行消息发送，使用@RabbitListener进行消息消费。</p>
     * 
     * @param rabbitTemplate RabbitMQ消息发送模板
     * @param props 事件总线配置属性
     * @param dispatcher 事件分发器
     * @return 配置好的RabbitMQ事件总线实例
     */
    @Bean
    @ConditionalOnProperty(prefix = "app.eventbus", name = "type", havingValue = "rabbitmq", matchIfMissing = true)
    public EventBus rabbitEventBus(RabbitTemplate rabbitTemplate, EventBusProperties props, EventDispatcher dispatcher) {
        return new RabbitEventBus(rabbitTemplate, props, dispatcher);
    }

    // -------- Kafka beans --------
    
    /**
     * 创建Kafka主题配置Bean
     * 
     * <p>当配置的消息中间件类型为kafka时创建。支持配置多个消费主题，
     * 如果未配置额外主题则使用主主题。</p>
     * 
     * @param props 事件总线配置属性
     * @return Kafka主题数组
     */
    @Bean(name = "eventKafkaTopics")
    @ConditionalOnProperty(prefix = "app.eventbus", name = "type", havingValue = "kafka")
    public String[] eventKafkaTopics(EventBusProperties props) {
        List<String> topics = props.getKafka().getConsumerTopics();
        if (topics == null || topics.isEmpty()) {
            return new String[]{props.getKafka().getTopic()};
        }
        return topics.toArray(new String[0]);
    }

    /**
     * 创建Kafka消费者组配置Bean
     * 
     * <p>当配置的消息中间件类型为kafka时创建。用于@KafkaListener注解中
     * 的groupId属性配置。</p>
     * 
     * @param props 事件总线配置属性
     * @return Kafka消费者组名称
     */
    @Bean(name = "eventKafkaGroupId")
    @ConditionalOnProperty(prefix = "app.eventbus", name = "type", havingValue = "kafka")
    public String eventKafkaGroupId(EventBusProperties props) {
        return props.getKafka().getConsumerGroup();
    }

    /**
     * 创建Kafka事件总线实现
     * 
     * <p>当配置的消息中间件类型为kafka时创建。使用KafkaTemplate进行消息发送，
     * 使用@KafkaListener进行消息消费。</p>
     * 
     * @param kafkaTemplate Kafka消息发送模板
     * @param props 事件总线配置属性
     * @param dispatcher 事件分发器
     * @return 配置好的Kafka事件总线实例
     */
    @Bean
    @ConditionalOnProperty(prefix = "app.eventbus", name = "type", havingValue = "kafka")
    public EventBus kafkaEventBus(KafkaTemplate<String, Object> kafkaTemplate, EventBusProperties props, EventDispatcher dispatcher) {
        return new KafkaEventBus(kafkaTemplate, props, dispatcher);
    }

    // -------- RocketMQ beans --------
    
    /**
     * 创建RocketMQ主题配置Bean
     * 
     * <p>当配置的消息中间件类型为rocketmq时创建。用于@RocketMQMessageListener
     * 注解中的topic属性配置。</p>
     * 
     * @param props 事件总线配置属性
     * @return RocketMQ主题名称
     */
    @Bean(name = "eventRocketTopic")
    @ConditionalOnProperty(prefix = "app.eventbus", name = "type", havingValue = "rocketmq")
    public String eventRocketTopic(EventBusProperties props) {
        return props.getRocket().getTopic();
    }

    /**
     * 创建RocketMQ消费者组配置Bean
     * 
     * <p>当配置的消息中间件类型为rocketmq时创建。用于@RocketMQMessageListener
     * 注解中的consumerGroup属性配置。</p>
     * 
     * @param props 事件总线配置属性
     * @return RocketMQ消费者组名称
     */
    @Bean(name = "eventRocketConsumerGroup")
    @ConditionalOnProperty(prefix = "app.eventbus", name = "type", havingValue = "rocketmq")
    public String eventRocketConsumerGroup(EventBusProperties props) {
        return props.getRocket().getConsumerGroup();
    }

    /**
     * 创建RocketMQ事件总线实现
     * 
     * <p>当配置的消息中间件类型为rocketmq时创建。使用RocketMQTemplate进行消息发送，
     * 使用@RocketMQMessageListener进行消息消费。支持标签功能。</p>
     * 
     * @param rocketMQTemplate RocketMQ消息发送模板
     * @param props 事件总线配置属性
     * @param dispatcher 事件分发器
     * @return 配置好的RocketMQ事件总线实例
     */
    @Bean
    @ConditionalOnProperty(prefix = "app.eventbus", name = "type", havingValue = "rocketmq")
    public EventBus rocketEventBus(RocketMQTemplate rocketMQTemplate, EventBusProperties props, EventDispatcher dispatcher) {
        return new RocketEventBus(rocketMQTemplate, props, dispatcher);
    }
}


