# chunyuw-generator-starter

适用：统一唯一 ID 与业务场景主键编号。坐标 `com.chunyuw.generator:chunyuw-generator-starter`，包名
`com.chunyuw.generator`，配置前缀 `app.generator.*`。通过 `IdGenerator` 作为唯一入口使用 Snowflake、Segment、SegmentChain；
也可以传入 `IdGenerationRequest` 生成订单号、工单号、设备号等带语义的编号。实现侧按策略模式分派，不要在业务代码里直接判断
生成模式。号段模式要求 Redis，禁止与旧 Snowflake 工具混用。
