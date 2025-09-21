package com.balance.util;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class EmailUtils {
    private static final Logger log = LoggerFactory.getLogger(EmailUtils.class);
    private final String from;
    private final JavaMailSender mailSender;

    public EmailUtils(JavaMailSender mailSender, String from) {
        this.from = from;
        this.mailSender = mailSender;
    }

    @Async
    public void send(String to, String subject, String text) {
        try {
            log.info("Sending email in 5 seconds.");
            Thread.sleep(5000);
            log.info("Sending email to {}, subject: {}", to, subject);
            send(List.of(to), subject, text);
            log.info("Sent email");
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    @Async
    public void send(Collection<String> toList, String subject, String text) {
        doSend(toList, subject, text, Collections.emptyList());
    }

    @Async
    public void send(String to, String subject, String text, String filePath) {
        send(List.of(to), subject, text, filePath);
    }

    @Async
    public void send(Collection<String> toList, String subject, String text, String filePath) {
        send(toList, subject, text, List.of(filePath));
    }

    @Async
    public void send(String to, String subject, String text, Collection<String> filePaths) {
        send(List.of(to), subject, text, filePaths);
    }

    @Async
    public void send(Collection<String> toList, String subject, String text, Collection<String> filePaths) {
        List<File> files = (filePaths == null) ? Collections.emptyList()
                : filePaths.stream().filter(Objects::nonNull).map(File::new).collect(Collectors.toList());
        doSend(toList, subject, text, files);
    }

    private void doSend(Collection<String> toList, String subject, String text, Collection<File> attachments) {
        log.info("Send email to {}, subject: {}, attachments: {}", toList, subject, attachments == null ? 0 : attachments.size());
        if (CollectionUtils.isEmpty(toList)) {
            log.error("To List cannot be empty");
            throw new IllegalArgumentException("email.toList.empty");
        }
        if (subject == null || subject.isBlank()) {
            log.error("Subject cannot be empty");
            throw new IllegalArgumentException("email.subject.empty");
        }

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom(from);
            helper.setTo(toList.toArray(new String[0]));
            helper.setSubject(subject);
            helper.setText(text, false);

            for (File file : Objects.requireNonNullElse(attachments, Collections.<File>emptyList())) {
                if (file != null && file.exists() && file.isFile()) {
                    helper.addAttachment(file.getName(), new FileSystemResource(file));
                } else {
                    log.warn("Attachment does not exist or is not a valid file: {}",
                            file == null ? "null" : file.getAbsolutePath());
                }
            }
            mailSender.send(mimeMessage);
        } catch (MessagingException e) {
            log.error("Failed to build email message", e);
            throw new RuntimeException("email.error.build.message", e);
        } catch (Exception e) {
            log.error("Unexpected error when sending email", e);
            throw new RuntimeException("email.error.unexpected", e);
        }
    }
}
