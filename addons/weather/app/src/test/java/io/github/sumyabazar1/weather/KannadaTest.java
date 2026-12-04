package io.github.sumyabazar1.weather;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

public class KannadaTest {
    private final Kannada mysuru = new Kannada(12.30, 76.64, ZoneId.of("Asia/Kolkata"));

    private List<String> names(int y, int m, int d) {
        List<String> out = new ArrayList<>();
        for (Object[] mark : mysuru.marks(LocalDate.of(y, m, d))) out.add((String) mark[1]);
        return out;
    }

    @Test
    public void deepavali2024IsAshwayujaAmavasyaInKrodhi() {
        assertTrue(names(2024, 11, 1).contains(Kannada.AMAVASYA));
        assertEquals("ಆಶ್ವಯುಜ · ಕ್ರೋಧಿ", mysuru.month(LocalDate.of(2024, 11, 1)));
        assertTrue(names(2024, 11, 2).contains("ಬಲಿಪಾಡ್ಯಮಿ"));
    }

    @Test
    public void holi2025IsPhalgunaHunnime() {
        assertTrue(names(2025, 3, 14).contains(Kannada.HUNNIME));
        assertEquals("ಫಾಲ್ಗುಣ · ಕ್ರೋಧಿ", mysuru.month(LocalDate.of(2025, 3, 14)));
    }

    @Test
    public void ugadiStartsTheNewSamvatsara() {
        assertEquals("ಚೈತ್ರ · ವಿಶ್ವಾವಸು", mysuru.month(LocalDate.of(2025, 4, 2)));
        assertTrue(names(2026, 3, 19).contains("ಯುಗಾದಿ"));
    }

    @Test
    public void knownVrataDays() {
        assertTrue(names(2026, 2, 15).contains("ಮಹಾ ಶಿವರಾತ್ರಿ"));
        assertTrue(names(2025, 12, 30).contains("ವೈಕುಂಠ " + Kannada.EKADASHI));
    }

    @Test
    public void everyMonthHasItsVrataDays() {
        int amavasya = 0, ekadashi = 0, sankashti = 0, pradosha = 0, shivaratri = 0;
        for (LocalDate d = LocalDate.of(2026, 1, 1); d.getYear() == 2026; d = d.plusDays(1)) {
            for (Object[] mark : mysuru.marks(d)) {
                String n = (String) mark[1];
                if (n.endsWith(Kannada.AMAVASYA)) amavasya++;
                if (n.endsWith(Kannada.EKADASHI)) ekadashi++;
                if (n.equals("ಸಂಕಷ್ಟ ಚತುರ್ಥಿ")) sankashti++;
                if (n.equals("ಪ್ರದೋಷ")) pradosha++;
                if (n.endsWith("ಶಿವರಾತ್ರಿ")) shivaratri++;
            }
        }
        // 2026 has an adhika month, so 12 or 13 of the monthly ones and 24 to 26 of the twice-monthly ones.
        assertTrue("amavasya " + amavasya, amavasya >= 12 && amavasya <= 13);
        assertTrue("ekadashi " + ekadashi, ekadashi >= 24 && ekadashi <= 26);
        assertTrue("sankashti " + sankashti, sankashti >= 12 && sankashti <= 13);
        assertTrue("pradosha " + pradosha, pradosha >= 24 && pradosha <= 26);
        assertTrue("shivaratri " + shivaratri, shivaratri >= 12 && shivaratri <= 13);
    }

    @Test
    public void panchangaLinesForDeepavali2024() {
        String[] lines = mysuru.panchanga(LocalDate.of(2024, 11, 1)).split("\n");
        assertEquals(5, lines.length);
        assertTrue(lines[0].startsWith(Kannada.AMAVASYA + " · "));
        // Friday's Rahu kala is the fourth eighth of the day, from about 10:30 in Mysuru then, so across noon.
        assertTrue(lines[2], lines[2].matches("ರಾಹುಕಾಲ 10:\\d\\d am–12:\\d\\d pm"));
        // Gulika is the second eighth, all morning: am once. Yamaganda the seventh, all afternoon: pm once.
        assertTrue(lines[3], lines[3].matches("ಗುಳಿಕ \\d:\\d\\d–\\d:\\d\\d am"));
        assertTrue(lines[4], lines[4].matches("ಯಮಗಂಡ \\d:\\d\\d–\\d:\\d\\d pm"));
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
}
