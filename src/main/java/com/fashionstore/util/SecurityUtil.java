package com.fashionstore.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * CSRF token generation/validation and role authorization helpers.
 */
public final class SecurityUtil {

    public static final String CSRF_ATTR = "csrfToken";
    private static final SecureRandom RANDOM = new SecureRandom();

    private SecurityUtil() {
    }

    public static String getOrCreateCsrfToken(HttpSession session) {
        Object existing = session.getAttribute(CSRF_ATTR);
        if (existing instanceof String token && !token.isEmpty()) {
            return token;
        }
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        session.setAttribute(CSRF_ATTR, token);
        return token;
    }

    public static boolean isValidCsrf(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        Object expectedObj = session.getAttribute(CSRF_ATTR);
        if (!(expectedObj instanceof String expected) || expected.isEmpty()) {
            return false;
        }
        String submitted = request.getParameter("_csrf");
        if (submitted == null || submitted.isEmpty()) {
            submitted = request.getHeader("X-CSRF-Token");
        }
        if (submitted == null || submitted.isEmpty()) {
            return false;
        }
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                submitted.getBytes(StandardCharsets.UTF_8)
        );
    }

    public static boolean isAdmin(HttpSession session) {
        if (session == null || session.getAttribute("userId") == null) {
            return false;
        }
        Object emailObj = session.getAttribute("userEmail");
        if (!(emailObj instanceof String email) || email.isBlank()) {
            return false;
        }
        String configured = DBConnection.getConfigValue("FASHIONSTORE_ADMIN_EMAILS", "admin.emails");
        if (configured.isEmpty()) {
            return false;
        }
        String normalized = email.trim().toLowerCase();
        for (String allowed : configured.split(",")) {
            if (allowed.trim().equalsIgnoreCase(normalized)) {
                return true;
            }
        }
        return false;
    }
}
