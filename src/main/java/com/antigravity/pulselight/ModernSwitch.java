package com.antigravity.pulselight;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

public class ModernSwitch extends View {

    private boolean isChecked = false;
    private float progress = 0.0f; // 0.0 (OFF) -> 1.0 (ON)
    private ValueAnimator animator;
    private boolean mLegacyDesign = false;

    // Paints
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Paint trackBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);

    private final RectF trackRect = new RectF();
    private final RectF borderRect = new RectF();
    private final float density;

    // New design tokens
    private static final int COLOR_OFF_TRACK_NEW = 0xFF262629;
    private static final int COLOR_OFF_BORDER_NEW = 0x1AEDEDED;
    private static final int COLOR_THUMB_OFF_NEW = 0xFFA1A1A6;

    // Legacy v1.7.0 design tokens
    private static final int COLOR_OFF_TRACK_LEGACY = 0xFF22242D;
    private static final int COLOR_THUMB_LEGACY = 0xFFFFFFFF;
    private static final int COLOR_SHADOW_LEGACY = 0x33000000;

    private static final int DEFAULT_ON_TRACK = 0xFFCCFF00;
    private int mOnColor = DEFAULT_ON_TRACK;

    private final ThemeManager.OnThemeChangeListener mThemeListener = (bgColor, accentColor) -> {
        mOnColor = accentColor;
        mLegacyDesign = ThemeManager.isLegacyDesign(getContext());
        postInvalidate();
    };

    public interface OnCheckedChangeListener {
        void onCheckedChanged(ModernSwitch view, boolean isChecked);
    }

    private OnCheckedChangeListener listener;

    public ModernSwitch(Context context) {
        this(context, null);
    }

    public ModernSwitch(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ModernSwitch(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        density = getResources().getDisplayMetrics().density;
        mOnColor = ThemeManager.getAccentColor(context);
        mLegacyDesign = ThemeManager.isLegacyDesign(context);

        trackPaint.setStyle(Paint.Style.FILL);
        trackBorderPaint.setStyle(Paint.Style.STROKE);
        trackBorderPaint.setStrokeWidth(1.0f * density);
        trackBorderPaint.setColor(COLOR_OFF_BORDER_NEW);

        thumbPaint.setStyle(Paint.Style.FILL);
        shadowPaint.setStyle(Paint.Style.FILL);
        shadowPaint.setColor(COLOR_SHADOW_LEGACY);

        setClickable(true);
        setFocusable(false);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        mOnColor = ThemeManager.getAccentColor(getContext());
        mLegacyDesign = ThemeManager.isLegacyDesign(getContext());
        ThemeManager.addListener(mThemeListener);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        ThemeManager.removeListener(mThemeListener);
    }

    public void setAccentColor(int color) {
        this.mOnColor = color;
        invalidate();
    }

    public void setOnCheckedChangeListener(OnCheckedChangeListener listener) {
        this.listener = listener;
    }

    public boolean isChecked() {
        return isChecked;
    }

    public void setChecked(boolean checked) {
        setChecked(checked, true);
    }

    public void setChecked(boolean checked, boolean animate) {
        if (this.isChecked == checked && progress == (checked ? 1.0f : 0.0f)) {
            return;
        }
        this.isChecked = checked;

        if (animate && isAttachedToWindow()) {
            if (animator != null && animator.isRunning()) {
                animator.cancel();
            }
            float target = checked ? 1.0f : 0.0f;
            animator = ValueAnimator.ofFloat(progress, target);
            animator.setDuration(mLegacyDesign ? 200 : 160);
            animator.setInterpolator(mLegacyDesign ? new DecelerateInterpolator(1.8f) : ThemeManager.EASE_OUT);
            animator.addUpdateListener(animation -> {
                progress = (float) animation.getAnimatedValue();
                invalidate();
            });
            animator.start();
        } else {
            if (animator != null && animator.isRunning()) {
                animator.cancel();
            }
            progress = checked ? 1.0f : 0.0f;
            invalidate();
        }
    }

    public void toggle() {
        toggle(true);
    }

    public void toggle(boolean animate) {
        setChecked(!isChecked, animate);
        if (listener != null) {
            listener.onCheckedChanged(this, isChecked);
        }
    }

    @Override
    public boolean performClick() {
        toggle(true);
        return super.performClick();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int desiredWidth = Math.round(48 * density);
        int desiredHeight = Math.round(28 * density);

        int width = resolveSize(desiredWidth, widthMeasureSpec);
        int height = resolveSize(desiredHeight, heightMeasureSpec);
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;

        float radius = h / 2f;
        trackRect.set(0, 0, w, h);

        int offTrack = mLegacyDesign ? COLOR_OFF_TRACK_LEGACY : COLOR_OFF_TRACK_NEW;
        int trackColor = blendColors(offTrack, mOnColor, progress);
        trackPaint.setColor(trackColor);
        canvas.drawRoundRect(trackRect, radius, radius, trackPaint);

        if (!mLegacyDesign) {
            float borderAlpha = (1.0f - progress) * Color.alpha(COLOR_OFF_BORDER_NEW);
            if (borderAlpha > 1f) {
                float halfStroke = 0.5f * density;
                borderRect.set(halfStroke, halfStroke, w - halfStroke, h - halfStroke);
                trackBorderPaint.setColor(Color.argb(Math.round(borderAlpha), 0xED, 0xED, 0xED));
                canvas.drawRoundRect(borderRect, radius - halfStroke, radius - halfStroke, trackBorderPaint);
            }
        }

        float padding = (mLegacyDesign ? 3.0f : 4.0f) * density;
        float thumbDiameter = Math.max(8f * density, h - (padding * 2f));
        float thumbRadius = thumbDiameter / 2f;

        float startX = padding + thumbRadius;
        float endX = w - padding - thumbRadius;
        float currentThumbCenterX = startX + (endX - startX) * progress;
        float centerY = h / 2f;

        if (mLegacyDesign) {
            canvas.drawCircle(currentThumbCenterX, centerY + 1.0f * density, thumbRadius, shadowPaint);
            thumbPaint.setColor(COLOR_THUMB_LEGACY);
            canvas.drawCircle(currentThumbCenterX, centerY, thumbRadius, thumbPaint);
        } else {
            int onThumbColor = ThemeManager.getContrastTextColor(mOnColor);
            thumbPaint.setColor(blendColors(COLOR_THUMB_OFF_NEW, onThumbColor, progress));
            canvas.drawCircle(currentThumbCenterX, centerY, thumbRadius, thumbPaint);
        }
    }

    private static int blendColors(int from, int to, float ratio) {
        float inverse = 1.0f - ratio;
        float a = Color.alpha(from) * inverse + Color.alpha(to) * ratio;
        float r = Color.red(from) * inverse + Color.red(to) * ratio;
        float g = Color.green(from) * inverse + Color.green(to) * ratio;
        float b = Color.blue(from) * inverse + Color.blue(to) * ratio;
        return Color.argb(Math.round(a), Math.round(r), Math.round(g), Math.round(b));
    }
}
