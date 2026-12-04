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
 * no account and has nothing to do with anyone's own calendar. Read every hour while the TV is on: an hourly alarm
 * that does not wake the TV (Sync, which refreshes the weather too), and Home's calendar query when the last read is
 * older than that.
 */
final class Holidays {
    static final String URL = "https://calendar.google.com/calendar/ical/"
            + "en.indian%23holiday%40group.v.calendar.google.com/public/basic.ics";
    static final long REFRESH_MS = 3600_000L;

    /** Reads the list again when the last read is an hour old, or always with {@code force}; offline keeps the last. */
    static synchronized void refresh(android.content.Context context, boolean force) {
        android.content.SharedPreferences h = context.getSharedPreferences("holidays", 0);
        if (!force && System.currentTimeMillis() - h.getLong("at", 0) < REFRESH_MS) return;
        try {
            List<String> lines = parse(fetch());
            if (!lines.isEmpty()) {
                h.edit().putString("list", android.text.TextUtils.join("\n", lines))
                        .putLong("at", System.currentTimeMillis()).apply();
            }
        } catch (IOException | RuntimeException e) {
            // offline: keep the last list, try again at the next hour
        }
    }

    /**
     * The next read an hour ahead, within 5 minutes: set at boot, each time it fires (Sync) and at each of Home's
     * calendar queries (which read the list themselves when it is an hour old). RTC: it waits while the TV sleeps.
     */
    static void schedule(android.content.Context context) {
        context.getSystemService(android.app.AlarmManager.class).setWindow(android.app.AlarmManager.RTC,
                System.currentTimeMillis() + REFRESH_MS, 5 * 60_000L, android.app.PendingIntent.getBroadcast(context, 0,
                        new android.content.Intent(context, Sync.class), android.app.PendingIntent.FLAG_IMMUTABLE));
    }

    /**
     * The hourly alarm and boot: sets the next alarm, reads the holidays list, and refreshes both weather readings
     * (a query of HomeProvider fetches when its reading is older than Forecast.REFRESH_MS, 30 minutes), off the main
     * thread. So the weather stays at most an hour old while the TV is on, even with Home not showing.
     */
    public static final class Sync extends android.content.BroadcastReceiver {
        @Override
        public void onReceive(android.content.Context context, android.content.Intent intent) {
            schedule(context);
            PendingResult done = goAsync();
            new Thread(() -> {
                try {
                    refresh(context, true);   // an inexact alarm can come a few minutes early
                    for (String reading : new String[]{"now", "now2"}) {
                        try (android.database.Cursor c = context.getContentResolver().query(
                                android.net.Uri.parse("content://io.github.sumyabazar1.weather.home/" + reading),
                                null, null, null, null)) {
                            if (c != null) c.getCount();
                        } catch (RuntimeException e) {
                            // offline: the next hour tries again
                        }
                    }
                } finally {
                    done.finish();
                }
            }, "holidays").start();
        }
    }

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
