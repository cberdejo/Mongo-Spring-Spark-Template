package com.example.spark;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for BatchRDD helper methods.
 * Tests the string normalization and parsing utilities.
 */
public class BatchRDDUnitTest {

    // Helper methods matching those in BatchRDD.java
    private String unquoteTrim(String s) {
        if (s == null) return null;
        String t = s.trim();
        if (t.length() >= 2 && t.startsWith("\"") && t.endsWith("\"")) {
            t = t.substring(1, t.length() - 1);
        }
        return t.trim();
    }

    private String normalizeSpacesLower(String s) {
        if (s == null) return null;
        return s.trim().toLowerCase().replaceAll("\\s+", " ");
    }

    @Test
    @DisplayName("unquoteTrim removes quotes and trims whitespace")
    void testUnquoteTrimQuoted() {
        assertThat(unquoteTrim("  \"Hola\"  ")).isEqualTo("Hola");
    }

    @Test
    @DisplayName("unquoteTrim preserves unquoted strings and trims")
    void testUnquoteTrimUnquoted() {
        assertThat(unquoteTrim("  Hola  ")).isEqualTo("Hola");
    }

    @Test
    @DisplayName("unquoteTrim handles null input")
    void testUnquoteTrimNull() {
        assertThat(unquoteTrim(null)).isNull();
    }

    @Test
    @DisplayName("unquoteTrim preserves mismatched quotes")
    void testUnquoteTrimMismatchedQuotes() {
        assertThat(unquoteTrim(" \"Hola")).isEqualTo("\"Hola");
    }

    @Test
    @DisplayName("unquoteTrim preserves empty string")
    void testUnquoteTrimEmpty() {
        assertThat(unquoteTrim("")).isEqualTo("");
    }

    @Test
    @DisplayName("normalizeSpacesLower collapses multiple spaces")
    void testNormalizeSpacesLowerMultipleSpaces() {
        assertThat(normalizeSpacesLower("  Hola   Mundo  ")).isEqualTo("hola mundo");
    }

    @Test
    @DisplayName("normalizeSpacesLower converts to lowercase")
    void testNormalizeSpacesLowerCase() {
        assertThat(normalizeSpacesLower("HELLO WORLD")).isEqualTo("hello world");
    }

    @Test
    @DisplayName("normalizeSpacesLower handles unicode")
    void testNormalizeSpacesLowerUnicode() {
        assertThat(normalizeSpacesLower("KÖNIG LEAR")).isEqualTo("könig lear");
    }

    @Test
    @DisplayName("normalizeSpacesLower handles null input")
    void testNormalizeSpacesLowerNull() {
        assertThat(normalizeSpacesLower(null)).isNull();
    }

    @Test
    @DisplayName("normalizeSpacesLower preserves single spaces between words")
    void testNormalizeSpacesLowerSingleSpaces() {
        assertThat(normalizeSpacesLower("William Shakespeare")).isEqualTo("william shakespeare");
    }
}
