package com.tylin.common.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 雪花算法ID生成器
 * 基于Twitter开源的雪花算法实现，用于生成全局唯一的64位长整型ID
 * 生成的ID由时间戳、机器ID、数据中心ID和序列号组成
 * 支持分布式环境下的ID生成，保证ID的唯一性和递增性
 * 
 * @author reagan
 */
@Slf4j
@Component
public class SnowflakeIdUtils {
    /**
     * 开始时间截 (2024-01-01)
     * 用于计算时间戳部分，避免ID过长
     */
    private final long twepoch = 1704067200000L;

    /**
     * 机器ID所占的位数
     * 支持最多32台机器
     */
    private final long workerIdBits = 5L;
    
    /**
     * 数据中心ID所占的位数
     * 支持最多32个数据中心
     */
    private final long datacenterIdBits = 5L;
    
    /**
     * 支持的最大机器ID
     * 值为31 (2^5 - 1)
     */
    private final long maxWorkerId = -1L ^ (-1L << workerIdBits);
    
    /**
     * 支持的最大数据中心ID
     * 值为31 (2^5 - 1)
     */
    private final long maxDatacenterId = -1L ^ (-1L << datacenterIdBits);
    
    /**
     * 序列在ID中占的位数
     * 支持每毫秒生成4096个不同的ID
     */
    private final long sequenceBits = 12L;

    /**
     * 机器ID向左移12位
     * 为序列号腾出空间
     */
    private final long workerIdShift = sequenceBits;
    
    /**
     * 数据中心ID向左移17位(12+5)
     * 为机器ID和序列号腾出空间
     */
    private final long datacenterIdShift = sequenceBits + workerIdBits;
    
    /**
     * 时间截向左移22位(5+5+12)
     * 为数据中心ID、机器ID和序列号腾出空间
     */
    private final long timestampLeftShift = sequenceBits + workerIdBits + datacenterIdBits;
    
    /**
     * 生成序列的掩码，这里为4095 (0b111111111111=0xfff=4095)
     * 用于限制序列号的范围
     */
    private final long sequenceMask = -1L ^ (-1L << sequenceBits);

    /**
     * 工作机器ID(0~31)
     * 用于标识不同的机器节点
     */
    private long workerId;
    
    /**
     * 数据中心ID(0~31)
     * 用于标识不同的数据中心
     */
    private long datacenterId;
    
    /**
     * 毫秒内序列(0~4095)
     * 用于在同一毫秒内生成不同的ID
     */
    private long sequence = 0L;
    
    /**
     * 上次生成ID的时间截
     * 用于检测时钟回退
     */
    private long lastTimestamp = -1L;

    /**
     * 默认构造函数
     * 使用默认的机器ID和数据中心ID
     */
    public SnowflakeIdUtils() {
        this(0L, 0L);
    }

    /**
     * 构造函数
     * 指定机器ID和数据中心ID
     *
     * @param workerId     工作ID (0~31)
     * @param datacenterId 数据中心ID (0~31)
     */
    public SnowflakeIdUtils(long workerId, long datacenterId) {
        if (workerId > maxWorkerId || workerId < 0) {
            throw new IllegalArgumentException(String.format("Worker ID can't be greater than %d or less than 0", maxWorkerId));
        }
        if (datacenterId > maxDatacenterId || datacenterId < 0) {
            throw new IllegalArgumentException(String.format("Datacenter ID can't be greater than %d or less than 0", maxDatacenterId));
        }
        this.workerId = workerId;
        this.datacenterId = datacenterId;
    }

    /**
     * 获得下一个ID (该方法是线程安全的)
     * 生成全局唯一的64位长整型ID
     *
     * @return SnowflakeId
     */
    public synchronized long nextId() {
        long timestamp = timeGen();

        // 如果当前时间小于上一次ID生成的时间戳，说明系统时钟回退过这个时候应当抛出异常
        if (timestamp < lastTimestamp) {
            long offset = lastTimestamp - timestamp;
            if (offset <= 5) {
                try {
                    wait(offset << 1);
                    timestamp = timeGen();
                    if (timestamp < lastTimestamp) {
                        throw new RuntimeException(String.format("Clock moved backwards. Refusing to generate id for %d milliseconds", offset));
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            } else {
                throw new RuntimeException(String.format("Clock moved backwards. Refusing to generate id for %d milliseconds", offset));
            }
        }

        // 如果是同一时间生成的，则进行毫秒内序列
        if (lastTimestamp == timestamp) {
            sequence = (sequence + 1) & sequenceMask;
            // 毫秒内序列溢出
            if (sequence == 0) {
                // 阻塞到下一个毫秒,获得新的时间戳
                timestamp = tilNextMillis(lastTimestamp);
            }
        } else {
            // 时间戳改变，毫秒内序列重置
            sequence = 0L;
        }

        // 上次生成ID的时间截
        lastTimestamp = timestamp;

        // 移位并通过或运算拼到一起组成64位的ID
        return ((timestamp - twepoch) << timestampLeftShift)
                | (datacenterId << datacenterIdShift)
                | (workerId << workerIdShift)
                | sequence;
    }

    /**
     * 阻塞到下一个毫秒，直到获得新的时间戳
     *
     * @param lastTimestamp 上次生成ID的时间截
     * @return 当前时间戳
     */
    private long tilNextMillis(long lastTimestamp) {
        long timestamp = timeGen();
        while (timestamp <= lastTimestamp) {
            timestamp = timeGen();
        }
        return timestamp;
    }

    /**
     * 返回以毫秒为单位的当前时间
     *
     * @return 当前时间(毫秒)
     */
    private long timeGen() {
        return System.currentTimeMillis();
    }
} 