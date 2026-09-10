package com.chunyuw.mq.core;

/**
 * MQ 消息处理器。
 *
 * @param <T> 载荷类型
 * @author reagan
 * @since 1.0.0
 */
public interface MqMessageHandler<T> {

    /**
     * 判断是否支持当前消息。
     *
     * @param message 消息信封
     * @return 是否支持
     */
    boolean supports(MqMessageEnvelope<?> message);

    /**
     * 处理 MQ 消息。
     *
     * @param message 消息信封
     * @throws Exception 处理异常
     */
    void onMessage(MqMessageEnvelope<T> message) throws Exception;
}
