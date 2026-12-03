package com.scanaura.common.util;

import java.security.SecureRandom;

/** Short, human-readable references. Database unique constraints remain the final collision guard. */
public final class ReferenceCodeGenerator {
    private static final char[] ALPHABET = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ".toCharArray();
    private static final SecureRandom RANDOM = new SecureRandom();
    private ReferenceCodeGenerator() {}
    public static String generate(String prefix) {
        StringBuilder value = new StringBuilder(prefix).append('-');
        for (int i = 0; i < 6; i++) value.append(ALPHABET[RANDOM.nextInt(ALPHABET.length)]);
        return value.toString();
    }
}
