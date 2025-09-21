package com.balance.starter.email;

import com.balance.util.EmailUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.mail.MailProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;

@Configuration
@ConditionalOnClass(JavaMailSender.class)
@EnableConfigurationProperties(MailProperties.class)
@ConditionalOnProperty(prefix = "spring.mail", name = {
        "host",
        "port",
        "username",
        "password",
        "protocol"
})
public class EmailAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    public EmailUtils emailUtils(JavaMailSender mailSender, MailProperties mailProperties) {
        return new EmailUtils(mailSender, mailProperties.getUsername());
    }
}