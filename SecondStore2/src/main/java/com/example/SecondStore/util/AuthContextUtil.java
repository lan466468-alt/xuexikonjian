package com.example.SecondStore.util;

import javax.servlet.http.HttpServletRequest;

public final class AuthContextUtil {

    private AuthContextUtil() {
    }

    public static String getRole(HttpServletRequest request) {
        Object role = request.getAttribute("authRole");
        return role == null ? null : role.toString();
    }

    public static Integer getUserId(HttpServletRequest request) {
        Object userId = request.getAttribute("authUserId");
        if (userId instanceof Integer) {
            return (Integer) userId;
        }
        if (userId == null) {
            return null;
        }
        return Integer.parseInt(userId.toString());
    }

    public static boolean isAdmin(HttpServletRequest request) {
        return "admin".equals(getRole(request));
    }

    public static void requireSelfOrAdmin(HttpServletRequest request, Integer targetUserId, String message) {
        if (isAdmin(request)) {
            return;
        }
        Integer currentUserId = getUserId(request);
        if (currentUserId == null || targetUserId == null || !currentUserId.equals(targetUserId)) {
            throw new IllegalStateException(message);
        }
    }

    public static void requireCondition(boolean expression, String message) {
        if (!expression) {
            throw new IllegalStateException(message);
        }
    }
}
