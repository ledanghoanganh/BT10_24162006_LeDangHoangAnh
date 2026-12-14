package com.hoanganh.baitap10.service;

public interface IOtpService {
    void sendRegisterOtp(String email, String recipientName);

    boolean verifyRegisterOtp(String email, String otp);

    void sendResetPasswordOtp(String email, String recipientName);

    boolean verifyResetPasswordOtp(String email, String otp);
}
