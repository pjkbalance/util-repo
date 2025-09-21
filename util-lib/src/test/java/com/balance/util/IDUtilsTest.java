package com.balance.util;

import com.balance.constant.SnowflakeIdEnum;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.*;

public class IDUtilsTest {
    private static final Logger logger = LoggerFactory.getLogger(IDUtilsTest.class);

    @Test
    public void testGetTraceId() {
        String traceId = IDUtils.getTraceId();
        logger.info("traceId: {}", traceId);
        assertNotNull(traceId);
        assertEquals(8, traceId.length());
    }

    @Test
    public void testGetSnowflakeId() {
        long snowflakeId = IDUtils.getSnowflakeId(SnowflakeIdEnum.DEFAULT);
        logger.info("snowflakeId: {}", snowflakeId);
        assertTrue(snowflakeId > 0);
        assertEquals(18, String.valueOf(snowflakeId).length());
    }
}
