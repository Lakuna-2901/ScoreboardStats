package com.github.games647.scoreboardstats.variables;

import com.github.games647.scoreboardstats.Version;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Version Test class
 *
 * @see Version
 */
public class VersionTest {

    @Test
    public void testParsing() {
        //Plugin Parsing of FactionsUUID; shouldn't fail
        Version.parse("1.6.9.5-U0.1.12-SNAPSHOT");
    }

    @Test
    public void testComparison() {
        Version low = new Version(1, 5, 4);
        Version high = new Version(1, 8, 5);

        assertEquals(1, high.compareTo(low));
        assertEquals(-1, low.compareTo(high));

        Version higher = new Version(1, 5, 5);
        assertEquals(1, higher.compareTo(low));
        assertEquals(-1, low.compareTo(higher));

        Version equal = new Version(1, 2, 3);
        Version equal1 = new Version(1, 2, 3);
        assertEquals(0, equal.compareTo(equal1));
        assertEquals(0, equal1.compareTo(equal1));
    }
}
