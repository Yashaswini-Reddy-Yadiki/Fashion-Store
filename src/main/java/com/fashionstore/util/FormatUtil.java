package com.fashionstore.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Shared HTML escaping, image URL resolution, and currency formatting helpers for JSPs.
 */
public final class FormatUtil {

    private static final Locale INDIA_LOCALE = new Locale("en", "IN");

    private FormatUtil() {
    }

    public static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }

    public static String formatPrice(BigDecimal price) {
        if (price == null) {
            return "0.00";
        }
        NumberFormat formatter = NumberFormat.getNumberInstance(INDIA_LOCALE);
        formatter.setMinimumFractionDigits(2);
        formatter.setMaximumFractionDigits(2);
        return formatter.format(price);
    }

    public static String resolveImageUrl(String imageUrl, String contextPath) {
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            return "";
        }
        String path = imageUrl.trim();
        if (path.startsWith("https://") || path.startsWith("http://") || path.startsWith("data:")) {
            return path;
        }
        if (path.startsWith("/")) {
            return contextPath + path;
        }
        return contextPath + "/" + path;
    }
}
