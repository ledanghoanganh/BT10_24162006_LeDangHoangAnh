package com.hoanganh.baitap10.service.impl;

import java.security.SecureRandom;
import java.time.LocalDateTime;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hoanganh.baitap10.entity.OtpToken;
import com.hoanganh.baitap10.repository.OtpTokenRepository;
import com.hoanganh.baitap10.service.EmailService;
import com.hoanganh.baitap10.service.IOtpService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OtpServiceImpl implements IOtpService {

    private static final int MAX_ATTEMPTS = 5;
    private static final int OTP_MINUTES = 5;

    private final OtpTokenRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final SecureRandom random = new SecureRandom();

    private String generateOtp() {
        return "%06d".formatted(random.nextInt(1_000_000));
    }

    private void send(String email, String recipientName, String type, String subject) {
        String normalizedEmail = email.trim().toLowerCase();
        repository.deleteByEmailAndType(normalizedEmail, type);

        String otp = generateOtp();
        OtpToken token = OtpToken.builder()
                .email(normalizedEmail)
                .otpHash(passwordEncoder.encode(otp))
                .type(type)
                .expiresAt(LocalDateTime.now().plusMinutes(OTP_MINUTES))
                .attempts(0)
                .used(false)
                .createdAt(LocalDateTime.now())
                .build();
        repository.save(token);

        String displayName = (recipientName != null && !recipientName.isBlank()) ? recipientName : normalizedEmail;
        String body = "<h3>Xin chào " + displayName + ",</h3>"
                + "<p>Mã OTP của bạn là: <b style='font-size:20px;color:#2563eb;'>" + otp + "</b></p>"
                + "<p>Mã có hiệu lực trong vòng 5 phút và chỉ sử dụng một lần.</p>";
        emailService.sendEmail(normalizedEmail, subject, body);
    }

    @Override
    @Transactional
    public void sendRegisterOtp(String email, String recipientName) {
        send(email, recipientName, "REGISTER", "VideoHub - Xác nhận đăng ký tài khoản");
    }

    @Override
    @Transactional
    public void sendResetPasswordOtp(String email, String recipientName) {
        send(email, recipientName, "RESET_PASSWORD", "VideoHub - OTP đặt lại mật khẩu");
    }

    private boolean verify(String email, String otp, String type) {
        if (email == null || otp == null || otp.isBlank()) {
            return false;
        }
        String normalizedEmail = email.trim().toLowerCase();
        OtpToken token = repository
                .findTopByEmailAndTypeAndUsedFalseOrderByCreatedAtDesc(normalizedEmail, type)
                .orElse(null);

        if (token == null || token.getExpiresAt().isBefore(LocalDateTime.now())
                || token.getAttempts() >= MAX_ATTEMPTS) {
            return false;
        }

        token.setAttempts(token.getAttempts() + 1);
        if (!passwordEncoder.matches(otp.trim(), token.getOtpHash())) {
            repository.save(token);
            return false;
        }

        token.setUsed(true);
        repository.save(token);
        return true;
    }

    @Override
    @Transactional
    public boolean verifyRegisterOtp(String email, String otp) {
        return verify(email, otp, "REGISTER");
    }

    @Override
    @Transactional
    public boolean verifyResetPasswordOtp(String email, String otp) {
        return verify(email, otp, "RESET_PASSWORD");
    }
}
