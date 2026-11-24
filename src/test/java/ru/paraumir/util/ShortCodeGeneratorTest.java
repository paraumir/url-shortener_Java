package ru.paraumir.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShortCodeGeneratorTest {

    private final ShortCodeGenerator generator =
            new ShortCodeGenerator();

    @Test
    void shouldGenerateCodeWithDefaultLength() {
        String code = generator.generate();

        assertEquals(10, code.length());
    }

    @Test
    void shouldGenerateCodeWithCustomLength() {
        ShortCodeGenerator customGenerator =
                new ShortCodeGenerator(15);

        String code = customGenerator.generate();

        assertEquals(15, code.length());
    }

    @Test
    void shouldGenerateOnlyAllowedCharacters() {
        String code = generator.generate();

        assertTrue(code.matches("[A-Za-z0-9_]+"));
    }

    @Test
    void shouldGenerateNonEmptyCode() {
        String code = generator.generate();

        assertFalse(code.isEmpty());
    }

    @Test
    void shouldRejectZeroLength() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ShortCodeGenerator(0)
        );
    }

    @Test
    void shouldRejectNegativeLength() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ShortCodeGenerator(-5)
        );
    }

    @Test
    void shouldGenerateDifferentCodesInTypicalCases() {
        String first = generator.generate();
        String second = generator.generate();

        assertNotEquals(first, second);
    }
}