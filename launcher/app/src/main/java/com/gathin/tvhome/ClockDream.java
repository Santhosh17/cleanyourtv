package com.gathin.tvhome;

import android.service.dreams.DreamService;

/**
 * Screensaver: the launcher's thin clock and date on black, over a slow ambient glow (ClockScene), with Home's
 * second and third clocks under them when world_clock is on (their cities from Launcher settings > Clock), and Home's
 * calendar beside them (from the Weather add-on, display only).
 * No network, no images: cheap enough for a 1 GB TV.
 */
public class ClockDream extends DreamService {

    private ClockScene scene;

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(LauncherLocale.wrap(base));   // the theme's locale, as ClockActivity
    }

    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        setInteractive(false);   // any key wakes the TV back to where it was
        setFullscreen(true);
        setScreenBright(false);
        setContentView(R.layout.dream_clock);
        if (getResources().getBoolean(R.bool.world_clock)) showWorldClocks();
        ClockFormat.apply(getWindow().getDecorView(), Config.load(this).clockFormat);
        showCalendar();   // before the scene: its space is kept from the first layout, so the first spot fits it
        scene = new ClockScene(getWindow().getDecorView());
        scene.useHomeWallpaper(this);
    }

    /** Home's calendar beside the clock (Launcher settings > Screensaver > Calendar), its days read off the main thread. */
    private void showCalendar() {
        android.content.SharedPreferences prefs = getSharedPreferences(Config.SETTINGS_NAME, MODE_PRIVATE);
        if (!prefs.getBoolean(LauncherSettingsActivity.DREAM_CALENDAR_KEY, true) || !WeatherNow.installed(this)) return;
        CalendarCard card = findViewById(R.id.dreamCalendar);
        card.setVisibility(android.view.View.INVISIBLE);   // its place, empty until its days arrive
        android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
        new Thread(() -> {
            CalendarCard.Days days = CalendarCard.read(getApplicationContext(), java.time.YearMonth.now());
            main.post(() -> {
                if (card.getWindowToken() == null) return;
                card.setVisibility(days == null ? android.view.View.GONE : android.view.View.VISIBLE);
                if (days == null) return;
                card.show(days, prefs.getInt(LauncherSettingsActivity.CALENDAR_OPACITY_KEY, 0));
            });
        }, "dream-calendar").start();
    }

    private void showWorldClocks() {
        findViewById(R.id.dreamWorld).setVisibility(android.view.View.VISIBLE);
        int[][] ids = {{R.id.dreamWorld2City, R.id.dreamWorld2Time, R.id.dreamWorld2Ampm},
                {R.id.dreamWorld3City, R.id.dreamWorld3Time, R.id.dreamWorld3Ampm}};
        for (int slot = 2; slot <= 3; slot++) {
            int[] id = ids[slot - 2];
            String zone = WorldClock.zone(this, slot);
            ((android.widget.TextView) findViewById(id[0])).setText(WorldClock.cityName(this, slot));
            ((android.widget.TextClock) findViewById(id[1])).setTimeZone(zone);
            ((android.widget.TextClock) findViewById(id[2])).setTimeZone(zone);
        }
    }

    @Override
    public void onDreamingStarted() {
        super.onDreamingStarted();
        scene.start();
    }

    @Override
    public void onDreamingStopped() {
        scene.stop();
        super.onDreamingStopped();
    }

    @Override
    public void onDetachedFromWindow() {
        if (scene != null) scene.stop();
        super.onDetachedFromWindow();
    }
}
