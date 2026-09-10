package com.chunyuw.mqtt.annotation;

import com.hivemq.client.mqtt.datatypes.MqttQos;

import java.lang.annotation.*;

/**
 * 声明 MQTT 主题订阅方法。
 *
 * @author reagan
 * @since 1.0.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface MqttSubscribe {
    String topic();

    MqttQos qos() default MqttQos.AT_LEAST_ONCE;

    String sharedGroup() default "";
}
