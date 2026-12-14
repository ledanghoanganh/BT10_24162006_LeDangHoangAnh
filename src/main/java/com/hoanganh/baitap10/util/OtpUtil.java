package com.hoanganh.baitap10.util;

import java.security.SecureRandom;

public final class OtpUtil {
    private static final SecureRandom RANDOM = new SecureRandom();

    private OtpUtil() {
    }

    public static String generateOTP() {
        return String.valueOf(100000 + RANDOM.nextInt(900000));
    }
}