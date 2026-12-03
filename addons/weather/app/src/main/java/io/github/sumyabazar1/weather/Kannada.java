package io.github.sumyabazar1.weather;

import java.time.LocalDate;
import java.time.ZoneId;

/**
 * The Kannada panchanga's marked days and month, worked out on the TV (Astro): Karnataka follows the amanta calendar
 * (months run new moon to new moon) with the Shalivahana Shaka year and its samvatsara name. A day takes the tithi
 * running at its sunrise, as printed panchangas do.
 */
final class Kannada {
    static final String AMAVASYA = "ಅಮಾವಾಸ್ಯೆ", HUNNIME = "ಹುಣ್ಣಿಮೆ", EKADASHI = "ಏಕಾದಶಿ", ADHIKA = "ಅಧಿಕ ";
    static final String[] MONTHS = {"ಚೈತ್ರ", "ವೈಶಾಖ", "ಜ್ಯೇಷ್ಠ", "ಆಷಾಢ", "ಶ್ರಾವಣ", "ಭಾದ್ರಪದ", "ಆಶ್ವಯುಜ", "ಕಾರ್ತೀಕ",
            "ಮಾರ್ಗಶಿರ", "ಪುಷ್ಯ", "ಮಾಘ", "ಫಾಲ್ಗುಣ"};
    static final String[] SAMVATSARA = {"ಪ್ರಭವ", "ವಿಭವ", "ಶುಕ್ಲ", "ಪ್ರಮೋದೂತ", "ಪ್ರಜೋತ್ಪತ್ತಿ", "ಆಂಗೀರಸ", "ಶ್ರೀಮುಖ", "ಭಾವ",
            "ಯುವ", "ಧಾತೃ", "ಈಶ್ವರ", "ಬಹುಧಾನ್ಯ", "ಪ್ರಮಾಥಿ", "ವಿಕ್ರಮ", "ವೃಷ", "ಚಿತ್ರಭಾನು", "ಸ್ವಭಾನು", "ತಾರಣ", "ಪಾರ್ಥಿವ",
            "ವ್ಯಯ", "ಸರ್ವಜಿತ್", "ಸರ್ವಧಾರಿ", "ವಿರೋಧಿ", "ವಿಕೃತಿ", "ಖರ", "ನಂದನ", "ವಿಜಯ", "ಜಯ", "ಮನ್ಮಥ", "ದುರ್ಮುಖಿ",
            "ಹೇವಿಳಂಬಿ", "ವಿಳಂಬಿ", "ವಿಕಾರಿ", "ಶಾರ್ವರಿ", "ಪ್ಲವ", "ಶುಭಕೃತ್", "ಶೋಭಕೃತ್", "ಕ್ರೋಧಿ", "ವಿಶ್ವಾವಸು", "ಪರಾಭವ",
            "ಪ್ಲವಂಗ", "ಕೀಲಕ", "ಸೌಮ್ಯ", "ಸಾಧಾರಣ", "ವಿರೋಧಿಕೃತ್", "ಪರಿಧಾವಿ", "ಪ್ರಮಾದಿ", "ಆನಂದ", "ರಾಕ್ಷಸ", "ನಳ", "ಪಿಂಗಳ",
            "ಕಾಳಯುಕ್ತಿ", "ಸಿದ್ಧಾರ್ಥಿ", "ರೌದ್ರಿ", "ದುರ್ಮತಿ", "ದುಂದುಭಿ", "ರುಧಿರೋದ್ಗಾರಿ", "ರಕ್ತಾಕ್ಷಿ", "ಕ್ರೋಧನ", "ಅಕ್ಷಯ"};

    private final double lat, lon;
    private final ZoneId zone;

    Kannada(double lat, double lon, ZoneId zone) {
        this.lat = lat;
        this.lon = lon;
        this.zone = zone;
    }

    long sunrise(LocalDate date) {
        long[] riseSet = Astro.sunriseSunset(date, lat, lon, zone);
        return riseSet != null ? riseSet[0] : date.atTime(6, 0).atZone(zone).toInstant().toEpochMilli();
    }

    /** 1 (Shukla Pratipada) to 30 (Amavasya). */
    static int tithi(long millis) {
        return (int) Math.floor(Astro.elongation(Astro.julianDay(millis)) / 12) + 1;
    }

    static String marked(int tithi) {
        if (tithi == 15) return HUNNIME;
        if (tithi == 30) return AMAVASYA;
        return tithi == 11 || tithi == 26 ? EKADASHI : null;
    }

    /** The day's marked name, or null. A tithi that begins and ends between two sunrises belongs to the first day. */
    String day(LocalDate date) {
        int at = tithi(sunrise(date)), next = tithi(sunrise(date.plusDays(1)));
        String name = marked(at);
        if (next != at) for (int t = at % 30 + 1; name == null && t != next; t = t % 30 + 1) name = marked(t);
        return name;
    }

    /** "ಮಾರ್ಗಶಿರ · ಪರಾಭವ": the lunar month running at the date's sunrise and its samvatsara. */
    String month(LocalDate date) {
        double jd = Astro.julianDay(sunrise(date));
        double start = Astro.previousCrossing(jd, 0, Astro::elongation);
        double end = Astro.nextCrossing(start + 0.01, 0, Astro::elongation);
        // An amanta month is named for the sign the Sun enters during it; with no entry it is the adhika month.
        int sign = (int) (Astro.siderealSun(start) / 30), endSign = (int) (Astro.siderealSun(end) / 30);
        int index = (sign + 1) % 12;
        // Ugadi (Chaitra) opens the Shaka year, so January to April before it is still last year's.
        int shaka = date.getYear() - (date.getMonthValue() <= 4 && index >= 9 ? 79 : 78);
        return (sign == endSign ? ADHIKA : "") + MONTHS[index] + " · " + SAMVATSARA[(shaka + 11) % 60];
    }
}
