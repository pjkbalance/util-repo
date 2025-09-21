package com.balance.util;

import com.balance.constant.SnowflakeIdEnum;

import java.util.UUID;

public class IDUtils {
    public static String getTraceId() {
        return String.valueOf(Math.abs(UUID.randomUUID().hashCode()) % 100000000);
    }

    private static final long epoch = 1577808000000L;

    private static final long datacenterIdBits = 5L;
    private static final long workerIdBits = 5L;
    private static final long sequenceBits = 12L;

    private static final long maxDatacenterId = ~(-1L << datacenterIdBits); // 31

    private static final long workerIdShift = sequenceBits;                 // 12
    private static final long datacenterIdShift = sequenceBits + workerIdBits; // 17
    private static final long timestampLeftShift = sequenceBits + workerIdBits + datacenterIdBits; // 22

    private static final long sequenceMask = ~(-1L << sequenceBits); // 4095

    private static long lastTimestamp = -1L;

    public static synchronized long getSnowflakeId(SnowflakeIdEnum idEnum) {
        long workerId = idEnum.getWorkerId();
        long datacenterId = idEnum.getDatacenterId();
        long sequence = idEnum.getSequence();

        long timestamp = System.currentTimeMillis();

        if (timestamp < lastTimestamp) {
            throw new RuntimeException("Clock moved backwards. Refusing to generate id");
        }

        if (timestamp == lastTimestamp) {
            sequence = (sequence + 1) & sequenceMask;
            if (sequence == 0) {
                timestamp = waitNextMillis(lastTimestamp);
            }
        } else {
            sequence = 0L;
        }

        lastTimestamp = timestamp;

        return ((timestamp - epoch) << timestampLeftShift)
                | (datacenterId << datacenterIdShift)
                | (workerId << workerIdShift)
                | sequence;
    }

    private static long waitNextMillis(long lastTimestamp) {
        long timestamp = System.currentTimeMillis();
        while (timestamp <= lastTimestamp) {
            timestamp = System.currentTimeMillis();
        }
        return timestamp;
    }
}
