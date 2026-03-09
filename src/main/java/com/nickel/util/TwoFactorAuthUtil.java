package com.nickel.util;

import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import com.warrenstrange.googleauth.GoogleAuthenticatorQRGenerator;

public final class TwoFactorAuthUtil {

    private static final GoogleAuthenticator AUTHENTICATOR = new GoogleAuthenticator();

    private TwoFactorAuthUtil() {
    }

    public static String generateSecret() {
        GoogleAuthenticatorKey key = AUTHENTICATOR.createCredentials();
        return key.getKey();
    }

    public static boolean verifyCode(String secret, String code) {
        if (secret == null || secret.isBlank() || code == null || code.isBlank()) {
            return false;
        }
        try {
            int intCode = Integer.parseInt(code.trim());
            return AUTHENTICATOR.authorize(secret.trim(), intCode);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static String buildOtpAuthUri(String issuer, String accountName, String secret) {
        return GoogleAuthenticatorQRGenerator.getOtpAuthURL(issuer, accountName, secret);
    }
}
