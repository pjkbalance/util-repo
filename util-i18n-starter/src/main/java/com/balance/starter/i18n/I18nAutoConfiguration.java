package com.balance.starter.i18n;

import com.balance.util.I18nUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@ConditionalOnClass({I18nUtils.class, MessageSource.class})
@Import(I18nConfiguration.class)
public class I18nAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    public I18nUtils i18nUtils(MessageSource messageSource) {
        return new I18nUtils(messageSource);
    }
}