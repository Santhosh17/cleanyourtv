package com.gathin.tvhome;

import android.content.Context;
import android.database.Cursor;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.net.Uri;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;

/**
 * The small month calendar beside the weather cards (Launcher settings > Weather > Calendar): this month with today
 * circled and a dot under each marked day, the Kannada lunar month and samvatsara, and the next marked day. The
 * Weather add-on supplies the days (India's holidays read online, the Kannada panchanga worked out on the TV); the
 * launcher itself never goes online. Drawn on one canvas: no child views to lay out.
 */
public final class CalendarCard extends View {
    static final Uri URI = Uri.parse("content://io.github.sumyabazar1.weather.home/calendar");
    static final int PUBLIC = 0, FESTIVAL = 1, MOON = 2;
    private static final int[] DOT = {0xFFFF5252, 0xFFFFB300, 0xFF81D4FA};

    /** One marked day from the add-on. */
    static final class Mark {
        final int kind;
        final String name;

        Mark(int kind, String name) {
            this.kind = kind;
            this.name = name;
        }
    }

    /** What the add-on returned: the lunar month line and the marked days by yyyyMMdd. */
    static final class Days {
        String lunar = "";
        final TreeMap<Integer, List<Mark>> marks = new TreeMap<>();
    }

    /** Off the main thread. Null without the add-on, or with one too old to know the calendar. */
    static Days read(Context context, YearMonth month) {
        try (Cursor c = context.getContentResolver().query(URI, null, month.toString(), null, null)) {
            if (c == null || c.getColumnIndex("date") < 0) return null;
            Days days = new Days();
            while (c.moveToNext()) {
                int date = c.getInt(0);
                if (date == 0) days.lunar = c.getString(2);
                else days.marks.computeIfAbsent(date, d -> new ArrayList<>()).add(new Mark(c.getInt(1), c.getString(2)));
            }
            return days;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private final float dp;
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG), fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private Days days;
    private LocalDate today = LocalDate.now();
    private int backgroundAlpha;

    public CalendarCard(Context context, AttributeSet attrs) {
        super(context, attrs);
        dp = getResources().getDisplayMetrics().density;
        text.setTextAlign(Paint.Align.CENTER);
    }

    void show(Days days, int backgroundPercent) {
        this.days = days;
        today = LocalDate.now();
        backgroundAlpha = Math.round(backgroundPercent * 2.55f);
        invalidate();
    }

    private static final float W = 196, H = 176;

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        setMeasuredDimension(Math.round(W * dp), Math.round(H * dp));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (days == null) return;
        if (backgroundAlpha > 0) {
            fill.setColor(Color.argb(backgroundAlpha, 0, 0, 0));
            box.set(0, 0, getWidth(), getHeight());
            canvas.drawRoundRect(box, 14 * dp, 14 * dp, fill);
        }
        float pad = 8 * dp, cell = (getWidth() - 2 * pad) / 7f;
        YearMonth month = YearMonth.from(today);

        text.setTextAlign(Paint.Align.LEFT);
        text.setTypeface(Typeface.DEFAULT_BOLD);
        text.setTextSize(13 * dp);
        text.setColor(Color.WHITE);
        canvas.drawText(month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())), pad, pad + 12 * dp, text);
        text.setTypeface(Typeface.DEFAULT);
        text.setTextSize(10.5f * dp);
        text.setColor(0xFFFFD54F);
        canvas.drawText(days.lunar, pad, pad + 27 * dp, text);

        text.setTextAlign(Paint.Align.CENTER);
        float y = pad + 42 * dp;
        text.setTextSize(9.5f * dp);
        String[] initials = {"S", "M", "T", "W", "T", "F", "S"};
        for (int i = 0; i < 7; i++) {
            text.setColor(i == 0 ? 0xCCFF8A80 : 0x99FFFFFF);
            canvas.drawText(initials[i], pad + cell * (i + 0.5f), y, text);
        }

        int lead = month.atDay(1).getDayOfWeek().getValue() % 7;   // Sunday first, as Indian calendars print it
        float row = 16 * dp;
        text.setTextSize(10.5f * dp);
        for (int d = 1; d <= month.lengthOfMonth(); d++) {
            int slot = lead + d - 1;
            float cx = pad + cell * (slot % 7 + 0.5f), cy = y + row * (slot / 7 + 1);
            List<Mark> marks = days.marks.get(key(month.atDay(d)));
            boolean holiday = slot % 7 == 0 || has(marks, PUBLIC);
            if (d == today.getDayOfMonth()) {
                fill.setColor(Color.WHITE);
                canvas.drawCircle(cx, cy - 3.5f * dp, 7.5f * dp, fill);
                text.setColor(0xFF111111);
            } else {
                text.setColor(holiday ? 0xFFFF8A80 : 0xE6FFFFFF);
            }
            canvas.drawText(Integer.toString(d), cx, cy, text);
            if (marks != null) {
                int n = Math.min(3, marks.size());
                for (int i = 0; i < n; i++) {
                    fill.setColor(DOT[marks.get(i).kind]);
                    canvas.drawCircle(cx + (i - (n - 1) / 2f) * 4 * dp, cy + 4 * dp, 1.4f * dp, fill);
                }
            }
        }

        String next = nextLine();
        if (next != null) {
            text.setTextAlign(Paint.Align.LEFT);
            text.setTextSize(10.5f * dp);
            text.setColor(0xE6FFFFFF);
            float width = getWidth() - 2 * pad;
            canvas.drawText(TextUtils.ellipsize(next, new android.text.TextPaint(text), width, TextUtils.TruncateAt.END)
                    .toString(), pad, getHeight() - pad, text);
        }
    }

    /** "Today · Christmas" or "Sat 5 · ಏಕಾದಶಿ": the first marked day from today on. */
    private String nextLine() {
        java.util.Map.Entry<Integer, List<Mark>> e = days.marks.ceilingEntry(key(today));
        if (e == null) return null;
        LocalDate date = LocalDate.of(e.getKey() / 10000, e.getKey() / 100 % 100, e.getKey() % 100);
        StringBuilder names = new StringBuilder();
        for (Mark m : e.getValue()) {
            if (names.length() > 0) names.append(", ");
            names.append(m.name);
        }
        String when = date.equals(today) ? getContext().getString(R.string.calendar_today)
                : date.format(DateTimeFormatter.ofPattern("EEE d", Locale.getDefault()));
        return when + " · " + names;
    }

    private static boolean has(List<Mark> marks, int kind) {
        if (marks != null) for (Mark m : marks) if (m.kind == kind) return true;
        return false;
    }

    static int key(LocalDate d) {
        return d.getYear() * 10000 + d.getMonthValue() * 100 + d.getDayOfMonth();
    }
}
