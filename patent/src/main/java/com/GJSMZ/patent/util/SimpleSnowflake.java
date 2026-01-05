package com.GJSMZ.patent.util;
import lombok.Getter;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 简化版雪花算法ID生成器
 * 适用于单机部署场景
 */
public class SimpleSnowflake {

    /**
     * 起始时间戳（2024-01-01 00:00:00）
     */
    private static final long EPOCH = 1704038400000L;

    /**
     * 序列号占用位数
     */
    private static final long SEQUENCE_BITS = 12L;

    /**
     * 机器ID占用位数
     */
    private static final long WORKER_ID_BITS = 10L;

    /**
     * 最大序列号
     */
    private static final long MAX_SEQUENCE = (1L << SEQUENCE_BITS) - 1;

    /**
     * 机器ID左移位数
     */
    private static final long WORKER_ID_SHIFT = SEQUENCE_BITS;

    /**
     * 时间戳左移位数
     */
    private static final long TIMESTAMP_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS;

    /**
     * -- GETTER --
     *  获取工作机器ID
     */
    @Getter
    private final long workerId;
    private final AtomicLong sequence = new AtomicLong(0L);
    private volatile long lastTimestamp = -1L;

    /**
     * 构造函数
     * @param workerId 工作机器ID (0-1023)
     */
    public SimpleSnowflake(long workerId) {
        if (workerId < 0 || workerId >= (1L << WORKER_ID_BITS)) {
            throw new IllegalArgumentException("Worker ID must be between 0 and " + ((1L << WORKER_ID_BITS) - 1));
        }
        this.workerId = workerId;
    }

    /**
     * 默认构造函数（使用随机workerId）
     */
    public SimpleSnowflake() {
        this.workerId = Thread.currentThread().getId() % (1L << WORKER_ID_BITS);
    }

    /**
     * 生成下一个ID
     */
    public synchronized long nextId() {
        long timestamp = timeGen();

        if (timestamp < lastTimestamp) {
            throw new RuntimeException("Clock moved backwards. Refusing to generate id");
        }

        if (timestamp == lastTimestamp) {
            long seq = sequence.incrementAndGet() & MAX_SEQUENCE;
            if (seq == 0) {
                timestamp = tilNextMillis(lastTimestamp);
            }
            return ((timestamp - EPOCH) << TIMESTAMP_SHIFT)
                    | (workerId << WORKER_ID_SHIFT)
                    | seq;
        } else {
            sequence.set(0L);
            lastTimestamp = timestamp;
            return ((timestamp - EPOCH) << TIMESTAMP_SHIFT)
                    | (workerId << WORKER_ID_SHIFT);
        }
    }

    /**
     * 等待到下一毫秒
     */
    private long tilNextMillis(long lastTimestamp) {
        long timestamp = timeGen();
        while (timestamp <= lastTimestamp) {
            timestamp = timeGen();
        }
        return timestamp;
    }

    /**
     * 获取当前时间戳
     */
    private long timeGen() {
        return System.currentTimeMillis();
    }

    /**
     * 批量生成ID
     * @param count 生成数量
     * @return ID数组
     */
    public long[] batchNextId(int count) {
        if (count <= 0 || count > 1000) {
            throw new IllegalArgumentException("Count must be between 1 and 1000");
        }

        long[] ids = new long[count];
        for (int i = 0; i < count; i++) {
            ids[i] = nextId();
        }
        return ids;
    }

}
