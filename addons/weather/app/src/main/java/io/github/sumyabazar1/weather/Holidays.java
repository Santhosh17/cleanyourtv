package io.github.sumyabazar1.weather;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * India's holidays and festivals from Google's public "Holidays in India" calendar: a plain iCalendar file that needs
 * no account and has nothing to do with anyone's own calendar. It runs a few years ahead, so a weekly read is plenty.
 */
final class Holidays {
    static final String URL = "https://calendar.google.com/calendar/ical/"
            + "en.indian%23holiday%40group.v.calendar.google.com/public/basic.ics";
    static final long REFRESH_MS = 7 * 24 * 3600_000L;

    static String fetch() throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(URL).openConnection();
        c.setConnectTimeout(8000);
        c.setReadTimeout(15000);
        StringBuilder ics = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream(), StandardCharsets.UTF_8))) {
            for (String line; (line = r.readLine()) != null; ) ics.append(line).append('\n');
        } finally {
            c.disconnect();
        }
        return ics.toString();
    }

    /** "yyyyMMdd|P|Name" lines (P a public holiday, O a festival or observance), from an iCalendar file. */
    static List<String> parse(String ics) {
        List<String> out = new ArrayList<>();
        String date = null, kind = "O", name = null;
        // Long lines are folded onto the next, which starts with a space.
        for (String line : ics.replace("\r", "").replace("\n ", "").split("\n")) {
            if (line.equals("BEGIN:VEVENT")) {
                date = null;
                name = null;
                kind = "O";
            } else if (line.startsWith("DTSTART")) {
                String d = line.substring(line.indexOf(':') + 1);
                if (d.length() >= 8) date = d.substring(0, 8);
            } else if (line.startsWith("DESCRIPTION:")) {
                if (line.contains("Public holiday")) kind = "P";
            } else if (line.startsWith("SUMMARY:")) {
                name = line.substring(8).replace("\\,", ",").replace("\\;", ";").replace("|", " ").trim();
            } else if (line.equals("END:VEVENT") && date != null && date.matches("\\d{8}") && name != null) {
                out.add(date + "|" + kind + "|" + name);
            }
        }
        return out;
    }
}
