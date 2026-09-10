package com.chunyuw.generator;

import com.chunyuw.generator.model.IdGenerationRequest;

import java.util.List;

/**
 * 统一的唯一 ID 生成接口。
 *
 * <p>业务代码只依赖本接口，不直接依赖 CosId 类型或实现细节。</p>
 *
 * @author reagan
 * @since 1.0.0
 */
public interface IdGenerator {
    /**
     * 生成 long 类型唯一 ID。
     *
     * @return 唯一数值 ID
     */
    long generate();

    /**
     * 生成字符串形式唯一 ID。
     *
     * @return 唯一字符串 ID
     */
    default String generateAsString() {
        return Long.toString(generate());
    }

    /**
     * 按业务场景请求生成唯一主键编号。
     *
     * <p>调用方可以通过场景码、前缀、后缀和格式参数生成不同业务语义的编号，底层仍然由 starter
     * 内部的唯一性实现保障。</p>
     *
     * @param request 业务场景生成请求
     * @return 场景化唯一主键编号
     */
    String generateBusinessId(IdGenerationRequest request);

    /**
     * 批量生成 ID。
     *
     * @param size 生成数量
     * @return 唯一 ID 列表
     * @throws IllegalArgumentException 数量超出允许范围时抛出
     */
    List<Long> generateBatch(int size);
}
