package com.antigravity.pulselight;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public class SpectrumVisualizerView extends View {

    public static final int MODE_NARROW = 0; // 4 bands
    public static final int MODE_WIDE = 1;   // 10 bands + spline curve
    public static final int MODE_BOTH = 2;   // 10 bands + 4 narrow indicators

    public interface OnBandSelectedListener {
        void onBandSelected(int bandIndex, boolean isWide);
    }

    private OnBandSelectedListener mBandSelectedListener;

    private int mMode = MODE_NARROW;
    private int mBarColor = 0xFFCCFF00;

    // Narrow 4 bands
    private final float[] mNarrowLevels = new float[4];
    private final float[] mNarrowTarget = new float[4];
    private final float[] mNarrowPeaks = new float[4];
    private final float[] mNarrowHitFlash = new float[4];
    private final float[] mNarrowThresholds = new float[]{0.52f, 0.48f, 0.48f, 0.48f};
    private final boolean[] mNarrowEnabled = new boolean[]{true, true, true, true};
    private static final String[] NARROW_LABELS_NEW = new String[]{"Sub", "Kick", "Snare", "Treb"};
    private static final String[] NARROW_LABELS_LEGACY = new String[]{"SUB", "KICK", "SNARE", "TREB"};
    private boolean mLegacyDesign = false;

    // Wide 12 bands (Musical Logarithmic Scale 22 Hz - 16.5 kHz)
    private final float[] mWideLevels = new float[12];
    private final float[] mWideTarget = new float[12];
    private final float[] mWidePeaks = new float[12];
    private final float[] mWideHitFlash = new float[12];
    private final float[] mWideThresholds = new float[]{0.54f, 0.48f, 0.50f, 0.50f, 0.48f, 0.48f, 0.48f, 0.50f, 0.48f, 0.48f, 0.52f, 0.54f};
    private final boolean[] mWideEnabled = new boolean[]{true, true, true, true, true, true, true, true, true, true, true, true};
    private static final String[] WIDE_LABELS = new String[]{"30", "60", "120", "250", "500", "1k", "2k", "3.5k", "5k", "8k", "11k", "15k"};

    private int mSelectedBand = 0;
    private float mVisualGain = 1.0f;
    private boolean mShowThresholds = true;

    // Drawing objects
    private Paint mBarPaint;
    private Paint mDisabledBarPaint;
    private Paint mBgBarPaint;
    private Paint mGridPaint;
    private Paint mCurvePaint;
    private Paint mTextPaint;
    private Paint mHighlightPaint;
    private Paint mHitFlashPaint;
    private Paint mPeakPaint;
    private Paint mThreshPaint;
    private final RectF mBarRect = new RectF();
    private final Path mSplinePath = new Path();

    private final ThemeManager.OnThemeChangeListener mThemeListener = (bgColor, accentColor) -> {
        applyDesignStyle(ThemeManager.isLegacyDesign(getContext()));
        setBarColor(accentColor);
    };

    public SpectrumVisualizerView(Context context) {
        super(context);
        init();
    }

    public SpectrumVisualizerView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SpectrumVisualizerView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        applyDesignStyle(ThemeManager.isLegacyDesign(getContext()));
        setBarColor(ThemeManager.getAccentColor(getContext()));
        ThemeManager.addListener(mThemeListener);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        ThemeManager.removeListener(mThemeListener);
    }

    private void init() {
        float density = getResources().getDisplayMetrics().density;
        mBarColor = ThemeManager.getAccentColor(getContext());

        mBarPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mBarPaint.setStyle(Paint.Style.FILL);
        mBarPaint.setColor(mBarColor);

        mDisabledBarPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mDisabledBarPaint.setStyle(Paint.Style.FILL);
        mDisabledBarPaint.setColor(0xFF343439);

        mBgBarPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mBgBarPaint.setStyle(Paint.Style.FILL);

        mGridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mGridPaint.setStyle(Paint.Style.STROKE);
        mGridPaint.setStrokeWidth(1.0f * density);
        mGridPaint.setColor(0x10EDEDED);

        mCurvePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mCurvePaint.setStyle(Paint.Style.STROKE);
        mCurvePaint.setColor(mBarColor);
        mCurvePaint.setStrokeCap(Paint.Cap.ROUND);
        mCurvePaint.setStrokeJoin(Paint.Join.ROUND);

        mTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mTextPaint.setTextAlign(Paint.Align.CENTER);

        mHighlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mHighlightPaint.setStyle(Paint.Style.STROKE);

        mHitFlashPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mHitFlashPaint.setStyle(Paint.Style.FILL);

        mPeakPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mPeakPaint.setStyle(Paint.Style.FILL);

        mThreshPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mThreshPaint.setStyle(Paint.Style.STROKE);
        mThreshPaint.setStrokeCap(Paint.Cap.ROUND);

        applyDesignStyle(ThemeManager.isLegacyDesign(getContext()));
    }

    public void applyDesignStyle(boolean legacy) {
        mLegacyDesign = legacy;
        float density = getResources().getDisplayMetrics().density;
        if (legacy) {
            mBgBarPaint.setColor(Color.parseColor("#151821"));
            mCurvePaint.setStrokeWidth(2.8f * density);
            mTextPaint.setColor(Color.parseColor("#8E909A"));
            mTextPaint.setTypeface(android.graphics.Typeface.DEFAULT);
            mTextPaint.setLetterSpacing(0.06f);
            mHighlightPaint.setStrokeWidth(2.0f * density);
            mHighlightPaint.setColor(Color.WHITE);
            mHitFlashPaint.setColor(Color.WHITE);
            mPeakPaint.setColor(Color.WHITE);
            mThreshPaint.setStrokeWidth(1.6f * density);
            mThreshPaint.setColor(Color.WHITE);
        } else {
            mBgBarPaint.setColor(0xFF202023);
            mCurvePaint.setStrokeWidth(1.6f * density);
            mTextPaint.setColor(0xFF85858B);
            mTextPaint.setTypeface(android.graphics.Typeface.MONOSPACE);
            mTextPaint.setLetterSpacing(0.0f);
            mHighlightPaint.setStrokeWidth(1.25f * density);
            mHighlightPaint.setColor(0xFFEDEDED);
            mHitFlashPaint.setColor(0xFFEDEDED);
            mPeakPaint.setColor(0xFFEDEDED);
            mThreshPaint.setStrokeWidth(1.5f * density);
            mThreshPaint.setColor(0xFFEDEDED);
        }
        postInvalidateOnAnimation();
    }

    public void setOnBandSelectedListener(OnBandSelectedListener listener) {
        mBandSelectedListener = listener;
    }

    public void setSpectrumMode(int mode) {
        mMode = mode;
        mSelectedBand = 0;
        postInvalidateOnAnimation();
    }

    public int getSpectrumMode() {
        return mMode;
    }

    public void setSelectedBand(int index) {
        mSelectedBand = index;
        postInvalidateOnAnimation();
    }

    public int getSelectedBand() {
        return mSelectedBand;
    }

    public void setBarColor(int color) {
        if (color != 0) {
            mBarColor = color;
            mBarPaint.setColor(color);
            mCurvePaint.setColor(color);
            postInvalidateOnAnimation();
        }
    }

    public void setVisualGain(float gain) {
        mVisualGain = Math.max(0.2f, Math.min(4.0f, gain));
        postInvalidateOnAnimation();
    }

    public float getVisualGain() {
        return mVisualGain;
    }

    public void setShowThresholds(boolean show) {
        mShowThresholds = show;
        postInvalidateOnAnimation();
    }

    public void setBandThreshold(int bandIndex, boolean isWide, float threshold) {
        float clamped = Math.max(0.02f, Math.min(2.00f, threshold));
        if (isWide && bandIndex >= 0 && bandIndex < 12) {
            mWideThresholds[bandIndex] = clamped;
            postInvalidateOnAnimation();
        } else if (!isWide && bandIndex >= 0 && bandIndex < 4) {
            mNarrowThresholds[bandIndex] = clamped;
            postInvalidateOnAnimation();
        }
    }

    public void updateData(AudioAnalyzer.AnalysisResult result) {
        if (result == null) return;

        mShowThresholds = result.enableBandThreshold;

        if (result.bandLevels != null) {
            int len = Math.min(4, result.bandLevels.length);
            for (int i = 0; i < len; i++) {
                mNarrowTarget[i] = Math.max(0f, Math.min(2.00f, result.bandLevels[i]));
            }
        }

        if (result.wideLevels != null) {
            int len = Math.min(12, result.wideLevels.length);
            for (int i = 0; i < len; i++) {
                mWideTarget[i] = Math.max(0f, Math.min(2.00f, result.wideLevels[i]));
            }
        }

        if (result.narrowEnabled != null) {
            int len = Math.min(4, result.narrowEnabled.length);
            System.arraycopy(result.narrowEnabled, 0, mNarrowEnabled, 0, len);
        }

        if (result.wideEnabled != null) {
            int len = Math.min(12, result.wideEnabled.length);
            System.arraycopy(result.wideEnabled, 0, mWideEnabled, 0, len);
        }

        if (result.narrowHit != null) {
            int len = Math.min(4, result.narrowHit.length);
            for (int i = 0; i < len; i++) {
                if (result.narrowHit[i]) {
                    mNarrowHitFlash[i] = 1.0f;
                }
            }
        }

        if (result.wideHit != null) {
            int len = Math.min(12, result.wideHit.length);
            for (int i = 0; i < len; i++) {
                if (result.wideHit[i]) {
                    mWideHitFlash[i] = 1.0f;
                }
            }
        }

        if (result.narrowThresholds != null) {
            int len = Math.min(4, result.narrowThresholds.length);
            System.arraycopy(result.narrowThresholds, 0, mNarrowThresholds, 0, len);
        }

        if (result.wideThresholds != null) {
            int len = Math.min(12, result.wideThresholds.length);
            System.arraycopy(result.wideThresholds, 0, mWideThresholds, 0, len);
        }

        postInvalidateOnAnimation();
    }

    public void latchHits(AudioAnalyzer.AnalysisResult result) {
        if (result == null) return;
        if (result.narrowHit != null) {
            int len = Math.min(4, result.narrowHit.length);
            for (int i = 0; i < len; i++) {
                if (result.narrowHit[i]) {
                    mNarrowHitFlash[i] = 1.0f;
                }
            }
        }
        if (result.wideHit != null) {
            int len = Math.min(12, result.wideHit.length);
            for (int i = 0; i < len; i++) {
                if (result.wideHit[i]) {
                    mWideHitFlash[i] = 1.0f;
                }
            }
        }
    }

    public void setBandEnabled(int bandIndex, boolean isWide, boolean enabled) {
        if (isWide && bandIndex >= 0 && bandIndex < 12) {
            mWideEnabled[bandIndex] = enabled;
            postInvalidateOnAnimation();
        } else if (!isWide && bandIndex >= 0 && bandIndex < 4) {
            mNarrowEnabled[bandIndex] = enabled;
            postInvalidateOnAnimation();
        }
    }

    public boolean isBandEnabled(int bandIndex, boolean isWide) {
        if (isWide && bandIndex >= 0 && bandIndex < 12) {
            return mWideEnabled[bandIndex];
        } else if (!isWide && bandIndex >= 0 && bandIndex < 4) {
            return mNarrowEnabled[bandIndex];
        }
        return true;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            int w = getWidth();
            if (w <= 0) return super.onTouchEvent(event);

            float x = event.getX();
            int count = (mMode == MODE_NARROW) ? 4 : 12;
            float totalSpace = w * 0.90f;
            float startX = (w - totalSpace) / 2f;
            float colWidth = totalSpace / count;

            int clickedIndex = (int) ((x - startX) / colWidth);
            if (clickedIndex >= 0 && clickedIndex < count) {
                mSelectedBand = clickedIndex;
                if (mBandSelectedListener != null) {
                    mBandSelectedListener.onBandSelected(mSelectedBand, mMode != MODE_NARROW);
                }
                postInvalidate();
                return true;
            }
        }
        return super.onTouchEvent(event);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        float density = getResources().getDisplayMetrics().density;
        float labelHeight = 22f * density;
        float barBottom = h - labelHeight - 4f;
        float barMaxHeight = barBottom - 16f;

        boolean isWide = (mMode != MODE_NARROW);
        int count = isWide ? 12 : 4;
        String[] labels = isWide ? WIDE_LABELS : (mLegacyDesign ? NARROW_LABELS_LEGACY : NARROW_LABELS_NEW);
        float[] levels = isWide ? mWideLevels : mNarrowLevels;
        float[] targets = isWide ? mWideTarget : mNarrowTarget;
        float[] peaks = isWide ? mWidePeaks : mNarrowPeaks;
        float[] hitFlashes = isWide ? mWideHitFlash : mNarrowHitFlash;
        float[] thresholds = isWide ? mWideThresholds : mNarrowThresholds;

        float totalSpace = w * 0.94f;
        float stepX = totalSpace / count;
        float barWidth = stepX * (mLegacyDesign ? (isWide ? 0.60f : 0.72f) : (isWide ? 0.58f : 0.70f));
        float startX = (w - totalSpace) / 2f + (stepX - barWidth) / 2f;
        float barRadius = (mLegacyDesign ? 6f : 4f) * density;

        mTextPaint.setTextSize((isWide ? (mLegacyDesign ? 8.2f : 9.0f) : 11.5f) * getResources().getDisplayMetrics().scaledDensity);

        boolean needRedraw = false;

        // Auto-headroom scaling for thresholds above 100% (up to 200% WYSIWYG)
        float maxScaledThresh = 0f;
        if (mShowThresholds) {
            for (int i = 0; i < count; i++) {
                boolean isEn = isWide ? mWideEnabled[i] : mNarrowEnabled[i];
                if (isEn || i == mSelectedBand) {
                    float st = thresholds[i] * mVisualGain;
                    if (st > maxScaledThresh) maxScaledThresh = st;
                }
            }
        }
        float viewScale = (maxScaledThresh > 0.90f)
                ? Math.min(2.15f, maxScaledThresh / 0.88f)
                : 1.0f;

        // Zero-lag Avee physics: instant 0.90 attack on beats/melody, clean 0.28 fall
        for (int i = 0; i < count; i++) {
            float diff = targets[i] - levels[i];
            if (Math.abs(diff) > 0.005f) {
                levels[i] += diff * (diff > 0 ? 0.90f : 0.28f);
                needRedraw = true;
            } else {
                levels[i] = targets[i];
            }

            float scaledNow = Math.max(0f, Math.min(1f, (levels[i] * mVisualGain) / viewScale));
            if (scaledNow >= peaks[i]) {
                peaks[i] = scaledNow;
            } else if (peaks[i] > 0.005f) {
                peaks[i] = Math.max(scaledNow, peaks[i] - 0.020f);
                needRedraw = true;
            }

            if (hitFlashes[i] > 0.02f) {
                hitFlashes[i] *= 0.80f;
                needRedraw = true;
            } else {
                hitFlashes[i] = 0f;
            }
        }

        // Calibrated muted studio grid lines at 25%, 50%, 75% (new design only)
        float gridLeft = startX;
        float gridRight = startX + (count - 1) * stepX + barWidth;
        if (!mLegacyDesign) {
            for (int g = 1; g <= 3; g++) {
                float gy = barBottom - (barMaxHeight * (g * 0.25f));
                canvas.drawLine(gridLeft, gy, gridRight, gy, mGridPaint);
            }
        }

        // Subtle 100% reference horizon when overdrive headroom (> 100%) is active
        if (viewScale > 1.05f) {
            float y100 = barBottom - ((1.0f / viewScale) * barMaxHeight);
            mThreshPaint.setAlpha(mLegacyDesign ? 45 : 55);
            canvas.drawLine(gridLeft, y100, gridRight, y100, mThreshPaint);
        }

        float[] curveX = new float[count];
        float[] curveY = new float[count];

        for (int i = 0; i < count; i++) {
            float cx = startX + i * stepX + barWidth / 2f;
            float barLeft = cx - barWidth / 2f;
            float barRight = cx + barWidth / 2f;
            float scaledLevel = Math.max(0f, Math.min(1f, (levels[i] * mVisualGain) / viewScale));
            float barTop = barBottom - (scaledLevel * barMaxHeight);

            curveX[i] = cx;
            curveY[i] = Math.max(16f, barTop);

            boolean isColEnabled = isWide ? mWideEnabled[i] : mNarrowEnabled[i];
            boolean isSelected = (i == mSelectedBand);

            // Background slot
            mBgBarPaint.setAlpha(isColEnabled ? 255 : (mLegacyDesign ? 95 : 110));
            mBarRect.set(barLeft, barBottom - barMaxHeight, barRight, barBottom);
            canvas.drawRoundRect(mBarRect, barRadius, barRadius, mBgBarPaint);

            // Active bar
            if (scaledLevel > 0.015f) {
                mBarRect.set(barLeft, barTop, barRight, barBottom);
                if (mLegacyDesign) {
                    mBarPaint.setAlpha(isColEnabled ? 255 : 115);
                    canvas.drawRoundRect(mBarRect, barRadius, barRadius, mBarPaint);
                } else if (!isColEnabled) {
                    canvas.drawRoundRect(mBarRect, barRadius, barRadius, mDisabledBarPaint);
                } else {
                    mBarPaint.setAlpha(isSelected ? 255 : 215);
                    canvas.drawRoundRect(mBarRect, barRadius, barRadius, mBarPaint);
                }
            }

            // Live hit flash overlay on trigger moment
            if (isColEnabled && hitFlashes[i] > 0.02f) {
                mHitFlashPaint.setAlpha((int) ((mLegacyDesign ? 200 : 180) * hitFlashes[i]));
                float flashTop = Math.min(barTop, barBottom - Math.max(6f * density, scaledLevel * barMaxHeight));
                mBarRect.set(barLeft, flashTop, barRight, barBottom);
                canvas.drawRoundRect(mBarRect, barRadius, barRadius, mHitFlashPaint);
            }

            // Floating precision peak cap
            if (isColEnabled && peaks[i] > 0.04f) {
                float peakY = barBottom - (peaks[i] * barMaxHeight);
                float capH = 2.0f * density;
                mPeakPaint.setAlpha(hitFlashes[i] > 0.1f ? 255 : (mLegacyDesign ? 210 : 185));
                mBarRect.set(barLeft + 1f * density, Math.max(16f, peakY - capH), barRight - 1f * density, Math.max(16f + capH, peakY));
                canvas.drawRoundRect(mBarRect, 1.0f * density, 1.0f * density, mPeakPaint);
            }

            // WYSIWYG Threshold marker line
            if (mShowThresholds && isColEnabled) {
                float tVal = Math.max(0.02f, Math.min(0.98f, (thresholds[i] * mVisualGain) / viewScale));
                float ty = barBottom - (tVal * barMaxHeight);
                mThreshPaint.setAlpha(isSelected ? (mLegacyDesign ? 255 : 245) : (mLegacyDesign ? 120 : 110));
                canvas.drawLine(barLeft + 1.5f * density, ty, barRight - 1.5f * density, ty, mThreshPaint);
            }

            // Selected band frame
            if (isSelected) {
                mHighlightPaint.setAlpha(isColEnabled ? (mLegacyDesign ? 255 : 220) : (mLegacyDesign ? 115 : 95));
                mBarRect.set(barLeft - 2f * density, barBottom - barMaxHeight - 2f * density,
                        barRight + 2f * density, barBottom + 2f * density);
                float frameRadius = (mLegacyDesign ? 8f : 6f) * density;
                canvas.drawRoundRect(mBarRect, frameRadius, frameRadius, mHighlightPaint);
                mHighlightPaint.setAlpha(255);
            }

            if (mLegacyDesign) {
                mTextPaint.setColor(0xFF8E909A);
                mTextPaint.setAlpha(isColEnabled ? 255 : 110);
            } else {
                mTextPaint.setColor(isSelected ? 0xFFEDEDED : 0xFF85858B);
                mTextPaint.setAlpha(isColEnabled ? 255 : 105);
            }
            canvas.drawText(labels[i], cx, h - 4f, mTextPaint);
        }
        mBgBarPaint.setAlpha(255);
        mBarPaint.setAlpha(255);
        mTextPaint.setAlpha(255);

        if (isWide && count >= 2) {
            mSplinePath.reset();
            mSplinePath.moveTo(curveX[0], curveY[0]);

            for (int i = 0; i < count - 1; i++) {
                float x1 = curveX[i];
                float y1 = curveY[i];
                float x2 = curveX[i + 1];
                float y2 = curveY[i + 1];

                float cx1 = x1 + (x2 - x1) / 2f;
                float cy1 = y1;
                float cx2 = x1 + (x2 - x1) / 2f;
                float cy2 = y2;

                mSplinePath.cubicTo(cx1, cy1, cx2, cy2, x2, y2);
            }

            mCurvePaint.setAlpha(mLegacyDesign ? 155 : 135);
            canvas.drawPath(mSplinePath, mCurvePaint);
            mCurvePaint.setAlpha(255);
        }

        if (needRedraw) {
            postInvalidateOnAnimation();
        }
    }
}
