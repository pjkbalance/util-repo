package com.balance.constant;


import com.balance.entity.SnowflakeId;

public enum SnowflakeIdEnum implements SnowflakeId {
    DEFAULT(1, 1, 0);

    private final long workerId;
    private final long datacenterId;
    private final long sequence;

    SnowflakeIdEnum(long workerId, long datacenterId, long sequence) {
        this.workerId = workerId;
        this.datacenterId = datacenterId;
        this.sequence = sequence;
    }

    @Override
    public long getWorkerId() {
        return 0;
    }

    @Override
    public long getDatacenterId() {
        return 0;
    }

    @Override
    public long getSequence() {
        return 0;
    }
}
