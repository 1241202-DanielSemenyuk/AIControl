package eapli.aisafe.util;

import java.util.Locale;

public final class TextNormalizer {

    public static String trim(final String value) {
        return value == null ? null : value.trim();
    }

    public static String lowerTrim(final String value) {
        final String trimmed = trim(value);
        return trimmed == null ? null : trimmed.toLowerCase(Locale.ROOT);
    }
}
