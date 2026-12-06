package com.antigravity.pulselight;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

public class AudioAnalyzer {

    // Spectrum Modes
    public static final int SPECTRUM_MODE_NARROW = 0;     // 4 bands (SUB, KICK, SNARE, TREBLE)
    public static final int SPECTRUM_MODE_WIDE = 1;       // 10/12 bands (Sub -> Air)
    public static final int SPECTRUM_MODE_BOTH = 2;       // Both narrow & wide simultaneously

    // Studio Modes: Fast (4 bands + quick combinations) vs Deep (12 bands + spatial styling)
    public static final int STUDIO_MODE_FAST = 0;
    public static final int STUDIO_MODE_DEEP = 1;

    // Quick Trigger Presets (for Fast Mode)
    public static final int QUICK_PRESET_CLASSIC_SPLIT = 0;
    public static final int QUICK_PRESET_CIRCLE_4WAY = 1;
    public static final int QUICK_PRESET_CENTER_BASS = 2;
    public static final int QUICK_PRESET_KICK_BASS_ONLY = 3;
    public static final int QUICK_PRESET_STEREO_SIDES = 4;
    public static final int QUICK_PRESET_VERTICAL_PULSE = 5;
    public static final int QUICK_PRESET_DIAGONAL_CROSS = 6;
    public static final int QUICK_PRESET_CLUB_DRIVE = 7;
    public static final int QUICK_PRESET_FULL_AURA = 8;
    public static final int QUICK_PRESET_MINIMAL_BOTTOM = 9;
    public static final int QUICK_PRESET_TOP_VOCAL = 10;
    public static final int QUICK_PRESET_CLOCKWISE_WAVE = 11;

    // 18 Glyph Trigger Patterns + OFF
    public static final int PATTERN_OFF = -1;             // No LEDs
    public static final int PATTERN_TOP = 0;              // LED_A
    public static final int PATTERN_BOTTOM = 1;           // LED_C
    public static final int PATTERN_LEFT = 2;             // LED_D
    public static final int PATTERN_RIGHT = 3;            // LED_B
    public static final int PATTERN_TOP_BOTTOM = 4;       // LED_A | LED_C
    public static final int PATTERN_LEFT_RIGHT = 5;       // LED_D | LED_B
    public static final int PATTERN_TOP_LEFT = 6;         // LED_A | LED_D
    public static final int PATTERN_TOP_RIGHT = 7;        // LED_A | LED_B
    public static final int PATTERN_BOTTOM_LEFT = 8;      // LED_C | LED_D
    public static final int PATTERN_BOTTOM_RIGHT = 9;     // LED_C | LED_B
    public static final int PATTERN_ALL = 10;             // All LEDs (LED_ALL)
    public static final int PATTERN_TOP_OR_BOTTOM = 11;   // Alternating LED_A or LED_C
    public static final int PATTERN_LEFT_OR_RIGHT = 12;   // Alternating LED_D or LED_B
    public static final int PATTERN_TOP_OR_LEFT = 13;     // Alternating LED_A or LED_D
    public static final int PATTERN_TOP_OR_RIGHT = 14;    // Alternating LED_A or LED_B
    public static final int PATTERN_BOTTOM_OR_LEFT = 15;  // Alternating LED_C or LED_D
    public static final int PATTERN_BOTTOM_OR_RIGHT = 16; // Alternating LED_C or LED_B
    public static final int PATTERN_RANDOM_SINGLE = 17;   // Random single LED (LED_A, B, C, D)
    public static final int PATTERN_RANDOM_PATTERN = 18;  // Random trigger pattern from available patterns (except random single)
    public static final int PATTERN_COLOR_CYCLE = 20;     // For GT Neo 5: Switches / cycles color on beat
    public static final int PATTERN_FLASH_AND_COLOR_CYCLE = 21; // For GT Neo 5: Flashes glyph and switches color on beat

    private static final String PREFS_NAME = "pulse_audio_engine";
    private static final String KEY_SENSITIVITY = "sensitivity_multiplier";
    private static final String KEY_NARROW_OR_RANDOM_PREFIX = "narrow_or_random_";
    private static final String KEY_WIDE_OR_RANDOM_PREFIX = "wide_or_random_";
    private static final String KEY_DECAY_MS = "decay_ms";
    private static final String KEY_ENGINE_ENABLED = "engine_enabled";
    private static final String KEY_SPECTRUM_MODE = "spectrum_mode";
    private static final String KEY_STUDIO_ANALYSIS_MODE = "studio_analysis_mode";
    private static final String KEY_QUICK_TRIGGER_PRESET = "quick_trigger_preset";
    private static final String KEY_PATTERN_INDEX = "pattern_index";
    private static final String KEY_NARROW_PATTERN_PREFIX = "narrow_pattern_";
    private static final String KEY_WIDE_PATTERN_PREFIX = "wide_pattern_";
    private static final String KEY_ENABLE_ONSET = "enable_onset";
    private static final String KEY_ENABLE_LOUDNESS = "enable_loudness";
    private static final String KEY_LOUDNESS_GATE = "loudness_gate";
    private static final String KEY_ENABLE_CENTROID = "enable_centroid";
    private static final String KEY_CENTROID_MODE = "centroid_mode";
    private static final String KEY_NARROW_GAIN_PREFIX = "gain_narrow_";
    private static final String KEY_WIDE_GAIN_PREFIX = "gain_wide_";
    private static final String KEY_FFT_SIZE = "fft_size";
    private static final String KEY_USE_TUKEY = "use_tukey";
    private static final String KEY_ACTIVE_PRESET_ID = "active_preset_id";
    private static final String KEY_NARROW_THRESH_PREFIX = "thresh_narrow_";
    private static final String KEY_WIDE_THRESH_PREFIX = "thresh_wide_";
    private static final String KEY_DIAGRAM_INTERVAL_MS = "diagram_interval_ms";
    private static final String KEY_ENABLE_BAND_THRESHOLD = "enable_band_threshold";
    private static final String KEY_SPECTRUM_VISUAL_GAIN = "spectrum_visual_gain";
    private static final String KEY_NARROW_ENABLED_PREFIX = "narrow_enabled_";
    private static final String KEY_WIDE_ENABLED_PREFIX = "wide_enabled_";
    private static final String KEY_NARROW_COLOR_CYCLE_PREFIX = "narrow_color_cycle_";
    private static final String KEY_WIDE_COLOR_CYCLE_PREFIX = "wide_color_cycle_";
    private static final String KEY_ENABLE_MIN_HOLD = "enable_min_hold";
    private static final String KEY_MIN_HOLD_MS = "min_hold_ms";
    private static final String KEY_ENABLE_MAX_HOLD = "enable_max_hold";
    private static final String KEY_MAX_HOLD_MS = "max_hold_ms";
    private static final String KEY_ENABLE_FINTERP = "enable_finterp";
    private static final String KEY_FINTERP_SPEED = "finterp_speed";
    private static final String KEY_ENABLE_VARIATION = "enable_variation";
    private static final String KEY_VARIATION_DEPTH = "variation_depth";
    private static final String KEY_ENABLE_LIMITER = "enable_limiter";
    private static final String KEY_ENABLE_BLUETOOTH_DELAY = "enable_bluetooth_delay";
    private static final String KEY_BLUETOOTH_DELAY_MS = "bluetooth_delay_ms";

    public static final int NARROW_BANDS_COUNT = 4;
    public static final int WIDE_BANDS_COUNT = 12;

    private boolean mEnableBandThreshold = true;
    private float mSpectrumVisualGain = 0.70f; // Global spectrum visual sensitivity (0.5x to 3.0x)

    // Bluetooth Latency Compensation Offset
    private boolean mEnableBluetoothDelay = false;
    private int mBluetoothDelayMs = 150;

    // Hold Time Constraints
    private boolean mEnableMinHoldTime = true;
    private int mMinHoldTimeMs = 50;
    private boolean mEnableMaxHoldTime = true;
    private int mMaxHoldTimeMs = 401;
    private long mLastBeatTime = 0;
    private boolean mIsBeatActive = false;
    private float mLastPeakIntensity = 0f;

    // Hardware Segment Constraints (LED_A=1, LED_D=2, LED_C=4, LED_B=8)
    private final long[] mSegmentOnTime = new long[4];
    private final long[] mSegmentBurnStart = new long[4];
    private final long[] mSegmentCooldownUntil = new long[4];
    private final boolean[] mSegmentWasOn = new boolean[4];

    // Advanced Sound Filters from Audio Analysis Tools
    private boolean mEnableFInterp = false;
    private float mFInterpSpeed = 14.0f;
    private boolean mEnableRandomVariation = false;
    private float mRandomVariationDepth = 0.10f;
    private boolean mEnableLimiter = false;
    private float mSmoothedIntensity = 0f;
    private long mLastFrameTime = 0;
    private final java.util.Random mFilterRnd = new java.util.Random();

    // Auto-Calibration Configuration
    private int mCalibrationDurationMs = 10000;
    private boolean mCalibGains = true;
    private boolean mCalibThresholds = true;
    private boolean mCalibSensitivity = true;
    private boolean mCalibLoudnessGate = true;
    private boolean mCalibDecay = true;
    private boolean mCalibMinHold = true;

    // Narrow bands (4): SUB (18-80), KICK (80-220), SNARE/VOCAL (220-2800), TREBLE (2800-16000)
    private final float[] mNarrowBands = new float[NARROW_BANDS_COUNT];
    private final float[] mPrevNarrowBands = new float[NARROW_BANDS_COUNT];
    private final float[] mNarrowFlux = new float[NARROW_BANDS_COUNT];
    private final float[] mNarrowAvg = new float[NARROW_BANDS_COUNT];
    private final float[] mNarrowIntensities = new float[NARROW_BANDS_COUNT];
    private final long[] mLastNarrowBeatTime = new long[NARROW_BANDS_COUNT];
    private final float[] mNarrowGains = new float[]{1.00f, 1.38f, 1.0808889f, 1.38f};
    private final int[] mNarrowPatterns = new int[]{PATTERN_OFF, PATTERN_TOP_OR_BOTTOM, PATTERN_LEFT_OR_RIGHT, PATTERN_TOP_OR_RIGHT};
    private final float[] mNarrowThresholds = new float[]{0.44f, 0.40f, 0.6841542f, 0.40f};
    private final boolean[] mNarrowEnabled = new boolean[]{false, true, true, true};
    private final boolean[] mNarrowColorCycle = new boolean[]{false, false, false, false};

    // Wide bands (12): 18 Hz to 16.5 kHz (30, 60, 120, 250, 500, 1k, 2k, 3.5k, 5k, 8k, 11k, 15k)
    private final float[] mWideBands = new float[WIDE_BANDS_COUNT];
    private final float[] mPrevWideBands = new float[WIDE_BANDS_COUNT];
    private final float[] mWideFlux = new float[WIDE_BANDS_COUNT];
    private final float[] mWideAvg = new float[WIDE_BANDS_COUNT];
    private final float[] mWideIntensities = new float[WIDE_BANDS_COUNT];
    private final long[] mLastWideBeatTime = new long[WIDE_BANDS_COUNT];
    private final float[] mWideGains = new float[]{1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f};
    private final float[] mWideCurvePoints = new float[WIDE_BANDS_COUNT];
    private final float[] mWideThresholds = new float[]{0.82f, 0.82f, 0.75f, 0.57f, 0.75f, 0.49f, 0.58f, 0.49f, 0.49f, 0.45f, 0.43f, 0.28f};
    private final int[] mWidePatterns = new int[]{
            PATTERN_OFF, PATTERN_OFF, PATTERN_BOTTOM, PATTERN_OFF,
            PATTERN_TOP, PATTERN_OFF, PATTERN_OFF, PATTERN_OFF,
            PATTERN_OFF, PATTERN_LEFT_OR_RIGHT, PATTERN_OFF, PATTERN_OFF
    };
    private final boolean[] mWideEnabled = new boolean[]{false, false, true, false, true, false, false, false, false, true, false, false};
    private final boolean[] mWideColorCycle = new boolean[WIDE_BANDS_COUNT];

    // Dynamic Alternating ("Or") and Random Pattern States
    private final boolean[] mNarrowToggle = new boolean[NARROW_BANDS_COUNT];
    private final boolean[] mWideToggle = new boolean[WIDE_BANDS_COUNT];
    private final int[] mNarrowActiveMask = new int[NARROW_BANDS_COUNT];
    private final int[] mWideActiveMask = new int[WIDE_BANDS_COUNT];
    private final boolean[] mNarrowOrRandom = new boolean[]{false, false, false, true};
    private final boolean[] mWideOrRandom = new boolean[]{false, false, false, false, false, false, false, false, false, false, false, false};
    private final java.util.Random mPatternRnd = new java.util.Random();

    private static final int[] RANDOM_PATTERN_POOL = {
            PATTERN_TOP,
            PATTERN_BOTTOM,
            PATTERN_LEFT,
            PATTERN_RIGHT,
            PATTERN_TOP_BOTTOM,
            PATTERN_LEFT_RIGHT,
            PATTERN_TOP_LEFT,
            PATTERN_TOP_RIGHT,
            PATTERN_BOTTOM_LEFT,
            PATTERN_BOTTOM_RIGHT,
            PATTERN_ALL,
            PATTERN_TOP_OR_BOTTOM,
            PATTERN_LEFT_OR_RIGHT,
            PATTERN_TOP_OR_LEFT,
            PATTERN_TOP_OR_RIGHT,
            PATTERN_BOTTOM_OR_LEFT,
            PATTERN_BOTTOM_OR_RIGHT
    };

    // Стадии многоэтапной глубокой калибровки
    public static final int CALIB_STAGE_IDLE = 0;
    public static final int CALIB_STAGE_SILENCE = 1;     // Этап 1: Замер тишины и диапазона
    public static final int CALIB_STAGE_PROFILING = 2;   // Этап 2: Профилирование и селекция полос
    public static final int CALIB_STAGE_THRESHOLDS = 3;  // Этап 3: Настройка атак и антистробоскопа
    public static final int CALIB_STAGE_SPATIAL = 4;     // Этап 4: Маршрутизация зон и паттернов

    // Стили зонирования
    public static final int STYLE_AUTO = 0;
    // Стили Realme GT 5 (10 шаблонов)
    public static final int GT5_STYLE_STAGE_CLASSIC = 1;      // Классическая сцена
    public static final int GT5_STYLE_STEREO_PINGPONG = 2;    // Стерео-Пинг-Понг
    public static final int GT5_STYLE_CROSS_PULSE = 3;        // Крест и Пульс
    public static final int GT5_STYLE_DIAGONAL_VORTEX = 4;    // Диагональный вихрь
    public static final int GT5_STYLE_BEAT_SNIPER = 5;        // Бит-Снайпер
    public static final int GT5_STYLE_VERTICAL_ELEVATOR = 6;  // Вертикальный эквалайзер
    public static final int GT5_STYLE_DROP_SLAM = 7;          // Дроп-Слэм
    public static final int GT5_STYLE_PERIMETER_ORBIT = 8;    // Периметр-Орбита
    public static final int GT5_STYLE_VOCAL_BREATHE = 9;      // Вокальное дыхание
    public static final int GT5_STYLE_ANTIPHASE = 10;         // Антифазный взрыв

    // Стили Realme GT Neo 5 (4 шаблона)
    public static final int NEO5_STYLE_PULSE_CHROMATIC = 1;   // Пульс и Хроматика
    public static final int NEO5_STYLE_STRICT_NEON = 2;       // Строгий Неон
    public static final int NEO5_STYLE_COLOR_KALEIDOSCOPE = 3;// Цветовой калейдоскоп
    public static final int NEO5_STYLE_AMBIENT_FLOW = 4;      // Глубокий градиент

    private int mDiagramIntervalMs = 1; // 1ms = 0.001 sec default (range: 1ms to 1000ms)

    private Context mContext;
    private final Handler mMainHandler = new Handler(Looper.getMainLooper());

    public interface CalibrationCallback {
        void onCalibrationProgress(int secondsRemaining);
        default void onCalibrationStage(int stage, String stageTitle, int secondsRemaining) {}
        void onCalibrationComplete();
    }

    private volatile boolean mIsCalibrating = false;
    private volatile boolean mIsDeepCalibrating = false;
    private int mCurrentCalibStage = CALIB_STAGE_IDLE;
    private int mCalibPatternStyle = STYLE_AUTO;
    private long mCalibrationStartTime = 0;
    private int mCalibLastReportedSec = -1;
    private CalibrationCallback mCalibrationCallback = null;
    private int mCalibFramesCount = 0;
    private final float[] mCalibNarrowMax = new float[NARROW_BANDS_COUNT];
    private final float[] mCalibNarrowFluxSum = new float[NARROW_BANDS_COUNT];
    private final float[] mCalibWideMax = new float[WIDE_BANDS_COUNT];
    private final float[] mCalibWideFluxSum = new float[WIDE_BANDS_COUNT];

    // Метрики глубокой калибровки для 12 полос
    private final float[] mCalibBandPeakMag = new float[WIDE_BANDS_COUNT];
    private final float[] mCalibBandSumSqMag = new float[WIDE_BANDS_COUNT];
    private final int[] mCalibBandSamplesCount = new int[WIDE_BANDS_COUNT];
    private final float[] mCalibBandPeakFlux = new float[WIDE_BANDS_COUNT];
    private final float[] mCalibBandSumFlux = new float[WIDE_BANDS_COUNT];

    // Глубокая калибровка: виртуальный 64-уровневый прогон порогов 12%..201% с шагом 3% и матрица корреляции полос
    private static final int DEEP_SWEEP_STEPS = 64;
    private static final float DEEP_SWEEP_MIN = 0.12f;
    private static final float DEEP_SWEEP_STEP = 0.03f;
    private static final int DEEP_MAG_BINS = 64;
    private static final float DEEP_MAG_STEP = 2.0f / DEEP_MAG_BINS;

    private int mDeepActiveFrames = 0;
    private int mDeepTotalWindows = 0;
    private long mDeepWindowStartMs = 0;
    private final float[] mDeepRawSmooth = new float[WIDE_BANDS_COUNT];
    private final float[] mDeepWindowMax = new float[WIDE_BANDS_COUNT];
    private final int[] mDeepBandActiveWindows = new int[WIDE_BANDS_COUNT];
    private final int[][] mDeepMagHist = new int[WIDE_BANDS_COUNT][DEEP_MAG_BINS];
    private final int[][] mDeepSweepHits = new int[WIDE_BANDS_COUNT][DEEP_SWEEP_STEPS];
    private final int[][] mDeepWindowHits = new int[WIDE_BANDS_COUNT][DEEP_SWEEP_STEPS];
    private final int[][] mDeepPeakWindowHits = new int[WIDE_BANDS_COUNT][DEEP_SWEEP_STEPS];
    private final int[][] mDeepSecondPeakWindowHits = new int[WIDE_BANDS_COUNT][DEEP_SWEEP_STEPS];
    private final boolean[][] mDeepSweepArmed = new boolean[WIDE_BANDS_COUNT][DEEP_SWEEP_STEPS];
    private final long[][] mDeepSweepLastHitMs = new long[WIDE_BANDS_COUNT][DEEP_SWEEP_STEPS];
    private final float[][] mDeepDotProd = new float[WIDE_BANDS_COUNT][WIDE_BANDS_COUNT];
    private final float[] mDeepSum = new float[WIDE_BANDS_COUNT];
    private final float[] mDeepNormSq = new float[WIDE_BANDS_COUNT];
    private String mLastDeepCalibSummary = "";

    public String getLastDeepCalibSummary() {
        return mLastDeepCalibSummary;
    }

    // Статистические гистограммы для простой автокалибровки без GC аллокаций
    private static final int CALIB_HIST_BINS = 32;
    private static final float CALIB_MAG_BIN_STEP = 1.0f / CALIB_HIST_BINS;
    private static final float CALIB_FLUX_MAX_RANGE = 0.50f;
    private static final float CALIB_FLUX_BIN_STEP = CALIB_FLUX_MAX_RANGE / CALIB_HIST_BINS;

    private final int[][] mCalibNarrowMagHist = new int[NARROW_BANDS_COUNT][CALIB_HIST_BINS];
    private final int[][] mCalibNarrowFluxHist = new int[NARROW_BANDS_COUNT][CALIB_HIST_BINS];
    private final int[][] mCalibWideMagHist = new int[WIDE_BANDS_COUNT][CALIB_HIST_BINS];
    private final int[][] mCalibWideFluxHist = new int[WIDE_BANDS_COUNT][CALIB_HIST_BINS];
    private final int[] mCalibRmsHist = new int[CALIB_HIST_BINS];

    // Отслеживание темпа и интервалов ритма для расчета decay
    private long mCalibLastBeatTime = 0;
    private long mCalibIntervalSumMs = 0;
    private int mCalibIntervalsCount = 0;

    // Settings
    private int mStudioAnalysisMode = STUDIO_MODE_DEEP;
    private int mQuickTriggerPreset = 0;
    private float mSensitivity = 1.30f;
    private int mDecayMs = 40;
    private int mSpectrumMode = SPECTRUM_MODE_WIDE;
    private int mCustomPattern = PATTERN_ALL;

    // Студийные фильтры детекции
    private boolean mEnableOnset = true;
    private boolean mEnableLoudnessGate = true;
    private float mLoudnessGateThreshold = 0.055f;
    private boolean mEnableCentroid = false;
    private int mCentroidMode = 0; // 0 = Bass focus, 1 = Treble focus

    private float mCurrentRms = 0f;
    private float mCurrentCentroid = 0f;

    // Sliding STFT Ring Buffer & Radix-2 FFT (1024 Fast / 2048 Deep)
    public static final int MAX_FFT_SIZE = 4096;
    private static final int RING_FFT_MAX = 2048;
    private int mFftSize = 2048;
    private boolean mUseTukeyWindow = false;
    private String mActivePresetId = AudioPresetManager.PRESET_STANDART_ID;

    private final float[] mRingPcm = new float[RING_FFT_MAX];
    private int mRingWritePos = 0;
    private int mRingFilled = 0;
    private int mLastFftN = 0;

    private final float[] mPcmReal = new float[RING_FFT_MAX];
    private final float[] mPcmImag = new float[RING_FFT_MAX];
    private final float[] mHann1024 = new float[1024];
    private final float[] mHann2048 = new float[2048];
    private final float[] mTiltTable = new float[RING_FFT_MAX / 2 + 1];
    private int mTiltSampleRate = 0;
    private int mTiltFftN = 0;

    // Volume-independent soft AGC & Parseval log compression
    private float mAgcRms = 0.16f;
    private static final float LOG_GAMMA = 10.0f;
    private static final float INV_LOG_NORM = (float) (1.0 / Math.log(1.0 + LOG_GAMMA));
    private static final float[] NARROW_BW_SCALE = { 0.95f, 0.95f, 0.68f, 0.64f };

    // Per-band raw (pre-gain) bar energy, adaptive background floor, zero-jitter smooth bars & re-arm state
    private final float[] mRawNarrowEnergy = new float[NARROW_BANDS_COUNT];
    private final float[] mRawWideEnergy = new float[WIDE_BANDS_COUNT];
    private final float[] mRawNarrowFlux = new float[NARROW_BANDS_COUNT];
    private final float[] mRawWideFlux = new float[WIDE_BANDS_COUNT];

    private final float[] mNarrowFloor = new float[NARROW_BANDS_COUNT];
    private final float[] mWideFloor = new float[WIDE_BANDS_COUNT];
    private final float[] mNarrowBarSmooth = new float[NARROW_BANDS_COUNT];
    private final float[] mWideBarSmooth = new float[WIDE_BANDS_COUNT];
    private final float[] mPrevNarrowBar = new float[NARROW_BANDS_COUNT];
    private final float[] mPrevWideBar = new float[WIDE_BANDS_COUNT];
    private final boolean[] mNarrowArmed = new boolean[]{true, true, true, true};
    private final boolean[] mWideArmed = new boolean[]{true, true, true, true, true, true, true, true, true, true, true, true};
    private final boolean[] mNarrowEnvActive = new boolean[NARROW_BANDS_COUNT];
    private final boolean[] mWideEnvActive = new boolean[WIDE_BANDS_COUNT];
    private final float[] mNarrowSalience = new float[NARROW_BANDS_COUNT];
    private final float[] mWideSalience = new float[WIDE_BANDS_COUNT];

    private static final long[] NARROW_MIN_INTERVAL_MS = { 105, 90, 75, 50 };
    private static final long[] WIDE_MIN_INTERVAL_MS = { 110, 95, 85, 80, 75, 70, 65, 60, 55, 50, 48, 45 };

    // Parseval energy accumulators (zero allocations per frame)
    private final float[] mNarrowSumSq = new float[NARROW_BANDS_COUNT];
    private final float[] mWideSumSq = new float[WIDE_BANDS_COUNT];

    public static class AnalysisResult {
        public int activeLedMask = 0;
        public float intensity = 0f;
        public boolean isBeat = false;
        public boolean isColorCycle = false;
        public float[] bandLevels = new float[NARROW_BANDS_COUNT];
        public float[] wideLevels = new float[WIDE_BANDS_COUNT];
        public float[] wideCurve = new float[WIDE_BANDS_COUNT];
        public boolean[] narrowEnabled = new boolean[NARROW_BANDS_COUNT];
        public boolean[] wideEnabled = new boolean[WIDE_BANDS_COUNT];
        public boolean[] narrowHit = new boolean[NARROW_BANDS_COUNT];
        public boolean[] wideHit = new boolean[WIDE_BANDS_COUNT];
        public float[] narrowThresholds = new float[NARROW_BANDS_COUNT];
        public float[] wideThresholds = new float[WIDE_BANDS_COUNT];
        public boolean enableBandThreshold = true;
        public float rmsLoudness = 0f;
        public float spectralCentroid = 0f;
        public int spectrumMode = SPECTRUM_MODE_NARROW;

        public AnalysisResult copy() {
            AnalysisResult res = new AnalysisResult();
            res.activeLedMask = this.activeLedMask;
            res.intensity = this.intensity;
            res.isBeat = this.isBeat;
            res.isColorCycle = this.isColorCycle;
            res.enableBandThreshold = this.enableBandThreshold;
            res.rmsLoudness = this.rmsLoudness;
            res.spectralCentroid = this.spectralCentroid;
            res.spectrumMode = this.spectrumMode;
            System.arraycopy(this.bandLevels, 0, res.bandLevels, 0, NARROW_BANDS_COUNT);
            System.arraycopy(this.wideLevels, 0, res.wideLevels, 0, WIDE_BANDS_COUNT);
            System.arraycopy(this.wideCurve, 0, res.wideCurve, 0, WIDE_BANDS_COUNT);
            System.arraycopy(this.narrowEnabled, 0, res.narrowEnabled, 0, NARROW_BANDS_COUNT);
            System.arraycopy(this.wideEnabled, 0, res.wideEnabled, 0, WIDE_BANDS_COUNT);
            System.arraycopy(this.narrowHit, 0, res.narrowHit, 0, NARROW_BANDS_COUNT);
            System.arraycopy(this.wideHit, 0, res.wideHit, 0, WIDE_BANDS_COUNT);
            System.arraycopy(this.narrowThresholds, 0, res.narrowThresholds, 0, NARROW_BANDS_COUNT);
            System.arraycopy(this.wideThresholds, 0, res.wideThresholds, 0, WIDE_BANDS_COUNT);
            return res;
        }
    }

    private final AnalysisResult mResult = new AnalysisResult();

    public float getEffectiveThreshold(float baseThreshold) {
        float sensMul = Math.max(0.55f, mSensitivity / 1.30f);
        float base = mEnableBandThreshold ? baseThreshold : 0.26f;
        return Math.max(0.05f, Math.min(2.00f, base / sensMul));
    }

    public AnalysisResult getEmptyResult() {
        mResult.activeLedMask = 0;
        mResult.intensity = 0f;
        mResult.isBeat = false;
        mResult.isColorCycle = false;
        mResult.enableBandThreshold = mEnableBandThreshold;
        mResult.rmsLoudness = 0f;
        mResult.spectralCentroid = 0f;
        mResult.spectrumMode = mSpectrumMode;
        System.arraycopy(mNarrowEnabled, 0, mResult.narrowEnabled, 0, NARROW_BANDS_COUNT);
        System.arraycopy(mWideEnabled, 0, mResult.wideEnabled, 0, WIDE_BANDS_COUNT);
        for (int i = 0; i < NARROW_BANDS_COUNT; i++) {
            mResult.bandLevels[i] = 0f;
            mResult.narrowHit[i] = false;
            mResult.narrowThresholds[i] = getEffectiveThreshold(mNarrowThresholds[i]);
            mNarrowBands[i] = 0f;
            mNarrowBarSmooth[i] = 0f;
            mPrevNarrowBar[i] = 0f;
            mNarrowIntensities[i] = 0f;
            mNarrowEnvActive[i] = false;
            mNarrowArmed[i] = true;
        }
        for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
            mResult.wideLevels[i] = 0f;
            mResult.wideCurve[i] = 0f;
            mResult.wideHit[i] = false;
            mResult.wideThresholds[i] = getEffectiveThreshold(mWideThresholds[i]);
            mWideBands[i] = 0f;
            mWideBarSmooth[i] = 0f;
            mPrevWideBar[i] = 0f;
            mWideIntensities[i] = 0f;
            mWideEnvActive[i] = false;
            mWideArmed[i] = true;
        }
        return mResult;
    }

    public AnalysisResult processSilence() {
        mCurrentRms = 0f;
        mCurrentCentroid = 0f;
        mRingFilled = 0;
        mRingWritePos = 0;
        java.util.Arrays.fill(mRingPcm, 0f);
        java.util.Arrays.fill(mSegmentWasOn, false);
        for (int i = 0; i < NARROW_BANDS_COUNT; i++) {
            mNarrowAvg[i] *= 0.80f;
            mNarrowFloor[i] *= 0.80f;
        }
        for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
            mWideAvg[i] *= 0.80f;
            mWideFloor[i] *= 0.80f;
        }
        mSmoothedIntensity = 0f;
        return getEmptyResult();
    }

    public void copyLiveParamsFrom(AudioAnalyzer src) {
        if (src == null || src == this) return;
        mSensitivity = src.mSensitivity;
        mDecayMs = src.mDecayMs;
        mSpectrumMode = src.mSpectrumMode;
        mStudioAnalysisMode = src.mStudioAnalysisMode;
        mQuickTriggerPreset = src.mQuickTriggerPreset;
        mCustomPattern = src.mCustomPattern;
        mEnableOnset = src.mEnableOnset;
        mEnableLoudnessGate = src.mEnableLoudnessGate;
        mLoudnessGateThreshold = src.mLoudnessGateThreshold;
        mEnableMinHoldTime = src.mEnableMinHoldTime;
        mMinHoldTimeMs = src.mMinHoldTimeMs;
        mEnableMaxHoldTime = src.mEnableMaxHoldTime;
        mMaxHoldTimeMs = src.mMaxHoldTimeMs;
        mEnableFInterp = src.mEnableFInterp;
        mFInterpSpeed = src.mFInterpSpeed;
        mEnableRandomVariation = src.mEnableRandomVariation;
        mRandomVariationDepth = src.mRandomVariationDepth;
        mEnableLimiter = src.mEnableLimiter;
        mEnableBandThreshold = src.mEnableBandThreshold;
        mSpectrumVisualGain = src.mSpectrumVisualGain;
        mDiagramIntervalMs = src.mDiagramIntervalMs;
        mEnableBluetoothDelay = src.mEnableBluetoothDelay;
        mBluetoothDelayMs = src.mBluetoothDelayMs;
        System.arraycopy(src.mNarrowGains, 0, mNarrowGains, 0, NARROW_BANDS_COUNT);
        System.arraycopy(src.mNarrowThresholds, 0, mNarrowThresholds, 0, NARROW_BANDS_COUNT);
        System.arraycopy(src.mNarrowPatterns, 0, mNarrowPatterns, 0, NARROW_BANDS_COUNT);
        System.arraycopy(src.mNarrowEnabled, 0, mNarrowEnabled, 0, NARROW_BANDS_COUNT);
        System.arraycopy(src.mNarrowColorCycle, 0, mNarrowColorCycle, 0, NARROW_BANDS_COUNT);
        System.arraycopy(src.mNarrowOrRandom, 0, mNarrowOrRandom, 0, NARROW_BANDS_COUNT);
        System.arraycopy(src.mWideGains, 0, mWideGains, 0, WIDE_BANDS_COUNT);
        System.arraycopy(src.mWideThresholds, 0, mWideThresholds, 0, WIDE_BANDS_COUNT);
        System.arraycopy(src.mWidePatterns, 0, mWidePatterns, 0, WIDE_BANDS_COUNT);
        System.arraycopy(src.mWideEnabled, 0, mWideEnabled, 0, WIDE_BANDS_COUNT);
        System.arraycopy(src.mWideColorCycle, 0, mWideColorCycle, 0, WIDE_BANDS_COUNT);
        System.arraycopy(src.mWideOrRandom, 0, mWideOrRandom, 0, WIDE_BANDS_COUNT);
    }

    public AudioAnalyzer(Context context) {
        if (context != null) {
            mContext = context.getApplicationContext();
        }
        for (int i = 0; i < 1024; i++) {
            mHann1024[i] = (float) (0.5 * (1.0 - Math.cos(2.0 * Math.PI * i / 1023.0)));
        }
        for (int i = 0; i < 2048; i++) {
            mHann2048[i] = (float) (0.5 * (1.0 - Math.cos(2.0 * Math.PI * i / 2047.0)));
        }
        for (int i = 0; i < NARROW_BANDS_COUNT; i++) {
            mNarrowGains[i] = 1.0f;
        }
        for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
            mWideGains[i] = 1.0f;
        }
        loadSettings(context);
    }

    private static final String KEY_WYSIWYG_MIGRATED_V1 = "wysiwyg_migrated_v1";

    public void loadSettings(Context context) {
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean hasExistingSettings = sp.contains(KEY_SENSITIVITY);

        mSensitivity = sp.getFloat(KEY_SENSITIVITY, 1.30f);
        mDecayMs = sp.getInt(KEY_DECAY_MS, 40);
        mSpectrumMode = sp.getInt(KEY_SPECTRUM_MODE, SPECTRUM_MODE_WIDE);
        mStudioAnalysisMode = sp.getInt(KEY_STUDIO_ANALYSIS_MODE, STUDIO_MODE_DEEP);
        mQuickTriggerPreset = sp.getInt(KEY_QUICK_TRIGGER_PRESET, 0);
        mCustomPattern = sp.getInt(KEY_PATTERN_INDEX, PATTERN_ALL);

        mEnableOnset = sp.getBoolean(KEY_ENABLE_ONSET, true);
        mEnableLoudnessGate = sp.getBoolean(KEY_ENABLE_LOUDNESS, true);
        mLoudnessGateThreshold = sp.getFloat(KEY_LOUDNESS_GATE, 0.055f);
        mEnableCentroid = sp.getBoolean(KEY_ENABLE_CENTROID, false);
        mCentroidMode = sp.getInt(KEY_CENTROID_MODE, 0);

        mEnableMinHoldTime = sp.getBoolean(KEY_ENABLE_MIN_HOLD, true);
        mMinHoldTimeMs = sp.getInt(KEY_MIN_HOLD_MS, 50);
        mEnableMaxHoldTime = sp.getBoolean(KEY_ENABLE_MAX_HOLD, true);
        mMaxHoldTimeMs = sp.getInt(KEY_MAX_HOLD_MS, 401);
        mEnableFInterp = sp.getBoolean(KEY_ENABLE_FINTERP, false);
        mFInterpSpeed = sp.getFloat(KEY_FINTERP_SPEED, 14.0f);
        mEnableRandomVariation = sp.getBoolean(KEY_ENABLE_VARIATION, false);
        mRandomVariationDepth = sp.getFloat(KEY_VARIATION_DEPTH, 0.10f);
        mEnableLimiter = sp.getBoolean(KEY_ENABLE_LIMITER, false);

        mFftSize = sp.getInt(KEY_FFT_SIZE, 2048);
        mUseTukeyWindow = sp.getBoolean(KEY_USE_TUKEY, false);
        mActivePresetId = sp.getString(KEY_ACTIVE_PRESET_ID, AudioPresetManager.PRESET_STANDART_ID);
        mDiagramIntervalMs = sp.getInt(KEY_DIAGRAM_INTERVAL_MS, 10);
        mEnableBandThreshold = sp.getBoolean(KEY_ENABLE_BAND_THRESHOLD, true);
        mSpectrumVisualGain = sp.getFloat(KEY_SPECTRUM_VISUAL_GAIN, 0.70f);
        mEnableBluetoothDelay = sp.getBoolean(KEY_ENABLE_BLUETOOTH_DELAY, false);
        mBluetoothDelayMs = sp.getInt(KEY_BLUETOOTH_DELAY_MS, 150);

        float[] defNarrowGains = {1.00f, 1.38f, 1.0808889f, 1.38f};
        int[] defNarrowPatterns = {PATTERN_OFF, PATTERN_TOP_OR_BOTTOM, PATTERN_LEFT_OR_RIGHT, PATTERN_TOP_OR_RIGHT};
        float[] defNarrowThresh = {0.44f, 0.40f, 0.6841542f, 0.40f};
        boolean[] defNarrowEnabled = {false, true, true, true};
        boolean[] defNarrowOrRandom = {false, false, false, true};
        for (int i = 0; i < NARROW_BANDS_COUNT; i++) {
            mNarrowGains[i] = sp.getFloat(KEY_NARROW_GAIN_PREFIX + i, defNarrowGains[i]);
            mNarrowPatterns[i] = sp.getInt(KEY_NARROW_PATTERN_PREFIX + i, defNarrowPatterns[i]);
            mNarrowThresholds[i] = sp.getFloat(KEY_NARROW_THRESH_PREFIX + i, defNarrowThresh[i]);
            mNarrowEnabled[i] = sp.getBoolean(KEY_NARROW_ENABLED_PREFIX + i, defNarrowEnabled[i]);
            mNarrowColorCycle[i] = sp.getBoolean(KEY_NARROW_COLOR_CYCLE_PREFIX + i, false);
            mNarrowOrRandom[i] = sp.getBoolean(KEY_NARROW_OR_RANDOM_PREFIX + i, defNarrowOrRandom[i]);
        }

        int[] defWidePatterns = {
                PATTERN_OFF, PATTERN_OFF, PATTERN_BOTTOM, PATTERN_OFF,
                PATTERN_TOP, PATTERN_OFF, PATTERN_OFF, PATTERN_OFF,
                PATTERN_OFF, PATTERN_LEFT_OR_RIGHT, PATTERN_OFF, PATTERN_OFF
        };
        float[] defWideThresh = {0.82f, 0.82f, 0.75f, 0.57f, 0.75f, 0.49f, 0.58f, 0.49f, 0.49f, 0.45f, 0.43f, 0.28f};
        boolean[] defWideEnabled = {false, false, true, false, true, false, false, false, false, true, false, false};
        for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
            mWideGains[i] = sp.getFloat(KEY_WIDE_GAIN_PREFIX + i, 1.0f);
            mWidePatterns[i] = sp.getInt(KEY_WIDE_PATTERN_PREFIX + i, defWidePatterns[i]);
            mWideThresholds[i] = sp.getFloat(KEY_WIDE_THRESH_PREFIX + i, defWideThresh[i]);
            mWideEnabled[i] = sp.getBoolean(KEY_WIDE_ENABLED_PREFIX + i, defWideEnabled[i]);
            mWideColorCycle[i] = sp.getBoolean(KEY_WIDE_COLOR_CYCLE_PREFIX + i, false);
            mWideOrRandom[i] = sp.getBoolean(KEY_WIDE_OR_RANDOM_PREFIX + i, false);
        }

        // One-time migration from legacy SuperFlux thresholds (0.12..0.28) to WYSIWYG bar-height scale (only for upgrades, never fresh installs)
        if (!sp.getBoolean(KEY_WYSIWYG_MIGRATED_V1, false)) {
            SharedPreferences.Editor ed = sp.edit();
            if (hasExistingSettings) {
                if (mSpectrumVisualGain > 1.20f) {
                    mSpectrumVisualGain = 1.00f;
                    ed.putFloat(KEY_SPECTRUM_VISUAL_GAIN, mSpectrumVisualGain);
                }
                for (int i = 0; i < NARROW_BANDS_COUNT; i++) {
                    if (mNarrowThresholds[i] < 0.34f) {
                        mNarrowThresholds[i] = Math.max(0.42f, Math.min(0.66f, 0.36f + mNarrowThresholds[i] * 0.85f));
                        ed.putFloat(KEY_NARROW_THRESH_PREFIX + i, mNarrowThresholds[i]);
                    }
                }
                for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
                    if (mWideThresholds[i] < 0.34f) {
                        mWideThresholds[i] = Math.max(0.42f, Math.min(0.68f, 0.36f + mWideThresholds[i] * 0.85f));
                        ed.putFloat(KEY_WIDE_THRESH_PREFIX + i, mWideThresholds[i]);
                    }
                }
            }
            ed.putBoolean(KEY_WYSIWYG_MIGRATED_V1, true);
            ed.apply();
        }
    }

    public void resetToDefaults(Context context) {
        mSensitivity = 1.30f;
        mDecayMs = 40;
        mSpectrumMode = SPECTRUM_MODE_WIDE;
        mStudioAnalysisMode = STUDIO_MODE_DEEP;
        mQuickTriggerPreset = 0;
        mCustomPattern = PATTERN_ALL;

        mEnableOnset = true;
        mEnableLoudnessGate = true;
        mLoudnessGateThreshold = 0.055f;
        mEnableCentroid = false;
        mCentroidMode = 0;

        mEnableMinHoldTime = true;
        mMinHoldTimeMs = 50;
        mEnableMaxHoldTime = true;
        mMaxHoldTimeMs = 401;
        java.util.Arrays.fill(mSegmentOnTime, 0);
        java.util.Arrays.fill(mSegmentBurnStart, 0);
        java.util.Arrays.fill(mSegmentCooldownUntil, 0);
        java.util.Arrays.fill(mSegmentWasOn, false);
        mEnableFInterp = false;
        mFInterpSpeed = 14.0f;
        mEnableRandomVariation = false;
        mRandomVariationDepth = 0.10f;
        mEnableLimiter = false;

        mFftSize = 2048;
        mUseTukeyWindow = false;
        mActivePresetId = AudioPresetManager.PRESET_STANDART_ID;
        mDiagramIntervalMs = 10;
        mEnableBandThreshold = true;
        mSpectrumVisualGain = 0.70f;

        float[] defNarrowGains = {1.00f, 1.38f, 1.0808889f, 1.38f};
        int[] defNarrowPatterns = {PATTERN_OFF, PATTERN_TOP_OR_BOTTOM, PATTERN_LEFT_OR_RIGHT, PATTERN_TOP_OR_RIGHT};
        float[] defNarrowThresh = {0.44f, 0.40f, 0.6841542f, 0.40f};
        boolean[] defNarrowEnabled = {false, true, true, true};
        boolean[] defNarrowOrRandom = {false, false, false, true};
        for (int i = 0; i < NARROW_BANDS_COUNT; i++) {
            mNarrowGains[i] = defNarrowGains[i];
            mNarrowPatterns[i] = defNarrowPatterns[i];
            mNarrowThresholds[i] = defNarrowThresh[i];
            mNarrowEnabled[i] = defNarrowEnabled[i];
            mNarrowColorCycle[i] = false;
            mNarrowOrRandom[i] = defNarrowOrRandom[i];
        }

        int[] defWidePatterns = {
                PATTERN_OFF, PATTERN_OFF, PATTERN_BOTTOM, PATTERN_OFF,
                PATTERN_TOP, PATTERN_OFF, PATTERN_OFF, PATTERN_OFF,
                PATTERN_OFF, PATTERN_LEFT_OR_RIGHT, PATTERN_OFF, PATTERN_OFF
        };
        float[] defWideThresh = {0.82f, 0.82f, 0.75f, 0.57f, 0.75f, 0.49f, 0.58f, 0.49f, 0.49f, 0.45f, 0.43f, 0.28f};
        boolean[] defWideEnabled = {false, false, true, false, true, false, false, false, false, true, false, false};
        for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
            mWideGains[i] = 1.0f;
            mWidePatterns[i] = defWidePatterns[i];
            mWideThresholds[i] = defWideThresh[i];
            mWideEnabled[i] = defWideEnabled[i];
            mWideColorCycle[i] = false;
            mWideOrRandom[i] = false;
        }

        if (context != null) {
            saveSettings(context);
            AudioPresetManager.setActivePresetId(context, mActivePresetId);
        }
    }

    public void generateRandomConfig(Context context) {
        java.util.Random rnd = new java.util.Random();

        // Mode: 40% Fast 4-band, 60% Deep 12-band
        boolean isWide = rnd.nextFloat() < 0.60f;
        mStudioAnalysisMode = isWide ? STUDIO_MODE_DEEP : STUDIO_MODE_FAST;
        mSpectrumMode = isWide ? SPECTRUM_MODE_WIDE : SPECTRUM_MODE_NARROW;
        mFftSize = isWide ? 2048 : 1024;
        mUseTukeyWindow = false;

        // Honest 1:1 WYSIWYG sensitivity and clean anti-strobe timings
        mSensitivity = 1.30f;
        mDecayMs = 48 + rnd.nextInt(38);
        mSpectrumVisualGain = 1.00f;
        mEnableBandThreshold = true;
        mEnableOnset = true;
        mEnableLoudnessGate = true;
        mLoudnessGateThreshold = (float) (Math.round((0.028f + rnd.nextFloat() * 0.022f) * 1000.0) / 1000.0);
        mEnableCentroid = false;
        mCentroidMode = 0;
        mEnableMinHoldTime = true;
        mMinHoldTimeMs = 40 + rnd.nextInt(16);
        mEnableMaxHoldTime = true;
        mMaxHoldTimeMs = 160 + rnd.nextInt(70);
        mEnableFInterp = rnd.nextFloat() < 0.25f;
        mEnableRandomVariation = false;
        mEnableLimiter = false;

        mQuickTriggerPreset = rnd.nextInt(12);

        // Clean narrow thresholds (0.58..0.96)
        float[] nBase = {0.86f, 0.74f, 0.68f, 0.60f};
        for (int i = 0; i < NARROW_BANDS_COUNT; i++) {
            mNarrowGains[i] = (float) (Math.round((0.96f + rnd.nextFloat() * 0.16f) * 100.0) / 100.0);
            mNarrowThresholds[i] = (float) (Math.round((nBase[i] - 0.05f + rnd.nextFloat() * 0.12f) * 100.0) / 100.0);
            mNarrowEnabled[i] = true;
            mNarrowOrRandom[i] = false;
        }
        applyQuickTriggerPreset(mQuickTriggerPreset);

        // Clean non-overlapping 3-4 role wide layout
        for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
            mWideGains[i] = 1.00f;
            mWideThresholds[i] = (i <= 2) ? 0.80f : (i <= 7 ? 0.70f : 0.62f);
            mWideEnabled[i] = false;
            mWidePatterns[i] = PATTERN_OFF;
            mWideOrRandom[i] = false;
        }
        int bBand = rnd.nextBoolean() ? 1 : 2;
        int mBand = 4 + rnd.nextInt(3); // 500 Hz, 1 kHz, or 2 kHz
        int hBand = 8 + rnd.nextInt(2); // 5 kHz or 8 kHz
        boolean addSubDrop = rnd.nextBoolean();

        mWideEnabled[bBand] = true;
        mWideThresholds[bBand] = (float) (Math.round((0.72f + rnd.nextFloat() * 0.14f) * 100.0) / 100.0);
        mWideEnabled[mBand] = true;
        mWideThresholds[mBand] = (float) (Math.round((0.64f + rnd.nextFloat() * 0.12f) * 100.0) / 100.0);
        mWideEnabled[hBand] = true;
        mWideThresholds[hBand] = (float) (Math.round((0.56f + rnd.nextFloat() * 0.12f) * 100.0) / 100.0);

        int layoutStyle = rnd.nextInt(3);
        if (layoutStyle == 0) {
            mWidePatterns[bBand] = PATTERN_BOTTOM;
            mWidePatterns[mBand] = PATTERN_TOP;
            mWidePatterns[hBand] = PATTERN_LEFT_OR_RIGHT;
        } else if (layoutStyle == 1) {
            mWidePatterns[bBand] = PATTERN_TOP_BOTTOM;
            mWidePatterns[mBand] = PATTERN_LEFT_RIGHT;
            mWidePatterns[hBand] = PATTERN_TOP_OR_RIGHT;
        } else {
            mWidePatterns[bBand] = PATTERN_BOTTOM;
            mWidePatterns[mBand] = PATTERN_LEFT_OR_RIGHT;
            mWidePatterns[hBand] = PATTERN_TOP;
        }
        if (addSubDrop) {
            mWideEnabled[0] = true;
            mWideThresholds[0] = (float) (Math.round((0.90f + rnd.nextFloat() * 0.14f) * 100.0) / 100.0);
            mWidePatterns[0] = rnd.nextBoolean() ? PATTERN_TOP_BOTTOM : PATTERN_ALL;
        }

        if (context != null) {
            saveSettings(context);
        }
    }

    public void saveSettings(Context context) {
        if (context == null) return;
        SharedPreferences.Editor ed = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit();
        ed.putFloat(KEY_SENSITIVITY, mSensitivity)
                .putInt(KEY_DECAY_MS, mDecayMs)
                .putInt(KEY_SPECTRUM_MODE, mSpectrumMode)
                .putInt(KEY_STUDIO_ANALYSIS_MODE, mStudioAnalysisMode)
                .putInt(KEY_QUICK_TRIGGER_PRESET, mQuickTriggerPreset)
                .putInt(KEY_PATTERN_INDEX, mCustomPattern)
                .putBoolean(KEY_ENABLE_ONSET, mEnableOnset)
                .putBoolean(KEY_ENABLE_LOUDNESS, mEnableLoudnessGate)
                .putFloat(KEY_LOUDNESS_GATE, mLoudnessGateThreshold)
                .putBoolean(KEY_ENABLE_CENTROID, mEnableCentroid)
                .putInt(KEY_CENTROID_MODE, mCentroidMode)
                .putBoolean(KEY_ENABLE_MIN_HOLD, mEnableMinHoldTime)
                .putInt(KEY_MIN_HOLD_MS, mMinHoldTimeMs)
                .putBoolean(KEY_ENABLE_MAX_HOLD, mEnableMaxHoldTime)
                .putInt(KEY_MAX_HOLD_MS, mMaxHoldTimeMs)
                .putBoolean(KEY_ENABLE_FINTERP, mEnableFInterp)
                .putFloat(KEY_FINTERP_SPEED, mFInterpSpeed)
                .putBoolean(KEY_ENABLE_VARIATION, mEnableRandomVariation)
                .putFloat(KEY_VARIATION_DEPTH, mRandomVariationDepth)
                .putBoolean(KEY_ENABLE_LIMITER, mEnableLimiter)
                .putInt(KEY_FFT_SIZE, mFftSize)
                .putBoolean(KEY_USE_TUKEY, mUseTukeyWindow)
                .putString(KEY_ACTIVE_PRESET_ID, mActivePresetId)
                .putInt(KEY_DIAGRAM_INTERVAL_MS, mDiagramIntervalMs)
                .putBoolean(KEY_ENABLE_BAND_THRESHOLD, mEnableBandThreshold)
                .putFloat(KEY_SPECTRUM_VISUAL_GAIN, mSpectrumVisualGain)
                .putBoolean(KEY_ENABLE_BLUETOOTH_DELAY, mEnableBluetoothDelay)
                .putInt(KEY_BLUETOOTH_DELAY_MS, mBluetoothDelayMs);

        for (int i = 0; i < NARROW_BANDS_COUNT; i++) {
            ed.putFloat(KEY_NARROW_GAIN_PREFIX + i, mNarrowGains[i]);
            ed.putInt(KEY_NARROW_PATTERN_PREFIX + i, mNarrowPatterns[i]);
            ed.putFloat(KEY_NARROW_THRESH_PREFIX + i, mNarrowThresholds[i]);
            ed.putBoolean(KEY_NARROW_ENABLED_PREFIX + i, mNarrowEnabled[i]);
            ed.putBoolean(KEY_NARROW_COLOR_CYCLE_PREFIX + i, mNarrowColorCycle[i]);
            ed.putBoolean(KEY_NARROW_OR_RANDOM_PREFIX + i, mNarrowOrRandom[i]);
        }
        for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
            ed.putFloat(KEY_WIDE_GAIN_PREFIX + i, mWideGains[i]);
            ed.putInt(KEY_WIDE_PATTERN_PREFIX + i, mWidePatterns[i]);
            ed.putFloat(KEY_WIDE_THRESH_PREFIX + i, mWideThresholds[i]);
            ed.putBoolean(KEY_WIDE_ENABLED_PREFIX + i, mWideEnabled[i]);
            ed.putBoolean(KEY_WIDE_COLOR_CYCLE_PREFIX + i, mWideColorCycle[i]);
            ed.putBoolean(KEY_WIDE_OR_RANDOM_PREFIX + i, mWideOrRandom[i]);
        }
        ed.apply();
        PulseAudioService.reloadSettings(context);
    }

    public static boolean isEngineEnabled(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_ENGINE_ENABLED, false);
    }

    public static void setEngineEnabled(Context context, boolean enabled) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_ENGINE_ENABLED, enabled).apply();
    }

    public static int getPatternLedMask(int patternIndex) {
        switch (patternIndex) {
            case PATTERN_TOP: return RealmeGlyphDriver.LED_A;
            case PATTERN_BOTTOM: return RealmeGlyphDriver.LED_C;
            case PATTERN_LEFT: return RealmeGlyphDriver.LED_D;
            case PATTERN_RIGHT: return RealmeGlyphDriver.LED_B;
            case PATTERN_TOP_BOTTOM:
            case PATTERN_TOP_OR_BOTTOM:
                return RealmeGlyphDriver.LED_A | RealmeGlyphDriver.LED_C;
            case PATTERN_LEFT_RIGHT:
            case PATTERN_LEFT_OR_RIGHT:
                return RealmeGlyphDriver.LED_D | RealmeGlyphDriver.LED_B;
            case PATTERN_TOP_LEFT:
            case PATTERN_TOP_OR_LEFT:
                return RealmeGlyphDriver.LED_A | RealmeGlyphDriver.LED_D;
            case PATTERN_TOP_RIGHT:
            case PATTERN_TOP_OR_RIGHT:
                return RealmeGlyphDriver.LED_A | RealmeGlyphDriver.LED_B;
            case PATTERN_BOTTOM_LEFT:
            case PATTERN_BOTTOM_OR_LEFT:
                return RealmeGlyphDriver.LED_C | RealmeGlyphDriver.LED_D;
            case PATTERN_BOTTOM_RIGHT:
            case PATTERN_BOTTOM_OR_RIGHT:
                return RealmeGlyphDriver.LED_C | RealmeGlyphDriver.LED_B;
            case PATTERN_RANDOM_SINGLE:
            case PATTERN_RANDOM_PATTERN:
            case PATTERN_ALL:
            case PATTERN_FLASH_AND_COLOR_CYCLE:
                return RealmeGlyphDriver.LED_ALL;
            case PATTERN_OFF:
            default: return 0;
        }
    }

    private int resolvePatternMask(int pattern, boolean isWide, int bandIndex) {
        boolean isRandomOr = isWide ? mWideOrRandom[bandIndex] : mNarrowOrRandom[bandIndex];
        boolean[] toggle = isWide ? mWideToggle : mNarrowToggle;

        switch (pattern) {
            case PATTERN_TOP: return RealmeGlyphDriver.LED_A;
            case PATTERN_BOTTOM: return RealmeGlyphDriver.LED_C;
            case PATTERN_LEFT: return RealmeGlyphDriver.LED_D;
            case PATTERN_RIGHT: return RealmeGlyphDriver.LED_B;
            case PATTERN_TOP_BOTTOM: return RealmeGlyphDriver.LED_A | RealmeGlyphDriver.LED_C;
            case PATTERN_LEFT_RIGHT: return RealmeGlyphDriver.LED_D | RealmeGlyphDriver.LED_B;
            case PATTERN_TOP_LEFT: return RealmeGlyphDriver.LED_A | RealmeGlyphDriver.LED_D;
            case PATTERN_TOP_RIGHT: return RealmeGlyphDriver.LED_A | RealmeGlyphDriver.LED_B;
            case PATTERN_BOTTOM_LEFT: return RealmeGlyphDriver.LED_C | RealmeGlyphDriver.LED_D;
            case PATTERN_BOTTOM_RIGHT: return RealmeGlyphDriver.LED_C | RealmeGlyphDriver.LED_B;
            case PATTERN_ALL: return RealmeGlyphDriver.LED_ALL;

            case PATTERN_TOP_OR_BOTTOM:
                if (isRandomOr) {
                    return mPatternRnd.nextBoolean() ? RealmeGlyphDriver.LED_A : RealmeGlyphDriver.LED_C;
                } else {
                    toggle[bandIndex] = !toggle[bandIndex];
                    return toggle[bandIndex] ? RealmeGlyphDriver.LED_A : RealmeGlyphDriver.LED_C;
                }

            case PATTERN_LEFT_OR_RIGHT:
                if (isRandomOr) {
                    return mPatternRnd.nextBoolean() ? RealmeGlyphDriver.LED_D : RealmeGlyphDriver.LED_B;
                } else {
                    toggle[bandIndex] = !toggle[bandIndex];
                    return toggle[bandIndex] ? RealmeGlyphDriver.LED_D : RealmeGlyphDriver.LED_B;
                }

            case PATTERN_TOP_OR_LEFT:
                if (isRandomOr) {
                    return mPatternRnd.nextBoolean() ? RealmeGlyphDriver.LED_A : RealmeGlyphDriver.LED_D;
                } else {
                    toggle[bandIndex] = !toggle[bandIndex];
                    return toggle[bandIndex] ? RealmeGlyphDriver.LED_A : RealmeGlyphDriver.LED_D;
                }

            case PATTERN_TOP_OR_RIGHT:
                if (isRandomOr) {
                    return mPatternRnd.nextBoolean() ? RealmeGlyphDriver.LED_A : RealmeGlyphDriver.LED_B;
                } else {
                    toggle[bandIndex] = !toggle[bandIndex];
                    return toggle[bandIndex] ? RealmeGlyphDriver.LED_A : RealmeGlyphDriver.LED_B;
                }

            case PATTERN_BOTTOM_OR_LEFT:
                if (isRandomOr) {
                    return mPatternRnd.nextBoolean() ? RealmeGlyphDriver.LED_C : RealmeGlyphDriver.LED_D;
                } else {
                    toggle[bandIndex] = !toggle[bandIndex];
                    return toggle[bandIndex] ? RealmeGlyphDriver.LED_C : RealmeGlyphDriver.LED_D;
                }

            case PATTERN_BOTTOM_OR_RIGHT:
                if (isRandomOr) {
                    return mPatternRnd.nextBoolean() ? RealmeGlyphDriver.LED_C : RealmeGlyphDriver.LED_B;
                } else {
                    toggle[bandIndex] = !toggle[bandIndex];
                    return toggle[bandIndex] ? RealmeGlyphDriver.LED_C : RealmeGlyphDriver.LED_B;
                }

            default:
                return RealmeGlyphDriver.LED_ALL;
        }
    }

    private int updateActiveBandMask(int pattern, boolean isHit, boolean isWide, int bandIndex) {
        if (pattern == PATTERN_OFF) return 0;
        if (pattern == PATTERN_ALL || pattern == PATTERN_FLASH_AND_COLOR_CYCLE) return RealmeGlyphDriver.LED_ALL;

        int[] activeMasks = isWide ? mWideActiveMask : mNarrowActiveMask;

        if (pattern == PATTERN_RANDOM_SINGLE) {
            if (isHit) {
                int[] all4 = { RealmeGlyphDriver.LED_A, RealmeGlyphDriver.LED_B, RealmeGlyphDriver.LED_C, RealmeGlyphDriver.LED_D };
                activeMasks[bandIndex] = all4[mPatternRnd.nextInt(4)];
            }
            if (activeMasks[bandIndex] == 0) activeMasks[bandIndex] = RealmeGlyphDriver.LED_A;
            return activeMasks[bandIndex];
        }

        if (pattern == PATTERN_RANDOM_PATTERN) {
            if (isHit) {
                int picked = RANDOM_PATTERN_POOL[mPatternRnd.nextInt(RANDOM_PATTERN_POOL.length)];
                activeMasks[bandIndex] = resolvePatternMask(picked, isWide, bandIndex);
            }
            if (activeMasks[bandIndex] == 0) activeMasks[bandIndex] = RealmeGlyphDriver.LED_ALL;
            return activeMasks[bandIndex];
        }

        if (isHit) {
            activeMasks[bandIndex] = resolvePatternMask(pattern, isWide, bandIndex);
        }
        if (activeMasks[bandIndex] == 0) {
            activeMasks[bandIndex] = resolvePatternMask(pattern, isWide, bandIndex);
        }
        return activeMasks[bandIndex];
    }

    public boolean isNarrowOrRandom(int index) {
        return (index >= 0 && index < NARROW_BANDS_COUNT) ? mNarrowOrRandom[index] : true;
    }

    public void setNarrowOrRandom(int index, boolean random) {
        if (index >= 0 && index < NARROW_BANDS_COUNT) {
            mNarrowOrRandom[index] = random;
        }
    }

    public boolean isWideOrRandom(int index) {
        return (index >= 0 && index < WIDE_BANDS_COUNT) ? mWideOrRandom[index] : true;
    }

    public void setWideOrRandom(int index, boolean random) {
        if (index >= 0 && index < WIDE_BANDS_COUNT) {
            mWideOrRandom[index] = random;
        }
    }

    public float getSensitivity() { return mSensitivity; }
    public void setSensitivity(float s) { mSensitivity = s; }
    public int getDecayMs() { return mDecayMs; }
    public void setDecayMs(int ms) { mDecayMs = ms; }

    public boolean isBluetoothDelayEnabled() { return mEnableBluetoothDelay; }
    public void setBluetoothDelayEnabled(boolean enabled) { mEnableBluetoothDelay = enabled; }
    public int getBluetoothDelayMs() { return mBluetoothDelayMs; }
    public void setBluetoothDelayMs(int delayMs) { mBluetoothDelayMs = Math.max(0, Math.min(1000, delayMs)); }

    public int getSpectrumMode() { return mSpectrumMode; }
    public void setSpectrumMode(int mode) { mSpectrumMode = mode; }
    public int getCustomPattern() { return mCustomPattern; }
    public void setCustomPattern(int pattern) { mCustomPattern = pattern; }

    public int getStudioAnalysisMode() { return mStudioAnalysisMode; }
    public void setStudioAnalysisMode(int mode) { mStudioAnalysisMode = mode; }
    public int getQuickTriggerPreset() { return mQuickTriggerPreset; }

    public void applyQuickTriggerPreset(int presetIndex) {
        mQuickTriggerPreset = presetIndex;
        switch (presetIndex) {
            case QUICK_PRESET_CLASSIC_SPLIT:
                mNarrowPatterns[0] = PATTERN_BOTTOM;
                mNarrowPatterns[1] = PATTERN_TOP;
                mNarrowPatterns[2] = PATTERN_LEFT_RIGHT;
                mNarrowPatterns[3] = PATTERN_LEFT_OR_RIGHT;
                break;
            case QUICK_PRESET_CIRCLE_4WAY:
                mNarrowPatterns[0] = PATTERN_BOTTOM;
                mNarrowPatterns[1] = PATTERN_LEFT;
                mNarrowPatterns[2] = PATTERN_TOP;
                mNarrowPatterns[3] = PATTERN_RIGHT;
                break;
            case QUICK_PRESET_CENTER_BASS:
                mNarrowPatterns[0] = PATTERN_ALL;
                mNarrowPatterns[1] = PATTERN_TOP_BOTTOM;
                mNarrowPatterns[2] = PATTERN_LEFT_RIGHT;
                mNarrowPatterns[3] = PATTERN_TOP;
                break;
            case QUICK_PRESET_KICK_BASS_ONLY:
                mNarrowPatterns[0] = PATTERN_ALL;
                mNarrowPatterns[1] = PATTERN_ALL;
                mNarrowPatterns[2] = PATTERN_OFF;
                mNarrowPatterns[3] = PATTERN_OFF;
                break;
            case QUICK_PRESET_STEREO_SIDES:
                mNarrowPatterns[0] = PATTERN_LEFT_RIGHT;
                mNarrowPatterns[1] = PATTERN_TOP_BOTTOM;
                mNarrowPatterns[2] = PATTERN_LEFT;
                mNarrowPatterns[3] = PATTERN_RIGHT;
                break;
            case QUICK_PRESET_VERTICAL_PULSE:
                mNarrowPatterns[0] = PATTERN_BOTTOM;
                mNarrowPatterns[1] = PATTERN_TOP;
                mNarrowPatterns[2] = PATTERN_TOP_BOTTOM;
                mNarrowPatterns[3] = PATTERN_ALL;
                break;
            case QUICK_PRESET_DIAGONAL_CROSS:
                mNarrowPatterns[0] = PATTERN_BOTTOM_LEFT;
                mNarrowPatterns[1] = PATTERN_TOP_RIGHT;
                mNarrowPatterns[2] = PATTERN_BOTTOM_RIGHT;
                mNarrowPatterns[3] = PATTERN_TOP_LEFT;
                break;
            case QUICK_PRESET_CLUB_DRIVE:
                mNarrowPatterns[0] = PATTERN_BOTTOM;
                mNarrowPatterns[1] = PATTERN_LEFT_RIGHT;
                mNarrowPatterns[2] = PATTERN_TOP_BOTTOM;
                mNarrowPatterns[3] = PATTERN_ALL;
                break;
            case QUICK_PRESET_FULL_AURA:
                mNarrowPatterns[0] = PATTERN_ALL;
                mNarrowPatterns[1] = PATTERN_ALL;
                mNarrowPatterns[2] = PATTERN_ALL;
                mNarrowPatterns[3] = PATTERN_ALL;
                break;
            case QUICK_PRESET_MINIMAL_BOTTOM:
                mNarrowPatterns[0] = PATTERN_BOTTOM;
                mNarrowPatterns[1] = PATTERN_BOTTOM;
                mNarrowPatterns[2] = PATTERN_OFF;
                mNarrowPatterns[3] = PATTERN_OFF;
                break;
            case QUICK_PRESET_TOP_VOCAL:
                mNarrowPatterns[0] = PATTERN_OFF;
                mNarrowPatterns[1] = PATTERN_BOTTOM;
                mNarrowPatterns[2] = PATTERN_TOP;
                mNarrowPatterns[3] = PATTERN_LEFT_OR_RIGHT;
                break;
            case QUICK_PRESET_CLOCKWISE_WAVE:
                mNarrowPatterns[0] = PATTERN_BOTTOM;
                mNarrowPatterns[1] = PATTERN_RIGHT;
                mNarrowPatterns[2] = PATTERN_TOP;
                mNarrowPatterns[3] = PATTERN_LEFT;
                break;
        }
        for (int i = 0; i < NARROW_BANDS_COUNT; i++) {
            mNarrowEnabled[i] = (mNarrowPatterns[i] != PATTERN_OFF);
            mNarrowOrRandom[i] = false;
        }
    }

    public int getNarrowPattern(int index) {
        return (index >= 0 && index < NARROW_BANDS_COUNT) ? mNarrowPatterns[index] : PATTERN_ALL;
    }
    public void setNarrowPattern(int index, int pattern) {
        if (index >= 0 && index < NARROW_BANDS_COUNT) mNarrowPatterns[index] = pattern;
    }

    public int getWidePattern(int index) {
        return (index >= 0 && index < WIDE_BANDS_COUNT) ? mWidePatterns[index] : PATTERN_ALL;
    }
    public void setWidePattern(int index, int pattern) {
        if (index >= 0 && index < WIDE_BANDS_COUNT) mWidePatterns[index] = pattern;
    }

    public float getNarrowGain(int index) {
        return (index >= 0 && index < NARROW_BANDS_COUNT) ? mNarrowGains[index] : 1.0f;
    }
    public void setNarrowGain(int index, float gain) {
        if (index >= 0 && index < NARROW_BANDS_COUNT) mNarrowGains[index] = Math.max(0.2f, Math.min(3.0f, gain));
    }

    public float getWideGain(int index) {
        return (index >= 0 && index < WIDE_BANDS_COUNT) ? mWideGains[index] : 1.0f;
    }
    public void setWideGain(int index, float gain) {
        if (index >= 0 && index < WIDE_BANDS_COUNT) mWideGains[index] = Math.max(0.2f, Math.min(3.0f, gain));
    }

    public float getNarrowThreshold(int index) {
        return (index >= 0 && index < NARROW_BANDS_COUNT) ? mNarrowThresholds[index] : 0.48f;
    }
    public void setNarrowThreshold(int index, float val) {
        if (index >= 0 && index < NARROW_BANDS_COUNT) mNarrowThresholds[index] = Math.max(0.0f, Math.min(2.00f, val));
    }

    public float getWideThreshold(int index) {
        return (index >= 0 && index < WIDE_BANDS_COUNT) ? mWideThresholds[index] : 0.48f;
    }
    public void setWideThreshold(int index, float val) {
        if (index >= 0 && index < WIDE_BANDS_COUNT) mWideThresholds[index] = Math.max(0.0f, Math.min(2.00f, val));
    }

    public float getSpectrumVisualGain() {
        return mSpectrumVisualGain;
    }
    public void setSpectrumVisualGain(float gain, Context context) {
        mSpectrumVisualGain = Math.max(0.3f, Math.min(4.0f, gain));
        if (context != null) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit().putFloat(KEY_SPECTRUM_VISUAL_GAIN, mSpectrumVisualGain).apply();
        }
        AudioAnalyzer serviceAnalyzer = PulseAudioService.getAnalyzer();
        if (serviceAnalyzer != null && serviceAnalyzer != this) {
            serviceAnalyzer.mSpectrumVisualGain = mSpectrumVisualGain;
        }
    }

    public boolean isNarrowBandEnabled(int index) {
        return (index >= 0 && index < NARROW_BANDS_COUNT) ? mNarrowEnabled[index] : true;
    }
    public void setNarrowBandEnabled(int index, boolean enabled, Context context) {
        if (index >= 0 && index < NARROW_BANDS_COUNT) {
            mNarrowEnabled[index] = enabled;
            if (context != null) {
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .edit().putBoolean(KEY_NARROW_ENABLED_PREFIX + index, enabled).apply();
            }
        }
    }

    public boolean isWideBandEnabled(int index) {
        return (index >= 0 && index < WIDE_BANDS_COUNT) ? mWideEnabled[index] : true;
    }
    public void setWideBandEnabled(int index, boolean enabled, Context context) {
        if (index >= 0 && index < WIDE_BANDS_COUNT) {
            mWideEnabled[index] = enabled;
            if (context != null) {
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .edit().putBoolean(KEY_WIDE_ENABLED_PREFIX + index, enabled).apply();
            }
        }
    }

    public boolean isNarrowColorCycle(int index) {
        return (index >= 0 && index < NARROW_BANDS_COUNT) && mNarrowColorCycle[index];
    }
    public void setNarrowColorCycle(int index, boolean enabled, Context context) {
        if (index >= 0 && index < NARROW_BANDS_COUNT) {
            mNarrowColorCycle[index] = enabled;
            if (context != null) {
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .edit().putBoolean(KEY_NARROW_COLOR_CYCLE_PREFIX + index, enabled).apply();
            }
        }
    }

    public boolean isWideColorCycle(int index) {
        return (index >= 0 && index < WIDE_BANDS_COUNT) && mWideColorCycle[index];
    }
    public void setWideColorCycle(int index, boolean enabled, Context context) {
        if (index >= 0 && index < WIDE_BANDS_COUNT) {
            mWideColorCycle[index] = enabled;
            if (context != null) {
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .edit().putBoolean(KEY_WIDE_COLOR_CYCLE_PREFIX + index, enabled).apply();
            }
        }
    }

    public int getDiagramIntervalMs() {
        return mDiagramIntervalMs;
    }
    public void setDiagramIntervalMs(int ms) {
        mDiagramIntervalMs = Math.max(1, Math.min(1000, ms));
    }

    private float getPercentileFromHist(int[] hist, int totalFrames, float percentile, float binStep) {
        if (totalFrames <= 0) return 0.05f;
        int targetCount = Math.max(1, (int) (totalFrames * percentile));
        int accumulated = 0;
        for (int i = 0; i < CALIB_HIST_BINS; i++) {
            accumulated += hist[i];
            if (accumulated >= targetCount) {
                return (i + 0.5f) * binStep;
            }
        }
        return (CALIB_HIST_BINS - 0.5f) * binStep;
    }

    public void startAutoCalibration(CalibrationCallback callback) {
        startAutoCalibration(10000, true, true, true, true, true, true, callback);
    }

    public void startAutoCalibration(int durationMs, boolean calibGains, boolean calibThresholds,
                                     boolean calibSens, boolean calibLoudness, boolean calibDecay,
                                     CalibrationCallback callback) {
        startAutoCalibration(durationMs, calibGains, calibThresholds, calibSens, calibLoudness, calibDecay, true, callback);
    }

    public void startAutoCalibration(int durationMs, boolean calibGains, boolean calibThresholds,
                                     boolean calibSens, boolean calibLoudness, boolean calibDecay,
                                     boolean calibMinHold, CalibrationCallback callback) {
        mCalibrationDurationMs = Math.max(2000, Math.min(20000, durationMs));
        mCalibGains = calibGains;
        mCalibThresholds = calibThresholds;
        mCalibSensitivity = calibSens;
        mCalibLoudnessGate = calibLoudness;
        mCalibDecay = calibDecay;
        mCalibMinHold = calibMinHold;

        mCalibrationCallback = callback;
        mCalibrationStartTime = System.currentTimeMillis();
        mCalibLastReportedSec = (int) Math.ceil(mCalibrationDurationMs / 1000.0) + 1;
        mCalibFramesCount = 0;
        mCalibLastBeatTime = 0;
        mCalibIntervalSumMs = 0;
        mCalibIntervalsCount = 0;

        for (int i = 0; i < NARROW_BANDS_COUNT; i++) {
            mCalibNarrowMax[i] = 0f;
            mCalibNarrowFluxSum[i] = 0f;
            java.util.Arrays.fill(mCalibNarrowMagHist[i], 0);
            java.util.Arrays.fill(mCalibNarrowFluxHist[i], 0);
        }
        for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
            mCalibWideMax[i] = 0f;
            mCalibWideFluxSum[i] = 0f;
            java.util.Arrays.fill(mCalibWideMagHist[i], 0);
            java.util.Arrays.fill(mCalibWideFluxHist[i], 0);
        }
        java.util.Arrays.fill(mCalibRmsHist, 0);

        mIsCalibrating = true;
    }

    public boolean isCalibrating() {
        return mIsCalibrating;
    }

    public void cancelCalibration() {
        mIsCalibrating = false;
        mIsDeepCalibrating = false;
        mCurrentCalibStage = CALIB_STAGE_IDLE;
        mCalibrationCallback = null;
    }

    private float solveWysiwygThreshold(float p50Raw, float p92Raw, float bandGain,
                                        float sensMul, float minThresh, float maxThresh) {
        float p50G = Math.min(0.88f, p50Raw * bandGain);
        float p92G = Math.min(1.00f, p92Raw * bandGain);
        float span = Math.max(0.08f, p92G - p50G);
        float targetLine = Math.min(0.84f, p50G + 0.62f * span);
        float baseThresh = targetLine * sensMul;
        return Math.max(minThresh, Math.min(maxThresh, baseThresh));
    }

    public void startDeepAutoCalibration(int durationMs, int patternStyleIndex, CalibrationCallback callback) {
        // Принудительный перевод в Studio Mode Deep и 12 полос
        mStudioAnalysisMode = STUDIO_MODE_DEEP;
        mSpectrumMode = SPECTRUM_MODE_WIDE;
        mFftSize = 2048;
        mUseTukeyWindow = false;

        mCalibrationDurationMs = Math.max(15000, Math.min(60000, durationMs));
        mCalibPatternStyle = patternStyleIndex;
        mCalibrationCallback = callback;
        mCalibrationStartTime = System.currentTimeMillis();
        mCalibLastReportedSec = (int) Math.ceil(mCalibrationDurationMs / 1000.0) + 1;
        mCurrentCalibStage = CALIB_STAGE_SILENCE;
        mCalibFramesCount = 0;
        mCalibLastBeatTime = 0;
        mCalibIntervalSumMs = 0;
        mCalibIntervalsCount = 0;
        mDeepActiveFrames = 0;
        mDeepTotalWindows = 0;
        mDeepWindowStartMs = 0;
        mLastDeepCalibSummary = "";

        for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
            mCalibWideMax[i] = 0f;
            mCalibWideFluxSum[i] = 0f;
            mCalibBandPeakMag[i] = 0f;
            mCalibBandSumSqMag[i] = 0f;
            mCalibBandSamplesCount[i] = 0;
            mCalibBandPeakFlux[i] = 0f;
            mCalibBandSumFlux[i] = 0f;
            mDeepRawSmooth[i] = 0f;
            mDeepWindowMax[i] = 0f;
            mDeepBandActiveWindows[i] = 0;
            mDeepSum[i] = 0f;
            mDeepNormSq[i] = 0f;
            java.util.Arrays.fill(mCalibWideMagHist[i], 0);
            java.util.Arrays.fill(mCalibWideFluxHist[i], 0);
            java.util.Arrays.fill(mDeepMagHist[i], 0);
            java.util.Arrays.fill(mDeepSweepHits[i], 0);
            java.util.Arrays.fill(mDeepWindowHits[i], 0);
            java.util.Arrays.fill(mDeepPeakWindowHits[i], 0);
            java.util.Arrays.fill(mDeepSecondPeakWindowHits[i], 0);
            java.util.Arrays.fill(mDeepSweepArmed[i], true);
            java.util.Arrays.fill(mDeepSweepLastHitMs[i], 0L);
            java.util.Arrays.fill(mDeepDotProd[i], 0f);
        }
        java.util.Arrays.fill(mCalibRmsHist, 0);

        mIsDeepCalibrating = true;
        mIsCalibrating = true;
    }

    private void finishAutoCalibration() {
        mIsCalibrating = false;
        final CalibrationCallback cb = mCalibrationCallback;
        mCalibrationCallback = null;

        int frames = Math.max(1, mCalibFramesCount);

        if (mContext != null && DeviceModelManager.isGtNeo5(mContext)) {
            finishAutoCalibrationNeo5(frames, cb);
            return;
        }

        // 1. RMS статистика для тишины, динамики и чувствительности
        float rmsP10 = getPercentileFromHist(mCalibRmsHist, frames, 0.10f, CALIB_MAG_BIN_STEP);
        float rmsP90 = getPercentileFromHist(mCalibRmsHist, frames, 0.90f, CALIB_MAG_BIN_STEP);
        float dynamicContrast = (rmsP90 - rmsP10) / Math.max(0.02f, rmsP90);

        // 2. Общая чувствительность и честный масштаб 1.00x для WYSIWYG линий
        if (mCalibSensitivity) {
            mSensitivity = Math.max(1.22f, Math.min(1.38f, 1.24f + dynamicContrast * 0.14f));
        }
        float sensMul = Math.max(0.55f, mSensitivity / 1.30f);
        mSpectrumVisualGain = 1.00f;

        // 3. Деликатный Silence Gate, не режущий тихие вокальные вступления
        if (mCalibLoudnessGate && mEnableLoudnessGate) {
            float calculatedGate = Math.max(rmsP10 * 1.20f + 0.004f, rmsP90 * 0.14f);
            mLoudnessGateThreshold = Math.max(0.025f, Math.min(0.080f, calculatedGate));
        }

        // 4. Темпо-адаптивные тайминги decay и hold time
        float avgInterval = (mCalibIntervalsCount >= 3)
                ? ((float) mCalibIntervalSumMs / mCalibIntervalsCount)
                : 440.0f;

        if (mCalibDecay) {
            int calculatedDecay = Math.round(avgInterval * 0.15f);
            mDecayMs = Math.max(46, Math.min(92, calculatedDecay));
        }

        if (mCalibMinHold) {
            mEnableMinHoldTime = true;
            int calculatedMinHold = Math.round(avgInterval * 0.105f);
            mMinHoldTimeMs = Math.max(38, Math.min(64, calculatedMinHold));
        }
        mEnableMaxHoldTime = true;
        mMaxHoldTimeMs = Math.max(150, Math.min(245, Math.round(avgInterval * 0.45f)));
        mEnableOnset = true;
        mEnableLimiter = true;

        // 5. Узкие полосы 4 диапазона: точный WYSIWYG баланс по p50 и p92 реальной высоты столбов
        float[] narrowP50 = new float[NARROW_BANDS_COUNT];
        float[] narrowP92 = new float[NARROW_BANDS_COUNT];
        for (int i = 0; i < NARROW_BANDS_COUNT; i++) {
            narrowP50[i] = getPercentileFromHist(mCalibNarrowMagHist[i], frames, 0.50f, CALIB_MAG_BIN_STEP);
            narrowP92[i] = getPercentileFromHist(mCalibNarrowMagHist[i], frames, 0.92f, CALIB_MAG_BIN_STEP);

            if (mCalibGains) {
                if (narrowP92[i] >= 0.14f) {
                    float targetGain = 0.76f / narrowP92[i];
                    mNarrowGains[i] = Math.max(0.82f, Math.min(1.38f, targetGain));
                } else {
                    mNarrowGains[i] = 1.0f;
                }
            }

            if (mCalibThresholds && mEnableBandThreshold) {
                float minT = (i == 0) ? 0.44f : 0.40f;
                mNarrowThresholds[i] = solveWysiwygThreshold(narrowP50[i], narrowP92[i], mNarrowGains[i], sensMul, minT, 0.78f);
            }
        }

        for (int i = 0; i < NARROW_BANDS_COUNT; i++) {
            mNarrowOrRandom[i] = (i == 3);
        }

        boolean n0Active = narrowP92[0] >= 0.14f && (narrowP92[0] - narrowP50[0]) >= 0.08f;
        boolean n1Active = narrowP92[1] >= 0.12f;
        boolean n2Active = narrowP92[2] >= 0.12f;
        boolean n3Active = narrowP92[3] >= 0.14f && (narrowP92[3] - narrowP50[3]) >= 0.08f;

        if (!n0Active) {
            mNarrowPatterns[0] = PATTERN_OFF;
        } else if (narrowP92[0] > narrowP92[1] * 1.18f) {
            mNarrowPatterns[0] = PATTERN_ALL;
        } else {
            mNarrowPatterns[0] = PATTERN_BOTTOM;
        }
        mNarrowPatterns[1] = n1Active ? PATTERN_TOP_OR_BOTTOM : PATTERN_OFF;
        mNarrowPatterns[2] = n2Active ? PATTERN_LEFT_OR_RIGHT : PATTERN_OFF;
        if (!n3Active) {
            mNarrowPatterns[3] = PATTERN_OFF;
        } else if (dynamicContrast > 0.56f) {
            mNarrowPatterns[3] = PATTERN_RANDOM_SINGLE;
        } else {
            mNarrowPatterns[3] = PATTERN_TOP_OR_RIGHT;
        }
        for (int i = 0; i < NARROW_BANDS_COUNT; i++) {
            mNarrowEnabled[i] = (mNarrowPatterns[i] != PATTERN_OFF);
        }

        // 6. Широкие 12 полос: прямая WYSIWYG калибровка и широкое покрытие без слепых дыр между треками
        float[] wideP50 = new float[WIDE_BANDS_COUNT];
        float[] wideP92 = new float[WIDE_BANDS_COUNT];
        float[] wideScore = new float[WIDE_BANDS_COUNT];
        for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
            wideP50[i] = getPercentileFromHist(mCalibWideMagHist[i], frames, 0.50f, CALIB_MAG_BIN_STEP);
            wideP92[i] = getPercentileFromHist(mCalibWideMagHist[i], frames, 0.92f, CALIB_MAG_BIN_STEP);
            float contrast = Math.max(0f, wideP92[i] - wideP50[i]);

            if (wideP92[i] >= 0.14f && contrast >= 0.08f) {
                wideScore[i] = contrast * (0.45f + wideP92[i]);
            } else {
                wideScore[i] = 0f;
            }

            if (mCalibGains) {
                if (wideP92[i] >= 0.14f) {
                    float targetGain = 0.76f / wideP92[i];
                    mWideGains[i] = Math.max(0.82f, Math.min(1.38f, targetGain));
                } else {
                    mWideGains[i] = 1.0f;
                }
            }

            if (mCalibThresholds && mEnableBandThreshold) {
                float minT = (i == 0) ? 0.46f : (i >= 10 ? 0.46f : 0.40f);
                mWideThresholds[i] = solveWysiwygThreshold(wideP50[i], wideP92[i], mWideGains[i], sensMul, minT, 0.78f);
            }
        }

        boolean[] keepWide = new boolean[WIDE_BANDS_COUNT];
        int b1 = getBestBandIndex(wideScore, 0, 2);
        if (b1 == -1) b1 = getBestMagBandIndex(frames, 0, 2);
        keepWide[b1] = true;
        int b2 = getSecondBestBandIndex(wideScore, 0, 2, b1);
        if (b2 != -1 && wideScore[b2] > wideScore[b1] * 0.40f) keepWide[b2] = true;

        int m1 = getBestBandIndex(wideScore, 3, 7);
        if (m1 == -1) m1 = getBestMagBandIndex(frames, 3, 7);
        keepWide[m1] = true;
        int m2 = getSecondBestSpacedBandIndex(wideScore, 3, 7, m1);
        if (m2 != -1 && wideScore[m2] > wideScore[m1] * 0.35f) keepWide[m2] = true;
        int m3 = -1;
        float bestM3 = 0f;
        for (int i = 3; i <= 7; i++) {
            if (i == m1 || i == m2) continue;
            if (wideScore[i] > bestM3 && wideScore[i] > wideScore[m1] * 0.45f) {
                bestM3 = wideScore[i];
                m3 = i;
            }
        }
        if (m3 != -1) keepWide[m3] = true;

        int h1 = getBestBandIndex(wideScore, 8, 11);
        if (h1 != -1 && wideScore[h1] > 0f) keepWide[h1] = true;
        int h2 = (h1 != -1) ? getSecondBestSpacedBandIndex(wideScore, 8, 11, h1) : -1;
        if (h2 != -1 && wideScore[h2] > wideScore[h1] * 0.42f) keepWide[h2] = true;

        for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
            mWideEnabled[i] = keepWide[i];
            mWideOrRandom[i] = (i >= 8);
            mWidePatterns[i] = PATTERN_OFF;
        }
        if (b1 != -1) mWidePatterns[b1] = PATTERN_BOTTOM;
        if (b2 != -1 && keepWide[b2]) mWidePatterns[b2] = (b2 == 0) ? PATTERN_ALL : PATTERN_TOP_OR_BOTTOM;
        if (m1 != -1) mWidePatterns[m1] = PATTERN_LEFT_OR_RIGHT;
        if (m2 != -1 && keepWide[m2]) mWidePatterns[m2] = PATTERN_TOP;
        if (m3 != -1 && keepWide[m3]) mWidePatterns[m3] = PATTERN_TOP_OR_LEFT;
        if (h1 != -1 && keepWide[h1]) mWidePatterns[h1] = PATTERN_TOP_OR_RIGHT;
        if (h2 != -1 && keepWide[h2]) mWidePatterns[h2] = PATTERN_TOP_OR_LEFT;

        if (mContext != null) {
            saveSettings(mContext);
        }

        if (cb != null) {
            mMainHandler.post(cb::onCalibrationComplete);
        }
    }

    private void finishAutoCalibrationNeo5(int frames, CalibrationCallback cb) {
        // 1. RMS статистика для тишины, динамики и чувствительности
        float rmsP10 = getPercentileFromHist(mCalibRmsHist, frames, 0.10f, CALIB_MAG_BIN_STEP);
        float rmsP90 = getPercentileFromHist(mCalibRmsHist, frames, 0.90f, CALIB_MAG_BIN_STEP);
        float dynamicContrast = (rmsP90 - rmsP10) / Math.max(0.02f, rmsP90);

        // 2. Чувствительность и масштаб 1.00x для единого глифа GT Neo 5 и GT 3
        if (mCalibSensitivity) {
            mSensitivity = Math.max(1.22f, Math.min(1.36f, 1.24f + dynamicContrast * 0.12f));
        }
        float sensMul = Math.max(0.55f, mSensitivity / 1.30f);
        mSpectrumVisualGain = 1.00f;

        // 3. Silence Gate с мягким порогом под тихие фрагменты
        if (mCalibLoudnessGate && mEnableLoudnessGate) {
            float calculatedGate = Math.max(rmsP10 * 1.20f + 0.004f, rmsP90 * 0.14f);
            mLoudnessGateThreshold = Math.max(0.025f, Math.min(0.080f, calculatedGate));
        }

        // 4. Четкие тайминги без смазывания быстрых ритмов
        float avgInterval = (mCalibIntervalsCount >= 3)
                ? ((float) mCalibIntervalSumMs / mCalibIntervalsCount)
                : 420.0f;

        if (mCalibDecay) {
            int calculatedDecay = Math.round(avgInterval * 0.14f);
            mDecayMs = Math.max(45, Math.min(82, calculatedDecay));
        }

        if (mCalibMinHold) {
            mEnableMinHoldTime = true;
            int calculatedMinHold = Math.round(avgInterval * 0.10f);
            mMinHoldTimeMs = Math.max(38, Math.min(60, calculatedMinHold));
        }
        mEnableMaxHoldTime = true;
        mMaxHoldTimeMs = Math.max(145, Math.min(220, Math.round(avgInterval * 0.42f)));
        mEnableOnset = true;

        // 5. Узкие полосы 4 диапазона
        float[] narrowP50 = new float[NARROW_BANDS_COUNT];
        float[] narrowP92 = new float[NARROW_BANDS_COUNT];
        for (int i = 0; i < NARROW_BANDS_COUNT; i++) {
            narrowP50[i] = getPercentileFromHist(mCalibNarrowMagHist[i], frames, 0.50f, CALIB_MAG_BIN_STEP);
            narrowP92[i] = getPercentileFromHist(mCalibNarrowMagHist[i], frames, 0.92f, CALIB_MAG_BIN_STEP);

            if (mCalibGains) {
                if (narrowP92[i] >= 0.14f) {
                    float targetGain = 0.76f / narrowP92[i];
                    mNarrowGains[i] = Math.max(0.82f, Math.min(1.38f, targetGain));
                } else {
                    mNarrowGains[i] = 1.0f;
                }
            }

            if (mCalibThresholds && mEnableBandThreshold) {
                float minT = (i == 0) ? 0.44f : 0.40f;
                mNarrowThresholds[i] = solveWysiwygThreshold(narrowP50[i], narrowP92[i], mNarrowGains[i], sensMul, minT, 0.78f);
            }
        }

        mNarrowPatterns[0] = (narrowP92[0] >= 0.14f) ? PATTERN_ALL : PATTERN_OFF;
        mNarrowPatterns[1] = (narrowP92[1] >= 0.12f) ? PATTERN_ALL : PATTERN_OFF;
        mNarrowPatterns[2] = (narrowP92[2] >= 0.12f) ? PATTERN_FLASH_AND_COLOR_CYCLE : PATTERN_OFF;
        mNarrowPatterns[3] = (narrowP92[3] >= 0.14f) ? PATTERN_COLOR_CYCLE : PATTERN_OFF;
        for (int i = 0; i < NARROW_BANDS_COUNT; i++) {
            mNarrowEnabled[i] = (mNarrowPatterns[i] != PATTERN_OFF);
        }

        // 6. Широкие 12 полос: прямая WYSIWYG калибровка без сплошного строба
        float[] wideP50 = new float[WIDE_BANDS_COUNT];
        float[] wideP92 = new float[WIDE_BANDS_COUNT];
        float[] wideScore = new float[WIDE_BANDS_COUNT];
        for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
            wideP50[i] = getPercentileFromHist(mCalibWideMagHist[i], frames, 0.50f, CALIB_MAG_BIN_STEP);
            wideP92[i] = getPercentileFromHist(mCalibWideMagHist[i], frames, 0.92f, CALIB_MAG_BIN_STEP);
            float contrast = Math.max(0f, wideP92[i] - wideP50[i]);

            if (wideP92[i] >= 0.14f && contrast >= 0.08f) {
                wideScore[i] = contrast * (0.45f + wideP92[i]);
            } else {
                wideScore[i] = 0f;
            }

            if (mCalibGains) {
                if (wideP92[i] >= 0.14f) {
                    float targetGain = 0.76f / wideP92[i];
                    mWideGains[i] = Math.max(0.82f, Math.min(1.38f, targetGain));
                } else {
                    mWideGains[i] = 1.0f;
                }
            }

            if (mCalibThresholds && mEnableBandThreshold) {
                float minT = (i == 0) ? 0.46f : (i >= 10 ? 0.46f : 0.40f);
                mWideThresholds[i] = solveWysiwygThreshold(wideP50[i], wideP92[i], mWideGains[i], sensMul, minT, 0.78f);
            }
        }

        boolean[] keepWide = new boolean[WIDE_BANDS_COUNT];
        int b1 = getBestBandIndex(wideScore, 0, 2);
        if (b1 == -1) b1 = getBestMagBandIndex(frames, 0, 2);
        keepWide[b1] = true;
        int b2 = getSecondBestBandIndex(wideScore, 0, 2, b1);
        if (b2 != -1 && wideScore[b2] > wideScore[b1] * 0.42f) keepWide[b2] = true;

        int m1 = getBestBandIndex(wideScore, 3, 7);
        if (m1 == -1) m1 = getBestMagBandIndex(frames, 3, 7);
        keepWide[m1] = true;
        int m2 = getSecondBestSpacedBandIndex(wideScore, 3, 7, m1);
        if (m2 != -1 && wideScore[m2] > wideScore[m1] * 0.38f) keepWide[m2] = true;

        int h1 = getBestBandIndex(wideScore, 8, 11);
        if (h1 != -1 && wideScore[h1] > 0f) keepWide[h1] = true;

        for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
            mWideEnabled[i] = keepWide[i];
            mWidePatterns[i] = PATTERN_OFF;
            mWideColorCycle[i] = false;
        }
        if (b1 != -1) mWidePatterns[b1] = PATTERN_ALL;
        if (b2 != -1 && keepWide[b2]) mWidePatterns[b2] = PATTERN_ALL;
        if (m1 != -1) {
            mWidePatterns[m1] = PATTERN_FLASH_AND_COLOR_CYCLE;
            mWideColorCycle[m1] = true;
        }
        if (m2 != -1 && keepWide[m2]) {
            mWidePatterns[m2] = PATTERN_COLOR_CYCLE;
            mWideColorCycle[m2] = true;
        }
        if (h1 != -1 && keepWide[h1]) {
            mWidePatterns[h1] = PATTERN_COLOR_CYCLE;
            mWideColorCycle[h1] = true;
        }

        if (mContext != null) {
            saveSettings(mContext);
        }

        if (cb != null) {
            mMainHandler.post(cb::onCalibrationComplete);
        }
    }

    private float getDeepPercentile(int bandIdx, float percentile) {
        if (mDeepActiveFrames <= 0) return 0.10f;
        int targetCount = Math.max(1, (int) (mDeepActiveFrames * percentile));
        int acc = 0;
        int[] hist = mDeepMagHist[bandIdx];
        for (int i = 0; i < DEEP_MAG_BINS; i++) {
            acc += hist[i];
            if (acc >= targetCount) {
                return (i + 0.5f) * DEEP_MAG_STEP;
            }
        }
        return (DEEP_MAG_BINS - 0.5f) * DEEP_MAG_STEP;
    }

    private float getDeepBandCorrelation(int a, int b) {
        if (a == b) return 1.0f;
        if (mDeepActiveFrames < 10) return 0f;
        int lo = Math.min(a, b);
        int hi = Math.max(a, b);
        double n = mDeepActiveFrames;
        double meanLo = mDeepSum[lo] / n;
        double meanHi = mDeepSum[hi] / n;
        double cov = (mDeepDotProd[lo][hi] / n) - (meanLo * meanHi);
        double varLo = (mDeepNormSq[lo] / n) - (meanLo * meanLo);
        double varHi = (mDeepNormSq[hi] / n) - (meanHi * meanHi);
        if (varLo <= 1e-6 || varHi <= 1e-6) return 0f;
        double r = cov / Math.sqrt(varLo * varHi);
        return (float) Math.max(0.0, Math.min(1.0, r));
    }

    private float findDeepClosedLoopThreshold(int bandIdx, float activeSec, float p50, float p95,
                                              float idealRate, float maxAvgRate, float maxBurstRate) {
        float span = Math.max(0.08f, p95 - p50);
        float safeFloor = Math.max(0.24f, p50 + 0.28f * span);
        float ceilingCap = Math.min(1.88f, Math.max(safeFloor + 0.08f, p50 + 0.72f * span));

        float bestT = -1f;
        float bestDiff = Float.MAX_VALUE;
        float fallbackT = -1f;
        float fallbackPenalty = Float.MAX_VALUE;

        for (int b = 0; b < DEEP_SWEEP_STEPS; b++) {
            float t = DEEP_SWEEP_MIN + b * DEEP_SWEEP_STEP;
            if (t < safeFloor || t > ceilingCap) continue;

            int hits = mDeepSweepHits[bandIdx][b];
            if (hits < 2) continue;

            float avgRate = hits / activeSec;
            int burstHits = (mDeepTotalWindows >= 10)
                    ? mDeepSecondPeakWindowHits[bandIdx][b]
                    : mDeepPeakWindowHits[bandIdx][b];
            float burstRate = burstHits / 2.0f;

            if (avgRate <= maxAvgRate && burstRate <= maxBurstRate) {
                float diff = Math.abs(avgRate - idealRate);
                // На почти равном совпадении выбираем чуть более низкий порог для уверенного срабатывания глифов
                if (diff < bestDiff - 0.08f) {
                    bestDiff = diff;
                    bestT = t;
                }
            }

            if (avgRate >= 0.45f) {
                float overAvg = Math.max(0f, avgRate - maxAvgRate);
                float overBurst = Math.max(0f, burstRate - maxBurstRate);
                float penalty = Math.abs(avgRate - idealRate) + overAvg * 1.4f + overBurst * 1.2f;
                if (penalty < fallbackPenalty) {
                    fallbackPenalty = penalty;
                    fallbackT = t;
                }
            }
        }

        if (bestT > 0f) {
            float seated = Math.max(safeFloor, bestT - 0.03f);
            return Math.max(0.24f, Math.min(1.88f, seated));
        }
        if (fallbackT > 0f) {
            float seated = Math.max(safeFloor, fallbackT - 0.02f);
            return Math.max(0.24f, Math.min(1.88f, seated));
        }
        return Math.max(0.24f, Math.min(1.85f, p50 + 0.48f * span));
    }

    private float measureDeepBandRate(int bandIdx, float rawThreshold, float activeSec) {
        int b = Math.round((rawThreshold - DEEP_SWEEP_MIN) / DEEP_SWEEP_STEP);
        b = Math.max(0, Math.min(DEEP_SWEEP_STEPS - 1, b));
        return mDeepSweepHits[bandIdx][b] / Math.max(1.0f, activeSec);
    }

    private static String getDeepZoneLabelRu(int pattern, boolean isNeo5) {
        switch (pattern) {
            case PATTERN_BOTTOM: return "Низ";
            case PATTERN_TOP: return "Верх";
            case PATTERN_LEFT: return "Лево";
            case PATTERN_RIGHT: return "Право";
            case PATTERN_TOP_BOTTOM: return "Верх и Низ";
            case PATTERN_LEFT_RIGHT: return "Лево и Право";
            case PATTERN_LEFT_OR_RIGHT: return "Лево / Право по очереди";
            case PATTERN_TOP_OR_BOTTOM: return "Верх / Низ по очереди";
            case PATTERN_COLOR_CYCLE: return "Смена цвета";
            case PATTERN_FLASH_AND_COLOR_CYCLE: return "Вспышка и смена цвета";
            case PATTERN_ALL: return isNeo5 ? "Вспышка кольца" : "Все глифы";
            default: return "Выкл";
        }
    }

    private void finishDeepAutoCalibration() {
        mIsCalibrating = false;
        mIsDeepCalibrating = false;
        mCurrentCalibStage = CALIB_STAGE_IDLE;
        final CalibrationCallback cb = mCalibrationCallback;
        mCalibrationCallback = null;

        int frames = Math.max(1, mCalibFramesCount);
        boolean isNeo5 = (mContext != null && DeviceModelManager.isGtNeo5(mContext));

        // Завершаем последнее 2-секундное окно всплесков и активности полос
        long now = System.currentTimeMillis();
        if (mDeepWindowStartMs > 0) {
            long winElapsed = now - mDeepWindowStartMs;
            if (winElapsed >= 700L) {
                mDeepTotalWindows++;
                float scale = 2000.0f / Math.min(2000L, winElapsed);
                for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
                    if (mDeepWindowMax[i] >= 0.18f) {
                        mDeepBandActiveWindows[i]++;
                    }
                    for (int b = 0; b < DEEP_SWEEP_STEPS; b++) {
                        int scaledHits = Math.round(mDeepWindowHits[i][b] * scale);
                        if (scaledHits >= mDeepPeakWindowHits[i][b]) {
                            mDeepSecondPeakWindowHits[i][b] = mDeepPeakWindowHits[i][b];
                            mDeepPeakWindowHits[i][b] = scaledHits;
                        } else if (scaledHits > mDeepSecondPeakWindowHits[i][b]) {
                            mDeepSecondPeakWindowHits[i][b] = scaledHits;
                        }
                    }
                }
            }
        }

        // 1. Базовая фиксация честной шкалы 1:1 и мягкого гейта тишины
        float rmsP10 = getPercentileFromHist(mCalibRmsHist, frames, 0.10f, CALIB_MAG_BIN_STEP);
        float rmsP90 = getPercentileFromHist(mCalibRmsHist, frames, 0.90f, CALIB_MAG_BIN_STEP);

        mStudioAnalysisMode = STUDIO_MODE_DEEP;
        mSpectrumMode = SPECTRUM_MODE_WIDE;
        mFftSize = 2048;
        mUseTukeyWindow = false;
        mSensitivity = 1.30f; // sensMul == 1.00x: белая линия совпадает с процентом порога 1 к 1
        mSpectrumVisualGain = 1.00f;
        mEnableBandThreshold = true;
        mEnableOnset = true;
        mEnableRandomVariation = false; // строго без рандомного плавания порога
        mEnableFInterp = false;
        mEnableLoudnessGate = true;
        mLoudnessGateThreshold = Math.max(0.018f, Math.min(0.055f, Math.max(rmsP10 * 1.15f + 0.003f, rmsP90 * 0.10f)));
        mEnableLimiter = false; // роли уже разведены по разным зонам без пересечений — лимитер не должен отрезать 3-й глиф

        // Полный сброс всех 12 полос перед точной ролевой раскладкой
        for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
            mWideEnabled[i] = false;
            mWidePatterns[i] = PATTERN_OFF;
            mWideColorCycle[i] = false;
            mWideOrRandom[i] = false; // строго детерминированное чередование без хаоса
            mWideGains[i] = 1.00f;
            mWideThresholds[i] = 0.55f;
        }

        final String[] wideNames = {"30 Гц", "60 Гц", "120 Гц", "250 Гц", "500 Гц", "1 кГц", "2 кГц", "3.5 кГц", "5 кГц", "8 кГц", "11 кГц", "15 кГц"};

        // Защита от запуска замера на полной тишине
        if (mDeepActiveFrames < 40) {
            mWideEnabled[1] = true;
            mWideEnabled[4] = true;
            mWideEnabled[9] = true;
            mWideThresholds[1] = 0.52f;
            mWideThresholds[4] = 0.52f;
            mWideThresholds[9] = 0.48f;
            if (isNeo5) {
                mWidePatterns[1] = PATTERN_ALL;
                mWidePatterns[4] = PATTERN_FLASH_AND_COLOR_CYCLE;
                mWideColorCycle[4] = true;
                mWidePatterns[9] = PATTERN_COLOR_CYCLE;
                mWideColorCycle[9] = true;
            } else {
                mWidePatterns[1] = PATTERN_BOTTOM;
                mWidePatterns[4] = PATTERN_TOP;
                mWidePatterns[9] = PATTERN_LEFT_OR_RIGHT;
            }
            mDecayMs = 62;
            mEnableMinHoldTime = true;
            mMinHoldTimeMs = 46;
            mEnableMaxHoldTime = true;
            mMaxHoldTimeMs = 185;
            mLastDeepCalibSummary = "Звук во время замера был слишком тихим — применена базовая чистая раскладка:\n\n"
                    + "Бас 60 Гц — " + getDeepZoneLabelRu(mWidePatterns[1], isNeo5) + " • порог 52%\n"
                    + "Мелодия / Снейр 500 Гц — " + getDeepZoneLabelRu(mWidePatterns[4], isNeo5) + " • порог 52%\n"
                    + "Хай-хэты 8 кГц — " + getDeepZoneLabelRu(mWidePatterns[9], isNeo5) + " • порог 48%";
            if (mContext != null) saveSettings(mContext);
            if (cb != null) mMainHandler.post(cb::onCalibrationComplete);
            return;
        }

        float activeSec = Math.max(2.0f, mDeepActiveFrames / 86.13f);
        float minBandSec = Math.min(activeSec, 6.0f);

        // 2. Анализ каждой из 12 полос: фон p50, реальные пики p95 до 200%, индекс четкости ударов
        float[] p50 = new float[WIDE_BANDS_COUNT];
        float[] p95 = new float[WIDE_BANDS_COUNT];
        float[] quality = new float[WIDE_BANDS_COUNT];
        float[] bandSec = new float[WIDE_BANDS_COUNT];

        for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
            p50[i] = getDeepPercentile(i, 0.50f);
            p95[i] = getDeepPercentile(i, 0.95f);
            bandSec[i] = Math.min(activeSec, Math.max(minBandSec, mDeepBandActiveWindows[i] * 2.0f));
            float contrast = Math.max(0f, p95[i] - p50[i]);
            float peakRatio = p95[i] / Math.max(0.08f, p50[i]);

            if (p95[i] >= 0.20f && contrast >= 0.12f && peakRatio >= 1.30f) {
                quality[i] = contrast * Math.min(2.4f, peakRatio);
            } else {
                quality[i] = 0f;
            }

            // Даже для выключенных полос заранее ставим чистый отзывчивый порог на случай ручного включения
            mWideThresholds[i] = findDeepClosedLoopThreshold(i, bandSec[i], p50[i], p95[i], 1.75f, 2.60f, 3.80f);
        }

        // 3. Роль 1: Главный тяжелый бас / бочка среди 30, 60, 120 Гц
        int b1 = -1;
        float bestBassScore = 0f;
        for (int i = 0; i <= 2; i++) {
            float pref = (i == 1) ? 1.12f : 1.00f;
            float sc = quality[i] * pref;
            if (sc > bestBassScore) {
                bestBassScore = sc;
                b1 = i;
            }
        }
        if (b1 == -1) {
            b1 = (p95[1] >= p95[0] && p95[1] >= p95[2]) ? 1 : (p95[0] >= p95[2] ? 0 : 2);
        }
        float b1RawT = findDeepClosedLoopThreshold(b1, bandSec[b1], p50[b1], p95[b1], 2.05f, 2.95f, 4.25f);
        float b1Gain = (p95[b1] < 0.65f && p95[b1] >= 0.18f) ? Math.max(1.0f, Math.min(1.35f, 0.76f / p95[b1])) : 1.00f;
        mWideGains[b1] = b1Gain;
        mWideThresholds[b1] = Math.min(1.92f, b1RawT * b1Gain);
        mWideEnabled[b1] = true;

        // Опциональная роль 1Б: Редкий глубокий суб-дроп 30 Гц, только если он реально отделен от бочки
        int b2 = -1;
        if (b1 != 0 && quality[0] > 0f && p95[0] >= 0.55f && getDeepBandCorrelation(0, b1) < 0.72f) {
            float subRawT = findDeepClosedLoopThreshold(0, bandSec[0], p50[0], p95[0], 0.75f, 1.25f, 2.25f);
            float subRate = measureDeepBandRate(0, subRawT, bandSec[0]);
            if (subRate >= 0.25f && subRate <= 1.30f) {
                b2 = 0;
                float b2Gain = (p95[0] < 0.68f) ? Math.max(1.0f, Math.min(1.25f, 0.78f / p95[0])) : 1.00f;
                mWideGains[b2] = b2Gain;
                mWideThresholds[b2] = Math.min(1.92f, subRawT * b2Gain);
                mWideEnabled[b2] = true;
            }
        }

        // 4. Роль 2: Главный снейр / мелодия / вокал среди 250..3.5k Гц с минимальным совпадением с бочкой
        int m1 = -1;
        float bestMidScore = 0f;
        for (int i = 3; i <= 7; i++) {
            if (quality[i] <= 0f) continue;
            float indep = 1.25f - getDeepBandCorrelation(i, b1);
            float sc = quality[i] * Math.max(0.20f, indep);
            if (sc > bestMidScore) {
                bestMidScore = sc;
                m1 = i;
            }
        }
        if (m1 == -1) {
            // Запасной выбор самой контрастной середины
            float maxC = -1f;
            for (int i = 3; i <= 7; i++) {
                float c = p95[i] - p50[i];
                if (c > maxC) {
                    maxC = c;
                    m1 = i;
                }
            }
        }
        if (m1 != -1 && (p95[m1] >= 0.20f)) {
            float m1RawT = findDeepClosedLoopThreshold(m1, bandSec[m1], p50[m1], p95[m1], 1.75f, 2.65f, 3.85f);
            float m1Gain = (p95[m1] < 0.65f && p95[m1] >= 0.18f) ? Math.max(1.0f, Math.min(1.38f, 0.76f / p95[m1])) : 1.00f;
            mWideGains[m1] = m1Gain;
            mWideThresholds[m1] = Math.min(1.92f, m1RawT * m1Gain);
            mWideEnabled[m1] = true;
        } else {
            m1 = -1;
        }

        // 5. Роль 3: Главные хай-хэты / перкуссия среди 5k..15k Гц с проверкой независимости от бочки и середины
        int h1 = -1;
        float bestHighScore = 0f;
        for (int i = 8; i <= 11; i++) {
            if (quality[i] <= 0f) continue;
            float maxCorr = getDeepBandCorrelation(i, b1);
            if (m1 != -1) maxCorr = Math.max(maxCorr, getDeepBandCorrelation(i, m1));
            float indep = 1.25f - maxCorr;
            float sc = quality[i] * Math.max(0.20f, indep);
            if (sc > bestHighScore) {
                bestHighScore = sc;
                h1 = i;
            }
        }
        if (h1 != -1 && p95[h1] >= 0.22f && (p95[h1] - p50[h1]) >= 0.12f) {
            float h1RawT = findDeepClosedLoopThreshold(h1, bandSec[h1], p50[h1], p95[h1], 2.60f, 3.75f, 5.00f);
            float h1Rate = measureDeepBandRate(h1, h1RawT, bandSec[h1]);
            if (h1Rate >= 0.40f) {
                float h1Gain = (p95[h1] < 0.65f && p95[h1] >= 0.18f) ? Math.max(1.0f, Math.min(1.40f, 0.76f / p95[h1])) : 1.00f;
                mWideGains[h1] = h1Gain;
                mWideThresholds[h1] = Math.min(1.92f, h1RawT * h1Gain);
                mWideEnabled[h1] = true;
            } else {
                h1 = -1;
            }
        } else {
            h1 = -1;
        }

        // 6. Строгая непересекающаяся маршрутизация ролей по физическим глифам без случайного хаоса
        if (isNeo5) {
            mWidePatterns[b1] = PATTERN_ALL;
            if (b2 != -1) {
                mWidePatterns[b2] = PATTERN_FLASH_AND_COLOR_CYCLE;
                mWideColorCycle[b2] = true;
            }
            if (m1 != -1) {
                mWidePatterns[m1] = PATTERN_FLASH_AND_COLOR_CYCLE;
                mWideColorCycle[m1] = true;
            }
            if (h1 != -1) {
                mWidePatterns[h1] = PATTERN_COLOR_CYCLE;
                mWideColorCycle[h1] = true;
            }
        } else {
            if (h1 != -1 && m1 != -1) {
                // Полная трехролевая сцена без пересечений:
                // Бас / Бочка -> Низ, Мелодия / Снейр -> Верх, Хай-хэты -> строгое чередование Лево / Право
                // Если есть редкий суб-дроп 30 Гц -> вертикальный удар Верх + Низ
                mWidePatterns[b1] = PATTERN_BOTTOM;
                if (b2 != -1) {
                    mWidePatterns[b2] = PATTERN_TOP_BOTTOM;
                }
                mWidePatterns[m1] = PATTERN_TOP;
                mWidePatterns[h1] = PATTERN_LEFT_OR_RIGHT;
                mWideOrRandom[h1] = false;
            } else if (m1 != -1) {
                // Трек без ярких хай-хэтов: Бас -> Верх и Низ, Мелодия / Снейр -> Лево и Право
                mWidePatterns[b1] = PATTERN_TOP_BOTTOM;
                if (b2 != -1) {
                    mWidePatterns[b2] = PATTERN_ALL;
                }
                mWidePatterns[m1] = PATTERN_LEFT_RIGHT;
            } else if (h1 != -1) {
                // Минимал / перкуссионный трек: Бас -> Верх и Низ, Хай-хэты -> Лево / Право по очереди
                mWidePatterns[b1] = PATTERN_TOP_BOTTOM;
                if (b2 != -1) {
                    mWidePatterns[b2] = PATTERN_ALL;
                }
                mWidePatterns[h1] = PATTERN_LEFT_OR_RIGHT;
                mWideOrRandom[h1] = false;
            } else {
                // Чисто басовый фрагмент
                mWidePatterns[b1] = PATTERN_TOP_BOTTOM;
                if (b2 != -1) {
                    mWidePatterns[b2] = PATTERN_ALL;
                }
            }
        }

        // 7. Четкие антистроб-тайминги по реальному темпу выбранной басовой полосы
        float b1Rate = measureDeepBandRate(b1, b1RawT, bandSec[b1]);
        float estIntervalMs = (b1Rate >= 0.7f) ? (1000.0f / b1Rate) : 500.0f;
        if (mCalibIntervalsCount >= 4) {
            float beatInt = (float) mCalibIntervalSumMs / mCalibIntervalsCount;
            estIntervalMs = 0.55f * estIntervalMs + 0.45f * beatInt;
        }
        mDecayMs = Math.max(46, Math.min(82, Math.round(estIntervalMs * 0.135f)));
        mEnableMinHoldTime = true;
        mMinHoldTimeMs = Math.max(40, Math.min(58, Math.round(estIntervalMs * 0.095f)));
        mEnableMaxHoldTime = true;
        mMaxHoldTimeMs = Math.max(140, Math.min(205, Math.round(estIntervalMs * 0.36f)));

        // 8. Формируем понятный отчет для пользователя о назначенных ролях и порогах
        StringBuilder summary = new StringBuilder();
        summary.append("Отключены шумовые полосы и настроена чистая раскладка без стробоскопа:\n\n");
        summary.append("• Бас / Бочка ").append(wideNames[b1]).append(" — ")
                .append(getDeepZoneLabelRu(mWidePatterns[b1], isNeo5))
                .append(" • порог ").append(Math.round(mWideThresholds[b1] * 100f)).append("%");
        if (b2 != -1) {
            summary.append("\n• Суб-дроп ").append(wideNames[b2]).append(" — ")
                    .append(getDeepZoneLabelRu(mWidePatterns[b2], isNeo5))
                    .append(" • порог ").append(Math.round(mWideThresholds[b2] * 100f)).append("%");
        }
        if (m1 != -1) {
            summary.append("\n• Мелодия / Снейр ").append(wideNames[m1]).append(" — ")
                    .append(getDeepZoneLabelRu(mWidePatterns[m1], isNeo5))
                    .append(" • порог ").append(Math.round(mWideThresholds[m1] * 100f)).append("%");
        }
        if (h1 != -1) {
            summary.append("\n• Хай-хэты ").append(wideNames[h1]).append(" — ")
                    .append(getDeepZoneLabelRu(mWidePatterns[h1], isNeo5))
                    .append(" • порог ").append(Math.round(mWideThresholds[h1] * 100f)).append("%");
        }
        summary.append("\n\nЗатухание ").append(mDecayMs).append(" мс • удержание ").append(mMinHoldTimeMs).append("–").append(mMaxHoldTimeMs).append(" мс.");
        mLastDeepCalibSummary = summary.toString();

        if (mContext != null) {
            saveSettings(mContext);
        }

        if (cb != null) {
            mMainHandler.post(cb::onCalibrationComplete);
        }
    }

    private int classifyGt5Style(int bestBass, int bestMid, int bestHigh) {
        float avgInterval = (mCalibIntervalsCount > 0) ? (float) mCalibIntervalSumMs / mCalibIntervalsCount : 480f;
        float bpm = (avgInterval > 0) ? (60000.0f / avgInterval) : 120.0f;
        float bassPeak = (bestBass != -1) ? mCalibBandPeakMag[bestBass] : 0f;
        float midPeak = (bestMid != -1) ? mCalibBandPeakMag[bestMid] : 0f;
        float highPeak = (bestHigh != -1) ? mCalibBandPeakMag[bestHigh] : 0f;

        if (bassPeak > 0.72f && bassPeak > midPeak * 1.15f) {
            return GT5_STYLE_DROP_SLAM;
        } else if (bpm >= 140f) {
            return GT5_STYLE_STEREO_PINGPONG;
        } else if (midPeak > 0.62f && midPeak > bassPeak * 1.04f) {
            return GT5_STYLE_VOCAL_BREATHE;
        } else if (highPeak > 0.55f && bpm >= 120f) {
            return GT5_STYLE_CROSS_PULSE;
        } else {
            return GT5_STYLE_STAGE_CLASSIC;
        }
    }

    private void applyGt5PatternStyle(int style, int b1, int b2, int m1, int m2, int h1, int h2) {
        boolean defaultOrRandom = (style != GT5_STYLE_STEREO_PINGPONG && style != GT5_STYLE_VERTICAL_ELEVATOR);
        for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
            mWideOrRandom[i] = defaultOrRandom;
            if (!mWideEnabled[i]) {
                mWidePatterns[i] = PATTERN_OFF;
                mWideColorCycle[i] = false;
            }
        }

        switch (style) {
            case GT5_STYLE_STAGE_CLASSIC: // 1. Классическая сцена
                if (b1 != -1) mWidePatterns[b1] = PATTERN_BOTTOM;
                if (b2 != -1) mWidePatterns[b2] = PATTERN_TOP_OR_BOTTOM;
                if (m1 != -1) mWidePatterns[m1] = PATTERN_LEFT_OR_RIGHT;
                if (m2 != -1) mWidePatterns[m2] = PATTERN_TOP_OR_LEFT;
                if (h1 != -1) mWidePatterns[h1] = PATTERN_TOP;
                if (h2 != -1) mWidePatterns[h2] = PATTERN_TOP_OR_RIGHT;
                break;

            case GT5_STYLE_STEREO_PINGPONG: // 2. Стерео-Пинг-Понг
                if (b1 != -1) mWidePatterns[b1] = PATTERN_BOTTOM;
                if (b2 != -1) mWidePatterns[b2] = PATTERN_TOP_OR_BOTTOM;
                if (m1 != -1) mWidePatterns[m1] = PATTERN_LEFT_OR_RIGHT;
                if (m2 != -1) mWidePatterns[m2] = PATTERN_LEFT_OR_RIGHT;
                if (h1 != -1) mWidePatterns[h1] = PATTERN_TOP_OR_LEFT;
                if (h2 != -1) mWidePatterns[h2] = PATTERN_TOP_OR_RIGHT;
                break;

            case GT5_STYLE_CROSS_PULSE: // 3. Крест и Пульс
                if (b1 != -1) mWidePatterns[b1] = PATTERN_BOTTOM;
                if (b2 != -1) mWidePatterns[b2] = PATTERN_TOP_OR_BOTTOM;
                if (m1 != -1) mWidePatterns[m1] = PATTERN_LEFT_OR_RIGHT;
                if (m2 != -1) mWidePatterns[m2] = PATTERN_TOP_OR_BOTTOM;
                if (h1 != -1) mWidePatterns[h1] = PATTERN_TOP;
                if (h2 != -1) mWidePatterns[h2] = PATTERN_RANDOM_PATTERN;
                break;

            case GT5_STYLE_DIAGONAL_VORTEX: // 4. Диагональный вихрь
                if (b1 != -1) mWidePatterns[b1] = PATTERN_BOTTOM_OR_LEFT;
                if (b2 != -1) mWidePatterns[b2] = PATTERN_BOTTOM_OR_RIGHT;
                if (m1 != -1) mWidePatterns[m1] = PATTERN_TOP_OR_LEFT;
                if (m2 != -1) mWidePatterns[m2] = PATTERN_BOTTOM_OR_RIGHT;
                if (h1 != -1) mWidePatterns[h1] = PATTERN_TOP_OR_RIGHT;
                if (h2 != -1) mWidePatterns[h2] = PATTERN_RANDOM_PATTERN;
                break;

            case GT5_STYLE_BEAT_SNIPER: // 5. Бит-Снайпер
                if (b1 != -1) mWidePatterns[b1] = PATTERN_BOTTOM;
                if (b2 != -1) mWidePatterns[b2] = PATTERN_OFF;
                if (m1 != -1) mWidePatterns[m1] = PATTERN_LEFT_OR_RIGHT;
                if (m2 != -1) mWidePatterns[m2] = PATTERN_OFF;
                if (h1 != -1) mWidePatterns[h1] = PATTERN_TOP_OR_RIGHT;
                if (h2 != -1) mWidePatterns[h2] = PATTERN_TOP_OR_LEFT;
                break;

            case GT5_STYLE_VERTICAL_ELEVATOR: // 6. Вертикальный эквалайзер — подъем снизу вверх по частоте
                if (b1 != -1) mWidePatterns[b1] = PATTERN_BOTTOM;
                if (b2 != -1) mWidePatterns[b2] = PATTERN_BOTTOM_OR_LEFT;
                if (m1 != -1) mWidePatterns[m1] = PATTERN_LEFT_RIGHT;
                if (m2 != -1) mWidePatterns[m2] = PATTERN_TOP_OR_BOTTOM;
                if (h1 != -1) mWidePatterns[h1] = PATTERN_TOP;
                if (h2 != -1) mWidePatterns[h2] = PATTERN_TOP_BOTTOM;
                break;

            case GT5_STYLE_DROP_SLAM: // 7. Дроп-Слэм
                if (b1 != -1) mWidePatterns[b1] = PATTERN_BOTTOM;
                if (b2 != -1) mWidePatterns[b2] = PATTERN_ALL;
                if (m1 != -1) mWidePatterns[m1] = PATTERN_LEFT_OR_RIGHT;
                if (m2 != -1) mWidePatterns[m2] = PATTERN_TOP_OR_LEFT;
                if (h1 != -1) mWidePatterns[h1] = PATTERN_TOP;
                if (h2 != -1) mWidePatterns[h2] = PATTERN_TOP_OR_RIGHT;
                break;

            case GT5_STYLE_PERIMETER_ORBIT: // 8. Периметр-Орбита
                if (b1 != -1) mWidePatterns[b1] = PATTERN_BOTTOM;
                if (b2 != -1) mWidePatterns[b2] = PATTERN_BOTTOM_OR_LEFT;
                if (m1 != -1) mWidePatterns[m1] = PATTERN_LEFT_OR_RIGHT;
                if (m2 != -1) mWidePatterns[m2] = PATTERN_TOP_OR_LEFT;
                if (h1 != -1) mWidePatterns[h1] = PATTERN_TOP;
                if (h2 != -1) mWidePatterns[h2] = PATTERN_TOP_OR_RIGHT;
                break;

            case GT5_STYLE_VOCAL_BREATHE: // 9. Вокальное дыхание
                if (b1 != -1) mWidePatterns[b1] = PATTERN_BOTTOM;
                if (b2 != -1) mWidePatterns[b2] = PATTERN_TOP_OR_BOTTOM;
                if (m1 != -1) mWidePatterns[m1] = PATTERN_LEFT_OR_RIGHT;
                if (m2 != -1) mWidePatterns[m2] = PATTERN_TOP_OR_RIGHT;
                if (h1 != -1) mWidePatterns[h1] = PATTERN_TOP;
                if (h2 != -1) mWidePatterns[h2] = PATTERN_TOP_OR_LEFT;
                mEnableFInterp = true;
                mFInterpSpeed = 12.0f;
                break;

            case GT5_STYLE_ANTIPHASE: // 10. Антифазный взрыв
                if (b1 != -1) mWidePatterns[b1] = PATTERN_BOTTOM;
                if (b2 != -1) mWidePatterns[b2] = PATTERN_TOP_OR_BOTTOM;
                if (m1 != -1) mWidePatterns[m1] = PATTERN_LEFT_OR_RIGHT;
                if (m2 != -1) mWidePatterns[m2] = PATTERN_TOP_OR_LEFT;
                if (h1 != -1) mWidePatterns[h1] = PATTERN_TOP_OR_RIGHT;
                if (h2 != -1) mWidePatterns[h2] = PATTERN_RANDOM_PATTERN;
                break;

            default:
                if (b1 != -1) mWidePatterns[b1] = PATTERN_BOTTOM;
                if (b2 != -1) mWidePatterns[b2] = PATTERN_TOP_OR_BOTTOM;
                if (m1 != -1) mWidePatterns[m1] = PATTERN_LEFT_OR_RIGHT;
                if (m2 != -1) mWidePatterns[m2] = PATTERN_TOP_OR_LEFT;
                if (h1 != -1) mWidePatterns[h1] = PATTERN_TOP;
                if (h2 != -1) mWidePatterns[h2] = PATTERN_TOP_OR_RIGHT;
                break;
        }
    }

    private int classifyNeo5Style(int bestBass, int bestMid, int bestHigh) {
        float avgInterval = (mCalibIntervalsCount > 0) ? (float) mCalibIntervalSumMs / mCalibIntervalsCount : 480f;
        float bpm = (avgInterval > 0) ? (60000.0f / avgInterval) : 120.0f;
        float bassPeak = (bestBass != -1) ? mCalibBandPeakMag[bestBass] : 0f;
        float midPeak = (bestMid != -1) ? mCalibBandPeakMag[bestMid] : 0f;

        if (bpm >= 135f) {
            return NEO5_STYLE_COLOR_KALEIDOSCOPE;
        } else if (bassPeak > 0.72f && bassPeak > midPeak * 1.12f) {
            return NEO5_STYLE_STRICT_NEON;
        } else if (midPeak > 0.60f) {
            return NEO5_STYLE_PULSE_CHROMATIC;
        } else {
            return NEO5_STYLE_AMBIENT_FLOW;
        }
    }

    private void applyNeo5PatternStyle(int style, int b1, int b2, int m1, int m2, int h1, int h2) {
        for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
            if (!mWideEnabled[i]) {
                mWidePatterns[i] = PATTERN_OFF;
                mWideColorCycle[i] = false;
            }
        }

        switch (style) {
            case NEO5_STYLE_PULSE_CHROMATIC: // 1. Пульс и Хроматика
                if (b1 != -1) mWidePatterns[b1] = PATTERN_ALL;
                if (b2 != -1) mWidePatterns[b2] = PATTERN_ALL;
                if (m1 != -1) mWidePatterns[m1] = PATTERN_FLASH_AND_COLOR_CYCLE;
                if (m2 != -1) mWidePatterns[m2] = PATTERN_COLOR_CYCLE;
                if (h1 != -1) mWidePatterns[h1] = PATTERN_COLOR_CYCLE;
                if (h2 != -1) mWidePatterns[h2] = PATTERN_OFF;
                break;

            case NEO5_STYLE_STRICT_NEON: // 2. Строгий Неон
                if (b1 != -1) mWidePatterns[b1] = PATTERN_ALL;
                if (b2 != -1) mWidePatterns[b2] = PATTERN_ALL;
                if (m1 != -1) mWidePatterns[m1] = PATTERN_ALL;
                if (m2 != -1) mWidePatterns[m2] = PATTERN_ALL;
                if (h1 != -1) mWidePatterns[h1] = PATTERN_COLOR_CYCLE;
                if (h2 != -1) mWidePatterns[h2] = PATTERN_OFF;
                break;

            case NEO5_STYLE_COLOR_KALEIDOSCOPE: // 3. Цветовой калейдоскоп
                if (b1 != -1) mWidePatterns[b1] = PATTERN_FLASH_AND_COLOR_CYCLE;
                if (b2 != -1) mWidePatterns[b2] = PATTERN_FLASH_AND_COLOR_CYCLE;
                if (m1 != -1) mWidePatterns[m1] = PATTERN_FLASH_AND_COLOR_CYCLE;
                if (m2 != -1) mWidePatterns[m2] = PATTERN_COLOR_CYCLE;
                if (h1 != -1) mWidePatterns[h1] = PATTERN_ALL;
                if (h2 != -1) mWidePatterns[h2] = PATTERN_COLOR_CYCLE;
                break;

            case NEO5_STYLE_AMBIENT_FLOW: // 4. Глубокий градиент
                if (b1 != -1) mWidePatterns[b1] = PATTERN_ALL;
                if (b2 != -1) mWidePatterns[b2] = PATTERN_ALL;
                if (m1 != -1) mWidePatterns[m1] = PATTERN_COLOR_CYCLE;
                if (m2 != -1) mWidePatterns[m2] = PATTERN_COLOR_CYCLE;
                if (h1 != -1) mWidePatterns[h1] = PATTERN_OFF;
                if (h2 != -1) mWidePatterns[h2] = PATTERN_OFF;
                mEnableFInterp = true;
                mFInterpSpeed = 10.0f;
                break;

            default:
                if (b1 != -1) mWidePatterns[b1] = PATTERN_ALL;
                if (b2 != -1) mWidePatterns[b2] = PATTERN_ALL;
                if (m1 != -1) mWidePatterns[m1] = PATTERN_FLASH_AND_COLOR_CYCLE;
                if (m2 != -1) mWidePatterns[m2] = PATTERN_COLOR_CYCLE;
                if (h1 != -1) mWidePatterns[h1] = PATTERN_COLOR_CYCLE;
                if (h2 != -1) mWidePatterns[h2] = PATTERN_OFF;
                break;
        }
    }

    private int getBestBandIndex(float[] scores, int start, int end) {
        int best = -1;
        float maxScore = 0f;
        for (int i = start; i <= end; i++) {
            if (scores[i] > maxScore) {
                maxScore = scores[i];
                best = i;
            }
        }
        return best;
    }

    private int getSecondBestBandIndex(float[] scores, int start, int end, int exclude) {
        int second = -1;
        float maxScore = 0f;
        for (int i = start; i <= end; i++) {
            if (i == exclude) continue;
            if (scores[i] > maxScore) {
                maxScore = scores[i];
                second = i;
            }
        }
        return second;
    }

    private int getSecondBestSpacedBandIndex(float[] scores, int start, int end, int exclude) {
        int second = -1;
        float maxScore = 0f;
        for (int i = start; i <= end; i++) {
            if (Math.abs(i - exclude) <= 1) continue;
            if (scores[i] > maxScore) {
                maxScore = scores[i];
                second = i;
            }
        }
        if (second != -1) return second;
        return getSecondBestBandIndex(scores, start, end, exclude);
    }

    private int getBestMagBandIndex(int frames, int start, int end) {
        int best = start;
        float maxP95 = -1f;
        for (int i = start; i <= end; i++) {
            float p95 = getPercentileFromHist(mCalibWideMagHist[i], frames, 0.95f, CALIB_MAG_BIN_STEP);
            if (p95 > maxP95) {
                maxP95 = p95;
                best = i;
            }
        }
        return best;
    }


    public boolean isEnableBandThreshold() { return mEnableBandThreshold; }
    public void setEnableBandThreshold(boolean enable) { mEnableBandThreshold = enable; }

    public boolean isEnableOnset() { return mEnableOnset; }
    public void setEnableOnset(boolean enable) { mEnableOnset = enable; }
    public boolean isEnableLoudnessGate() { return mEnableLoudnessGate; }
    public void setEnableLoudnessGate(boolean enable) { mEnableLoudnessGate = enable; }
    public float getLoudnessGateThreshold() { return mLoudnessGateThreshold; }
    public void setLoudnessGateThreshold(float threshold) { mLoudnessGateThreshold = threshold; }
    public boolean isEnableCentroid() { return mEnableCentroid; }
    public void setEnableCentroid(boolean enable) { mEnableCentroid = enable; }
    public int getCentroidMode() { return mCentroidMode; }
    public void setCentroidMode(int mode) { mCentroidMode = mode; }

    public boolean isEnableMinHoldTime() { return mEnableMinHoldTime; }
    public void setEnableMinHoldTime(boolean enable) { mEnableMinHoldTime = enable; }
    public int getMinHoldTimeMs() { return mMinHoldTimeMs; }
    public void setMinHoldTimeMs(int ms) { mMinHoldTimeMs = Math.max(10, Math.min(500, ms)); }

    public boolean isEnableMaxHoldTime() { return mEnableMaxHoldTime; }
    public void setEnableMaxHoldTime(boolean enable) { mEnableMaxHoldTime = enable; }
    public int getMaxHoldTimeMs() { return mMaxHoldTimeMs; }
    public void setMaxHoldTimeMs(int ms) { mMaxHoldTimeMs = Math.max(30, Math.min(2000, ms)); }

    public boolean isEnableFInterp() { return mEnableFInterp; }
    public void setEnableFInterp(boolean enable) { mEnableFInterp = enable; }
    public float getFInterpSpeed() { return mFInterpSpeed; }
    public void setFInterpSpeed(float speed) { mFInterpSpeed = Math.max(1.0f, Math.min(50.0f, speed)); }

    public boolean isEnableRandomVariation() { return mEnableRandomVariation; }
    public void setEnableRandomVariation(boolean enable) { mEnableRandomVariation = enable; }
    public float getRandomVariationDepth() { return mRandomVariationDepth; }
    public void setRandomVariationDepth(float depth) { mRandomVariationDepth = Math.max(0.02f, Math.min(0.50f, depth)); }

    public boolean isEnableLimiter() { return mEnableLimiter; }
    public void setEnableLimiter(boolean enable) { mEnableLimiter = enable; }

    private void ensureTiltTable(int samplingRateHz, int fftN) {
        if (mTiltSampleRate == samplingRateHz && mTiltFftN == fftN) return;
        mTiltSampleRate = samplingRateHz;
        mTiltFftN = fftN;
        float binWidth = (float) samplingRateHz / (float) fftN;
        int halfN = fftN / 2;
        mTiltTable[0] = 0.48f;
        // Flat monotonic pink-balanced curve (zero artificial middle hill, crisp bright hi-hats!):
        // Sub/kick stays tight & controlled, vocals & melodies dance clearly, 5-16 kHz hi-hats stay vivid!
        for (int k = 1; k <= halfN; k++) {
            float freq = k * binWidth;
            float w;
            if (freq < 80f) {
                w = 0.48f;
            } else if (freq < 200f) {
                float t = (freq - 80f) / 120f;
                w = 0.48f + t * 0.20f; // 0.48 -> 0.68
            } else if (freq < 500f) {
                float t = (freq - 200f) / 300f;
                w = 0.68f + t * 0.34f; // 0.68 -> 1.02
            } else if (freq < 2500f) {
                float t = (freq - 500f) / 2000f;
                w = 1.02f + t * 0.28f; // 1.02 -> 1.30
            } else if (freq < 6000f) {
                float t = (freq - 2500f) / 3500f;
                w = 1.30f + t * 0.28f; // 1.30 -> 1.58
            } else {
                float t = Math.min(1.0f, (freq - 6000f) / 10500f);
                w = 1.58f + t * 0.52f; // 1.58 -> 2.10 (crisp, vivid hi-hats & cymbals!)
            }
            mTiltTable[k] = w;
        }
    }

    /**
     * Process raw 16-bit mono PCM audio from AudioPlaybackCapture (System Audio).
     * Zero-Lag Parseval-Avee Engine:
     * - Mode-aware sliding STFT (1024 Fast / 2048 Deep) with Parseval-invariant band energy
     * - Flat pink-balanced curve (zero middle hill, vivid hi-hats & clear vocals/melody)
     * - Per-band adaptive noise floor subtraction (peels away haze while preserving sustained vocals)
     * - Fixed post-AGC headroom (zero cross-band bass pumping) + zero-jitter bar smoothing
     */
    public AnalysisResult processPcm(short[] pcm, int length, int samplingRateHz) {
        if (pcm == null || length < 64) {
            return getEmptyResult();
        }

        // 1. Feed new PCM hop into circular ring buffer & compute exact chunk RMS
        long sumSq = 0;
        for (int i = 0; i < length; i++) {
            short s = pcm[i];
            sumSq += (long) s * s;
            mRingPcm[mRingWritePos] = s / 32768.0f;
            mRingWritePos++;
            if (mRingWritePos >= RING_FFT_MAX) {
                mRingWritePos = 0;
            }
        }
        mRingFilled = Math.min(RING_FFT_MAX, mRingFilled + length);
        mCurrentRms = (float) Math.sqrt((double) sumSq / length) / 32768.0f;

        // 2. Dynamic-preserving Soft AGC (moderate attack ~230 ms, very slow release ~8 s)
        // Normalizes phone media volume while keeping breakdowns vs drops completely intact
        if (mCurrentRms > mAgcRms) {
            mAgcRms = 0.95f * mAgcRms + 0.05f * mCurrentRms;
        } else {
            mAgcRms = 0.9985f * mAgcRms + 0.0015f * mCurrentRms;
        }
        if (mAgcRms < 0.055f) mAgcRms = 0.055f;
        float agcScale = Math.max(0.75f, Math.min(3.2f, 0.20f / mAgcRms));

        // 3. True Mode-Aware STFT Window: 1024 Fast (50% overlap) / 2048 Deep (75% overlap)
        int targetFft = (mStudioAnalysisMode == STUDIO_MODE_FAST) ? 1024 : 2048;
        mLastFftN = targetFft;
        ensureTiltTable(samplingRateHz, targetFft);

        float[] win = (targetFft == 1024) ? mHann1024 : mHann2048;
        int startPos = mRingWritePos - targetFft;
        if (startPos < 0) startPos += RING_FFT_MAX;

        for (int i = 0; i < targetFft; i++) {
            int idx = startPos + i;
            if (idx >= RING_FFT_MAX) idx -= RING_FFT_MAX;
            mPcmReal[i] = mRingPcm[idx] * win[i];
            mPcmImag[i] = 0f;
        }

        computeRadix2Fft(mPcmReal, mPcmImag, targetFft);

        // 4. Reset Parseval band power accumulators
        java.util.Arrays.fill(mNarrowSumSq, 0f);
        java.util.Arrays.fill(mWideSumSq, 0f);

        float binWidth = (float) samplingRateHz / (float) targetFft;
        int halfN = targetFft / 2;
        // Parseval-invariant Hann scaling: identical band energy for both N=1024 and N=2048,
        // and immune to bin-count dilution across narrow & wide frequency ranges
        float fftScale = (3.2f / (float) targetFft) * agcScale;

        float sumFreqMag = 0f;
        float sumMag = 0f;

        for (int k = 1; k < halfN; k++) {
            float rawMag = (float) Math.hypot(mPcmReal[k], mPcmImag[k]) * fftScale;
            float freq = k * binWidth;
            sumFreqMag += freq * rawMag;
            sumMag += rawMag;

            float weighted = rawMag * mTiltTable[k];
            float power = weighted * weighted;

            // Narrow Bands (4): 18-80 Sub, 80-220 Kick, 220-2800 Snare/Vocal/Melody, 2800-16000 Hi-Hat/Treble
            int nIdx = -1;
            if (freq >= 18f && freq < 80f) nIdx = 0;
            else if (freq >= 80f && freq < 220f) nIdx = 1;
            else if (freq >= 220f && freq < 2800f) nIdx = 2;
            else if (freq >= 2800f && freq <= 16000f) nIdx = 3;

            if (nIdx >= 0) {
                mNarrowSumSq[nIdx] += power;
            }

            // Wide Bands (12): Musical logarithmic scale from 18 Hz to 16.5 kHz
            int wIdx = -1;
            if (freq >= 18f && freq < 55f) wIdx = 0;
            else if (freq >= 55f && freq < 105f) wIdx = 1;
            else if (freq >= 105f && freq < 200f) wIdx = 2;
            else if (freq >= 200f && freq < 380f) wIdx = 3;
            else if (freq >= 380f && freq < 700f) wIdx = 4;
            else if (freq >= 700f && freq < 1300f) wIdx = 5;
            else if (freq >= 1300f && freq < 2400f) wIdx = 6;
            else if (freq >= 2400f && freq < 4000f) wIdx = 7;
            else if (freq >= 4000f && freq < 6200f) wIdx = 8;
            else if (freq >= 6200f && freq < 9200f) wIdx = 9;
            else if (freq >= 9200f && freq < 12800f) wIdx = 10;
            else if (freq >= 12800f && freq <= 16500f) wIdx = 11;

            if (wIdx >= 0) {
                mWideSumSq[wIdx] += power;
            }
        }

        mCurrentCentroid = (sumMag > 0.001f) ? (sumFreqMag / sumMag) : 0f;

        // 5. Log Compression + Adaptive Background Floor + Independent Post-AGC Normalization + Zero-Jitter Envelope
        float attackAlpha = 0.82f;
        float decayAlpha = mEnableFInterp ? 0.14f : 0.28f;

        for (int i = 0; i < NARROW_BANDS_COUNT; i++) {
            float bandAmp = (float) Math.sqrt(mNarrowSumSq[i]) * NARROW_BW_SCALE[i];
            float logVal = (float) Math.log(1.0f + LOG_GAMMA * bandAmp) * INV_LOG_NORM;

            float floor = mNarrowFloor[i];
            if (logVal < floor) {
                floor = 0.88f * floor + 0.12f * logVal;
            } else {
                floor = 0.994f * floor + 0.006f * logVal;
            }
            mNarrowFloor[i] = floor;

            float clean = Math.max(0f, logVal - 0.58f * Math.min(floor, 0.22f));
            float rawLevel = Math.min(2.00f, clean / 0.36f);
            float prevRaw = mRawNarrowEnergy[i];
            mRawNarrowEnergy[i] = rawLevel;
            mRawNarrowFlux[i] = Math.max(0f, rawLevel - prevRaw);

            float targetBar = Math.max(0f, Math.min(2.00f, rawLevel * mNarrowGains[i]));
            float prevBar = mNarrowBarSmooth[i];
            mPrevNarrowBar[i] = prevBar;
            float smooth = prevBar + (targetBar - prevBar) * (targetBar > prevBar ? attackAlpha : decayAlpha);
            mNarrowBarSmooth[i] = smooth;
            mNarrowBands[i] = smooth;
            mNarrowFlux[i] = Math.max(0f, smooth - prevBar);
        }

        for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
            float bandAmp = (float) Math.sqrt(mWideSumSq[i]);
            float logVal = (float) Math.log(1.0f + LOG_GAMMA * bandAmp) * INV_LOG_NORM;

            float floor = mWideFloor[i];
            if (logVal < floor) {
                floor = 0.88f * floor + 0.12f * logVal;
            } else {
                floor = 0.994f * floor + 0.006f * logVal;
            }
            mWideFloor[i] = floor;

            float clean = Math.max(0f, logVal - 0.58f * Math.min(floor, 0.22f));
            float rawLevel = Math.min(2.00f, clean / 0.36f);
            float prevRaw = mRawWideEnergy[i];
            mRawWideEnergy[i] = rawLevel;
            mRawWideFlux[i] = Math.max(0f, rawLevel - prevRaw);

            float targetBar = Math.max(0f, Math.min(2.00f, rawLevel * mWideGains[i]));
            float prevBar = mWideBarSmooth[i];
            mPrevWideBar[i] = prevBar;
            float smooth = prevBar + (targetBar - prevBar) * (targetBar > prevBar ? attackAlpha : decayAlpha);
            mWideBarSmooth[i] = smooth;
            mWideBands[i] = smooth;
            mWideFlux[i] = Math.max(0f, smooth - prevBar);
        }

        return analyzeBands();
    }

    public void applyPreset(AudioPreset preset, Context context) {
        if (preset == null) return;
        mActivePresetId = preset.id;
        mFftSize = preset.fftSize;
        mUseTukeyWindow = preset.useTukeyWindow;
        mCustomPattern = preset.patternIndex;
        mSpectrumMode = preset.spectrumMode;
        mStudioAnalysisMode = preset.studioAnalysisMode;
        mQuickTriggerPreset = preset.quickTriggerPreset;
        mSensitivity = preset.sensitivity;
        mDecayMs = preset.decayMs;
        mEnableOnset = preset.enableOnset;
        mEnableLoudnessGate = preset.enableLoudnessGate;
        mLoudnessGateThreshold = preset.loudnessGateThreshold;
        mEnableCentroid = preset.enableCentroid;
        mCentroidMode = preset.centroidMode;
        mEnableMinHoldTime = preset.enableMinHoldTime;
        mMinHoldTimeMs = preset.minHoldTimeMs;
        mEnableMaxHoldTime = preset.enableMaxHoldTime;
        mMaxHoldTimeMs = preset.maxHoldTimeMs;
        mEnableFInterp = preset.enableFInterp;
        mFInterpSpeed = preset.fInterpSpeed;
        mEnableRandomVariation = preset.enableRandomVariation;
        mRandomVariationDepth = preset.randomVariationDepth;
        mEnableLimiter = preset.enableLimiter;
        mDiagramIntervalMs = preset.diagramIntervalMs;
        mSpectrumVisualGain = preset.spectrumVisualGain;
        mEnableBandThreshold = preset.enableBandThreshold;
        mEnableBluetoothDelay = preset.enableBluetoothDelay;
        mBluetoothDelayMs = preset.bluetoothDelayMs;

        if (preset.narrowGains != null) {
            for (int i = 0; i < Math.min(NARROW_BANDS_COUNT, preset.narrowGains.length); i++) {
                mNarrowGains[i] = preset.narrowGains[i];
            }
        }
        if (preset.wideGains != null) {
            for (int i = 0; i < Math.min(WIDE_BANDS_COUNT, preset.wideGains.length); i++) {
                mWideGains[i] = preset.wideGains[i];
            }
        }
        if (preset.narrowPatterns != null) {
            for (int i = 0; i < Math.min(NARROW_BANDS_COUNT, preset.narrowPatterns.length); i++) {
                mNarrowPatterns[i] = preset.narrowPatterns[i];
            }
        }
        if (preset.widePatterns != null) {
            for (int i = 0; i < Math.min(WIDE_BANDS_COUNT, preset.widePatterns.length); i++) {
                mWidePatterns[i] = preset.widePatterns[i];
            }
        }
        if (preset.narrowThresholds != null) {
            for (int i = 0; i < Math.min(NARROW_BANDS_COUNT, preset.narrowThresholds.length); i++) {
                mNarrowThresholds[i] = preset.narrowThresholds[i];
            }
        }
        if (preset.wideThresholds != null) {
            for (int i = 0; i < Math.min(WIDE_BANDS_COUNT, preset.wideThresholds.length); i++) {
                mWideThresholds[i] = preset.wideThresholds[i];
            }
        }
        if (preset.narrowEnabled != null) {
            for (int i = 0; i < Math.min(NARROW_BANDS_COUNT, preset.narrowEnabled.length); i++) {
                mNarrowEnabled[i] = preset.narrowEnabled[i];
            }
        }
        if (preset.wideEnabled != null) {
            for (int i = 0; i < Math.min(WIDE_BANDS_COUNT, preset.wideEnabled.length); i++) {
                mWideEnabled[i] = preset.wideEnabled[i];
            }
        }
        if (preset.narrowColorCycle != null) {
            for (int i = 0; i < Math.min(NARROW_BANDS_COUNT, preset.narrowColorCycle.length); i++) {
                mNarrowColorCycle[i] = preset.narrowColorCycle[i];
            }
        }
        if (preset.wideColorCycle != null) {
            for (int i = 0; i < Math.min(WIDE_BANDS_COUNT, preset.wideColorCycle.length); i++) {
                mWideColorCycle[i] = preset.wideColorCycle[i];
            }
        }
        if (preset.narrowOrRandom != null) {
            for (int i = 0; i < Math.min(NARROW_BANDS_COUNT, preset.narrowOrRandom.length); i++) {
                mNarrowOrRandom[i] = preset.narrowOrRandom[i];
            }
        } else {
            java.util.Arrays.fill(mNarrowOrRandom, false);
        }
        if (preset.wideOrRandom != null) {
            for (int i = 0; i < Math.min(WIDE_BANDS_COUNT, preset.wideOrRandom.length); i++) {
                mWideOrRandom[i] = preset.wideOrRandom[i];
            }
        } else {
            java.util.Arrays.fill(mWideOrRandom, false);
        }

        saveSettings(context);
        AudioPresetManager.setActivePresetId(context, preset.id);
    }

    public AudioPreset exportCurrentAsPreset(String id, String name) {
        int model = (mContext != null) ? DeviceModelManager.getDeviceModel(mContext) : DeviceModelManager.MODEL_GT_5;
        AudioPreset p = new AudioPreset(id, name, false, model);
        p.fftSize = mFftSize;
        p.useTukeyWindow = mUseTukeyWindow;
        p.patternIndex = mCustomPattern;
        p.spectrumMode = mSpectrumMode;
        p.studioAnalysisMode = mStudioAnalysisMode;
        p.quickTriggerPreset = mQuickTriggerPreset;
        p.sensitivity = mSensitivity;
        p.decayMs = mDecayMs;
        p.enableOnset = mEnableOnset;
        p.enableLoudnessGate = mEnableLoudnessGate;
        p.loudnessGateThreshold = mLoudnessGateThreshold;
        p.enableCentroid = mEnableCentroid;
        p.centroidMode = mCentroidMode;
        p.enableMinHoldTime = mEnableMinHoldTime;
        p.minHoldTimeMs = mMinHoldTimeMs;
        p.enableMaxHoldTime = mEnableMaxHoldTime;
        p.maxHoldTimeMs = mMaxHoldTimeMs;
        p.enableFInterp = mEnableFInterp;
        p.fInterpSpeed = mFInterpSpeed;
        p.enableRandomVariation = mEnableRandomVariation;
        p.randomVariationDepth = mRandomVariationDepth;
        p.enableLimiter = mEnableLimiter;
        p.diagramIntervalMs = mDiagramIntervalMs;
        p.spectrumVisualGain = mSpectrumVisualGain;
        p.enableBandThreshold = mEnableBandThreshold;
        p.enableBluetoothDelay = mEnableBluetoothDelay;
        p.bluetoothDelayMs = mBluetoothDelayMs;
        p.narrowGains = mNarrowGains.clone();
        p.wideGains = mWideGains.clone();
        p.narrowPatterns = mNarrowPatterns.clone();
        p.widePatterns = mWidePatterns.clone();
        p.narrowThresholds = mNarrowThresholds.clone();
        p.wideThresholds = mWideThresholds.clone();
        p.narrowEnabled = mNarrowEnabled.clone();
        p.wideEnabled = mWideEnabled.clone();
        p.narrowColorCycle = mNarrowColorCycle.clone();
        p.wideColorCycle = mWideColorCycle.clone();
        p.narrowOrRandom = mNarrowOrRandom.clone();
        p.wideOrRandom = mWideOrRandom.clone();
        return p;
    }

    public String getActivePresetId() {
        return mActivePresetId;
    }

    public void setActivePresetId(String id) {
        mActivePresetId = id;
    }

    public int getFftSize() { return mFftSize; }
    public void setFftSize(int size) { mFftSize = size; }
    public boolean isUseTukeyWindow() { return mUseTukeyWindow; }
    public void setUseTukeyWindow(boolean use) { mUseTukeyWindow = use; }

    private static void computeRadix2Fft(float[] real, float[] imag, int n) {
        int j = 0;
        for (int i = 0; i < n - 1; i++) {
            if (i < j) {
                float tr = real[i]; real[i] = real[j]; real[j] = tr;
                float ti = imag[i]; imag[i] = imag[j]; imag[j] = ti;
            }
            int k = n >> 1;
            while (k <= j) {
                j -= k;
                k >>= 1;
            }
            j += k;
        }

        for (int len = 2; len <= n; len <<= 1) {
            int halfLen = len >> 1;
            double angle = -2.0 * Math.PI / len;
            float wStepR = (float) Math.cos(angle);
            float wStepI = (float) Math.sin(angle);

            for (int i = 0; i < n; i += len) {
                float wR = 1.0f;
                float wI = 0.0f;
                for (int m = 0; m < halfLen; m++) {
                    int pos = i + m;
                    int match = pos + halfLen;
                    float uR = real[pos];
                    float uI = imag[pos];
                    float vR = real[match] * wR - imag[match] * wI;
                    float vI = real[match] * wI + imag[match] * wR;
                    real[pos] = uR + vR;
                    imag[pos] = uI + vI;
                    real[match] = uR - vR;
                    imag[match] = uI - vI;
                    float nextWR = wR * wStepR - wI * wStepI;
                    wI = wR * wStepI + wI * wStepR;
                    wR = nextWR;
                }
            }
        }
    }

    private AnalysisResult analyzeBands() {
        mResult.spectrumMode = mSpectrumMode;
        mResult.rmsLoudness = mCurrentRms;
        mResult.spectralCentroid = mCurrentCentroid;
        mResult.enableBandThreshold = mEnableBandThreshold;

        // 1. Direct Parseval-Avee Bar Output (zero cross-band bass pumping, zero jitter)
        for (int i = 0; i < NARROW_BANDS_COUNT; i++) {
            mResult.bandLevels[i] = mNarrowBarSmooth[i];
        }

        for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
            float lvl = mWideBarSmooth[i];
            mResult.wideLevels[i] = lvl;
            mWideCurvePoints[i] = 0.55f * mWideCurvePoints[i] + 0.45f * lvl;
            mResult.wideCurve[i] = mWideCurvePoints[i];
        }

        System.arraycopy(mNarrowEnabled, 0, mResult.narrowEnabled, 0, NARROW_BANDS_COUNT);
        System.arraycopy(mWideEnabled, 0, mResult.wideEnabled, 0, WIDE_BANDS_COUNT);

        long now = System.currentTimeMillis();
        float sensMul = Math.max(0.55f, mSensitivity / 1.30f);
        float avgAlpha = 0.90f; // ~115 ms local average for fresh-surge re-trigger on fast rolls

        // 2. 100% WYSIWYG Threshold Triggering for Narrow Bands (4)
        boolean[] narrowHit = new boolean[NARROW_BANDS_COUNT];
        for (int i = 0; i < NARROW_BANDS_COUNT; i++) {
            float bar = mNarrowBarSmooth[i];
            float prevBar = mPrevNarrowBar[i];
            float prevAvg = mNarrowAvg[i];
            mNarrowAvg[i] = avgAlpha * prevAvg + (1.0f - avgAlpha) * bar;

            float baseLine = mEnableBandThreshold ? mNarrowThresholds[i] : 0.26f;
            float effectiveLine = Math.max(0.05f, Math.min(2.00f, baseLine / sensMul));
            mResult.narrowThresholds[i] = effectiveLine;

            float testLine = effectiveLine;
            if (mEnableRandomVariation) {
                float jitter = (mFilterRnd.nextFloat() * 2.0f - 1.0f) * (mRandomVariationDepth * 0.40f);
                testLine = Math.max(0.05f, Math.min(2.00f, effectiveLine * (1.0f + jitter)));
            }

            mNarrowSalience[i] = (effectiveLine > 0.01f) ? (bar / effectiveLine) : 0f;

            if (mEnableOnset) {
                if (bar < effectiveLine * 0.88f) {
                    mNarrowArmed[i] = true;
                }
                float surgeMin = Math.max(0.07f, effectiveLine * 0.10f);
                boolean crossedUp = mNarrowArmed[i] && (bar >= testLine);
                boolean freshSurge = !mNarrowArmed[i] && (bar >= testLine)
                        && ((bar - prevAvg) > surgeMin) && ((bar - prevBar) > 0.015f);
                boolean triggered = (crossedUp || freshSurge) && (bar > 0.04f);

                if (triggered && (now - mLastNarrowBeatTime[i] >= NARROW_MIN_INTERVAL_MS[i])) {
                    narrowHit[i] = true;
                    mNarrowArmed[i] = false;
                    mLastNarrowBeatTime[i] = now;
                    mNarrowIntensities[i] = 1.0f;
                } else {
                    long elapsed = now - mLastNarrowBeatTime[i];
                    if (elapsed >= mDecayMs) {
                        mNarrowIntensities[i] = 0f;
                    } else {
                        float progress = (float) elapsed / Math.max(1, mDecayMs);
                        if (mEnableFInterp) {
                            mNarrowIntensities[i] = (float) Math.exp(-3.0f * progress);
                        } else {
                            mNarrowIntensities[i] = 1.0f - progress;
                        }
                    }
                }
                mNarrowEnvActive[i] = false;
            } else {
                // Continuous Vocal / Melody / LFO Follower with clean hysteresis
                boolean wasActive = mNarrowEnvActive[i];
                float offLine = effectiveLine * 0.86f;
                boolean nowActive = wasActive
                        ? (bar >= offLine && bar > 0.03f)
                        : (bar >= testLine && bar > 0.04f);
                mNarrowEnvActive[i] = nowActive;
                mNarrowArmed[i] = !nowActive;

                if (nowActive) {
                    if (!wasActive && (now - mLastNarrowBeatTime[i] >= NARROW_MIN_INTERVAL_MS[i])) {
                        narrowHit[i] = true;
                        mLastNarrowBeatTime[i] = now;
                    }
                    mNarrowIntensities[i] = Math.max(0.45f, Math.min(1.0f, bar));
                } else {
                    long elapsed = now - mLastNarrowBeatTime[i];
                    if (wasActive) {
                        mLastNarrowBeatTime[i] = now;
                        elapsed = 0;
                    }
                    if (elapsed >= mDecayMs) {
                        mNarrowIntensities[i] = 0f;
                    } else {
                        float progress = (float) elapsed / Math.max(1, mDecayMs);
                        if (mEnableFInterp) {
                            mNarrowIntensities[i] = 0.55f * (float) Math.exp(-3.0f * progress);
                        } else {
                            mNarrowIntensities[i] = 0.55f * (1.0f - progress);
                        }
                    }
                }
            }

            if (!mNarrowEnabled[i]) {
                mNarrowIntensities[i] = 0f;
                narrowHit[i] = false;
                mNarrowEnvActive[i] = false;
                mNarrowArmed[i] = true;
            }
            mResult.narrowHit[i] = narrowHit[i];
        }

        // 3. 100% WYSIWYG Threshold Triggering for Wide Bands (12)
        boolean[] wideHit = new boolean[WIDE_BANDS_COUNT];
        for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
            float bar = mWideBarSmooth[i];
            float prevBar = mPrevWideBar[i];
            float prevAvg = mWideAvg[i];
            mWideAvg[i] = avgAlpha * prevAvg + (1.0f - avgAlpha) * bar;

            float baseLine = mEnableBandThreshold ? mWideThresholds[i] : 0.26f;
            float effectiveLine = Math.max(0.05f, Math.min(2.00f, baseLine / sensMul));
            mResult.wideThresholds[i] = effectiveLine;

            float testLine = effectiveLine;
            if (mEnableRandomVariation) {
                float jitter = (mFilterRnd.nextFloat() * 2.0f - 1.0f) * (mRandomVariationDepth * 0.40f);
                testLine = Math.max(0.05f, Math.min(2.00f, effectiveLine * (1.0f + jitter)));
            }

            mWideSalience[i] = (effectiveLine > 0.01f) ? (bar / effectiveLine) : 0f;

            if (mEnableOnset) {
                if (bar < effectiveLine * 0.88f) {
                    mWideArmed[i] = true;
                }
                float surgeMin = Math.max(0.07f, effectiveLine * 0.10f);
                boolean crossedUp = mWideArmed[i] && (bar >= testLine);
                boolean freshSurge = !mWideArmed[i] && (bar >= testLine)
                        && ((bar - prevAvg) > surgeMin) && ((bar - prevBar) > 0.015f);
                boolean triggered = (crossedUp || freshSurge) && (bar > 0.04f);

                if (triggered && (now - mLastWideBeatTime[i] >= WIDE_MIN_INTERVAL_MS[i])) {
                    wideHit[i] = true;
                    mWideArmed[i] = false;
                    mLastWideBeatTime[i] = now;
                    mWideIntensities[i] = 1.0f;
                } else {
                    long elapsed = now - mLastWideBeatTime[i];
                    if (elapsed >= mDecayMs) {
                        mWideIntensities[i] = 0f;
                    } else {
                        float progress = (float) elapsed / Math.max(1, mDecayMs);
                        if (mEnableFInterp) {
                            mWideIntensities[i] = (float) Math.exp(-3.0f * progress);
                        } else {
                            mWideIntensities[i] = 1.0f - progress;
                        }
                    }
                }
                mWideEnvActive[i] = false;
            } else {
                // Continuous Vocal / Melody / LFO Follower with clean hysteresis
                boolean wasActive = mWideEnvActive[i];
                float offLine = effectiveLine * 0.86f;
                boolean nowActive = wasActive
                        ? (bar >= offLine && bar > 0.03f)
                        : (bar >= testLine && bar > 0.04f);
                mWideEnvActive[i] = nowActive;
                mWideArmed[i] = !nowActive;

                if (nowActive) {
                    if (!wasActive && (now - mLastWideBeatTime[i] >= WIDE_MIN_INTERVAL_MS[i])) {
                        wideHit[i] = true;
                        mLastWideBeatTime[i] = now;
                    }
                    mWideIntensities[i] = Math.max(0.45f, Math.min(1.0f, bar));
                } else {
                    long elapsed = now - mLastWideBeatTime[i];
                    if (wasActive) {
                        mLastWideBeatTime[i] = now;
                        elapsed = 0;
                    }
                    if (elapsed >= mDecayMs) {
                        mWideIntensities[i] = 0f;
                    } else {
                        float progress = (float) elapsed / Math.max(1, mDecayMs);
                        if (mEnableFInterp) {
                            mWideIntensities[i] = 0.55f * (float) Math.exp(-3.0f * progress);
                        } else {
                            mWideIntensities[i] = 0.55f * (1.0f - progress);
                        }
                    }
                }
            }

            if (!mWideEnabled[i]) {
                mWideIntensities[i] = 0f;
                wideHit[i] = false;
                mWideEnvActive[i] = false;
                mWideArmed[i] = true;
            }
            mResult.wideHit[i] = wideHit[i];
        }

        // 4. Calibration Statistics Collection (always measures pure RAW un-gained signals!)
        if (mIsCalibrating) {
            long elapsed = now - mCalibrationStartTime;
            int remainingSec = (int) Math.max(0, Math.ceil((mCalibrationDurationMs - elapsed) / 1000.0));

            if (mIsDeepCalibrating) {
                float progress = (float) elapsed / mCalibrationDurationMs;
                int newStage;
                String stageTitle;
                if (progress < 0.20f) {
                    newStage = CALIB_STAGE_SILENCE;
                    stageTitle = "Этап 1: Тишина и диапазон";
                } else if (progress < 0.60f) {
                    newStage = CALIB_STAGE_PROFILING;
                    stageTitle = "Этап 2: Спектр и отсев полос";
                } else if (progress < 0.85f) {
                    newStage = CALIB_STAGE_THRESHOLDS;
                    stageTitle = "Этап 3: Пороги и антистроб";
                } else {
                    newStage = CALIB_STAGE_SPATIAL;
                    stageTitle = "Этап 4: Маршрутизация зон";
                }

                if (newStage != mCurrentCalibStage || remainingSec != mCalibLastReportedSec) {
                    mCurrentCalibStage = newStage;
                    mCalibLastReportedSec = remainingSec;
                    if (mCalibrationCallback != null) {
                        final int st = newStage;
                        final String ttl = stageTitle;
                        final int sec = remainingSec;
                        mMainHandler.post(() -> {
                            if (mCalibrationCallback != null) {
                                mCalibrationCallback.onCalibrationStage(st, ttl, sec);
                            }
                        });
                    }
                }
            } else {
                if (remainingSec != mCalibLastReportedSec) {
                    mCalibLastReportedSec = remainingSec;
                    if (mCalibrationCallback != null) {
                        final int sec = remainingSec;
                        mMainHandler.post(() -> {
                            if (mCalibrationCallback != null) mCalibrationCallback.onCalibrationProgress(sec);
                        });
                    }
                }
            }

            mCalibFramesCount++;
            for (int i = 0; i < NARROW_BANDS_COUNT; i++) {
                float val = mRawNarrowEnergy[i];
                float flux = mRawNarrowFlux[i];
                if (val > mCalibNarrowMax[i]) mCalibNarrowMax[i] = val;
                mCalibNarrowFluxSum[i] += flux;

                int magBin = Math.max(0, Math.min(CALIB_HIST_BINS - 1, (int) (val / CALIB_MAG_BIN_STEP)));
                mCalibNarrowMagHist[i][magBin]++;

                int fluxBin = Math.max(0, Math.min(CALIB_HIST_BINS - 1, (int) (flux / CALIB_FLUX_BIN_STEP)));
                mCalibNarrowFluxHist[i][fluxBin]++;
            }
            for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
                float val = mRawWideEnergy[i];
                float flux = mRawWideFlux[i];
                if (val > mCalibWideMax[i]) mCalibWideMax[i] = val;
                mCalibWideFluxSum[i] += flux;

                int magBin = Math.max(0, Math.min(CALIB_HIST_BINS - 1, (int) (val / CALIB_MAG_BIN_STEP)));
                mCalibWideMagHist[i][magBin]++;

                int fluxBin = Math.max(0, Math.min(CALIB_HIST_BINS - 1, (int) (flux / CALIB_FLUX_BIN_STEP)));
                mCalibWideFluxHist[i][fluxBin]++;
            }

            // Глубокая калибровка: виртуальный 64-уровневый прогон порогов и матрица корреляции только по активной музыке
            if (mIsDeepCalibrating && mCurrentRms >= 0.025f) {
                if (mDeepWindowStartMs == 0L) {
                    mDeepWindowStartMs = now;
                } else if (now - mDeepWindowStartMs >= 2000L) {
                    mDeepTotalWindows++;
                    for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
                        if (mDeepWindowMax[i] >= 0.18f) {
                            mDeepBandActiveWindows[i]++;
                        }
                        mDeepWindowMax[i] = 0f;
                        for (int b = 0; b < DEEP_SWEEP_STEPS; b++) {
                            int wHits = mDeepWindowHits[i][b];
                            if (wHits >= mDeepPeakWindowHits[i][b]) {
                                mDeepSecondPeakWindowHits[i][b] = mDeepPeakWindowHits[i][b];
                                mDeepPeakWindowHits[i][b] = wHits;
                            } else if (wHits > mDeepSecondPeakWindowHits[i][b]) {
                                mDeepSecondPeakWindowHits[i][b] = wHits;
                            }
                            mDeepWindowHits[i][b] = 0;
                        }
                    }
                    mDeepWindowStartMs = now;
                }

                mDeepActiveFrames++;
                for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
                    float raw = mRawWideEnergy[i];
                    float prev = mDeepRawSmooth[i];
                    float smooth = prev + (raw - prev) * (raw > prev ? 0.82f : 0.28f);
                    mDeepRawSmooth[i] = smooth;
                    if (smooth > mDeepWindowMax[i]) mDeepWindowMax[i] = smooth;

                    if (smooth > mCalibBandPeakMag[i]) mCalibBandPeakMag[i] = smooth;
                    mCalibBandSumSqMag[i] += smooth * smooth;
                    mCalibBandSamplesCount[i]++;
                    mDeepSum[i] += smooth;
                    mDeepNormSq[i] += smooth * smooth;

                    int dBin = Math.max(0, Math.min(DEEP_MAG_BINS - 1, (int) (smooth / DEEP_MAG_STEP)));
                    mDeepMagHist[i][dBin]++;

                    long minInt = WIDE_MIN_INTERVAL_MS[i];
                    for (int b = 0; b < DEEP_SWEEP_STEPS; b++) {
                        float thr = DEEP_SWEEP_MIN + b * DEEP_SWEEP_STEP;
                        if (smooth < thr * 0.88f) {
                            mDeepSweepArmed[i][b] = true;
                        } else if (mDeepSweepArmed[i][b] && smooth >= thr && (now - mDeepSweepLastHitMs[i][b] >= minInt)) {
                            mDeepSweepHits[i][b]++;
                            mDeepWindowHits[i][b]++;
                            mDeepSweepArmed[i][b] = false;
                            mDeepSweepLastHitMs[i][b] = now;
                        }
                    }
                }
                for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
                    float vi = mDeepRawSmooth[i];
                    for (int j = i + 1; j < WIDE_BANDS_COUNT; j++) {
                        mDeepDotProd[i][j] += vi * mDeepRawSmooth[j];
                    }
                }
            }

            int rmsBin = Math.max(0, Math.min(CALIB_HIST_BINS - 1, (int) (mCurrentRms / CALIB_MAG_BIN_STEP)));
            mCalibRmsHist[rmsBin]++;

            // Clean primary bass beat tracking (240..1200 ms refractory prevents double-counting one kick!)
            boolean isPrimaryBassBeat = narrowHit[1] || wideHit[1];
            if (isPrimaryBassBeat) {
                if (mCalibLastBeatTime > 0) {
                    long dt = now - mCalibLastBeatTime;
                    if (dt >= 240 && dt <= 1200) {
                        mCalibIntervalSumMs += dt;
                        mCalibIntervalsCount++;
                        mCalibLastBeatTime = now;
                    } else if (dt > 1200) {
                        mCalibLastBeatTime = now;
                    }
                } else {
                    mCalibLastBeatTime = now;
                }
            }

            if (elapsed >= mCalibrationDurationMs) {
                if (mIsDeepCalibrating) {
                    finishDeepAutoCalibration();
                } else {
                    finishAutoCalibration();
                }
            }
        }

        // 5. Silence Gate Check
        boolean passesFilter = true;
        if (mEnableLoudnessGate && mCurrentRms < mLoudnessGateThreshold) {
            passesFilter = false;
        }

        // 6. Trigger Decision & Per-Segment Salience Scoring
        boolean beatHit = false;
        boolean colorCycleHit = false;
        boolean explicitAllRequested = false;
        float maxIntensity = 0f;
        int activeMask = 0;

        int[] segMasks = { RealmeGlyphDriver.LED_A, RealmeGlyphDriver.LED_D, RealmeGlyphDriver.LED_C, RealmeGlyphDriver.LED_B };
        float[] segSalience = { 0f, 0f, 0f, 0f };

        if (passesFilter) {
            if (mStudioAnalysisMode == STUDIO_MODE_FAST || mSpectrumMode == SPECTRUM_MODE_NARROW) {
                for (int i = 0; i < NARROW_BANDS_COUNT; i++) {
                    if (narrowHit[i] && mNarrowColorCycle[i]) {
                        colorCycleHit = true;
                    }
                    if (mNarrowPatterns[i] == PATTERN_COLOR_CYCLE) {
                        if (narrowHit[i]) {
                            colorCycleHit = true;
                        }
                    } else if (mNarrowPatterns[i] == PATTERN_FLASH_AND_COLOR_CYCLE) {
                        if (narrowHit[i]) {
                            colorCycleHit = true;
                            beatHit = true;
                        }
                        if (mNarrowIntensities[i] > 0.05f) {
                            activeMask |= RealmeGlyphDriver.LED_ALL;
                            explicitAllRequested = true;
                            maxIntensity = Math.max(maxIntensity, mNarrowIntensities[i]);
                        }
                    } else {
                        int mask = updateActiveBandMask(mNarrowPatterns[i], narrowHit[i], false, i);
                        if (mNarrowIntensities[i] > 0.05f && mask != 0) {
                            activeMask |= mask;
                            if (mNarrowPatterns[i] == PATTERN_ALL) {
                                explicitAllRequested = true;
                            }
                            maxIntensity = Math.max(maxIntensity, mNarrowIntensities[i]);
                            float score = mNarrowIntensities[i] + mNarrowSalience[i] * 0.5f + (narrowHit[i] ? 1.0f : 0f);
                            for (int s = 0; s < 4; s++) {
                                if ((mask & segMasks[s]) != 0 && score > segSalience[s]) {
                                    segSalience[s] = score;
                                }
                            }
                        }
                        if (narrowHit[i] && mask != 0) beatHit = true;
                    }
                }
            } else {
                for (int i = 0; i < WIDE_BANDS_COUNT; i++) {
                    if (wideHit[i] && mWideColorCycle[i]) {
                        colorCycleHit = true;
                    }
                    if (mWidePatterns[i] == PATTERN_COLOR_CYCLE) {
                        if (wideHit[i]) {
                            colorCycleHit = true;
                        }
                    } else if (mWidePatterns[i] == PATTERN_FLASH_AND_COLOR_CYCLE) {
                        if (wideHit[i]) {
                            colorCycleHit = true;
                            beatHit = true;
                        }
                        if (mWideIntensities[i] > 0.05f) {
                            activeMask |= RealmeGlyphDriver.LED_ALL;
                            explicitAllRequested = true;
                            maxIntensity = Math.max(maxIntensity, mWideIntensities[i]);
                        }
                    } else {
                        int mask = updateActiveBandMask(mWidePatterns[i], wideHit[i], true, i);
                        if (mWideIntensities[i] > 0.05f && mask != 0) {
                            activeMask |= mask;
                            if (mWidePatterns[i] == PATTERN_ALL) {
                                explicitAllRequested = true;
                            }
                            maxIntensity = Math.max(maxIntensity, mWideIntensities[i]);
                            float score = mWideIntensities[i] + mWideSalience[i] * 0.5f + (wideHit[i] ? 1.0f : 0f);
                            for (int s = 0; s < 4; s++) {
                                if ((mask & segMasks[s]) != 0 && score > segSalience[s]) {
                                    segSalience[s] = score;
                                }
                            }
                        }
                        if (wideHit[i] && mask != 0) beatHit = true;
                    }
                }
            }
        }

        // 7. Smart Spatial Anti-Strobe Limiter:
        // Respects explicit PATTERN_ALL drops; otherwise keeps the 2 highest-salience zones
        // instead of hardcoding Top + Bottom!
        if (mEnableLimiter && !explicitAllRequested && Integer.bitCount(activeMask) > 2) {
            int first = -1;
            int second = -1;
            float firstScore = -1f;
            float secondScore = -1f;
            for (int k = 0; k < 4; k++) {
                if ((activeMask & segMasks[k]) != 0) {
                    float sc = segSalience[k];
                    if (sc > firstScore) {
                        second = first;
                        secondScore = firstScore;
                        first = k;
                        firstScore = sc;
                    } else if (sc > secondScore) {
                        second = k;
                        secondScore = sc;
                    }
                }
            }
            int limitedMask = 0;
            if (first >= 0) limitedMask |= segMasks[first];
            if (second >= 0) limitedMask |= segMasks[second];
            activeMask = limitedMask;
        }

        // 8. Hardware Segment Timing Control (Min Hold Time & Max Hold Time with anti-strobe rest)
        for (int k = 0; k < 4; k++) {
            int segMask = segMasks[k];
            boolean requested = (activeMask & segMask) != 0;

            if (mSegmentCooldownUntil[k] > now) {
                requested = false;
                activeMask &= ~segMask;
            }

            if (requested) {
                if (!mSegmentWasOn[k]) {
                    mSegmentOnTime[k] = now;
                    mSegmentBurnStart[k] = now;
                    mSegmentWasOn[k] = true;
                }
            }

            if (mEnableMinHoldTime && mSegmentWasOn[k]) {
                long heldMs = now - mSegmentOnTime[k];
                if (heldMs < mMinHoldTimeMs) {
                    activeMask |= segMask;
                }
            }

            if (mEnableMaxHoldTime && (activeMask & segMask) != 0) {
                long burnMs = now - mSegmentBurnStart[k];
                if (burnMs >= mMaxHoldTimeMs) {
                    activeMask &= ~segMask;
                    mSegmentWasOn[k] = false;
                    mSegmentCooldownUntil[k] = now + 95;
                }
            }

            if ((activeMask & segMask) == 0) {
                mSegmentWasOn[k] = false;
            }
        }

        if (activeMask != 0) {
            maxIntensity = Math.max(maxIntensity, 0.45f);
        } else {
            maxIntensity = 0f;
            beatHit = false;
        }

        // Screen/mirror intensity smoothing (FInterp) without altering hardware mask timing
        if (mEnableFInterp) {
            if (maxIntensity > mSmoothedIntensity) {
                mSmoothedIntensity = maxIntensity;
            } else {
                float dt = (mLastFrameTime > 0) ? (now - mLastFrameTime) / 1000.0f : 0.012f;
                dt = Math.max(0.005f, Math.min(0.05f, dt));
                float alphaInterp = (float) (1.0 - Math.exp(-mFInterpSpeed * dt));
                mSmoothedIntensity += (maxIntensity - mSmoothedIntensity) * alphaInterp;
            }
            maxIntensity = mSmoothedIntensity;
        } else {
            mSmoothedIntensity = maxIntensity;
        }
        mLastFrameTime = now;

        mResult.activeLedMask = activeMask;
        mResult.intensity = maxIntensity;
        mResult.isBeat = beatHit;
        mResult.isColorCycle = colorCycleHit;
        return mResult;
    }
}
