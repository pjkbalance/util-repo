import com.balance.starter.json.JsonAutoConfiguration;
import com.balance.util.JsonUtils;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = {
        JsonAutoConfiguration.class,
})
public class JsonStarterTest {
    private static final Logger log = LoggerFactory.getLogger(JsonStarterTest.class);
    @Resource
    private JsonUtils jsonUtils;

    @Test
    void testToJson() {
        Map<String, Object> data = Map.of("name", "Alice", "age", 30);
        String json = jsonUtils.toJson(data);
        assertNotNull(json);
        assertTrue(json.contains("\"name\":\"Alice\""));
        assertTrue(json.contains("\"age\":30"));
    }

    static class Person {
        public String name;
        public int age;

        public void setName(String name) {
            this.name = name;
        }

        public void setAge(int age) {
            this.age = age;
        }

        public String getName() {
            return name;
        }

        public int getAge() {
            return age;
        }
    }

    @Test
    void testFromJson() {
        String json = "{\"name\":\"Bob\",\"age\":25}";
        Person result = jsonUtils.fromJson(json, Person.class);
        assertNotNull(result);
        assertEquals("Bob", result.getName());
        assertEquals(25, result.getAge());
    }

    @Test
    void testSerializationException() {
        Object obj = new Object() {
            // ObjectMapper 无法序列化这种匿名类
        };

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            jsonUtils.toJson(obj);
        });
        assertEquals("json.error.serialization", exception.getMessage());
    }

    @Test
    void testDeserializationException() {
        String invalidJson = "{invalid json}";

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            jsonUtils.fromJson(invalidJson, Map.class);
        });
        assertEquals("json.error.deserialization", exception.getMessage());
    }
}
