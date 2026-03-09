package com.nickel.util;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;

import java.util.Optional;
import java.util.regex.Pattern;

public final class InputSanitizer {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    );

    private InputSanitizer() {
    }

    public static String cleanText(String input, int maxLen) {
        if (input == null) return "";
        String cleaned = Jsoup.clean(input.trim(), Safelist.none());
        return truncate(cleaned, maxLen);
    }

    public static String cleanMultilineText(String input, int maxLen) {
        if (input == null) return "";
        String cleaned = Jsoup.clean(input.trim(), Safelist.none());
        return truncate(cleaned, maxLen);
    }

    public static Optional<String> cleanEmail(String email) {
        if (email == null || email.isBlank()) return Optional.empty();
        String trimmed = email.trim().toLowerCase();
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) return Optional.empty();
        return Optional.of(Jsoup.clean(trimmed, Safelist.none()));
    }

    public static String cleanUrlOrEmpty(String url) {
        if (url == null || url.isBlank()) return "";
        String cleaned = Jsoup.clean(url.trim(), Safelist.none());
        return truncate(cleaned, 2048);
    }

    private static String truncate(String s, int maxLen) {
        if (s == null) return "";
        if (s.length() <= maxLen) return s;
        return s.substring(0, maxLen);
    }
}
