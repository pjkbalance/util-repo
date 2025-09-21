package com.balance.starter.redis;
//
//import com.balance.starter.redis.autoconfigure.CustomRedisProperties;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
//import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
//import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
//import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
//import org.springframework.boot.context.properties.EnableConfigurationProperties;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.data.redis.connection.RedisConnectionFactory;
//import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
//import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
//import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
//import org.springframework.data.redis.serializer.StringRedisSerializer;
//
//import java.util.HashMap;
//import java.util.Map;
//
//@Configuration
//@ConditionalOnClass(RedisConnectionFactory.class)
////@EnableConfigurationProperties(RedisProperties.class)
//@EnableConfigurationProperties(CustomRedisProperties.class)
//@ConditionalOnProperty(prefix = "com.balance.redis", name = {"host", "port"},
//        matchIfMissing = true)
public class RedisConfiguration {
//    private static final Logger log = LoggerFactory.getLogger(RedisConfiguration.class);
//
//    @Configuration
//    @EnableConfigurationProperties(CustomRedisProperties.class)
//    @ConditionalOnProperty(prefix = "com.balance.redis", name = {"host", "port"})
//
//
//
//
//    @Bean
//    @ConditionalOnMissingBean
//    public RedisConnectionFactory redisConnectionFactory(RedisProperties props) {
//        log.info("Loading Default RedisConnectionFactory in com.balance.util Host: {}, Port: {}, Database: {}",
//                props.getHost(), props.getPort(), props.getDatabase());
//        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration();
//        config.setHostName(props.getHost());
//        config.setPort(props.getPort());
//        config.setDatabase(props.getDatabase());
//        if (props.getPassword() != null && !props.getPassword().isEmpty()) {
//            config.setPassword(props.getPassword());
//        }
//
//        LettuceConnectionFactory factory = new LettuceConnectionFactory(config);
//        factory.afterPropertiesSet();
//        return factory;
//    }
//
//    @Bean
//    @ConditionalOnMissingBean(RedisTemplate.class)
//    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
//        log.info("Loading Default RedisTemplate in com.balance.util");
//        RedisTemplate<String, Object> template = new RedisTemplate<>();
//        template.setConnectionFactory(factory);
//        template.setKeySerializer(new StringRedisSerializer());
//        template.setHashKeySerializer(new StringRedisSerializer());
//        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
//        template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());
//        template.afterPropertiesSet();
//        return template;
//    }
//
//    @Bean
//    @ConditionalOnMissingBean(name = "redisTemplateMap")
//    public Map<Integer, RedisTemplate<String, Object>> redisTemplateMap(CustomRedisProperties props) {
//        log.info("Loading Multiple RedisTemplate Map in com.balance.starter.redis, Host: {}, Port: {}, DB Count: {}",
//                props.getHost(), props.getPort(), props.getDbCount());
//        Map<Integer, RedisTemplate<String, Object>> map = new HashMap<>();
//        int dbCount = Math.max(props.getDbCount(), 1);
//        for (int dbIndex = 0; dbIndex < dbCount; dbIndex++) {
//            RedisStandaloneConfiguration config = new RedisStandaloneConfiguration();
//            config.setHostName(props.getHost());
//            config.setPort(props.getPort());
//            config.setDatabase(dbIndex);
//            if (props.getPassword() != null && !props.getPassword().isEmpty()) {
//                config.setPassword(props.getPassword());
//            }
//
//            LettuceConnectionFactory factory = new LettuceConnectionFactory(config);
//            factory.afterPropertiesSet();
//
//            RedisTemplate<String, Object> template = new RedisTemplate<>();
//            template.setConnectionFactory(factory);
//            template.setKeySerializer(new StringRedisSerializer());
//            template.setHashKeySerializer(new StringRedisSerializer());
//            template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
//            template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());
//            template.afterPropertiesSet();
//
//            map.put(dbIndex, template);
//        }
//        return map;
//    }
}