package com.github.ik.utils;

public class StringUtils {

    /**
     * Checks if a string is {@code null}, empty, or contains only whitespace characters (Java 8 compatible).
     *
     * @param str the string to check
     * @return {@code true} if the string is null or blank, {@code false} otherwise
     */
    public static boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }

    public static boolean isNotBlank(String str) {
        return !isBlank(str);
    }

}
