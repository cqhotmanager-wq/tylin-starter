package com.tylin.executor.disruptor;

/**
 * 任务类型枚举
 * 
 * <p>定义了系统中支持的任务类型，不同类型的任务可能有不同的处理策略和优先级。</p>
 * 
 * @author reagan
 * @since 1.0.0
 */
public enum TaskType {

    /**
     * 高优先级任务
     * <p>需要立即处理的重要任务，如系统关键操作、用户紧急请求等</p>
     */
    HIGH_PRIORITY("high_priority", 10),

    /**
     * 普通任务
     * <p>常规的业务任务，如数据处理、文件操作等</p>
     */
    NORMAL("normal", 5),

    /**
     * 低优先级任务
     * <p>可以延迟处理的任务，如日志清理、数据备份等</p>
     */
    LOW_PRIORITY("low_priority", 1),

    /**
     * 批量任务
     * <p>需要批量处理的任务，如批量数据导入、批量文件处理等</p>
     */
    BATCH("batch", 3),

    /**
     * 定时任务
     * <p>按时间计划执行的任务，如定时清理、定时统计等</p>
     */
    SCHEDULED("scheduled", 4),

    /**
     * 异步任务
     * <p>不需要立即返回结果的任务，如异步通知、异步日志记录等</p>
     */
    ASYNC("async", 2),

    /**
     * 系统任务
     * <p>系统内部维护任务，如健康检查、资源监控等</p>
     */
    SYSTEM("system", 8),

    /**
     * 用户任务
     * <p>用户主动发起的任务，如用户操作、用户请求等</p>
     */
    USER("user", 6),

    /**
     * 监控任务
     * <p>用于监控和统计的任务，如性能监控、业务统计等</p>
     */
    MONITOR("monitor", 7),

    /**
     * 自定义任务
     * <p>用户自定义的任务类型</p>
     */
    CUSTOM("custom", 0);

    /**
     * 类型标识
     */
    private final String code;

    /**
     * 默认优先级
     */
    private final int defaultPriority;

    /**
     * 构造函数
     * 
     * @param code 类型标识
     * @param defaultPriority 默认优先级
     */
    TaskType(String code, int defaultPriority) {
        this.code = code;
        this.defaultPriority = defaultPriority;
    }

    /**
     * 获取类型标识
     * 
     * @return 类型标识
     */
    public String getCode() {
        return code;
    }

    /**
     * 获取默认优先级
     * 
     * @return 默认优先级
     */
    public int getDefaultPriority() {
        return defaultPriority;
    }

    /**
     * 根据代码获取任务类型
     * 
     * @param code 类型代码
     * @return 对应的任务类型，如果找不到则返回CUSTOM
     */
    public static TaskType fromCode(String code) {
        if (code == null) {
            return CUSTOM;
        }
        
        for (TaskType type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        
        return CUSTOM;
    }

    /**
     * 检查是否为高优先级任务
     * 
     * @return true表示是高优先级任务
     */
    public boolean isHighPriority() {
        return this == HIGH_PRIORITY || this == SYSTEM;
    }

    /**
     * 检查是否为低优先级任务
     * 
     * @return true表示是低优先级任务
     */
    public boolean isLowPriority() {
        return this == LOW_PRIORITY || this == ASYNC;
    }

    /**
     * 检查是否为系统任务
     * 
     * @return true表示是系统任务
     */
    public boolean isSystemTask() {
        return this == SYSTEM || this == MONITOR;
    }

    @Override
    public String toString() {
        return code;
    }
}
