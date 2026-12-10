package io.aetherium.api;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class VersionRangeTest {
    @Test
    void comparesSemanticVersionsNumerically() {
        assertTrue(SemanticVersion.parse("1.10.0").compareTo(SemanticVersion.parse("1.9.9")) > 0);
        assertEquals(0, SemanticVersion.parse("2.0.0").compareTo(SemanticVersion.parse("2.0.0")));
    }

    @Test
    void supportsAnyExactAndComparatorRanges() {
        assertTrue(VersionRange.parse("*").includes("99.0.0"));
        assertTrue(VersionRange.parse("1.2.3").includes("1.2.3"));
        assertFalse(VersionRange.parse("1.2.3").includes("1.2.4"));
        assertTrue(VersionRange.parse(">=1.2.0 <2.0.0").includes("1.9.9"));
        assertFalse(VersionRange.parse(">=1.2.0 <2.0.0").includes("2.0.0"));
    }

    @Test
    void supportsCaretAndTildeRanges() {
        assertTrue(VersionRange.parse("^1.2.3").includes("1.9.0"));
        assertFalse(VersionRange.parse("^1.2.3").includes("2.0.0"));
        assertTrue(VersionRange.parse("^0.2.3").includes("0.2.9"));
        assertFalse(VersionRange.parse("^0.2.3").includes("0.3.0"));
        assertTrue(VersionRange.parse("~1.2.3").includes("1.2.99"));
        assertFalse(VersionRange.parse("~1.2.3").includes("1.3.0"));
    }

    @Test
    void rejectsMalformedVersionsAndRanges() {
        assertThrows(IllegalArgumentException.class, () -> SemanticVersion.parse("1.2"));
        assertThrows(IllegalArgumentException.class, () -> SemanticVersion.parse("01.2.3"));
        assertThrows(IllegalArgumentException.class, () -> VersionRange.parse(">=not-a-version"));
        assertThrows(IllegalArgumentException.class, () -> VersionRange.parse(" "));
    }
}
