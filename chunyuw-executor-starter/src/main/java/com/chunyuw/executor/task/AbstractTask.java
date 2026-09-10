package com.chunyuw.executor.task;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

/**
 * 抽象任务基类
 *
 * <p>提供了Task接口的通用实现，包括任务ID、名称、优先级等基本属性的管理。
 * 子类只需要实现execute方法即可。</p>
 *
 * @param <T> 任务执行结果的类型
 * @author reagan
 * @since 1.0.0
 */
public abstract class AbstractTask<T> implements Task<T> {

    /**
     * 任务创建时间
     */
    @Getter
    private final long createTime;
    /**
     * 任务ID
     */
    @Getter
    @Setter
    private String taskId;
    /**
     * 任务名称
     */
    @Getter
    @Setter
    private String taskName;
    /**
     * 任务优先级
     */
    @Getter
    @Setter
    private int priority;
    /**
     * 任务超时时间（毫秒）
     */
    @Getter
    @Setter
    private long timeout;
    /**
     * 任务是否可以被中断
     */
    @Getter
    @Setter
    private boolean interruptible;

    /**
     * 默认构造函数
     * <p>自动生成任务ID，设置默认优先级为5，超时时间为-1（无超时）</p>
     */
    public AbstractTask() {
        this.taskId = UUID.randomUUID().toString();
        this.priority = 5;
        this.timeout = -1L;
        this.interruptible = true;
        this.createTime = System.currentTimeMillis();
    }

    /**
     * 带名称的构造函数
     *
     * @param taskName 任务名称
     */
    public AbstractTask(String taskName) {
        this();
        this.taskName = taskName;
    }

    /**
     * 带名称和优先级的构造函数
     *
     * @param taskName 任务名称
     * @param priority 任务优先级
     */
    public AbstractTask(String taskName, int priority) {
        this(taskName);
        this.priority = priority;
    }

    /**
     * 带名称、优先级和超时时间的构造函数
     *
     * @param taskName 任务名称
     * @param priority 任务优先级
     * @param timeout  超时时间（毫秒）
     */
    public AbstractTask(String taskName, int priority, long timeout) {
        this(taskName, priority);
        this.timeout = timeout;
    }

    /**
     * 带名称、优先级、超时时间和中断性的构造函数
     *
     * @param taskName      任务名称
     * @param priority      任务优先级
     * @param timeout       超时时间（毫秒）
     * @param interruptible 是否可以被中断
     */
    public AbstractTask(String taskName, int priority, long timeout, boolean interruptible) {
        this(taskName, priority, timeout);
        this.interruptible = interruptible;
    }

    /**
     * 获取任务状态信息
     *
     * @return 任务状态信息的字符串表示
     */
    public String getTaskInfo() {
        return String.format("Task[id=%s, name=%s, priority=%d, timeout=%dms, interruptible=%s, createTime=%d]",
                taskId, taskName, priority, timeout, interruptible, createTime);
    }

    /**
     * 检查任务是否已超时
     *
     * @return true表示任务已超时，false表示任务未超时
     */
    public boolean isTimeout() {
        if (timeout <= 0) {
            return false;
        }
        return (System.currentTimeMillis() - createTime) > timeout;
    }

    /**
     * 获取任务已运行时间（毫秒）
     *
     * @return 任务已运行的时间
     */
    public long getRunningTime() {
        return System.currentTimeMillis() - createTime;
    }

    @Override
    public String toString() {
        return getTaskInfo();
    }
}
