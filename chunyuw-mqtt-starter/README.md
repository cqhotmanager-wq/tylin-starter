# chunyuw-mqtt-starter

`chunyuw-mqtt-starter` 基于 HiveMQ MQTT Client 提供 MQTT 5 消息接收能力，适合设备数据上报、IoT 网关接入和轻量主题订阅。

## Maven 依赖

```xml
<dependency>
    <groupId>com.chunyuw.mqtt</groupId>
    <artifactId>chunyuw-mqtt-starter</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

## 配置

```yaml
app:
  mqtt:
    enabled: true
    host: localhost
    port: 1883
    client-id: demo-client
    username: demo
    password: ${MQTT_PASSWORD}
    tls: false
    connect-timeout-seconds: 10
    automatic-reconnect: true
    reconnect-delay-seconds: 1
    stop-on-handler-error: false
```

敏感字段请使用环境变量或配置中心，不要写入源码仓库。

## 订阅消息

```java
@Component
class SensorMessageListener {

    @MqttSubscribe(topic = "sensor/+/data", qos = MqttQos.AT_LEAST_ONCE)
    public void onSensorMessage(MqttMessage message) {
        // 可读取 topic、payload、qos、retain 和用户属性
    }

    @MqttSubscribe(topic = "device/status")
    public void onStatus(String payload) {
        // payload 按 UTF-8 转为字符串
    }
}
```

## 方法参数

| 类型 | 含义 |
| --- | --- |
| `MqttMessage` | 完整消息模型 |
| `byte[]` | 原始载荷 |
| `String` | UTF-8 字符串载荷 |
| `int` / `Integer` | QoS |
| `boolean` / `Boolean` | retain 标记 |
| `Map` | 用户属性 |

## 生命周期

应用就绪后自动连接 broker 并订阅注解声明的主题；应用关闭时取消订阅、断开连接并释放客户端资源。启用自动重连后，连接恢复会重新订阅。

## TLS

```yaml
app:
  mqtt:
    tls: true
    port: 8883
```

当前版本使用 HiveMQ 默认 TLS 配置。证书、信任库等高级 TLS 参数可在后续变更中扩展。

## 异常处理

处理方法异常会被包装为包含主题信息的运行时异常。默认不记录密码、证书内容或完整连接 URI。
