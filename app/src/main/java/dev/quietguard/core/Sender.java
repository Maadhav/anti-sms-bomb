package dev.quietguard.core;

import java.util.Locale;

/**
 * Turns the sender a phone shows into a short name people recognise and a key for counting.
 *
 * Indian bulk senders arrive as "VM-AMAZON" or "JD-SWIGGY-S": two letters for the operator and
 * circle, the registered header, and since 2025 a suffix for the message type (S service,
 * T transactional, P promotional, G government). Only the header identifies the business.
 */
public final class Sender {
    private Sender() {}

    /** A display name: the bare header for bulk senders, the number as given for phone numbers. */
    public static String name(String raw) {
        if (raw == null) return "";
        String s = raw.trim();
        if (s.isEmpty()) return "";
        if (looksLikeNumber(s)) return s;
        String upper = s.toUpperCase(Locale.ROOT);
        if (upper.matches("[A-Z0-9]{2}-[A-Z0-9]{2,11}(-[STPG])?")) {
            upper = upper.substring(3);
            if (upper.matches(".+-[STPG]")) upper = upper.substring(0, upper.length() - 2);
            return upper;
        }
        return s;
    }

    /** A stable key so that the same sender counts once however it was formatted. */
    public static String key(String raw) {
        if (raw == null) return "";
        String s = raw.trim();
        if (looksLikeNumber(s)) {
            String digits = s.replaceAll("[^0-9]", "");
            // Compare on the national part so +91 98xxx and 098xxx are one sender.
            return digits.length() > 10 ? digits.substring(digits.length() - 10) : digits;
        }
        return name(s).toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }

    private static boolean looksLikeNumber(String s) {
        return s.matches("[+]?[0-9 ()\\-]{3,20}");
    }
}
