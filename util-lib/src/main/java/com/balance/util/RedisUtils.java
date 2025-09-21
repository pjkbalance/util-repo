package com.balance.util;

import jakarta.annotation.Resource;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.Map;
import java.util.concurrent.TimeUnit;

public class RedisUtils {
    //    private final RedisTemplate<String, Object> redisTemplate;
    @Resource
    private JsonUtils jsonUtils;

    private final Map<Integer, RedisTemplate<String, Object>> templateMap;

    public RedisUtils(Map<Integer, RedisTemplate<String, Object>> templateMap) {
        this.templateMap = templateMap;
    }

    private RedisTemplate<String, Object> getTemplate(int dbIndex) {
        RedisTemplate<String, Object> template = templateMap.get(dbIndex);
        if (template == null) {
            throw new IllegalArgumentException("Redis DB " + dbIndex + " not configured");
        }
        return template;
    }

    // ------------------- Key 操作 -------------------
    public boolean expire(String key, long seconds) {
        return expire(0, key, seconds);
    }

    public boolean expire(int db, String key, long seconds) {
        return getTemplate(db).expire(key, seconds, TimeUnit.SECONDS);
    }

    public boolean expire(String key, long timeout, TimeUnit unit) {
        return expire(0, key, timeout, unit);
    }

    public boolean expire(int db, String key, long timeout, TimeUnit unit) {
        return getTemplate(db).expire(key, timeout, unit);
    }

    public void delete(String key) {
        delete(0, key);
    }

    public void delete(int db, String key) {
        getTemplate(db).delete(key);
    }

    public boolean hasKey(String key) {
        return hasKey(0, key);
    }

    public boolean hasKey(int db, String key) {
        return Boolean.TRUE.equals(getTemplate(db).hasKey(key));
    }

    // ------------------- String 操作 -------------------
    public void set(String key, Object value) {
        set(0, key, value);
    }

    public void set(int db, String key, Object value) {
        getTemplate(db).opsForValue().set(key, jsonUtils.toJson(value));
    }

    public void set(String key, Object value, long seconds) {
        set(0, key, value, seconds);
    }

    public void set(int db, String key, Object value, long seconds) {
        getTemplate(db).opsForValue().set(key, jsonUtils.toJson(value), seconds, TimeUnit.SECONDS);
    }

    public <T> T get(String key, Class<T> clazz) {
        return get(0, key, clazz);
    }

    public <T> T get(int db, String key, Class<T> clazz) {
        Object val = getTemplate(db).opsForValue().get(key);
        if (val == null) return null;
        return jsonUtils.fromJson(val.toString(), clazz);
    }

    // ------------------- Hash 操作 -------------------
    public void hset(String key, String hashKey, Object value) {
        hset(0, key, hashKey, value);
    }

    public void hset(int db, String key, String hashKey, Object value) {
        getTemplate(db).opsForHash().put(key, hashKey, jsonUtils.toJson(value));
    }

    public <T> T hget(String key, String hashKey, Class<T> clazz) {
        return hget(0, key, hashKey, clazz);
    }

    public <T> T hget(int db, String key, String hashKey, Class<T> clazz) {
        Object val = getTemplate(db).opsForHash().get(key, hashKey);
        if (val == null) return null;
        return jsonUtils.fromJson(val.toString(), clazz);
    }

    public Map<Object, Object> hgetAll(String key) {
        return hgetAll(0, key);
    }

    public Map<Object, Object> hgetAll(int db, String key) {
        return getTemplate(db).opsForHash().entries(key);
    }

    public void hdel(String key, String... hashKeys) {
        hdel(0, key, hashKeys);
    }

    public void hdel(int db, String key, String... hashKeys) {
        getTemplate(db).opsForHash().delete(key, (Object[]) hashKeys);
    }

    // ------------------- List 操作 -------------------
    public void lpush(String key, Object value) {
        lpush(0, key, value);
    }

    public void lpush(int db, String key, Object value) {
        getTemplate(db).opsForList().leftPush(key, jsonUtils.toJson(value));
    }

    public <T> T lpop(String key, Class<T> clazz) {
        return lpop(0, key, clazz);
    }

    public <T> T lpop(int db, String key, Class<T> clazz) {
        Object val = getTemplate(db).opsForList().leftPop(key);
        if (val == null) return null;
        return jsonUtils.fromJson(val.toString(), clazz);
    }
}
