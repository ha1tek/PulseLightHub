package com.antigravity.pulselight;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AudioPresetManager {

    private static final String PREFS_NAME = "pulse_audio_presets";
    private static final String KEY_USER_PRESETS = "user_presets_json";
    private static final String KEY_FAVORITE_PRESET_IDS = "favorite_preset_ids_json";
    private static final String KEY_ACTIVE_PRESET_ID = "active_preset_id";
    private static final String KEY_ACTIVE_PRESET_ID_GT5 = "active_preset_id_gt5";
    private static final String KEY_ACTIVE_PRESET_ID_NEO5 = "active_preset_id_neo5";

    public static final String PRESET_STANDART_ID = "standart";
    public static final String PRESET_STUDIO_PRO_ID = "studio_pro";
    public static final String PRESET_NOTHING_PURE_ID = "nothing_pure";
    public static final String PRESET_PHONK_808_ID = "phonk_808";
    public static final String PRESET_ROCK_DRUMS_ID = "rock_drums";
    public static final String PRESET_EDM_CLUB_ID = "edm_club";

    public static final String PRESET_NEO5_BASS_SNARE_ID = "neo5_bass_snare";
    public static final String PRESET_NEO5_BASS_HIHAT_ID = "neo5_bass_hihat";
    public static final String PRESET_NEO5_FULL_DRIVE_ID = "neo5_full_drive";
    public static final String PRESET_NEO5_NEON_CHAOS_ID = "neo5_neon_chaos";
    public static final String PRESET_NEO5_MINIMAL_BASS_ID = "neo5_minimal_bass";

    public static AudioPreset createStandartPreset() {
        AudioPreset p = new AudioPreset(PRESET_STANDART_ID, "Standart", true, DeviceModelManager.MODEL_GT_5, "Базовые профили");
        p.fftSize = 2048;
        p.useTukeyWindow = false;
        p.patternIndex = AudioAnalyzer.PATTERN_ALL;
        p.spectrumMode = AudioAnalyzer.SPECTRUM_MODE_WIDE;
        p.studioAnalysisMode = AudioAnalyzer.STUDIO_MODE_DEEP;
        p.quickTriggerPreset = 0;
        p.sensitivity = 1.30f;
        p.decayMs = 40;
        p.diagramIntervalMs = 10;
        p.spectrumVisualGain = 0.70f;
        p.enableBandThreshold = true;
        p.enableBluetoothDelay = false;
        p.bluetoothDelayMs = 150;
        p.enableOnset = true;
        p.enableLoudnessGate = true;
        p.loudnessGateThreshold = 0.055f;
        p.enableCentroid = false;
        p.centroidMode = 0;
        p.enableMinHoldTime = true;
        p.minHoldTimeMs = 50;
        p.enableMaxHoldTime = true;
        p.maxHoldTimeMs = 401;
        p.enableFInterp = false;
        p.fInterpSpeed = 14.0f;
        p.enableRandomVariation = false;
        p.randomVariationDepth = 0.10f;
        p.enableLimiter = false;
        p.narrowGains = new float[]{1.00f, 1.38f, 1.0808889f, 1.38f};
        p.wideGains = new float[]{1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f};
        p.narrowPatterns = new int[]{
                AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_TOP_OR_BOTTOM,
                AudioAnalyzer.PATTERN_LEFT_OR_RIGHT, AudioAnalyzer.PATTERN_TOP_OR_RIGHT
        };
        p.widePatterns = new int[]{
                AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_BOTTOM,
                AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_LEFT_OR_RIGHT, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
        };
        p.narrowThresholds = new float[]{0.44f, 0.40f, 0.6841542f, 0.40f};
        p.wideThresholds = new float[]{
                0.82f, 0.82f, 0.75f, 0.57f, 0.75f, 0.49f,
                0.58f, 0.49f, 0.49f, 0.45f, 0.43f, 0.28f
        };
        p.narrowEnabled = new boolean[]{false, true, true, true};
        p.wideEnabled = new boolean[]{false, false, true, false, true, false, false, false, false, true, false, false};
        p.narrowColorCycle = new boolean[]{false, false, false, false};
        p.wideColorCycle = new boolean[12];
        p.narrowOrRandom = new boolean[]{false, false, false, true};
        p.wideOrRandom = new boolean[12];
        return p;
    }

    public static AudioPreset createStudioProPreset() {
        AudioPreset p = new AudioPreset(PRESET_STUDIO_PRO_ID, "Студийный Pro", true, DeviceModelManager.MODEL_GT_5, "Базовые профили");
        p.fftSize = 2048;
        p.useTukeyWindow = false;
        p.patternIndex = AudioAnalyzer.PATTERN_ALL;
        p.spectrumMode = AudioAnalyzer.SPECTRUM_MODE_WIDE;
        p.studioAnalysisMode = AudioAnalyzer.STUDIO_MODE_DEEP;
        p.quickTriggerPreset = 0;
        p.sensitivity = 1.30f;
        p.decayMs = 62;
        p.diagramIntervalMs = 10;
        p.spectrumVisualGain = 1.00f;
        p.enableBandThreshold = true;
        p.enableBluetoothDelay = false;
        p.bluetoothDelayMs = 150;
        p.enableOnset = true;
        p.enableLoudnessGate = true;
        p.loudnessGateThreshold = 0.036f;
        p.enableCentroid = false;
        p.centroidMode = 0;
        p.enableMinHoldTime = true;
        p.minHoldTimeMs = 46;
        p.enableMaxHoldTime = true;
        p.maxHoldTimeMs = 195;
        p.enableFInterp = false;
        p.fInterpSpeed = 13.5f;
        p.enableRandomVariation = false;
        p.randomVariationDepth = 0.08f;
        p.enableLimiter = false;
        p.narrowGains = new float[]{1.00f, 1.04f, 1.02f, 1.05f};
        p.wideGains = new float[]{1.04f, 1.05f, 1.00f, 1.00f, 1.04f, 1.02f, 1.04f, 1.00f, 1.02f, 1.06f, 1.00f, 0.95f};
        p.narrowPatterns = new int[]{
                AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM,
                AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_LEFT_OR_RIGHT
        };
        // Чистая 4-ролевая сцена без наложений: 30 Гц Суб-дроп -> Верх+Низ, 60 Гц Бочка -> Низ, 500 Гц Снейр/Мелодия -> Верх, 8 кГц Хэты -> Лево/Право по очереди
        p.widePatterns = new int[]{
                AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_LEFT_OR_RIGHT, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
        };
        p.narrowThresholds = new float[]{0.88f, 0.74f, 0.68f, 0.60f};
        p.wideThresholds = new float[]{0.94f, 0.76f, 0.80f, 0.74f, 0.68f, 0.70f, 0.70f, 0.72f, 0.64f, 0.60f, 0.68f, 0.74f};
        p.narrowEnabled = new boolean[]{true, true, true, true};
        p.wideEnabled = new boolean[]{true, true, false, false, true, false, false, false, false, true, false, false};
        p.narrowColorCycle = new boolean[]{false, false, false, false};
        p.wideColorCycle = new boolean[12];
        p.narrowOrRandom = new boolean[]{false, false, false, false};
        p.wideOrRandom = new boolean[12];
        return p;
    }

    public static AudioPreset createNothingPurePreset() {
        AudioPreset p = new AudioPreset(PRESET_NOTHING_PURE_ID, "Nothing Phone Pure", true, DeviceModelManager.MODEL_GT_5, "Базовые профили");
        p.fftSize = 1024;
        p.useTukeyWindow = false;
        p.patternIndex = AudioAnalyzer.PATTERN_ALL;
        p.spectrumMode = AudioAnalyzer.SPECTRUM_MODE_NARROW;
        p.studioAnalysisMode = AudioAnalyzer.STUDIO_MODE_FAST;
        p.quickTriggerPreset = AudioAnalyzer.QUICK_PRESET_CLASSIC_SPLIT;
        p.sensitivity = 1.30f;
        p.decayMs = 54;
        p.diagramIntervalMs = 10;
        p.spectrumVisualGain = 1.00f;
        p.enableBandThreshold = true;
        p.enableBluetoothDelay = false;
        p.bluetoothDelayMs = 150;
        p.enableOnset = true;
        p.enableLoudnessGate = true;
        p.loudnessGateThreshold = 0.034f;
        p.enableCentroid = false;
        p.centroidMode = 0;
        p.enableMinHoldTime = true;
        p.minHoldTimeMs = 42;
        p.enableMaxHoldTime = true;
        p.maxHoldTimeMs = 175;
        p.enableFInterp = false;
        p.fInterpSpeed = 14.0f;
        p.enableRandomVariation = false;
        p.randomVariationDepth = 0.08f;
        p.enableLimiter = false;
        p.narrowGains = new float[]{1.02f, 1.06f, 1.04f, 1.08f};
        p.wideGains = new float[]{1.02f, 1.06f, 1.00f, 1.00f, 1.04f, 1.02f, 1.04f, 1.00f, 1.04f, 1.08f, 1.00f, 0.94f};
        p.narrowPatterns = new int[]{
                AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM,
                AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_LEFT_OR_RIGHT
        };
        p.widePatterns = new int[]{
                AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_LEFT_OR_RIGHT, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
        };
        p.narrowThresholds = new float[]{0.86f, 0.72f, 0.66f, 0.58f};
        p.wideThresholds = new float[]{0.92f, 0.74f, 0.78f, 0.72f, 0.66f, 0.68f, 0.68f, 0.70f, 0.62f, 0.58f, 0.66f, 0.72f};
        p.narrowEnabled = new boolean[]{true, true, true, true};
        p.wideEnabled = new boolean[]{false, true, false, false, true, false, false, false, false, true, false, false};
        p.narrowColorCycle = new boolean[]{false, false, false, false};
        p.wideColorCycle = new boolean[12];
        p.narrowOrRandom = new boolean[]{false, false, false, false};
        p.wideOrRandom = new boolean[12];
        return p;
    }

    public static AudioPreset createPhonk808Preset() {
        AudioPreset p = new AudioPreset(PRESET_PHONK_808_ID, "Phonk / 808 Bass", true, DeviceModelManager.MODEL_GT_5, "Базовые профили");
        p.fftSize = 2048;
        p.useTukeyWindow = false;
        p.patternIndex = AudioAnalyzer.PATTERN_ALL;
        p.spectrumMode = AudioAnalyzer.SPECTRUM_MODE_WIDE;
        p.studioAnalysisMode = AudioAnalyzer.STUDIO_MODE_DEEP;
        p.quickTriggerPreset = 0;
        p.sensitivity = 1.30f;
        p.decayMs = 64;
        p.diagramIntervalMs = 10;
        p.spectrumVisualGain = 1.00f;
        p.enableBandThreshold = true;
        p.enableBluetoothDelay = false;
        p.bluetoothDelayMs = 150;
        p.enableOnset = true;
        p.enableLoudnessGate = true;
        p.loudnessGateThreshold = 0.044f;
        p.enableCentroid = false;
        p.centroidMode = 0;
        p.enableMinHoldTime = true;
        p.minHoldTimeMs = 48;
        p.enableMaxHoldTime = true;
        p.maxHoldTimeMs = 205;
        p.enableFInterp = false;
        p.fInterpSpeed = 13.0f;
        p.enableRandomVariation = false;
        p.randomVariationDepth = 0.08f;
        p.enableLimiter = false;
        p.narrowGains = new float[]{1.08f, 1.06f, 1.04f, 1.04f};
        p.wideGains = new float[]{1.10f, 1.08f, 1.02f, 0.96f, 1.04f, 1.08f, 1.06f, 1.00f, 1.02f, 1.08f, 0.96f, 0.90f};
        p.narrowPatterns = new int[]{
                AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_BOTTOM,
                AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_LEFT_OR_RIGHT
        };
        // Phonk 808: 30 Гц 808-дроп -> Все глифы, 60 Гц Бочка -> Низ, 1 кГц Ковбелл -> Верх, 8 кГц Трэп-хэты -> Лево/Право по очереди
        p.widePatterns = new int[]{
                AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_TOP,
                AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_LEFT_OR_RIGHT, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
        };
        p.narrowThresholds = new float[]{0.94f, 0.82f, 0.74f, 0.64f};
        p.wideThresholds = new float[]{0.98f, 0.84f, 0.86f, 0.80f, 0.76f, 0.74f, 0.74f, 0.76f, 0.68f, 0.64f, 0.72f, 0.78f};
        p.narrowEnabled = new boolean[]{true, true, true, true};
        p.wideEnabled = new boolean[]{true, true, false, false, false, true, false, false, false, true, false, false};
        p.narrowColorCycle = new boolean[]{false, false, false, false};
        p.wideColorCycle = new boolean[12];
        p.narrowOrRandom = new boolean[]{false, false, false, false};
        p.wideOrRandom = new boolean[12];
        return p;
    }

    public static AudioPreset createRockDrumsPreset() {
        AudioPreset p = new AudioPreset(PRESET_ROCK_DRUMS_ID, "Rock / Drums", true, DeviceModelManager.MODEL_GT_5, "Базовые профили");
        p.fftSize = 2048;
        p.useTukeyWindow = false;
        p.patternIndex = AudioAnalyzer.PATTERN_TOP_BOTTOM;
        p.spectrumMode = AudioAnalyzer.SPECTRUM_MODE_WIDE;
        p.studioAnalysisMode = AudioAnalyzer.STUDIO_MODE_DEEP;
        p.quickTriggerPreset = AudioAnalyzer.QUICK_PRESET_CLASSIC_SPLIT;
        p.sensitivity = 1.30f;
        p.decayMs = 60;
        p.diagramIntervalMs = 10;
        p.spectrumVisualGain = 1.00f;
        p.enableBandThreshold = true;
        p.enableBluetoothDelay = false;
        p.bluetoothDelayMs = 150;
        p.enableOnset = true;
        p.enableLoudnessGate = true;
        p.loudnessGateThreshold = 0.036f;
        p.enableCentroid = false;
        p.centroidMode = 0;
        p.enableMinHoldTime = true;
        p.minHoldTimeMs = 44;
        p.enableMaxHoldTime = true;
        p.maxHoldTimeMs = 190;
        p.enableFInterp = false;
        p.fInterpSpeed = 13.0f;
        p.enableRandomVariation = false;
        p.randomVariationDepth = 0.08f;
        p.enableLimiter = false;
        p.narrowGains = new float[]{0.98f, 1.06f, 1.06f, 1.04f};
        p.wideGains = new float[]{0.98f, 1.08f, 1.04f, 1.02f, 1.08f, 1.04f, 1.06f, 1.02f, 1.02f, 1.06f, 1.02f, 0.94f};
        p.narrowPatterns = new int[]{
                AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM,
                AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_LEFT_OR_RIGHT
        };
        // Rock Drums: 60 Гц Бочка -> Низ, 500 Гц Малый барабан -> Верх, 8 кГц Тарелки -> Лево/Право по очереди
        p.widePatterns = new int[]{
                AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_LEFT_OR_RIGHT, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
        };
        p.narrowThresholds = new float[]{0.86f, 0.74f, 0.68f, 0.62f};
        p.wideThresholds = new float[]{0.92f, 0.74f, 0.78f, 0.74f, 0.68f, 0.70f, 0.72f, 0.74f, 0.66f, 0.62f, 0.68f, 0.74f};
        p.narrowEnabled = new boolean[]{true, true, true, true};
        p.wideEnabled = new boolean[]{false, true, false, false, true, false, false, false, false, true, false, false};
        p.narrowColorCycle = new boolean[]{false, false, false, false};
        p.wideColorCycle = new boolean[12];
        p.narrowOrRandom = new boolean[]{false, false, false, false};
        p.wideOrRandom = new boolean[12];
        return p;
    }

    public static AudioPreset createEdmClubPreset() {
        AudioPreset p = new AudioPreset(PRESET_EDM_CLUB_ID, "EDM / Club", true, DeviceModelManager.MODEL_GT_5, "Базовые профили");
        p.fftSize = 1024;
        p.useTukeyWindow = false;
        p.patternIndex = AudioAnalyzer.PATTERN_ALL;
        p.spectrumMode = AudioAnalyzer.SPECTRUM_MODE_NARROW;
        p.studioAnalysisMode = AudioAnalyzer.STUDIO_MODE_FAST;
        p.quickTriggerPreset = AudioAnalyzer.QUICK_PRESET_CLUB_DRIVE;
        p.sensitivity = 1.30f;
        p.decayMs = 52;
        p.diagramIntervalMs = 8;
        p.spectrumVisualGain = 1.00f;
        p.enableBandThreshold = true;
        p.enableBluetoothDelay = false;
        p.bluetoothDelayMs = 150;
        p.enableOnset = true;
        p.enableLoudnessGate = true;
        p.loudnessGateThreshold = 0.042f;
        p.enableCentroid = false;
        p.centroidMode = 0;
        p.enableMinHoldTime = true;
        p.minHoldTimeMs = 40;
        p.enableMaxHoldTime = true;
        p.maxHoldTimeMs = 168;
        p.enableFInterp = false;
        p.fInterpSpeed = 15.0f;
        p.enableRandomVariation = false;
        p.randomVariationDepth = 0.08f;
        p.enableLimiter = false;
        p.narrowGains = new float[]{1.04f, 1.06f, 1.04f, 1.06f};
        p.wideGains = new float[]{1.06f, 1.08f, 1.02f, 1.00f, 1.04f, 1.04f, 1.06f, 1.02f, 1.06f, 1.08f, 1.00f, 0.94f};
        p.narrowPatterns = new int[]{
                AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_BOTTOM,
                AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_LEFT_OR_RIGHT
        };
        p.widePatterns = new int[]{
                AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_LEFT_OR_RIGHT, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
        };
        p.narrowThresholds = new float[]{0.94f, 0.78f, 0.72f, 0.62f};
        p.wideThresholds = new float[]{0.98f, 0.80f, 0.84f, 0.78f, 0.74f, 0.74f, 0.72f, 0.74f, 0.66f, 0.62f, 0.70f, 0.76f};
        p.narrowEnabled = new boolean[]{true, true, true, true};
        p.wideEnabled = new boolean[]{true, true, false, false, false, false, true, false, false, true, false, false};
        p.narrowColorCycle = new boolean[]{false, true, false, true};
        p.wideColorCycle = new boolean[]{false, false, false, false, false, false, true, false, false, true, false, false};
        p.narrowOrRandom = new boolean[]{false, false, false, false};
        p.wideOrRandom = new boolean[12];
        return p;
    }

    public static AudioPreset createNeo5BassSnarePreset() {
        AudioPreset p = new AudioPreset(PRESET_NEO5_BASS_SNARE_ID, "Бас + Смена на Снейр", true, DeviceModelManager.MODEL_GT_NEO_5, "Базовые профили");
        p.fftSize = 1024;
        p.useTukeyWindow = false;
        p.patternIndex = AudioAnalyzer.PATTERN_ALL;
        p.spectrumMode = AudioAnalyzer.SPECTRUM_MODE_NARROW;
        p.studioAnalysisMode = AudioAnalyzer.STUDIO_MODE_FAST;
        p.quickTriggerPreset = 0;
        p.sensitivity = 1.30f;
        p.decayMs = 56;
        p.diagramIntervalMs = 10;
        p.spectrumVisualGain = 1.00f;
        p.enableBandThreshold = true;
        p.enableBluetoothDelay = false;
        p.bluetoothDelayMs = 150;
        p.enableOnset = true;
        p.enableLoudnessGate = true;
        p.loudnessGateThreshold = 0.038f;
        p.enableCentroid = false;
        p.centroidMode = 0;
        p.enableMinHoldTime = true;
        p.minHoldTimeMs = 46;
        p.enableMaxHoldTime = true;
        p.maxHoldTimeMs = 185;
        p.enableFInterp = false;
        p.fInterpSpeed = 12.0f;
        p.enableRandomVariation = false;
        p.randomVariationDepth = 0.08f;
        p.enableLimiter = false;
        p.narrowGains = new float[]{1.04f, 1.06f, 1.04f, 1.00f};
        p.wideGains = new float[]{1.06f, 1.06f, 1.02f, 1.00f, 1.06f, 1.02f, 1.04f, 1.00f, 1.00f, 1.02f, 0.96f, 0.90f};
        p.narrowThresholds = new float[]{0.86f, 0.74f, 0.68f, 0.66f};
        p.wideThresholds = new float[]{0.92f, 0.76f, 0.80f, 0.76f, 0.68f, 0.72f, 0.72f, 0.74f, 0.68f, 0.66f, 0.72f, 0.78f};
        p.narrowPatterns = new int[]{AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF};
        p.widePatterns = new int[]{
                AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
        };
        p.narrowEnabled = new boolean[]{true, true, true, false};
        p.wideEnabled = new boolean[]{true, true, false, false, true, false, false, false, false, false, false, false};
        p.narrowColorCycle = new boolean[]{false, false, true, false};
        p.wideColorCycle = new boolean[]{false, false, false, false, true, false, false, false, false, false, false, false};
        p.narrowOrRandom = new boolean[]{false, false, false, false};
        p.wideOrRandom = new boolean[12];
        return p;
    }

    public static AudioPreset createNeo5BassHihatPreset() {
        AudioPreset p = new AudioPreset(PRESET_NEO5_BASS_HIHAT_ID, "Бас + Смена на Хэты", true, DeviceModelManager.MODEL_GT_NEO_5, "Базовые профили");
        p.fftSize = 1024;
        p.useTukeyWindow = false;
        p.patternIndex = AudioAnalyzer.PATTERN_ALL;
        p.spectrumMode = AudioAnalyzer.SPECTRUM_MODE_NARROW;
        p.studioAnalysisMode = AudioAnalyzer.STUDIO_MODE_FAST;
        p.quickTriggerPreset = 0;
        p.sensitivity = 1.30f;
        p.decayMs = 52;
        p.diagramIntervalMs = 10;
        p.spectrumVisualGain = 1.00f;
        p.enableBandThreshold = true;
        p.enableBluetoothDelay = false;
        p.bluetoothDelayMs = 150;
        p.enableOnset = true;
        p.enableLoudnessGate = true;
        p.loudnessGateThreshold = 0.036f;
        p.enableCentroid = false;
        p.centroidMode = 0;
        p.enableMinHoldTime = true;
        p.minHoldTimeMs = 42;
        p.enableMaxHoldTime = true;
        p.maxHoldTimeMs = 175;
        p.enableFInterp = false;
        p.fInterpSpeed = 14.0f;
        p.enableRandomVariation = false;
        p.randomVariationDepth = 0.08f;
        p.enableLimiter = false;
        p.narrowGains = new float[]{1.04f, 1.06f, 1.02f, 1.08f};
        p.wideGains = new float[]{1.04f, 1.06f, 1.02f, 1.00f, 1.02f, 1.00f, 1.02f, 1.02f, 1.06f, 1.08f, 1.00f, 0.94f};
        p.narrowThresholds = new float[]{0.86f, 0.74f, 0.72f, 0.60f};
        p.wideThresholds = new float[]{0.92f, 0.76f, 0.80f, 0.76f, 0.72f, 0.74f, 0.74f, 0.74f, 0.64f, 0.60f, 0.68f, 0.74f};
        p.narrowPatterns = new int[]{AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_COLOR_CYCLE};
        p.widePatterns = new int[]{
                AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
        };
        p.narrowEnabled = new boolean[]{true, true, true, true};
        p.wideEnabled = new boolean[]{true, true, false, false, true, false, false, false, false, true, false, false};
        p.narrowColorCycle = new boolean[]{false, false, false, true};
        p.wideColorCycle = new boolean[]{false, false, false, false, false, false, false, false, false, true, false, false};
        p.narrowOrRandom = new boolean[]{false, false, false, false};
        p.wideOrRandom = new boolean[12];
        return p;
    }

    public static AudioPreset createNeo5FullDrivePreset() {
        AudioPreset p = new AudioPreset(PRESET_NEO5_FULL_DRIVE_ID, "Полный драйв", true, DeviceModelManager.MODEL_GT_NEO_5, "Базовые профили");
        p.fftSize = 2048;
        p.useTukeyWindow = false;
        p.patternIndex = AudioAnalyzer.PATTERN_ALL;
        p.spectrumMode = AudioAnalyzer.SPECTRUM_MODE_WIDE;
        p.studioAnalysisMode = AudioAnalyzer.STUDIO_MODE_DEEP;
        p.quickTriggerPreset = 0;
        p.sensitivity = 1.30f;
        p.decayMs = 58;
        p.diagramIntervalMs = 8;
        p.spectrumVisualGain = 1.00f;
        p.enableBandThreshold = true;
        p.enableBluetoothDelay = false;
        p.bluetoothDelayMs = 150;
        p.enableOnset = true;
        p.enableLimiter = false;
        p.enableLoudnessGate = true;
        p.loudnessGateThreshold = 0.040f;
        p.enableCentroid = false;
        p.centroidMode = 0;
        p.enableMinHoldTime = true;
        p.minHoldTimeMs = 44;
        p.enableMaxHoldTime = true;
        p.maxHoldTimeMs = 185;
        p.enableFInterp = false;
        p.fInterpSpeed = 15.0f;
        p.enableRandomVariation = false;
        p.randomVariationDepth = 0.08f;
        p.narrowGains = new float[]{1.04f, 1.08f, 1.04f, 1.06f};
        p.wideGains = new float[]{1.06f, 1.08f, 1.02f, 1.00f, 1.06f, 1.04f, 1.06f, 1.02f, 1.04f, 1.06f, 1.00f, 0.94f};
        p.narrowThresholds = new float[]{0.88f, 0.76f, 0.70f, 0.62f};
        p.wideThresholds = new float[]{0.94f, 0.78f, 0.82f, 0.76f, 0.70f, 0.72f, 0.70f, 0.74f, 0.66f, 0.62f, 0.70f, 0.76f};
        p.narrowPatterns = new int[]{AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE};
        p.widePatterns = new int[]{
                AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
        };
        p.narrowEnabled = new boolean[]{true, true, true, true};
        p.wideEnabled = new boolean[]{true, true, false, false, true, false, false, false, false, true, false, false};
        p.narrowColorCycle = new boolean[]{false, false, true, true};
        p.wideColorCycle = new boolean[]{false, false, false, false, true, false, false, false, false, true, false, false};
        p.narrowOrRandom = new boolean[]{false, false, false, false};
        p.wideOrRandom = new boolean[12];
        return p;
    }

    public static AudioPreset createNeo5NeonChaosPreset() {
        AudioPreset p = new AudioPreset(PRESET_NEO5_NEON_CHAOS_ID, "Неоновый хаос", true, DeviceModelManager.MODEL_GT_NEO_5, "Базовые профили");
        p.fftSize = 1024;
        p.useTukeyWindow = false;
        p.patternIndex = AudioAnalyzer.PATTERN_ALL;
        p.spectrumMode = AudioAnalyzer.SPECTRUM_MODE_NARROW;
        p.studioAnalysisMode = AudioAnalyzer.STUDIO_MODE_FAST;
        p.quickTriggerPreset = 0;
        p.sensitivity = 1.30f;
        p.decayMs = 48;
        p.diagramIntervalMs = 8;
        p.spectrumVisualGain = 1.00f;
        p.enableBandThreshold = true;
        p.enableBluetoothDelay = false;
        p.bluetoothDelayMs = 150;
        p.enableOnset = true;
        p.enableLoudnessGate = true;
        p.loudnessGateThreshold = 0.036f;
        p.enableCentroid = false;
        p.centroidMode = 0;
        p.enableMinHoldTime = true;
        p.minHoldTimeMs = 40;
        p.enableMaxHoldTime = true;
        p.maxHoldTimeMs = 160;
        p.enableFInterp = false;
        p.fInterpSpeed = 16.0f;
        p.enableRandomVariation = false;
        p.randomVariationDepth = 0.10f;
        p.enableLimiter = false;
        p.narrowGains = new float[]{1.06f, 1.08f, 1.06f, 1.08f};
        p.wideGains = new float[]{1.06f, 1.08f, 1.04f, 1.02f, 1.06f, 1.04f, 1.06f, 1.04f, 1.06f, 1.08f, 1.00f, 0.94f};
        p.narrowThresholds = new float[]{0.84f, 0.72f, 0.66f, 0.58f};
        p.wideThresholds = new float[]{0.90f, 0.74f, 0.78f, 0.74f, 0.66f, 0.70f, 0.68f, 0.72f, 0.64f, 0.58f, 0.68f, 0.74f};
        p.narrowPatterns = new int[]{AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE};
        p.widePatterns = new int[]{
                AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
        };
        p.narrowEnabled = new boolean[]{true, true, true, true};
        p.wideEnabled = new boolean[]{true, true, false, false, true, false, true, false, false, true, false, false};
        p.narrowColorCycle = new boolean[]{false, true, true, true};
        p.wideColorCycle = new boolean[]{false, true, false, false, true, false, true, false, false, true, false, false};
        p.narrowOrRandom = new boolean[]{false, false, false, false};
        p.wideOrRandom = new boolean[12];
        return p;
    }

    public static AudioPreset createNeo5MinimalBassPreset() {
        AudioPreset p = new AudioPreset(PRESET_NEO5_MINIMAL_BASS_ID, "Минимал бас", true, DeviceModelManager.MODEL_GT_NEO_5, "Базовые профили");
        p.fftSize = 2048;
        p.useTukeyWindow = false;
        p.patternIndex = AudioAnalyzer.PATTERN_ALL;
        p.spectrumMode = AudioAnalyzer.SPECTRUM_MODE_WIDE;
        p.studioAnalysisMode = AudioAnalyzer.STUDIO_MODE_DEEP;
        p.quickTriggerPreset = 0;
        p.sensitivity = 1.30f;
        p.decayMs = 76;
        p.diagramIntervalMs = 10;
        p.spectrumVisualGain = 1.00f;
        p.enableBandThreshold = true;
        p.enableBluetoothDelay = false;
        p.bluetoothDelayMs = 150;
        p.enableOnset = true;
        p.enableLoudnessGate = true;
        p.loudnessGateThreshold = 0.044f;
        p.enableCentroid = false;
        p.centroidMode = 0;
        p.enableMinHoldTime = true;
        p.minHoldTimeMs = 52;
        p.enableMaxHoldTime = true;
        p.maxHoldTimeMs = 225;
        p.enableFInterp = false;
        p.fInterpSpeed = 11.0f;
        p.enableRandomVariation = false;
        p.randomVariationDepth = 0.08f;
        p.enableLimiter = false;
        p.narrowGains = new float[]{1.08f, 1.08f, 1.00f, 1.00f};
        p.wideGains = new float[]{1.10f, 1.08f, 1.02f, 0.98f, 0.94f, 0.92f, 0.92f, 0.92f, 0.90f, 0.90f, 0.88f, 0.85f};
        p.narrowThresholds = new float[]{0.86f, 0.76f, 0.80f, 0.80f};
        p.wideThresholds = new float[]{0.88f, 0.76f, 0.82f, 0.82f, 0.82f, 0.82f, 0.82f, 0.82f, 0.80f, 0.80f, 0.82f, 0.84f};
        p.narrowPatterns = new int[]{AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF};
        p.widePatterns = new int[]{
                AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
        };
        p.narrowEnabled = new boolean[]{true, true, false, false};
        p.wideEnabled = new boolean[]{true, true, false, false, false, false, false, false, false, false, false, false};
        p.narrowColorCycle = new boolean[]{false, false, false, false};
        p.wideColorCycle = new boolean[12];
        p.narrowOrRandom = new boolean[]{false, false, false, false};
        p.wideOrRandom = new boolean[12];
        return p;
    }

    public static List<AudioPreset> getBuiltInPresets(int deviceModel) {
        List<AudioPreset> list = new ArrayList<>();
        if (deviceModel == DeviceModelManager.MODEL_GT_NEO_5) {
            list.add(createNeo5BassSnarePreset());
            list.add(createNeo5BassHihatPreset());
            list.add(createNeo5FullDrivePreset());
            list.add(createNeo5NeonChaosPreset());
            list.add(createNeo5MinimalBassPreset());
        } else {
            list.add(createStandartPreset());
            list.add(createStudioProPreset());
            list.add(createNothingPurePreset());
            list.add(createPhonk808Preset());
            list.add(createRockDrumsPreset());
            list.add(createEdmClubPreset());
        }
        list.addAll(GenrePresetCatalog.getPresetsForModel(deviceModel));
        return list;
    }

    public static List<AudioPreset> getAllPresets(Context context) {
        int model = (context != null) ? DeviceModelManager.getDeviceModel(context) : DeviceModelManager.MODEL_GT_5;
        return getAllPresets(context, model);
    }

    public static List<AudioPreset> getAllPresets(Context context, int deviceModel) {
        List<AudioPreset> list = new ArrayList<>(getBuiltInPresets(deviceModel));
        list.addAll(getUserPresets(context, deviceModel));
        return list;
    }

    public static List<AudioPreset> getUserPresets(Context context, int deviceModel) {
        List<AudioPreset> userList = new ArrayList<>();
        if (context == null) return userList;
        for (AudioPreset p : getUserPresets(context)) {
            if (p.deviceModel == deviceModel) {
                userList.add(p);
            }
        }
        return userList;
    }

    public static AudioPreset getPresetById(Context context, String id) {
        if (id == null) {
            boolean isNeo5 = (context != null) && DeviceModelManager.isGtNeo5(context);
            return isNeo5 ? createNeo5BassSnarePreset() : createStandartPreset();
        }
        if ("ue5_blueprint".equals(id)) return createStandartPreset();

        if (PRESET_NEO5_BASS_SNARE_ID.equals(id)) return createNeo5BassSnarePreset();
        if (PRESET_NEO5_BASS_HIHAT_ID.equals(id)) return createNeo5BassHihatPreset();
        if (PRESET_NEO5_FULL_DRIVE_ID.equals(id)) return createNeo5FullDrivePreset();
        if (PRESET_NEO5_NEON_CHAOS_ID.equals(id)) return createNeo5NeonChaosPreset();
        if (PRESET_NEO5_MINIMAL_BASS_ID.equals(id)) return createNeo5MinimalBassPreset();

        if (PRESET_STANDART_ID.equals(id)) return createStandartPreset();
        if (PRESET_STUDIO_PRO_ID.equals(id)) return createStudioProPreset();
        if (PRESET_NOTHING_PURE_ID.equals(id)) return createNothingPurePreset();
        if (PRESET_PHONK_808_ID.equals(id)) return createPhonk808Preset();
        if (PRESET_ROCK_DRUMS_ID.equals(id)) return createRockDrumsPreset();
        if (PRESET_EDM_CLUB_ID.equals(id)) return createEdmClubPreset();

        AudioPreset catPreset = GenrePresetCatalog.getPresetById(id);
        if (catPreset != null) return catPreset;

        for (AudioPreset p : getUserPresets(context)) {
            if (id.equals(p.id)) return p;
        }

        boolean isNeo5 = (context != null) && DeviceModelManager.isGtNeo5(context);
        return isNeo5 ? createNeo5BassSnarePreset() : createStandartPreset();
    }

    public static void saveUserPreset(Context context, AudioPreset newPreset) {
        if (newPreset == null || context == null) return;
        newPreset.isBuiltIn = false;
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        List<AudioPreset> userList = getUserPresets(context);

        boolean found = false;
        for (int i = 0; i < userList.size(); i++) {
            if (userList.get(i).id.equals(newPreset.id)) {
                userList.set(i, newPreset);
                found = true;
                break;
            }
        }
        if (!found) {
            userList.add(newPreset);
        }

        JSONArray arr = new JSONArray();
        for (AudioPreset p : userList) {
            arr.put(p.toJson());
        }
        prefs.edit().putString(KEY_USER_PRESETS, arr.toString()).apply();
    }

    public static void deleteUserPreset(Context context, String id) {
        if (id == null || context == null) return;
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        List<AudioPreset> userList = getUserPresets(context);
        for (int i = userList.size() - 1; i >= 0; i--) {
            if (id.equals(userList.get(i).id)) {
                userList.remove(i);
            }
        }

        JSONArray arr = new JSONArray();
        for (AudioPreset p : userList) {
            arr.put(p.toJson());
        }
        prefs.edit().putString(KEY_USER_PRESETS, arr.toString()).apply();
    }

    public static List<AudioPreset> getUserPresets(Context context) {
        List<AudioPreset> userList = new ArrayList<>();
        if (context == null) return userList;
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_USER_PRESETS, null);
        if (json != null && !json.isEmpty()) {
            try {
                JSONArray arr = new JSONArray(json);
                for (int i = 0; i < arr.length(); i++) {
                    userList.add(AudioPreset.fromJson(arr.getJSONObject(i)));
                }
            } catch (Throwable ignored) {}
        }
        return userList;
    }

    public static String getActivePresetId(Context context) {
        if (context == null) return PRESET_STANDART_ID;
        int model = DeviceModelManager.getDeviceModel(context);
        return getActivePresetId(context, model);
    }

    public static String getActivePresetId(Context context, int deviceModel) {
        if (context == null) return (deviceModel == DeviceModelManager.MODEL_GT_NEO_5) ? PRESET_NEO5_BASS_SNARE_ID : PRESET_STANDART_ID;
        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        if (deviceModel == DeviceModelManager.MODEL_GT_NEO_5) {
            return sp.getString(KEY_ACTIVE_PRESET_ID_NEO5, PRESET_NEO5_BASS_SNARE_ID);
        } else {
            String id = sp.getString(KEY_ACTIVE_PRESET_ID_GT5, null);
            if (id == null) {
                id = sp.getString(KEY_ACTIVE_PRESET_ID, PRESET_STANDART_ID);
            }
            if ("ue5_blueprint".equals(id)) {
                id = PRESET_STANDART_ID;
            }
            return id;
        }
    }

    public static void setActivePresetId(Context context, String id) {
        if (context == null || id == null) return;
        int model = DeviceModelManager.getDeviceModel(context);
        if (id.startsWith("neo5_")) {
            model = DeviceModelManager.MODEL_GT_NEO_5;
        } else {
            AudioPreset p = getPresetById(context, id);
            if (p != null) {
                model = p.deviceModel;
            }
        }
        setActivePresetId(context, id, model);
    }

    public static void setActivePresetId(Context context, String id, int deviceModel) {
        if (context == null) return;
        SharedPreferences.Editor ed = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit();
        if (deviceModel == DeviceModelManager.MODEL_GT_NEO_5) {
            ed.putString(KEY_ACTIVE_PRESET_ID_NEO5, id);
        } else {
            ed.putString(KEY_ACTIVE_PRESET_ID_GT5, id);
            ed.putString(KEY_ACTIVE_PRESET_ID, id);
        }
        ed.apply();
    }

    public static boolean isFavorite(Context context, String id) {
        if (context == null || id == null) return false;
        return getFavoritePresetIds(context).contains(id);
    }

    public static boolean toggleFavorite(Context context, String id) {
        if (context == null || id == null) return false;
        Set<String> set = new HashSet<>(getFavoritePresetIds(context));
        boolean added;
        if (set.contains(id)) {
            set.remove(id);
            added = false;
        } else {
            set.add(id);
            added = true;
        }
        saveFavorites(context, set);
        return added;
    }

    public static Set<String> getFavoritePresetIds(Context context) {
        Set<String> set = new HashSet<>();
        if (context == null) return set;
        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String json = sp.getString(KEY_FAVORITE_PRESET_IDS, null);
        if (json != null && !json.isEmpty()) {
            try {
                JSONArray arr = new JSONArray(json);
                for (int i = 0; i < arr.length(); i++) {
                    set.add(arr.getString(i));
                }
            } catch (Throwable ignored) {}
        }
        return set;
    }

    private static void saveFavorites(Context context, Set<String> set) {
        if (context == null) return;
        JSONArray arr = new JSONArray();
        if (set != null) {
            for (String s : set) {
                arr.put(s);
            }
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putString(KEY_FAVORITE_PRESET_IDS, arr.toString()).apply();
    }

    public static String exportPresetToJson(AudioPreset preset) {
        if (preset == null) return "";
        try {
            return preset.toJson().toString(2);
        } catch (Throwable t) {
            return preset.toJson().toString();
        }
    }

    public static AudioPreset importPresetFromJson(Context context, String jsonStr) {
        if (jsonStr == null || jsonStr.trim().isEmpty() || context == null) return null;
        try {
            JSONObject obj = new JSONObject(jsonStr.trim());
            AudioPreset p = AudioPreset.fromJson(obj);
            p.id = "user_" + System.currentTimeMillis();
            p.isBuiltIn = false;
            if (p.name == null || p.name.trim().isEmpty()) {
                p.name = "Импорт №" + (getUserPresets(context).size() + 1);
            }
            saveUserPreset(context, p);
            setActivePresetId(context, p.id);
            return p;
        } catch (Throwable t) {
            return null;
        }
    }
}
