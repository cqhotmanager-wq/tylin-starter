package com.tylin.eventbus.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * 事件总线配置属性类
 * 
 * <p>定义了事件总线的所有配置选项，支持三种消息中间件：
 * <ul>
 *   <li>RabbitMQ：使用交换机和队列模式</li>
 *   <li>Kafka：使用主题和消费者组模式</li>
 *   <li>RocketMQ：使用主题、消费者组和标签模式</li>
 * </ul></p>
 * 
 * <p>配置前缀为 {@code app.eventbus}，可以通过配置文件或环境变量进行配置。
 * 支持热更新，修改配置后无需重启应用。</p>
 * 
 * @author reagan
 * @since 1.0.0
 */
@ConfigurationProperties(prefix = "app.eventbus")
@Data
public class EventBusProperties {

    /**
     * 是否启用事件总线功能
     * <p>默认值为true，设置为false时整个事件总线功能将被禁用</p>
     */
    private boolean enabled = true;
    
    /**
     * 使用的消息中间件类型
     * <p>可选值：rabbitmq | kafka | rocketmq，默认使用rabbitmq</p>
     */
    private String type = "rabbitmq";

    /**
     * RabbitMQ相关配置
     */
    private final Rabbit rabbit = new Rabbit();
    
    /**
     * Kafka相关配置
     */
    private final Kafka kafka = new Kafka();
    
    /**
     * RocketMQ相关配置
     */
    private final Rocket rocket = new Rocket();

    /**
     * RabbitMQ配置类
     * <p>包含交换机、队列和路由键的配置</p>
     */
    @Data
    public static class Rabbit {
        /**
         * 交换机名称
         * <p>用于接收生产者发送的消息，默认值为"app.event.exchange"</p>
         */
        private String exchange = "app.event.exchange";
        
        /**
         * 队列名称（消费端监听）
         * <p>消费者监听的队列，默认值为"app.event.queue"</p>
         */
        private String queue = "app.event.queue";
        
        /**
         * 路由键（生产端发送）
         * <p>生产者发送消息时使用的路由键，默认值为"app.event.key"</p>
         */
        private String routingKey = "app.event.key";
    }
    
    /**
     * Kafka配置类
     * <p>包含主题和消费者组的配置</p>
     */
    @Data
    public static class Kafka {
        /**
         * 生产/消费的主题
         * <p>Kafka中用于消息传输的主题，默认值为"app.event.topic"</p>
         */
        private String topic = "app.event.topic";
        
        /**
         * 消费者组
         * <p>用于标识消费者组的名称，默认值为"app-event-consumer"</p>
         */
        private String consumerGroup = "app-event-consumer";
        
        /**
         * 额外消费主题（可选，多主题监听）
         * <p>支持监听多个主题，如果为空则只监听主主题</p>
         */
        private List<String> consumerTopics;
    }
    
    /**
     * RocketMQ配置类
     * <p>包含主题、消费者组、生产者组和标签的配置</p>
     */
    @Data
    public static class Rocket {
        /**
         * 生产/消费的主题
         * <p>RocketMQ中用于消息传输的主题，默认值为"app_event_topic"</p>
         */
        private String topic = "app_event_topic";
        
        /**
         * 消费者组
         * <p>用于标识消费者组的名称，默认值为"app_event_consumer"</p>
         */
        private String consumerGroup = "app_event_consumer";
        
        /**
         * 生产者组
         * <p>用于标识生产者组的名称，默认值为"app_event_producer"</p>
         */
        private String producerGroup = "app_event_producer";
        
        /**
         * 可选标签（发送/订阅）
         * <p>用于消息过滤和路由，支持通配符匹配</p>
         */
        private String tag;
    }
}


