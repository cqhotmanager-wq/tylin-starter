# Generator Starter

- Maven：`com.chunyuw.generator:chunyuw-generator-starter`
- API：`com.chunyuw.generator.IdGenerator`
- 配置前缀：`app.generator`。
- CosId 模式：`snowflake`、`segment`、`segment-chain`。
- 业务场景主键：通过 `IdGenerationRequest` 传入场景码、前缀、日期格式和补零宽度生成带语义的编号。
- Segment/SegmentChain 使用 Redis `INCR` 分配号段；生产环境需要高可用 Redis。

该模块不兼容、不委托、也不复用 common 中的 `SnowflakeIdUtils`。
