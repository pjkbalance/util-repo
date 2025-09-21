import com.balance.starter.i18n.CustomLocaleResolver;
import com.balance.starter.i18n.I18nAutoConfiguration;
import com.balance.util.I18nUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(classes = {
        I18nAutoConfiguration.class,
})
class I18nStarterTest {
    private static final Logger log = LoggerFactory.getLogger(I18nStarterTest.class);
    @Resource
    private I18nUtils i18nUtils;

    @Test
    void testGetMessage() {
        log.info("test.message: {}", i18nUtils.getMessage("test.message"));
        log.info("hello world: {}", i18nUtils.getMessage("hello world"));
        log.info("test.message1: {}", i18nUtils.getMessage("test.message1"));
        assertEquals("Hello, World!", i18nUtils.getMessage("test.message"));
        assertEquals("hello world", i18nUtils.getMessage("hello world"));
    }

    @Test
    void testSetLocale() {
        CustomLocaleResolver resolver = new CustomLocaleResolver();
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        log.info("test message: {}", i18nUtils.getMessage("test.message"));

        Locale locale = Locale.US;
        resolver.setLocale(request, response, locale);
        // 校验 LocaleContextHolder 是否设置成功
        assertEquals(locale, LocaleContextHolder.getLocale());
        log.info("locale: {}; test message: {}", locale, i18nUtils.getMessage("test.message"));

        // 校验响应中是否添加了 Cookie
        Cookie[] cookies = response.getCookies();
        assertNotNull(cookies);
        assertEquals(1, cookies.length);
        assertEquals("lang", cookies[0].getName());
        assertEquals("en-US", cookies[0].getValue());
        assertEquals("/", cookies[0].getPath());
        assertEquals(60 * 60 * 24 * 30, cookies[0].getMaxAge());
    }
}