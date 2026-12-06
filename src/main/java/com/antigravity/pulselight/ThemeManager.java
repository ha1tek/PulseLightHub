package com.antigravity.pulselight;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;

import java.util.ArrayList;
import java.util.List;

public class ThemeManager {

    private static final String PREFS_NAME = "pulse_theme_prefs";
    private static final String KEY_BG_COLOR = "theme_bg_color";
    private static final String KEY_ACCENT_COLOR = "theme_accent_color";

    // Single motion easing curve across the entire interface: cubic-bezier(0.22, 1, 0.36, 1)
    public static final Interpolator EASE_OUT = new PathInterpolator(0.22f, 1.0f, 0.36f, 1.0f);

    // Quiet hairline borders derived from #EDEDED at 8% and 14% opacity
    public static final int HAIRLINE_SUBTLE = 0x14EDEDED;
    public static final int HAIRLINE_STRONG = 0x24EDEDED;

    public static class ColorOption {
        public final int color;
        public final String name;

        public ColorOption(int color, String name) {
            this.color = color;
            this.name = name;
        }
    }

    // Restrained dark hardware surfaces (low saturation, neutral graphite ramp by default)
    public static final ColorOption[] BG_OPTIONS = new ColorOption[]{
            new ColorOption(0xFF141415, "Графит"),
            new ColorOption(0xFF0F0F10, "Глубокий графит"),
            new ColorOption(0xFF161513, "Теплый графит"),
            new ColorOption(0xFF111317, "Ночной сланец"),
            new ColorOption(0xFF121514, "Базальт"),
            new ColorOption(0xFF151317, "Обсидиан")
    };

    // Preserves exact hex values mapped to launcher icon aliases
    public static final ColorOption[] ACCENT_OPTIONS = new ColorOption[]{
            new ColorOption(0xFFCCFF00, "Лайм"),
            new ColorOption(0xFF00F0FF, "Циан"),
            new ColorOption(0xFF10B981, "Изумруд"),
            new ColorOption(0xFFF59E0B, "Янтарь"),
            new ColorOption(0xFFFF3B30, "Алый"),
            new ColorOption(0xFFA855F7, "Фиолет"),
            new ColorOption(0xFFF8FAFC, "Белый"),
            new ColorOption(0xFFFF2E93, "Маджента")
    };

    public interface OnThemeChangeListener {
        void onThemeChanged(int bgColor, int accentColor);
    }

    private static final List<OnThemeChangeListener> sListeners = new ArrayList<>();

    public static void addListener(OnThemeChangeListener listener) {
        if (listener != null && !sListeners.contains(listener)) {
            sListeners.add(listener);
        }
    }

    public static void removeListener(OnThemeChangeListener listener) {
        sListeners.remove(listener);
    }

    public static int getBackgroundColor(Context context) {
        if (context == null) return BG_OPTIONS[0].color;
        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        int saved = sp.getInt(KEY_BG_COLOR, BG_OPTIONS[0].color);
        // Migrate legacy garish/bluish background presets cleanly onto the neutral hardware ramp
        for (ColorOption opt : BG_OPTIONS) {
            if (opt.color == saved) return saved;
        }
        return BG_OPTIONS[0].color;
    }

    public static void setBackgroundColor(Context context, int color) {
        if (context == null) return;
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putInt(KEY_BG_COLOR, color).apply();
        notifyListeners(color, getAccentColor(context));
    }

    public static int getAccentColor(Context context) {
        if (context == null) return ACCENT_OPTIONS[0].color;
        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return sp.getInt(KEY_ACCENT_COLOR, ACCENT_OPTIONS[0].color);
    }

    private static final String[] ALIAS_CLASSES = {
            "com.antigravity.pulselight.MainActivityLime",
            "com.antigravity.pulselight.MainActivityCyan",
            "com.antigravity.pulselight.MainActivityEmerald",
            "com.antigravity.pulselight.MainActivityAmber",
            "com.antigravity.pulselight.MainActivityRed",
            "com.antigravity.pulselight.MainActivityPurple",
            "com.antigravity.pulselight.MainActivityWhite",
            "com.antigravity.pulselight.MainActivityPink"
    };

    private static final int[] ALIAS_COLORS = {
            0xFFCCFF00,
            0xFF00F0FF,
            0xFF10B981,
            0xFFF59E0B,
            0xFFFF3B30,
            0xFFA855F7,
            0xFFF8FAFC,
            0xFFFF2E93
    };

    public static void updateAppIcon(Context context, int accentColor) {
        if (context == null) return;
        int targetIndex = 0;
        for (int i = 0; i < ALIAS_COLORS.length; i++) {
            if (ALIAS_COLORS[i] == accentColor) {
                targetIndex = i;
                break;
            }
        }

        try {
            android.content.pm.PackageManager pm = context.getPackageManager();
            String targetAlias = ALIAS_CLASSES[targetIndex];
            android.content.ComponentName targetComp = new android.content.ComponentName(context, targetAlias);
            int currentStatus = pm.getComponentEnabledSetting(targetComp);
            if (currentStatus == android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                return;
            }

            pm.setComponentEnabledSetting(targetComp,
                    android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    android.content.pm.PackageManager.DONT_KILL_APP);

            for (int i = 0; i < ALIAS_CLASSES.length; i++) {
                if (i != targetIndex) {
                    android.content.ComponentName otherComp = new android.content.ComponentName(context, ALIAS_CLASSES[i]);
                    pm.setComponentEnabledSetting(otherComp,
                            android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                            android.content.pm.PackageManager.DONT_KILL_APP);
                }
            }
        } catch (Throwable ignored) {}
    }

    public static void setAccentColor(Context context, int color) {
        if (context == null) return;
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putInt(KEY_ACCENT_COLOR, color).apply();
        updateAppIcon(context, color);
        notifyListeners(getBackgroundColor(context), color);
    }

    public static int getDeepestSurfaceColor(int bgColor) {
        int r = Math.max(0, Color.red(bgColor) - 5);
        int g = Math.max(0, Color.green(bgColor) - 5);
        int b = Math.max(0, Color.blue(bgColor) - 5);
        return Color.rgb(r, g, b);
    }

    public static int getCardBackgroundColor(int bgColor) {
        int r = Math.min(255, Color.red(bgColor) + 6);
        int g = Math.min(255, Color.green(bgColor) + 6);
        int b = Math.min(255, Color.blue(bgColor) + 7);
        return Color.rgb(r, g, b);
    }

    public static int getRaisedSurfaceColor(int bgColor) {
        int r = Math.min(255, Color.red(bgColor) + 15);
        int g = Math.min(255, Color.green(bgColor) + 15);
        int b = Math.min(255, Color.blue(bgColor) + 16);
        return Color.rgb(r, g, b);
    }

    public static int getCardStrokeColor(int cardBgColor) {
        return HAIRLINE_SUBTLE;
    }

    public static int blendOver(int baseColor, int overlayColor, float alpha) {
        float inv = 1.0f - alpha;
        int r = Math.round(Color.red(baseColor) * inv + Color.red(overlayColor) * alpha);
        int g = Math.round(Color.green(baseColor) * inv + Color.green(overlayColor) * alpha);
        int b = Math.round(Color.blue(baseColor) * inv + Color.blue(overlayColor) * alpha);
        return Color.rgb(Math.max(0, Math.min(255, r)),
                Math.max(0, Math.min(255, g)),
                Math.max(0, Math.min(255, b)));
    }

    public static int withAlpha(int color, int alpha) {
        return Color.argb(Math.max(0, Math.min(255, alpha)),
                Color.red(color), Color.green(color), Color.blue(color));
    }

    // WCAG 2.1 sRGB relative luminance guarantees >= 4.5:1 text contrast on every accent
    public static int getContrastTextColor(int color) {
        double rs = Color.red(color) / 255.0;
        double gs = Color.green(color) / 255.0;
        double bs = Color.blue(color) / 255.0;
        double r = (rs <= 0.03928) ? rs / 12.92 : Math.pow((rs + 0.055) / 1.055, 2.4);
        double g = (gs <= 0.03928) ? gs / 12.92 : Math.pow((gs + 0.055) / 1.055, 2.4);
        double b = (bs <= 0.03928) ? bs / 12.92 : Math.pow((bs + 0.055) / 1.055, 2.4);
        double luminance = 0.2126 * r + 0.7152 * g + 0.0722 * b;
        return luminance > 0.179 ? 0xFF141415 : 0xFFEDEDED;
    }

    public static Drawable createPillDrawable(int color, float radiusDp, Context context) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        float density = context != null ? context.getResources().getDisplayMetrics().density : 2.5f;
        gd.setCornerRadius(radiusDp * density);
        gd.setColor(color);
        return gd;
    }

    // Subtle raised surface + restrained accent hairline highlight for selected controls
    public static Drawable createActiveControlDrawable(int bgColor, int accentColor, float radiusDp, Context context) {
        int raised = getRaisedSurfaceColor(bgColor);
        int fill = blendOver(raised, accentColor, 0.13f);
        int stroke = withAlpha(accentColor, 140);
        return createStrokedCardDrawable(fill, stroke, 1.0f, radiusDp, context);
    }

    public static Drawable createInactiveControlDrawable(int bgColor, float radiusDp, Context context) {
        int raised = getRaisedSurfaceColor(bgColor);
        return createStrokedCardDrawable(raised, HAIRLINE_SUBTLE, 1.0f, radiusDp, context);
    }

    public static Drawable createCardDrawable(int cardBgColor, int strokeColor, float radiusDp, Context context) {
        return createStrokedCardDrawable(cardBgColor, strokeColor, 1.0f, radiusDp, context);
    }

    public static Drawable createStrokedCardDrawable(int cardBgColor, int strokeColor, float strokeWidthDp, float radiusDp, Context context) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        float density = context != null ? context.getResources().getDisplayMetrics().density : 2.5f;
        gd.setCornerRadius(radiusDp * density);
        gd.setColor(cardBgColor);
        if (strokeColor != 0) {
            gd.setStroke(Math.max(1, Math.round(strokeWidthDp * density)), strokeColor);
        }
        return gd;
    }

    private static void notifyListeners(int bgColor, int accentColor) {
        for (OnThemeChangeListener l : sListeners) {
            try {
                l.onThemeChanged(bgColor, accentColor);
            } catch (Throwable ignored) {}
        }
    }
}
