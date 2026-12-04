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

    /** Ekadashi names by amanta month (Chaitra first), the bright fortnight's then the dark one's. */
    private static final String[] SHUKLA_EKADASHI = {"ಕಾಮದಾ", "ಮೋಹಿನಿ", "ನಿರ್ಜಲಾ", "ಶಯನಿ", "ಪುತ್ರದಾ", "ಪರಿವರ್ತಿನಿ",
            "ಪಾಶಾಂಕುಶಾ", "ಉತ್ಥಾನ", "ಮೋಕ್ಷದಾ", "ಪುತ್ರದಾ", "ಜಯಾ", "ಆಮಲಕೀ"};
    private static final String[] KRISHNA_EKADASHI = {"ವರೂಥಿನಿ", "ಅಪರಾ", "ಯೋಗಿನಿ", "ಕಾಮಿಕಾ", "ಅಜಾ", "ಇಂದಿರಾ", "ರಮಾ",
            "ಉತ್ಪನ್ನಾ", "ಸಫಲಾ", "ಷಟ್ತಿಲಾ", "ವಿಜಯಾ", "ಪಾಪಮೋಚನಿ"};
    /** Festivals Karnataka keeps on a bright-fortnight tithi: {month (Chaitra 0), tithi}, then the name. */
    private static final int[][] FESTIVAL_AT = {{0, 1}, {1, 3}, {1, 5}, {1, 14}, {4, 5}, {5, 3}, {5, 14}, {6, 9},
            {7, 1}, {7, 12}, {8, 6}, {8, 13}, {10, 7}};
    private static final String[] FESTIVAL = {"ಯುಗಾದಿ", "ಅಕ್ಷಯ ತೃತೀಯ · ಬಸವ ಜಯಂತಿ", "ಶಂಕರ ಜಯಂತಿ", "ನರಸಿಂಹ ಜಯಂತಿ",
            "ನಾಗರ ಪಂಚಮಿ", "ಸ್ವರ್ಣ ಗೌರಿ ವ್ರತ", "ಅನಂತ ಚತುರ್ದಶಿ", "ಆಯುಧ ಪೂಜೆ", "ಬಲಿಪಾಡ್ಯಮಿ", "ಉತ್ಥಾನ ದ್ವಾದಶಿ", "ಚಂಪಾ ಷಷ್ಠಿ",
            "ಹನುಮದ್ ವ್ರತ", "ರಥಸಪ್ತಮಿ"};
    static final int FESTIVAL_KIND = 1, VRATA_KIND = 2;
    private static final long HOUR = 3600_000L;

    /**
     * The day's marks as {kind, name}: festivals (FESTIVAL_KIND), and moon and vrata days (VRATA_KIND): Hunnime,
     * Amavasya (Mahalaya in Bhadrapada), each Ekadashi by name (Vaikuntha with the Sun in Dhanu), Pradosha
     * (Trayodashi at sunset), Sankashti (Krishna Chaturthi at moonrise, about 3 h 20 min after sunset), Masa or Maha
     * Shivaratri (Krishna Chaturdashi at midnight) and Varamahalakshmi (Shravana's Friday before Hunnime).
     * A day stands for the tithi at its sunrise and any that begins and ends before the next one; the evening and
     * night vratas go to the first of two days whose evening or midnight falls in the tithi.
     */
    java.util.List<Object[]> marks(LocalDate date) {
        java.util.List<Object[]> out = new java.util.ArrayList<>();
        long rise = sunrise(date);
        int at = tithi(rise), next = tithi(sunrise(date.plusDays(1)));
        int[] month = monthAt(rise), after = null;
        boolean adhika = month[1] == 1;
        java.util.List<Integer> covered = new java.util.ArrayList<>();
        covered.add(at);
        if (next != at) for (int t = at % 30 + 1; t != next; t = t % 30 + 1) covered.add(t);
        for (int t : covered) {
            int[] m = month;
            if (t < at) {   // past this day's new moon: a tithi of the next month
                if (after == null) after = monthAt(sunrise(date.plusDays(1)));
                m = after;
            }
            boolean mAdhika = m[1] == 1;
            if (t == 15) out.add(new Object[]{VRATA_KIND, HUNNIME});
            if (t == 30) out.add(new Object[]{VRATA_KIND, m[0] == 5 && !mAdhika ? "ಮಹಾಲಯ " + AMAVASYA : AMAVASYA});
            if (t == 11 || t == 26) out.add(new Object[]{VRATA_KIND, ekadashi(t, m[0], mAdhika, rise) + " " + EKADASHI});
            if (!mAdhika) {
                for (int i = 0; i < FESTIVAL_AT.length; i++) {
                    if (FESTIVAL_AT[i][0] == m[0] && FESTIVAL_AT[i][1] == t) out.add(new Object[]{FESTIVAL_KIND, FESTIVAL[i]});
                }
            }
        }
        if (firstWith(date, d -> sunset(d), 13, 28)) out.add(new Object[]{VRATA_KIND, "ಪ್ರದೋಷ"});
        if (firstWith(date, d -> sunset(d) + 10 * HOUR / 3, 19, 19)) out.add(new Object[]{VRATA_KIND, "ಸಂಕಷ್ಟ ಚತುರ್ಥಿ"});
        if (firstWith(date, d -> d.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli(), 29, 29)) {
            out.add(new Object[]{VRATA_KIND, month[0] == 10 && !adhika ? "ಮಹಾ ಶಿವರಾತ್ರಿ" : "ಮಾಸ ಶಿವರಾತ್ರಿ"});
        }
        if (month[0] == 4 && !adhika && date.getDayOfWeek() == java.time.DayOfWeek.FRIDAY && at >= 8 && at <= 15) {
            out.add(new Object[]{FESTIVAL_KIND, "ವರಮಹಾಲಕ್ಷ್ಮಿ ವ್ರತ"});
        }
        return out;
    }

    /** True when the tithi at {@code moment} of this day is {@code a} or {@code b} and was not at the day before's. */
    private boolean firstWith(LocalDate date, java.util.function.ToLongFunction<LocalDate> moment, int a, int b) {
        int t = tithi(moment.applyAsLong(date)), before = tithi(moment.applyAsLong(date.minusDays(1)));
        return (t == a || t == b) && t != before;
    }

    private long sunset(LocalDate date) {
        long[] riseSet = Astro.sunriseSunset(date, lat, lon, zone);
        return riseSet != null ? riseSet[1] : date.atTime(18, 0).atZone(zone).toInstant().toEpochMilli();
    }

    private static String ekadashi(int tithi, int month, boolean adhika, long rise) {
        if (adhika) return tithi == 11 ? "ಪದ್ಮಿನಿ" : "ಪರಮಾ";
        if (tithi == 11 && (int) (Astro.siderealSun(Astro.julianDay(rise)) / 30) == 8) return "ವೈಕುಂಠ";
        return (tithi == 11 ? SHUKLA_EKADASHI : KRISHNA_EKADASHI)[month];
    }

    /** The lunar month that started before the last new moon: kept, as a day after day walk asks for it often. */
    private double monthStart = Double.NaN, monthEnd;
    private int monthIndex, monthAdhika;

    /** {month index (Chaitra 0), 1 when adhika} at an instant. */
    int[] monthAt(long millis) {
        double jd = Astro.julianDay(millis);
        if (Double.isNaN(monthStart) || jd < monthStart || jd >= monthEnd) {
            monthStart = Astro.previousCrossing(jd, 0, Astro::elongation);
            monthEnd = Astro.nextCrossing(monthStart + 0.01, 0, Astro::elongation);
            // An amanta month is named for the sign the Sun enters during it; with no entry it is the adhika month.
            int sign = (int) (Astro.siderealSun(monthStart) / 30), endSign = (int) (Astro.siderealSun(monthEnd) / 30);
            monthIndex = (sign + 1) % 12;
            monthAdhika = sign == endSign ? 1 : 0;
        }
        return new int[]{monthIndex, monthAdhika};
    }

    static String tithiName(int tithi) {
        if (tithi == 15) return HUNNIME;
        if (tithi == 30) return AMAVASYA;
        return (tithi > 15 ? "ಕೃಷ್ಣ " : "ಶುಕ್ಲ ") + TITHI[(tithi - 1) % 15];
    }

    /**
     * The day's panchanga as printed, one line each: the tithi and nakshatra at sunrise with the time each ends ("+1"
     * past midnight), Rahu kala, Gulika and Yamaganda (sunrise and sunset are on the weather card). Times are 12-hour, at the TV's zone.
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
                + "ಗುಳಿಕ " + window(rise, eighth, GULIKA[weekday]) + "\n"
                + "ಯಮಗಂಡ " + window(rise, eighth, YAMA[weekday]);
    }

    private String until(long millis, LocalDate date) {
        long days = java.time.temporal.ChronoUnit.DAYS.between(date,
                java.time.Instant.ofEpochMilli(millis).atZone(zone).toLocalDate());
        return time(millis) + (days > 0 ? " +" + days : "") + " ವರೆಗೆ";
    }

    /** "3:05–4:31 pm", or "11:30 am–12:56 pm" across noon. */
    private String window(long rise, long eighth, int part) {
        String from = time(rise + eighth * (part - 1)), to = time(rise + eighth * part);
        String half = from.substring(from.length() - 2);
        return (to.endsWith(half) ? from.substring(0, from.length() - 3) : from) + "–" + to;
    }

    /** 12-hour time with am or pm ("3:05 pm"), at the TV's zone. */
    private String time(long millis) {
        return java.time.Instant.ofEpochMilli(millis).atZone(zone).toLocalTime()
                .format(java.time.format.DateTimeFormatter.ofPattern("h:mm a", java.util.Locale.ENGLISH)).toLowerCase(java.util.Locale.ENGLISH);
    }

    /** "ಮಾರ್ಗಶಿರ · ಪರಾಭವ": the lunar month running at the date's sunrise and its samvatsara. */
    String month(LocalDate date) {
        int[] month = monthAt(sunrise(date));
        // Ugadi (Chaitra) opens the Shaka year, so January to April before it is still last year's.
        int shaka = date.getYear() - (date.getMonthValue() <= 4 && month[0] >= 9 ? 79 : 78);
        return (month[1] == 1 ? ADHIKA : "") + MONTHS[month[0]] + " · " + SAMVATSARA[(shaka + 11) % 60];
    }
}
