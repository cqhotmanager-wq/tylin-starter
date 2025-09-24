package com.tylin.executor.disruptor;

import com.lmax.disruptor.EventFactory;

/**
 * 任务事件工厂
 * 
 * <p>Disruptor框架使用的事件工厂，负责创建TaskEvent实例。
 * 该工厂支持事件对象的重用，提高性能并减少GC压力。</p>
 * 
 * @author reagan
 * @since 1.0.0
 */
public class TaskEventFactory implements EventFactory<TaskEvent> {

    /**
     * 创建新的事件实例
     * 
     * <p>每次调用都会创建一个新的TaskEvent实例。Disruptor框架会预分配
     * 一定数量的事件对象，并在处理完成后重用这些对象。</p>
     * 
     * @return 新创建的TaskEvent实例
     */
    @Override
    public TaskEvent newInstance() {
        return new TaskEvent();
    }
}
