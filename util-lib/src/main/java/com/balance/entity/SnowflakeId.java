package com.balance.entity;

public interface SnowflakeId {
    long getWorkerId(); // 机器ID

    long getDatacenterId(); // 数据中心ID

    long getSequence(); // 序列号
}
