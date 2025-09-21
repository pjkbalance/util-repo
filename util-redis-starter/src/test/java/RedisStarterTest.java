import com.balance.starter.json.JsonAutoConfiguration;
import com.balance.starter.redis.RedisAutoConfiguration;
import com.balance.util.RedisUtils;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = {
        RedisAutoConfiguration.class,
        JsonAutoConfiguration.class
})
class RedisStarterTest {
    @Resource
    private RedisUtils redisUtils;

    static class User {
        private Long id;
        private String name;

        public User() {
        }

        public User(Long id, String name) {
            this.id = id;
            this.name = name;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    @Test
    void testStringSetAndGet() {
        String key = "test:user:1";
        User user = new User(1L, "Alice");

        redisUtils.set(key, user, 1000000); // 设置10秒过期
        redisUtils.set(0, "test:user:2", user, 1000000); // 设置10秒过期
//        redisUtils.set(2, key, user, 1000000); // 设置10秒过期
//        redisUtils.set(3, key, user, 1000000); // 设置10秒过期
        User result = redisUtils.get(key, User.class);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Alice", result.getName());
    }

    @Test
    void testHashOperations() {
        String key = "test:user:hash";
        User user = new User(2L, "Bob");

        redisUtils.hset(key, "2", user);
        User result = redisUtils.hget(key, "2", User.class);

        assertNotNull(result);
        assertEquals("Bob", result.getName());

        redisUtils.hdel(key, "2");
        assertNull(redisUtils.hget(key, "2", User.class));
    }

    @Test
    void testListOperations() {
        String key = "test:tasks";
        String task = "task1";

        redisUtils.lpush(key, task);
        String result = redisUtils.lpop(key, String.class);

        assertEquals(task, result);
    }

    @Test
    void testExpireAndHasKey() throws InterruptedException {
        String key = "test:expire";
        redisUtils.set(key, "value", 1); // 1秒过期
        assertTrue(redisUtils.hasKey(key));

        Thread.sleep(1500); // 等待1.5秒
        assertFalse(redisUtils.hasKey(key));
    }
}