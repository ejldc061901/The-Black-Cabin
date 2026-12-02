package com.blackcabin.domain;

import java.security.SecureRandom;

/** Generates non-guessable public booking references (IDOR mitigation). */
public final class ReferenceCode {

    private static final char[] ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789".toCharArray();
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int LENGTH = 8;

    private ReferenceCode() {
    }

    public static String generate() {
        StringBuilder builder = new StringBuilder("BC-");
        for (int i = 0; i < LENGTH; i++) {
            builder.append(ALPHABET[RANDOM.nextInt(ALPHABET.length)]);
        }
        return builder.toString();
    }
}
