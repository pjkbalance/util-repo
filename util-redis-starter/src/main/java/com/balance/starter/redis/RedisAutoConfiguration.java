package com.balance.starter.redis;

import com.balance.starter.redis.autoconfigure.CustomRedisProperties;
import com.balance.util.RedisUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
@ConditionalOnClass(RedisConnectionFactory.class)
@EnableConfigurationProperties({RedisProperties.class, CustomRedisProperties.class})
public class RedisAutoConfiguration {
    private static final Logger log = LoggerFactory.getLogger(RedisAutoConfiguration.class);

    @Bean
    @ConditionalOnMissingBean
    public RedisUtils redisUtils(
            @Autowired(required = false) RedisTemplate<String, Object> redisTemplate,
            @Autowired(required = false) Map<Integer, RedisTemplate<String, Object>> redisTemplateMap) {
        Map<Integer, RedisTemplate<String, Object>> map;
        if (redisTemplate != null) {
            map = new HashMap<>();
            map.put(0, redisTemplate);
        } else if (redisTemplateMap != null && !redisTemplateMap.isEmpty()) {
            map = redisTemplateMap;
        } else {
            throw new IllegalStateException("No RedisTemplate available to create RedisUtils");
        }

        return new RedisUtils(map);
    }

    @Bean
    @ConditionalOnMissingBean(name = {"redisTemplateMap", "redisTemplate"})
    public Map<Integer, RedisTemplate<String, Object>> redisTemplateMap(
            @Autowired(required = false) CustomRedisProperties customProps,
            @Autowired(required = false) RedisProperties springProps) {

        Map<Integer, RedisTemplate<String, Object>> map = new HashMap<>();

        // 优先使用 com.balance.redis 配置
        if (customProps != null
                && customProps.getHost() != null
                && !customProps.getHost().isBlank()) {

            log.info("Loading RedisTemplate Map for com.balance.redis, Host: {}, Port: {}, DB Count: {}",
                    customProps.getHost(), customProps.getPort(), customProps.getDbCount());

            int dbCount = Math.max(customProps.getDbCount(), 1);
            for (int i = 0; i < dbCount; i++) {
                map.put(i, createTemplate(customProps.getHost(),
                        customProps.getPort(),
                        customProps.getPassword(),
                        i));
            }

        } else if (springProps != null
                && springProps.getHost() != null
                && !springProps.getHost().isBlank()) {

            log.info("Loading RedisTemplate Map for spring.data.redis, Host: {}, Port: {}, Database: {}",
                    springProps.getHost(), springProps.getPort(), springProps.getDatabase());
            map.put(0, createTemplate(springProps.getHost(),
                    springProps.getPort(),
                    springProps.getPassword(),
                    springProps.getDatabase()));
        }

        return map;
    }

    private RedisTemplate<String, Object> createTemplate(String host, int port, String password, int dbIndex) {
        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration();
        config.setHostName(host);
        config.setPort(port);
        config.setDatabase(dbIndex);
        if (password != null && !password.isEmpty()) {
            config.setPassword(password);
        }

        LettuceConnectionFactory factory = new LettuceConnectionFactory(config);
        factory.afterPropertiesSet();

        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());
        template.afterPropertiesSet();

        return template;
    }
}