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

    static final String[] TITHI = {"ಪಾಡ್ಯ", "ಬಿದಿಗೆ", "ತದಿಗೆ", "ಚೌತಿ", "ಪಂಚಮಿ", "ಷಷ್ಠಿ", "ಸಪ್ತಮಿ", "ಅಷ್ಟಮಿ", "ನವಮಿ",
            "ದಶಮಿ", "ಏಕಾದಶಿ", "ದ್ವಾದಶಿ", "ತ್ರಯೋದಶಿ", "ಚತುರ್ದಶಿ"};
    static final String[] NAKSHATRA = {"ಅಶ್ವಿನಿ", "ಭರಣಿ", "ಕೃತ್ತಿಕಾ", "ರೋಹಿಣಿ", "ಮೃಗಶಿರ", "ಆರ್ದ್ರಾ", "ಪುನರ್ವಸು", "ಪುಷ್ಯ",
            "ಆಶ್ಲೇಷ", "ಮಘ", "ಹುಬ್ಬ", "ಉತ್ತರ", "ಹಸ್ತ", "ಚಿತ್ತ", "ಸ್ವಾತಿ", "ವಿಶಾಖ", "ಅನುರಾಧ", "ಜ್ಯೇಷ್ಠ", "ಮೂಲ", "ಪೂರ್ವಾಷಾಢ",
            "ಉತ್ತರಾಷಾಢ", "ಶ್ರವಣ", "ಧನಿಷ್ಠ", "ಶತಭಿಷ", "ಪೂರ್ವಾಭಾದ್ರ", "ಉತ್ತರಾಭಾದ್ರ", "ರೇವತಿ"};
    /** The eighth of the daylight each weekday gives up, Sunday first (addons/hindu-calendar Muhurta). */
    private static final int[] RAHU = {8, 2, 7, 5, 6, 4, 3}, GULIKA = {7, 6, 5, 4, 3, 2, 1}, YAMA = {5, 4, 3, 2, 1, 7, 6};
    private static final double NAKSHATRA_ARC = 360 / 27.0;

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

    static String tithiName(int tithi) {
        if (tithi == 15) return HUNNIME;
        if (tithi == 30) return AMAVASYA;
        return (tithi > 15 ? "ಕೃಷ್ಣ " : "ಶುಕ್ಲ ") + TITHI[(tithi - 1) % 15];
    }

    /**
     * The day's panchanga as printed, one line each: the tithi and nakshatra at sunrise with the time each ends ("+1"
     * past midnight), Rahu kala, then Gulika and Yamaganda (sunrise and sunset are on the weather card). Times are 24-hour, at the TV's zone.
     */
    String panchanga(LocalDate date) {
        long[] riseSet = Astro.sunriseSunset(date, lat, lon, zone);
        long rise = sunrise(date), set = riseSet != null ? riseSet[1] : rise + 12 * 3600_000L;
        double jd = Astro.julianDay(rise);
        int tithi = tithi(rise);
        long tithiEnd = Astro.millis(Astro.nextCrossing(jd, tithi * 12.0, Astro::elongation));
        int star = (int) Math.floor(Astro.siderealMoon(jd) / NAKSHATRA_ARC);
        long starEnd = Astro.millis(Astro.nextCrossing(jd, (star + 1) * NAKSHATRA_ARC, Astro::siderealMoon));
        int weekday = date.getDayOfWeek().getValue() % 7;   // Sunday 0
        long eighth = (set - rise) / 8;
        return tithiName(tithi) + " · " + until(tithiEnd, date) + "\n"
                + NAKSHATRA[star] + " · " + until(starEnd, date) + "\n"
                + "ರಾಹುಕಾಲ " + window(rise, eighth, RAHU[weekday]) + "\n"
                + "ಗುಳಿಕ " + window(rise, eighth, GULIKA[weekday]) + " · ಯಮಗಂಡ " + window(rise, eighth, YAMA[weekday]);
    }

    private String until(long millis, LocalDate date) {
        long days = java.time.temporal.ChronoUnit.DAYS.between(date,
                java.time.Instant.ofEpochMilli(millis).atZone(zone).toLocalDate());
        return time(millis) + (days > 0 ? " +" + days : "") + " ವರೆಗೆ";
    }

    private String window(long rise, long eighth, int part) {
        return time(rise + eighth * (part - 1)) + "–" + time(rise + eighth * part);
    }

    private String time(long millis) {
        return java.time.Instant.ofEpochMilli(millis).atZone(zone).toLocalTime()
                .format(java.time.format.DateTimeFormatter.ofPattern("H:mm"));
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
