package com.gathin.tvhome;

import static org.junit.Assert.assertArrayEquals;

import org.junit.Test;

public class CalendarCardTest {
    private static final String[] LINES = {"tithi", "star", "rahu", "gulika", "yama"};

    @Test
    public void shortCardKeepsTheMostLookedForLinesInOrder() {
        assertArrayEquals(new String[0], CalendarCard.keep(LINES, 0));
        assertArrayEquals(new String[]{"tithi", "star"}, CalendarCard.keep(LINES, 2));
        assertArrayEquals(new String[]{"tithi", "star", "rahu"}, CalendarCard.keep(LINES, 3));
        assertArrayEquals(new String[]{"tithi", "star", "rahu", "gulika"}, CalendarCard.keep(LINES, 4));
        assertArrayEquals(LINES, CalendarCard.keep(LINES, 5));
    }
}
