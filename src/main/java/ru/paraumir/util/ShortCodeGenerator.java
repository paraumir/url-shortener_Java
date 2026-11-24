package ru.paraumir.util;

import java.security.SecureRandom;

public class ShortCodeGenerator {

    private static final String ALPHABET =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789_";

    private static final int DEFAULT_CODE_LENGTH = 10;

    private final SecureRandom random;
    private final int codeLength;

    public ShortCodeGenerator() {
        this(DEFAULT_CODE_LENGTH);
    }

    public ShortCodeGenerator(int codeLength) {
        if (codeLength <= 0) {
            throw new IllegalArgumentException(
                    "Code length must be greater than zero"
            );
        }

        this.codeLength = codeLength;
        this.random = new SecureRandom();
    }

    /**
     * Generates a random code of the configured length.
     */
    public String generate() {
        StringBuilder code = new StringBuilder(codeLength);

        for (int i = 0; i < codeLength; i++) {
            int index = random.nextInt(ALPHABET.length());
            code.append(ALPHABET.charAt(index));
        }

        return code.toString();
    }
}