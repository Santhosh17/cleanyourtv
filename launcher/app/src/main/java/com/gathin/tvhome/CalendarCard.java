package com.gathin.tvhome;

import android.content.Context;
import android.database.Cursor;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.net.Uri;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.KeyEvent;
import android.view.SoundEffectConstants;
import android.view.View;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * The small month calendar beside the weather cards (Launcher settings > Weather > Calendar): a month with today
 * circled and a dot under each marked day, the Kannada lunar month and samvatsara, and a line naming the next marked
 * day. The Weather add-on supplies the days (India's holidays read online, the Kannada panchanga worked out on the
 * TV); the launcher itself never goes online. Drawn on one canvas: no child views to lay out.
 *
 * Up from a tile below it focuses it (MainActivity); it takes focus no other way, so the focus finder never lands
 * on it. OK starts picking a date: the arrows move a day or a week, Channel/Page Up and Down or Rewind and Fast
 * forward a month, and the line shows the picked day's events. Back, or Down when not picking, returns to the tile;
 * Up goes to the top bar.
 */
public final class CalendarCard extends View {
    static final String URI = "content://io.github.sumyabazar1.weather.home/calendar";
    static final int PUBLIC = 0, FESTIVAL = 1, MOON = 2, LUNAR = 3, PANCHANGA = 4;
    private static final int[] DOT = {0xFFFF5252, 0xFFFFB300, 0xFF81D4FA};

    /** What the launcher does when focus leaves, and how it asks for another month's days. */
    interface Host {
        void calendarUp();
        void calendarDown();
        void calendarMonth(YearMonth month);
    }

    /** One marked day from the add-on. */
    static final class Mark {
        final int kind;
        final String name;

        Mark(int kind, String name) {
            this.kind = kind;
            this.name = name;
        }
    }

    /** One month's answer from the add-on: marked days and lunar months by yyyyMMdd. */
    static final class Days {
        final YearMonth month;
        final TreeMap<Integer, List<Mark>> marks = new TreeMap<>();
        final TreeMap<Integer, String> lunar = new TreeMap<>();
        /** The day's panchanga lines (tithi, nakshatra, Rahu kala, Gulika, Yamaganda). */
        final TreeMap<Integer, String[]> panchanga = new TreeMap<>();

        Days(YearMonth month) {
            this.month = month;
        }
    }

    /** Off the main thread. Null without the add-on, or with one too old to know the calendar. */
    static Days read(Context context, YearMonth month) {
        try (Cursor c = context.getContentResolver().query(Uri.parse(URI), null, month.toString(), null, null)) {
            if (c == null || c.getColumnIndex("date") < 0) return null;
            Days days = new Days(month);
            while (c.moveToNext()) {
                int date = c.getInt(0), kind = c.getInt(1);
                if (kind == LUNAR) days.lunar.put(date, c.getString(2));
                else if (kind == PANCHANGA) days.panchanga.put(date, c.getString(2).split("\n"));
                else if (kind >= 0) days.marks.computeIfAbsent(date, d -> new ArrayList<>()).add(new Mark(kind, c.getString(2)));
            }
            return days;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private final float dp;
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG), fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint line = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private Host host;
    private Days days;
    private LocalDate today = LocalDate.now();
    /** The month on screen, and the picked day while picking (null otherwise). */
    private YearMonth shown = YearMonth.now();
    private LocalDate picked;
    private int backgroundAlpha;

    public CalendarCard(Context context, AttributeSet attrs) {
        super(context, attrs);
        dp = getResources().getDisplayMetrics().density;
        setFocusable(false);
    }

    void setHost(Host host) {
        this.host = host;
    }

    YearMonth shownMonth() {
        return shown;
    }

    /** New days from the add-on; ignored when they are for a month no longer on screen. */
    void show(Days days, int backgroundPercent) {
        backgroundAlpha = Math.round(backgroundPercent * 2.55f);
        today = LocalDate.now();
        // Not picking: back to this month. At power-on the clock can read an old date (March 2026 on the 55U6K)
        // until it syncs, and the card would otherwise stay on that month.
        if (picked == null && !isFocused()) shown = YearMonth.from(today);
        if (!days.month.equals(shown)) return;
        this.days = days;
        invalidate();
    }

    /** Up from a tile below: focusable for as long as it holds the focus. */
    void take() {
        setFocusable(true);
        requestFocus();
        playSoundEffect(SoundEffectConstants.NAVIGATION_UP);
    }

    @Override
    protected void onFocusChanged(boolean gained, int direction, Rect previous) {
        super.onFocusChanged(gained, direction, previous);
        if (!gained) {
            setFocusable(false);
            picked = null;
            showMonth(YearMonth.from(LocalDate.now()));
        }
        invalidate();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (host == null) return super.onKeyDown(keyCode, event);
        int month = monthStep(keyCode);
        if (picked == null) {
            switch (keyCode) {
                case KeyEvent.KEYCODE_DPAD_CENTER:
                case KeyEvent.KEYCODE_ENTER:
                case KeyEvent.KEYCODE_NUMPAD_ENTER:
                    pick(shown.equals(YearMonth.from(today)) ? today : shown.atDay(1));
                    return true;
                case KeyEvent.KEYCODE_DPAD_UP:
                    host.calendarUp();
                    return true;
                case KeyEvent.KEYCODE_DPAD_DOWN:
                    host.calendarDown();
                    return true;
                case KeyEvent.KEYCODE_DPAD_LEFT:
                case KeyEvent.KEYCODE_DPAD_RIGHT:
                case KeyEvent.KEYCODE_BACK:
                    return true;   // nothing focusable beside it; Back acts on release
                default:
                    if (month != 0) pick((shown.equals(YearMonth.from(today)) ? today : shown.atDay(1)).plusMonths(month));
                    return month != 0 || super.onKeyDown(keyCode, event);
            }
        }
        switch (keyCode) {
            case KeyEvent.KEYCODE_DPAD_LEFT: pick(picked.minusDays(1)); return true;
            case KeyEvent.KEYCODE_DPAD_RIGHT: pick(picked.plusDays(1)); return true;
            case KeyEvent.KEYCODE_DPAD_UP: pick(picked.minusWeeks(1)); return true;
            case KeyEvent.KEYCODE_DPAD_DOWN: pick(picked.plusWeeks(1)); return true;
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER:
            case KeyEvent.KEYCODE_BACK:
                return true;
            default:
                if (month != 0) pick(picked.plusMonths(month));
                return month != 0 || super.onKeyDown(keyCode, event);
        }
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (host != null && keyCode == KeyEvent.KEYCODE_BACK) {
            if (!event.isCanceled()) host.calendarDown();
            return true;
        }
        return super.onKeyUp(keyCode, event);
    }

    private static int monthStep(int keyCode) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_CHANNEL_UP:
            case KeyEvent.KEYCODE_PAGE_DOWN:
            case KeyEvent.KEYCODE_MEDIA_FAST_FORWARD:
                return 1;
            case KeyEvent.KEYCODE_CHANNEL_DOWN:
            case KeyEvent.KEYCODE_PAGE_UP:
            case KeyEvent.KEYCODE_MEDIA_REWIND:
                return -1;
            default:
                return 0;
        }
    }

    private void pick(LocalDate date) {
        picked = date;
        showMonth(YearMonth.from(date));
        playSoundEffect(SoundEffectConstants.CLICK);
        invalidate();
    }

    private void showMonth(YearMonth month) {
        if (month.equals(shown)) return;
        shown = month;
        days = null;   // until the add-on answers: the grid without dots
        if (host != null) host.calendarMonth(month);
    }

    /** The size before MainActivity fits it to the free space (placeCalendar sets exact layout params). */
    private static final float W = 196, H = 176;

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        setMeasuredDimension(MeasureSpec.getMode(widthSpec) == MeasureSpec.EXACTLY ? MeasureSpec.getSize(widthSpec) : Math.round(W * dp),
                MeasureSpec.getMode(heightSpec) == MeasureSpec.EXACTLY ? MeasureSpec.getSize(heightSpec) : Math.round(H * dp));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        boolean focused = isFocused();
        int alpha = focused ? Math.max(backgroundAlpha, 110) : backgroundAlpha;
        box.set(dp, dp, getWidth() - dp, getHeight() - dp);
        if (alpha > 0) {
            fill.setStyle(Paint.Style.FILL);
            fill.setColor(Color.argb(alpha, 0, 0, 0));
            canvas.drawRoundRect(box, 14 * dp, 14 * dp, fill);
        }
        if (focused) {
            fill.setStyle(Paint.Style.STROKE);
            fill.setStrokeWidth(2 * dp);
            fill.setColor(0xE6FFFFFF);
            canvas.drawRoundRect(box, 14 * dp, 14 * dp, fill);
            fill.setStyle(Paint.Style.FILL);
        }
        // Everything scales with the tighter of its width and height; the spare height decides the rows and whether
        // the panchanga fits.
        LocalDate focusDay = picked != null ? picked : shown.equals(YearMonth.from(today)) ? today : null;
        String[] lines = focusDay == null || days == null ? null : days.panchanga.get(key(focusDay));
        int lead = shown.atDay(1).getDayOfWeek().getValue() % 7;   // Sunday first, as Indian calendars print it
        int weeks = (lead + shown.lengthOfMonth() + 6) / 7;   // 4 to 6
        float k = Math.max(0.7f, Math.min(1.35f, Math.min(getWidth() / (W * dp), getHeight() / (H * dp))));
        // Smaller text rather than fewer panchanga lines, down to 80%: header, weeks, gap, lines, footer, padding.
        if (lines != null) k = Math.min(k, Math.max(0.8f, getHeight() / ((67 + weeks * 14 + lines.length * 12.5f + 29.5f) * dp)));
        float u = dp * k;
        float pad = 9 * u, cell = (getWidth() - 2 * pad) / 7f;

        text.setTextAlign(Paint.Align.LEFT);
        text.setTypeface(Typeface.DEFAULT_BOLD);
        text.setTextSize(13 * u);
        text.setColor(Color.WHITE);
        canvas.drawText(shown.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())), pad, pad + 12 * u, text);
        text.setTypeface(Typeface.DEFAULT);
        String lunar = lunarFor(focusDay != null ? focusDay : shown.atDay(1));
        if (lunar != null) {
            text.setTextSize(10.5f * u);
            text.setColor(0xFFFFD54F);
            canvas.drawText(lunar, pad, pad + 27 * u, text);
        }

        String bottom = picked != null ? dayLine(picked) : focusDay != null ? nextLine() : null;
        float lineH = 12.5f * u, top = pad + 40 * u;
        float rowMin = 14 * u, rowMax = 24 * u;
        float footer = (bottom != null ? lineH + 8 * u : 0) + pad;
        // As many panchanga lines as fit under the grid, the most looked-for first (tithi, nakshatra, Rahu kala).
        int fit = lines == null ? 0 : (int) Math.max(0, Math.min(lines.length,
                (getHeight() - top - footer - weeks * rowMin - 10 * u) / lineH));
        if (lines != null) lines = keep(lines, fit);
        float panchangaH = fit == 0 ? 0 : fit * lineH + 10 * u;   // a gap below the dots
        float row = Math.max(rowMin, Math.min(rowMax, (getHeight() - top - footer - panchangaH) / weeks));

        text.setTextAlign(Paint.Align.CENTER);
        text.setTextSize(9.5f * u);
        String[] initials = {"S", "M", "T", "W", "T", "F", "S"};
        for (int i = 0; i < 7; i++) {
            text.setColor(i == 0 ? 0xCCFF8A80 : 0x99FFFFFF);
            canvas.drawText(initials[i], pad + cell * (i + 0.5f), top, text);
        }

        text.setTextSize(10.5f * u);
        float circle = Math.min(7.5f * u, row * 0.46f);
        for (int d = 1; d <= shown.lengthOfMonth(); d++) {
            LocalDate date = shown.atDay(d);
            int slot = lead + d - 1;
            float cx = pad + cell * (slot % 7 + 0.5f), cy = top + row * (slot / 7 + 1);
            List<Mark> marks = days == null ? null : days.marks.get(key(date));
            boolean holiday = slot % 7 == 0 || has(marks, PUBLIC);
            if (date.equals(picked)) {
                fill.setStyle(Paint.Style.STROKE);
                fill.setStrokeWidth(1.5f * u);
                fill.setColor(0xFFFFD54F);
                box.set(cx - cell / 2 + u, cy - 3.5f * u - row / 2, cx + cell / 2 - u, cy - 3.5f * u + row / 2);
                canvas.drawRoundRect(box, 4 * u, 4 * u, fill);
                fill.setStyle(Paint.Style.FILL);
            }
            if (date.equals(today)) {
                fill.setColor(Color.WHITE);
                canvas.drawCircle(cx, cy - 3.5f * u, circle, fill);
                text.setColor(0xFF111111);
            } else {
                text.setColor(holiday ? 0xFFFF8A80 : 0xE6FFFFFF);
            }
            canvas.drawText(Integer.toString(d), cx, cy, text);
            if (marks != null) {
                int n = Math.min(3, marks.size());
                for (int i = 0; i < n; i++) {
                    fill.setColor(DOT[marks.get(i).kind]);
                    canvas.drawCircle(cx + (i - (n - 1) / 2f) * 4 * u, cy + 4 * u, 1.4f * u, fill);
                }
            }
        }

        line.set(text);
        line.setTextAlign(Paint.Align.LEFT);
        float width = getWidth() - 2 * pad, y = getHeight() - footer;
        if (fit > 0) {
            line.setTextSize(9.5f * u);
            float ly = y - (lines.length - 1) * lineH - 3 * u;   // the lines sit on the footer; the gap stays above
            for (int i = 0; i < lines.length; i++, ly += lineH) {
                line.setColor(i < 2 ? 0xF2FFFFFF : lines[i].startsWith("ರಾಹು") ? 0xFFFF8A80 : 0xB3FFFFFF);
                canvas.drawText(TextUtils.ellipsize(lines[i], line, width, TextUtils.TruncateAt.END).toString(), pad, ly, line);
            }
        }
        if (bottom != null) {
            line.setTextSize(10.5f * u);
            line.setColor(picked != null ? 0xFFFFD54F : 0xE6FFFFFF);
            canvas.drawText(TextUtils.ellipsize(bottom, line, width, TextUtils.TruncateAt.END).toString(),
                    pad, getHeight() - pad, line);
        }
    }

    /** The first {@code n} lines by importance (tithi, nakshatra, Rahu kala, Gulika, Yamaganda), in their own order. */
    static String[] keep(String[] lines, int n) {
        int[] priority = {0, 1, 2, 3, 4};
        boolean[] kept = new boolean[lines.length];
        for (int i = 0; i < n && i < priority.length; i++) if (priority[i] < lines.length) kept[priority[i]] = true;
        List<String> out = new ArrayList<>();
        for (int i = 0; i < lines.length; i++) if (kept[i]) out.add(lines[i]);
        return out.toArray(new String[0]);
    }

    private String lunarFor(LocalDate date) {
        Map.Entry<Integer, String> e = days == null ? null : days.lunar.floorEntry(key(date));
        return e == null ? null : e.getValue();
    }

    /** "Thu 24 · ಹುಣ್ಣಿಮೆ, Christmas Eve", or "Thu 24 · No events": the picked day. */
    private String dayLine(LocalDate date) {
        List<Mark> marks = days == null ? null : days.marks.get(key(date));
        String names = marks == null ? getContext().getString(R.string.calendar_no_events) : names(marks);
        return date.format(DateTimeFormatter.ofPattern("EEE d", Locale.getDefault())) + " · " + names;
    }

    /** "Today · Christmas" or "Sat 5 · ಏಕಾದಶಿ": the first marked day from today on. */
    private String nextLine() {
        Map.Entry<Integer, List<Mark>> e = days == null ? null : days.marks.ceilingEntry(key(today));
        if (e == null) return null;
        LocalDate date = LocalDate.of(e.getKey() / 10000, e.getKey() / 100 % 100, e.getKey() % 100);
        String when = date.equals(today) ? getContext().getString(R.string.calendar_today)
                : date.format(DateTimeFormatter.ofPattern("EEE d", Locale.getDefault()));
        return when + " · " + names(e.getValue());
    }

    private static String names(List<Mark> marks) {
        StringBuilder names = new StringBuilder();
        for (Mark m : marks) {
            if (names.length() > 0) names.append(", ");
            names.append(m.name);
        }
        return names.toString();
    }

    private static boolean has(List<Mark> marks, int kind) {
        if (marks != null) for (Mark m : marks) if (m.kind == kind) return true;
        return false;
    }

    static int key(LocalDate d) {
        return d.getYear() * 10000 + d.getMonthValue() * 100 + d.getDayOfMonth();
    }
}
