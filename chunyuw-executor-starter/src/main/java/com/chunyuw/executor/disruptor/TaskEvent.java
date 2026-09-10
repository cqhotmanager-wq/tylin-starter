package com.chunyuw.executor.disruptor;

import com.chunyuw.executor.task.Task;
import lombok.Data;

/**
 * 任务事件类
 *
 * <p>用于在Disruptor的Ring Buffer中传递任务信息。该类封装了任务对象和相关的元数据，
 * 支持任务的分发和执行。</p>
 *
 * @author reagan
 * @since 1.0.0
 */
@Data
public class TaskEvent {

    /**
     * 任务对象
     */
    private Task<?> task;

    /**
     * 任务类型
     */
    private TaskType taskType;

    /**
     * 任务优先级
     */
    private int priority;

    /**
     * 任务创建时间戳
     */
    private long timestamp;

    /**
     * 任务来源标识
     */
    private String source;

    /**
     * 任务标签，用于分类和过滤
     */
    private String tag;

    /**
     * 任务元数据，可以存储额外的信息
     */
    private Object metadata;

    /**
     * 默认构造函数
     */
    public TaskEvent() {
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 带任务的构造函数
     *
     * @param task 任务对象
     */
    public TaskEvent(Task<?> task) {
        this();
        this.task = task;
        if (task != null) {
            this.priority = task.getPriority();
        }
    }

    /**
     * 带任务和类型的构造函数
     *
     * @param task     任务对象
     * @param taskType 任务类型
     */
    public TaskEvent(Task<?> task, TaskType taskType) {
        this(task);
        this.taskType = taskType;
    }

    /**
     * 带任务、类型和来源的构造函数
     *
     * @param task     任务对象
     * @param taskType 任务类型
     * @param source   任务来源
     */
    public TaskEvent(Task<?> task, TaskType taskType, String source) {
        this(task, taskType);
        this.source = source;
    }

    /**
     * 设置任务并更新相关属性（Object类型版本）
     *
     * @param task 任务对象
     */
    @SuppressWarnings("unchecked")
    public void setTaskObject(Task<Object> task) {
        // 安全地设置任务，Task<Object> 是 Task<?> 的子类型
        this.task = task;
        if (task != null) {
            this.priority = task.getPriority();
        }
    }

    /**
     * 获取任务对象
     *
     * @return 任务对象
     */
    public Task<?> getTask() {
        return task;
    }

    /**
     * 设置任务并更新相关属性
     *
     * @param task 任务对象
     */
    public void setTask(Task<?> task) {
        this.task = task;
        if (task != null) {
            this.priority = task.getPriority();
        }
    }

    /**
     * 获取任务ID
     *
     * @return 任务ID，如果任务为null则返回null
     */
    public String getTaskId() {
        return task != null ? task.getTaskId() : null;
    }

    /**
     * 获取任务名称
     *
     * @return 任务名称，如果任务为null则返回null
     */
    public String getTaskName() {
        return task != null ? task.getTaskName() : null;
    }

    /**
     * 检查任务是否为空
     *
     * @return true表示任务为空，false表示任务不为空
     */
    public boolean isEmpty() {
        return task == null;
    }

    /**
     * 清空事件内容
     * <p>用于事件重用，避免创建新对象</p>
     */
    public void clear() {
        this.task = null;
        this.taskType = null;
        this.priority = 0;
        this.source = null;
        this.tag = null;
        this.metadata = null;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 获取事件摘要信息
     *
     * @return 事件的摘要字符串
     */
    public String getEventSummary() {
        return String.format("TaskEvent[taskId=%s, taskName=%s, type=%s, priority=%d, source=%s, tag=%s]",
                getTaskId(), getTaskName(), taskType, priority, source, tag);
    }

    @Override
    public String toString() {
        return getEventSummary();
    }
}
