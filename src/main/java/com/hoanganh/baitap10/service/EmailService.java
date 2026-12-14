package com.hoanganh.baitap10.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String fromEmail;

    @Value("${app.mail.sender-name:VideoHub}")
    private String senderName;

    public boolean sendEmail(String toEmail, String subject, String htmlContent) {
        log.info("[EMAIL SENDER] Gửi tới: {} | Tiêu đề: {}", toEmail, subject);
        log.info("[EMAIL SENDER] Nội dung:\n{}", htmlContent);

        if (fromEmail == null || fromEmail.isBlank()) {
            log.warn("[EMAIL SENDER] Chưa cấu hình SMTP trong .env! Xem log nội dung ở trên để lấy mã OTP test.");
            return false;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail, senderName);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            mailSender.send(message);
            log.info("[EMAIL SENDER] Đã gửi email thành công tới {}!", toEmail);
            return true;
        } catch (Exception e) {
            log.error("[EMAIL SENDER] Không gửi được qua SMTP: {}", e.getMessage());
            return false;
        }
    }
}
