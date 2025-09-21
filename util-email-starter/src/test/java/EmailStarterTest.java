import com.balance.starter.email.EmailAutoConfiguration;
import com.balance.util.EmailUtils;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.mail.MailSenderAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(classes = {
        EmailAutoConfiguration.class,
        MailSenderAutoConfiguration.class
})
class EmailStarterTest {
    private static final Logger log = LoggerFactory.getLogger(EmailStarterTest.class);
    @Resource
    private EmailUtils emailUtils;

    @Test
    void testEmailUtilsLoaded() {
        assertNotNull(emailUtils, "EmailUtils should be loaded by starter");
    }

    @Test
    void testSendEmail() {
        log.info("Testing email sending functionality...");
        assertDoesNotThrow(() -> {
            emailUtils.send("pjkbalance@163.com", "Test Subject", "Test Body");
        });
        log.info("Testing email sending functionality done.");
    }
}