package io.github.sumyabazar1.weather;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.junit.Test;

public class KannadaTest {
    private final Kannada mysuru = new Kannada(12.30, 76.64, ZoneId.of("Asia/Kolkata"));

    @Test
    public void deepavali2024IsAshwayujaAmavasyaInKrodhi() {
        assertEquals(Kannada.AMAVASYA, mysuru.day(LocalDate.of(2024, 11, 1)));
        assertEquals("ಆಶ್ವಯುಜ · ಕ್ರೋಧಿ", mysuru.month(LocalDate.of(2024, 11, 1)));
    }

    @Test
    public void holi2025IsPhalgunaHunnime() {
        assertEquals(Kannada.HUNNIME, mysuru.day(LocalDate.of(2025, 3, 14)));
        assertEquals("ಫಾಲ್ಗುಣ · ಕ್ರೋಧಿ", mysuru.month(LocalDate.of(2025, 3, 14)));
        assertNull(mysuru.day(LocalDate.of(2025, 3, 18)));
    }

    @Test
    public void ugadiStartsTheNewSamvatsara() {
        // Ugadi 2025 was 30 March: Vishvavasu from then.
        assertEquals("ಚೈತ್ರ · ವಿಶ್ವಾವಸು", mysuru.month(LocalDate.of(2025, 4, 2)));
    }

    @Test
    public void everyMonthHasOneAmavasyaAndTwoEkadashis() {
        int amavasya = 0, ekadashi = 0;
        for (LocalDate d = LocalDate.of(2026, 1, 1); d.getYear() == 2026; d = d.plusDays(1)) {
            String n = mysuru.day(d);
            if (Kannada.AMAVASYA.equals(n)) amavasya++;
            if (Kannada.EKADASHI.equals(n)) ekadashi++;
        }
        assertEquals("amavasya", 12, amavasya);
        assertEquals("ekadashi", true, ekadashi >= 24 && ekadashi <= 26);   // 2026 has an adhika month
    }

    @Test
    public void icsParsesPublicHolidaysAndFestivals() {
        List<String> got = Holidays.parse("BEGIN:VEVENT\r\nDTSTART;VALUE=DATE:20270126\r\nDESCRIPTION:Public holiday\r\n"
                + "SUMMARY:Republic Day\r\nEND:VEVENT\r\nBEGIN:VEVENT\r\nDTSTART;VALUE=DATE:20270114\r\n"
                + "DESCRIPTION:Observance\\nTo hide observances\\, go to Google Calendar Setting\r\n s > Holidays\r\n"
                + "SUMMARY:Makar Sankranti\\, Pongal\r\nEND:VEVENT\r\n");
        assertEquals("20270126|P|Republic Day", got.get(0));
        assertEquals("20270114|O|Makar Sankranti, Pongal", got.get(1));
    }

    @Test
    public void panchangaLinesForDeepavali2024() {
        String[] lines = mysuru.panchanga(LocalDate.of(2024, 11, 1)).split("\n");
        assertEquals(4, lines.length);
        assertEquals(true, lines[0].startsWith(Kannada.AMAVASYA + " · "));
        // Friday's Rahu kala is the fourth eighth of the day, from about 10:30 in Mysuru then.
        assertEquals(true, lines[2].startsWith("ರಾಹುಕಾಲ 10:"));
        assertEquals(true, lines[3].startsWith("ಗುಳಿಕ "));
    }
}
