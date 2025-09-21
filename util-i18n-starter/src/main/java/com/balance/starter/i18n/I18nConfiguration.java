package com.balance.starter.i18n;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.web.servlet.LocaleResolver;

import java.time.ZoneId;
import java.util.TimeZone;

@Configuration
@ConditionalOnClass({LocaleResolver.class, MessageSource.class})
public class I18nConfiguration {
    private static final Logger log = LoggerFactory.getLogger(I18nConfiguration.class);

    @Bean
    @ConditionalOnClass(LocaleResolver.class)
    @ConditionalOnMissingBean(LocaleResolver.class)
    public LocaleResolver localeResolver() {
        return new CustomLocaleResolver();
    }

    @Bean
    @ConditionalOnMissingBean(MessageSource.class)
    public MessageSource messageSource() {
        log.info("Loading Default MessageSource(BASENAME: classpath:/i18n/messages, ENCODING: UTF-8) in com.balance.util");
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasename("classpath:/i18n/messages");
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setCacheSeconds(3600);
        return messageSource;
    }

    @Bean
    @ConditionalOnMissingBean(MessageSourceAccessor.class)
    public MessageSourceAccessor messageSourceAccessor(MessageSource messageSource) {
        log.info("Loading Default MessageSourceAccessor in com.balance.util");
        return new MessageSourceAccessor(messageSource);
    }

    @PostConstruct
    public void init() {
        log.info("Loading Default TimeZone-UTC in com.balance.util");
        TimeZone.setDefault(TimeZone.getTimeZone(ZoneId.of("UTC")));
    }
}
