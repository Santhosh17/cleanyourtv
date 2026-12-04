package com.gathin.tvhome;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class WeatherNowTest {
    @Test public void compassHasEightPoints() {
        assertEquals("N", WeatherNow.compass(0));
        assertEquals("N", WeatherNow.compass(350));
        assertEquals("NE", WeatherNow.compass(40));
        assertEquals("S", WeatherNow.compass(180));
        assertEquals("NW", WeatherNow.compass(315));
        assertEquals("N", WeatherNow.compass(360));
    }

    @Test public void wearFollowsFeelsLikeRainAndSun() {
        assertTrue(WeatherNow.wear(-3, false, false).endsWith("Coat"));
        assertTrue(WeatherNow.wear(5, false, false).endsWith("Coat"));
        assertTrue(WeatherNow.wear(12, false, false).endsWith(" Jacket"));
        assertTrue(WeatherNow.wear(18, false, false).endsWith("Light jacket"));
        assertTrue(WeatherNow.wear(27, false, false).endsWith("T-shirt"));
        assertTrue(WeatherNow.wear(33, false, false).endsWith("Shorts"));
        assertTrue(WeatherNow.wear(10, true, false).endsWith("☂️"));
        assertTrue(WeatherNow.wear(30, true, true).endsWith("☂️ 🧴"));
    }

    @Test public void rainTodayNeedsAChanceOrAnAmount() {
        org.junit.Assert.assertFalse(WeatherNow.rainLikely(51, 0, 0.0));    // drizzle code, 0%, no rain: say nothing
        org.junit.Assert.assertTrue(WeatherNow.rainLikely(61, 40, 0.0));
        org.junit.Assert.assertTrue(WeatherNow.rainLikely(61, 0, 0.3));
        org.junit.Assert.assertTrue(WeatherNow.rainLikely(61, -1, -1));     // nothing else known: the code
        org.junit.Assert.assertFalse(WeatherNow.rainLikely(3, 90, 5.0));    // not a rain code
    }

    @Test public void hourLabelsKeepHalfHours() {
        org.junit.Assert.assertEquals("3pm", WeatherNow.hourLabel(15 * 60, false));
        org.junit.Assert.assertEquals("2:30pm", WeatherNow.hourLabel(14 * 60 + 30, false));
        org.junit.Assert.assertEquals("12am", WeatherNow.hourLabel(0, false));
        org.junit.Assert.assertEquals("12:30pm", WeatherNow.hourLabel(12 * 60 + 30, false));
        org.junit.Assert.assertEquals("14:30", WeatherNow.hourLabel(14 * 60 + 30, true));
    }
}
