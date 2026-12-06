package com.antigravity.pulselight;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GenrePresetCatalog {

    private static List<AudioPreset> sGt5Presets = null;
    private static List<AudioPreset> sGtNeo5Presets = null;
    private static Map<String, AudioPreset> sPresetMap = null;

    public static final List<String> ALL_SUBGENRES = Collections.unmodifiableList(Arrays.asList(
            "Testing",
            "House",
            "Techno",
            "Drum and Bass",
            "Dubstep и Bass",
            "Trance",
            "Hard Dance",
            "Synthwave",
            "Ambient",
            "Trap",
            "Phonk",
            "Boom Bap",
            "R&B и Соул",
            "Hard Rock",
            "Punk Rock",
            "Grunge",
            "Progressive Rock",
            "Heavy Metal",
            "Extreme Metal",
            "Metalcore",
            "Dance Pop",
            "K-Pop",
            "Jazz",
            "Blues",
            "Funk и Disco",
            "Reggae и Dub",
            "Reggaeton и Латина",
            "Симфоническая классика",
            "Неоклассика и Саундтреки",
            "Фолк и Кантри",
            "Мировая этника и Афробит"
    ));

    public static synchronized List<AudioPreset> getPresetsForModel(int deviceModel) {
        ensureCatalog();
        return (deviceModel == DeviceModelManager.MODEL_GT_NEO_5) ? sGtNeo5Presets : sGt5Presets;
    }

    public static synchronized AudioPreset getPresetById(String id) {
        if (id == null) return null;
        ensureCatalog();
        return sPresetMap.get(id);
    }

    public static List<String> getAllSubgenres() {
        return ALL_SUBGENRES;
    }

    private static synchronized void ensureCatalog() {
        if (sGt5Presets != null && sGtNeo5Presets != null && sPresetMap != null) {
            return;
        }

        sGt5Presets = new ArrayList<>(250);
        sGtNeo5Presets = new ArrayList<>(250);
        sPresetMap = new HashMap<>(600);

        buildModelCatalog(sGt5Presets, DeviceModelManager.MODEL_GT_5);
        buildModelCatalog(sGtNeo5Presets, DeviceModelManager.MODEL_GT_NEO_5);

        for (AudioPreset p : sGt5Presets) {
            sPresetMap.put(p.id, p);
        }
        for (AudioPreset p : sGtNeo5Presets) {
            sPresetMap.put(p.id, p);
        }
    }

    private static void buildModelCatalog(List<AudioPreset> list, int model) {
        // 0. Testing section (12 presets based on reference tracks)
        buildTestingCatalog(list, model);

        // 1. Electronic - Base 5 presets per subgenre
        addSubgenre(list, model, "House", "house",
                "House: Deep Tech", "House: Electro Groove", "House: Progressive",
                1.40f, 70, 1.35f, 1.40f, 1.25f, 1.00f, true);

        addSubgenre(list, model, "Techno", "techno",
                "Techno: Peak Time", "Techno: Dark Industrial", "Techno: Acid Drive",
                1.48f, 50, 1.45f, 1.50f, 1.20f, 1.15f, true);

        addSubgenre(list, model, "Drum and Bass", "dnb",
                "DnB: Liquid Funk", "DnB: Neurofunk Drive", "DnB: Jungle Breakbeat",
                1.45f, 45, 1.50f, 1.40f, 1.45f, 1.10f, true);

        buildBaseDubstepCatalog(list, model);

        addSubgenre(list, model, "Trance", "trance",
                "Trance: Uplifting Euphoria", "Trance: Psytrance Pulse", "Trance: Progressive Flow",
                1.42f, 75, 1.30f, 1.45f, 1.25f, 1.25f, true);

        addSubgenre(list, model, "Hard Dance", "hard_dance",
                "Hardstyle: Rawstyle Kick", "Hardstyle: Euphoric Melodic", "Hardcore: Fast Gabber",
                1.50f, 45, 1.40f, 1.60f, 1.25f, 1.10f, true);

        addSubgenre(list, model, "Synthwave", "synthwave",
                "Synthwave: Neon Retrowave", "Synthwave: Darksynth Outrun", "Synthwave: 80s Dream",
                1.40f, 85, 1.35f, 1.30f, 1.30f, 1.20f, false);

        addSubgenre(list, model, "Ambient", "ambient",
                "Ambient: Deep Space Drone", "Ambient: Chillout Lounge", "Ambient: IDM Micro-Pulse",
                1.30f, 140, 1.20f, 1.10f, 1.35f, 1.30f, false);

        // 1.1 Electronic - Additional High-Quality Deep 12-Band Wide Spectrum Presets
        buildDeepElectronicCatalog(list, model);

        // 2. Hip-Hop & Urban (4 subgenres)
        addSubgenre(list, model, "Trap", "trap",
                "Trap: Heavy 808 Sub", "Trap: Dark Drill Sliding", "Trap: Melodic Plugg",
                1.45f, 75, 2.00f, 1.50f, 1.35f, 1.15f, false);

        addSubgenre(list, model, "Phonk", "phonk",
                "Phonk: Drift Cowbell", "Phonk: Wave Ethereal", "Phonk: Brazilian Bass",
                1.48f, 70, 1.85f, 1.45f, 1.40f, 1.25f, true);

        addSubgenre(list, model, "Boom Bap", "boombap",
                "Boom Bap: 90s Golden Era", "Boom Bap: Vinyl Jazz Rap", "Boom Bap: Underground Punch",
                1.38f, 80, 1.30f, 1.40f, 1.45f, 0.95f, false);

        addSubgenre(list, model, "R&B и Соул", "rnb",
                "R&B: Contemporary Smooth", "R&B: Trap Soul Mood", "R&B: Neo-Soul Warmth",
                1.36f, 95, 1.40f, 1.30f, 1.35f, 1.15f, false);

        // 3. Rock & Alternative (4 subgenres)
        addSubgenre(list, model, "Hard Rock", "hard_rock",
                "Rock: Classic Stadium", "Rock: Blues Rock Drive", "Rock: Garage Riff",
                1.42f, 70, 1.25f, 1.40f, 1.40f, 1.10f, true);

        addSubgenre(list, model, "Punk Rock", "punk",
                "Punk: Fast Skate Punk", "Punk: Pop-Punk Energy", "Punk: Post-Punk Wave",
                1.45f, 50, 1.20f, 1.45f, 1.45f, 1.15f, true);

        addSubgenre(list, model, "Grunge", "grunge",
                "Grunge: 90s Seattle Sound", "Grunge: Loud-Quiet Dynamics", "Grunge: Sludge Alternative",
                1.40f, 75, 1.35f, 1.35f, 1.35f, 1.05f, false);

        addSubgenre(list, model, "Progressive Rock", "prog_rock",
                "Prog Rock: Complex Time", "Post-Rock: Cinematic Build", "Shoegaze: Wall of Sound",
                1.38f, 90, 1.30f, 1.30f, 1.35f, 1.25f, false);

        // 4. Metal & Extreme (3 subgenres)
        addSubgenre(list, model, "Heavy Metal", "heavy_metal",
                "Metal: Classic Heavy", "Metal: Power Gallop", "Metal: Speed Thrash",
                1.45f, 55, 1.25f, 1.50f, 1.40f, 1.15f, true);

        addSubgenre(list, model, "Extreme Metal", "extreme_metal",
                "Death Metal: Blastbeat Assault", "Black Metal: Tremolo Fury", "Grindcore: Micro-Burst",
                1.48f, 40, 1.20f, 1.55f, 1.45f, 1.10f, true);

        addSubgenre(list, model, "Metalcore", "metalcore",
                "Metalcore: Heavy Breakdown", "Deathcore: Sub-Drop Slam", "Djent: Poly-Rhythmic Chug",
                1.48f, 60, 1.70f, 1.50f, 1.45f, 1.10f, true);

        // 5. Pop (2 subgenres)
        addSubgenre(list, model, "Dance Pop", "dance_pop",
                "Pop: Modern Radio Hit", "Pop: Europop Energy", "Pop: Electropop Sparkle",
                1.42f, 70, 1.35f, 1.40f, 1.30f, 1.15f, true);

        addSubgenre(list, model, "K-Pop", "kpop",
                "K-Pop: Dynamic Dance Drop", "K-Pop: Hyper Pop Spark", "K-Pop: Vocal Chorus Climax",
                1.48f, 65, 1.40f, 1.45f, 1.35f, 1.25f, true);

        // 6. Jazz, Blues & Funk (3 subgenres)
        addSubgenre(list, model, "Jazz", "jazz",
                "Jazz: Swing Ride Cymbal", "Jazz: Bebop Fast Walk", "Jazz: Smooth Fusion Night",
                1.36f, 85, 1.30f, 1.25f, 1.35f, 1.30f, false);

        addSubgenre(list, model, "Blues", "blues",
                "Blues: Delta Acoustic Slide", "Blues: Chicago Electric Solo", "Blues: Texas Shuffle",
                1.38f, 80, 1.25f, 1.30f, 1.40f, 1.15f, false);

        addSubgenre(list, model, "Funk и Disco", "funk_disco",
                "Funk: Slap Bass Groove", "Disco: Studio 70s Beat", "Nu-Disco: Modern French Touch",
                1.44f, 65, 1.30f, 1.45f, 1.45f, 1.15f, true);

        // 7. Latin & Reggae (2 subgenres)
        addSubgenre(list, model, "Reggae и Dub", "reggae_dub",
                "Reggae: Roots One Drop", "Dub: Deep Echo Sub", "Dancehall: Tropical Riddim",
                1.40f, 95, 1.70f, 1.35f, 1.35f, 1.05f, false);

        addSubgenre(list, model, "Reggaeton и Латина", "reggaeton",
                "Reggaeton: Classic Dembow", "Salsa: Afro-Cuban Brass", "Bachata: Syncopated Romance",
                1.46f, 65, 1.40f, 1.45f, 1.40f, 1.20f, true);

        // 8. Classical (2 subgenres)
        addSubgenre(list, model, "Симфоническая классика", "classic_sym",
                "Классика: Симфоническое Tutti", "Классика: Драматическое Скерцо", "Классика: Барочный Кончерто",
                1.35f, 110, 1.30f, 1.25f, 1.35f, 1.35f, false);

        addSubgenre(list, model, "Неоклассика и Саундтреки", "neoclassic",
                "Неоклассика: Интроспективное Пианино", "Неоклассика: Кинематографический Саундтрек", "Неоклассика: Эпический Трейлер",
                1.38f, 115, 1.45f, 1.30f, 1.40f, 1.30f, false);

        // 9. Folk & Ethnic (2 subgenres)
        addSubgenre(list, model, "Фолк и Кантри", "folk_country",
                "Фолк: Акустический Фингерстайл", "Кантри: Блюграсс Банджо", "Кельтский фолк: Быстрая Джига",
                1.38f, 75, 1.25f, 1.30f, 1.40f, 1.25f, true);

        addSubgenre(list, model, "Мировая этника и Афробит", "ethnic_afro",
                "Афробит: Полиритмический Грув", "Этника: Барабаны Джембе и Токи", "Фламенко: Пальмас и Испанская Гитара",
                1.45f, 60, 1.40f, 1.45f, 1.45f, 1.25f, true);
    }

    private static void buildBaseDubstepCatalog(List<AudioPreset> list, int model) {
        // 1. Dubstep: Heavy Brostep (Deep 12-band: 30Hz drop + 60Hz kick + 500Hz cracking snare + 8kHz hats)
        addTunedDubstepWidePreset(list, model, "dubstep_style1", "Dubstep: Heavy Brostep",
                true, 1.30f, 56, 0.044f, 44, 190, false, 14.0f, false, 0.08f, false,
                new float[]{1.08f, 1.08f, 1.00f, 0.98f, 1.06f, 1.02f, 1.04f, 1.00f, 1.02f, 1.06f, 0.96f, 0.90f},
                new float[]{1.00f, 0.84f, 0.86f, 0.80f, 0.74f, 0.76f, 0.74f, 0.76f, 0.68f, 0.64f, 0.72f, 0.78f},
                new boolean[]{true, true, false, false, true, false, false, false, false, true, false, false},
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_LEFT_OR_RIGHT, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[12],
                new int[]{
                        AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[]{true, false, false, false, true, false, false, false, false, true, false, false}
        );

        // 2. Dubstep: Deep Riddim (Deep 12-band: hypnotic quarter-note left/right chop ping-pong + kick + snare)
        addTunedDubstepWidePreset(list, model, "dubstep_style2", "Dubstep: Deep Riddim",
                true, 1.30f, 48, 0.044f, 40, 160, false, 14.5f, false, 0.08f, false,
                new float[]{1.04f, 1.08f, 1.00f, 1.08f, 1.06f, 1.04f, 1.00f, 0.98f, 1.00f, 1.06f, 0.94f, 0.88f},
                new float[]{0.96f, 0.82f, 0.84f, 0.74f, 0.74f, 0.76f, 0.76f, 0.78f, 0.70f, 0.66f, 0.74f, 0.78f},
                new boolean[]{false, true, false, true, true, false, false, false, false, false, false, false},
                new int[]{
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_LEFT_OR_RIGHT, AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[12],
                new int[]{
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[]{false, false, false, true, true, false, false, false, false, false, false, false}
        );

        // 3. Dubstep: Bass Wobble (Fast 4-band: punchy half-time groove across all 4 non-overlapping zones)
        addTunedDubstepNarrowPreset(list, model, "dubstep_style3", "Dubstep: Bass Wobble",
                AudioAnalyzer.STUDIO_MODE_FAST, true, 1.30f, 62, 0.042f, 46, 200,
                true, 13.0f, false, 0.08f, false,
                new float[]{1.06f, 1.06f, 1.04f, 1.04f},
                new float[]{0.92f, 0.80f, 0.72f, 0.62f},
                new boolean[]{true, true, true, true},
                new int[]{
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM,
                        AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_LEFT_OR_RIGHT
                },
                new boolean[4],
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE
                },
                new boolean[]{false, false, true, true}
        );

        // 4. Dubstep и Bass: Бит-Трекер (Fast 4-band: ultra-strict half-time kick + snare + sub drop sniper)
        addTunedDubstepNarrowPreset(list, model, "dubstep_beat", "Dubstep и Bass: Бит-Трекер",
                AudioAnalyzer.STUDIO_MODE_FAST, true, 1.30f, 46, 0.048f, 38, 150,
                false, 15.0f, false, 0.06f, false,
                new float[]{1.08f, 1.08f, 1.06f, 0.92f},
                new float[]{1.00f, 0.84f, 0.76f, 0.78f},
                new boolean[]{true, true, true, false},
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_BOTTOM,
                        AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[4],
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[]{false, true, true, false}
        );

        // 5. Dubstep и Bass: Мелоди-Трекер (Deep 12-band: continuous vocal & melody level follower, enableOnset=false)
        addTunedDubstepWidePreset(list, model, "dubstep_melody", "Dubstep и Bass: Мелоди-Трекер",
                false, 1.30f, 88, 0.034f, 50, 260, true, 12.0f, false, 0.08f, false,
                new float[]{0.96f, 1.02f, 0.98f, 1.02f, 1.06f, 1.08f, 1.08f, 1.04f, 1.04f, 1.04f, 0.96f, 0.92f},
                new float[]{0.96f, 0.84f, 0.84f, 0.74f, 0.68f, 0.66f, 0.68f, 0.72f, 0.68f, 0.68f, 0.74f, 0.78f},
                new boolean[]{false, true, false, false, true, true, true, false, false, false, false, false},
                new int[]{
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_RIGHT, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[12],
                new int[]{
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[]{false, false, false, false, true, true, true, false, false, false, false, false}
        );
    }

    private static void addTunedDubstepWidePreset(
            List<AudioPreset> list,
            int model,
            String idSuffix,
            String name,
            boolean enableOnset,
            float sens,
            int decayMs,
            float gateThresh,
            int minHoldMs,
            int maxHoldMs,
            boolean fInterp,
            float fInterpSpeed,
            boolean variation,
            float varDepth,
            boolean limiter,
            float[] wide12Gains,
            float[] wide12Thresholds,
            boolean[] wide12Enabled,
            int[] gt5Patterns,
            boolean[] gt5OrRandom,
            int[] neo5Patterns,
            boolean[] neo5ColorCycle
    ) {
        boolean isNeo5 = (model == DeviceModelManager.MODEL_GT_NEO_5);
        String fullId = isNeo5 ? ("neo5_" + idSuffix) : idSuffix;

        AudioPreset p = new AudioPreset(fullId, name, true, model, "Dubstep и Bass");
        p.studioAnalysisMode = AudioAnalyzer.STUDIO_MODE_DEEP;
        p.spectrumMode = AudioAnalyzer.SPECTRUM_MODE_WIDE;
        p.fftSize = 2048;
        p.useTukeyWindow = false;
        p.patternIndex = AudioAnalyzer.PATTERN_ALL;
        p.sensitivity = sens;
        p.decayMs = decayMs;
        p.diagramIntervalMs = 10;
        p.spectrumVisualGain = 1.00f;
        p.enableBandThreshold = true;
        p.enableBluetoothDelay = false;
        p.bluetoothDelayMs = 150;
        p.enableOnset = enableOnset;
        p.enableLoudnessGate = (gateThresh > 0.001f);
        p.loudnessGateThreshold = gateThresh;
        p.enableMinHoldTime = true;
        p.minHoldTimeMs = minHoldMs;
        p.enableMaxHoldTime = true;
        p.maxHoldTimeMs = maxHoldMs;
        p.enableFInterp = fInterp;
        p.fInterpSpeed = fInterpSpeed;
        p.enableRandomVariation = variation;
        p.randomVariationDepth = varDepth;
        p.enableLimiter = limiter;

        p.narrowGains = new float[]{wide12Gains[0], wide12Gains[1], wide12Gains[5], wide12Gains[9]};
        p.narrowThresholds = new float[]{0.94f, 0.80f, 0.72f, 0.64f};
        p.narrowEnabled = new boolean[]{true, true, true, true};
        p.narrowPatterns = isNeo5 ?
                new int[]{AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE} :
                new int[]{AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_LEFT_OR_RIGHT};
        p.narrowColorCycle = isNeo5 ? new boolean[]{false, false, true, true} : new boolean[]{false, false, false, false};
        p.narrowOrRandom = new boolean[]{false, false, false, false};

        p.wideGains = wide12Gains;
        p.wideThresholds = wide12Thresholds;
        p.wideEnabled = wide12Enabled;
        p.wideOrRandom = gt5OrRandom;

        if (isNeo5) {
            p.widePatterns = neo5Patterns;
            p.wideColorCycle = neo5ColorCycle;
        } else {
            p.widePatterns = gt5Patterns;
            p.wideColorCycle = new boolean[12];
        }

        list.add(p);
    }

    private static void addTunedDubstepNarrowPreset(
            List<AudioPreset> list,
            int model,
            String idSuffix,
            String name,
            int studioMode,
            boolean enableOnset,
            float sens,
            int decayMs,
            float gateThresh,
            int minHoldMs,
            int maxHoldMs,
            boolean fInterp,
            float fInterpSpeed,
            boolean variation,
            float varDepth,
            boolean limiter,
            float[] narrow4Gains,
            float[] narrow4Thresholds,
            boolean[] narrow4Enabled,
            int[] gt5Patterns,
            boolean[] gt5OrRandom,
            int[] neo5Patterns,
            boolean[] neo5ColorCycle
    ) {
        boolean isNeo5 = (model == DeviceModelManager.MODEL_GT_NEO_5);
        String fullId = isNeo5 ? ("neo5_" + idSuffix) : idSuffix;

        AudioPreset p = new AudioPreset(fullId, name, true, model, "Dubstep и Bass");
        p.studioAnalysisMode = studioMode;
        p.spectrumMode = AudioAnalyzer.SPECTRUM_MODE_NARROW;
        p.fftSize = (studioMode == AudioAnalyzer.STUDIO_MODE_DEEP) ? 2048 : 1024;
        p.useTukeyWindow = false;
        p.patternIndex = AudioAnalyzer.PATTERN_ALL;
        p.sensitivity = sens;
        p.decayMs = decayMs;
        p.diagramIntervalMs = 10;
        p.spectrumVisualGain = 1.00f;
        p.enableBandThreshold = true;
        p.enableBluetoothDelay = false;
        p.bluetoothDelayMs = 150;
        p.enableOnset = enableOnset;
        p.enableLoudnessGate = (gateThresh > 0.001f);
        p.loudnessGateThreshold = gateThresh;
        p.enableMinHoldTime = true;
        p.minHoldTimeMs = minHoldMs;
        p.enableMaxHoldTime = true;
        p.maxHoldTimeMs = maxHoldMs;
        p.enableFInterp = fInterp;
        p.fInterpSpeed = fInterpSpeed;
        p.enableRandomVariation = variation;
        p.randomVariationDepth = varDepth;
        p.enableLimiter = limiter;

        p.narrowGains = narrow4Gains;
        p.narrowThresholds = narrow4Thresholds;
        p.narrowEnabled = narrow4Enabled;
        p.narrowPatterns = isNeo5 ? neo5Patterns : gt5Patterns;
        p.narrowColorCycle = isNeo5 ? neo5ColorCycle : new boolean[]{false, false, false, false};
        p.narrowOrRandom = gt5OrRandom;

        p.wideGains = new float[]{
                narrow4Gains[0], narrow4Gains[1], narrow4Gains[1] * 0.96f, narrow4Gains[2] * 0.96f,
                narrow4Gains[2], narrow4Gains[2] * 0.98f, narrow4Gains[2] * 1.00f, narrow4Gains[3] * 0.98f,
                narrow4Gains[3], narrow4Gains[3], narrow4Gains[3] * 0.94f, narrow4Gains[3] * 0.90f
        };
        p.wideThresholds = new float[]{
                0.98f, 0.82f, 0.84f, 0.78f, 0.74f, 0.76f,
                0.76f, 0.78f, 0.68f, 0.64f, 0.72f, 0.78f
        };
        p.wideEnabled = new boolean[]{true, true, false, false, true, false, false, false, false, narrow4Enabled[3], false, false};
        p.widePatterns = isNeo5 ?
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                } :
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_LEFT_OR_RIGHT, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                };
        p.wideColorCycle = new boolean[12];
        p.wideOrRandom = new boolean[12];

        list.add(p);
    }

    private static void buildDeepElectronicCatalog(List<AudioPreset> list, int model) {
        // ==========================================
        // 1. DUBSTEP & BASS: 10 HAND-TUNED DEEP 12-BAND PRESETS (v1.6.2)
        // ==========================================

        // 1. Dubstep: Deep Sub Low-End 30Hz (UK sub monster: 30Hz sub + 60Hz kick + 500Hz snare + 8kHz hats)
        addTunedDubstepWidePreset(list, model, "dubstep_deep_sub30",
                "Dubstep: Deep Sub Low-End 30Hz",
                true, 1.30f, 68, 0.044f, 48, 215, false, 12.0f, false, 0.08f, false,
                new float[]{1.12f, 1.08f, 0.98f, 0.94f, 1.04f, 0.96f, 0.98f, 1.04f, 0.96f, 1.04f, 0.90f, 0.85f},
                new float[]{0.88f, 0.82f, 0.86f, 0.82f, 0.74f, 0.78f, 0.78f, 0.74f, 0.70f, 0.64f, 0.74f, 0.78f},
                new boolean[]{true, true, false, false, true, false, false, false, false, true, false, false},
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_LEFT_OR_RIGHT, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[12],
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[]{false, false, false, false, true, false, false, false, false, true, false, false}
        );

        // 2. Dubstep: Riddim Chop & Bounce (Ultra-crisp quarter-note Riddim stereo ping-pong)
        addTunedDubstepWidePreset(list, model, "dubstep_deep_riddim",
                "Dubstep: Riddim Chop & Bounce",
                true, 1.30f, 46, 0.044f, 38, 155, false, 14.5f, false, 0.08f, false,
                new float[]{1.04f, 1.08f, 1.00f, 1.08f, 1.06f, 1.02f, 1.06f, 1.00f, 1.00f, 1.06f, 0.94f, 0.88f},
                new float[]{0.96f, 0.82f, 0.84f, 0.72f, 0.74f, 0.76f, 0.74f, 0.78f, 0.70f, 0.64f, 0.74f, 0.78f},
                new boolean[]{false, true, false, true, false, false, true, false, false, false, false, false},
                new int[]{
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_LEFT_OR_RIGHT, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[12],
                new int[]{
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[]{false, false, false, true, false, false, true, false, false, false, false, false}
        );

        // 3. Dubstep: Tearout Aggression (Brutal gun-drops, metallic mids & rapid snare slams)
        addTunedDubstepWidePreset(list, model, "dubstep_deep_tearout",
                "Dubstep: Tearout Aggression",
                true, 1.30f, 42, 0.046f, 38, 145, false, 15.5f, false, 0.08f, false,
                new float[]{1.08f, 1.08f, 1.02f, 1.02f, 1.06f, 1.08f, 1.04f, 1.06f, 1.00f, 1.06f, 0.94f, 0.88f},
                new float[]{1.02f, 0.84f, 0.86f, 0.80f, 0.76f, 0.74f, 0.76f, 0.76f, 0.70f, 0.66f, 0.74f, 0.78f},
                new boolean[]{true, true, false, false, false, true, false, false, false, true, false, false},
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_LEFT_OR_RIGHT, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[12],
                new int[]{
                        AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[]{true, false, false, false, false, true, false, false, false, true, false, false}
        );

        // 4. Dubstep: Melodic Color Bass (Vocoder chords + sparkling arps + punchy kick across 4 dedicated zones)
        addTunedDubstepWidePreset(list, model, "dubstep_deep_colorbass",
                "Dubstep: Melodic Color Bass",
                true, 1.30f, 76, 0.036f, 46, 225, true, 12.5f, false, 0.08f, false,
                new float[]{1.02f, 1.06f, 1.00f, 1.02f, 1.04f, 1.08f, 1.08f, 1.04f, 1.06f, 1.06f, 1.00f, 0.94f},
                new float[]{0.94f, 0.78f, 0.82f, 0.76f, 0.72f, 0.68f, 0.70f, 0.72f, 0.62f, 0.62f, 0.70f, 0.76f},
                new boolean[]{false, true, false, false, false, true, true, false, true, false, false, false},
                new int[]{
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_RIGHT,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[12],
                new int[]{
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[]{false, false, false, false, false, true, true, false, true, false, false, false}
        );

        // 5. Dubstep: Deep Dark & Dangerous (Minimal dark 140: huge dark pauses, lethal sub & rimshot)
        addTunedDubstepWidePreset(list, model, "dubstep_deep_ddd",
                "Dubstep: Deep Dark & Dangerous",
                true, 1.30f, 72, 0.048f, 48, 220, false, 11.5f, false, 0.06f, false,
                new float[]{1.12f, 1.08f, 0.96f, 0.90f, 0.90f, 0.90f, 0.94f, 1.08f, 0.94f, 1.06f, 0.88f, 0.84f},
                new float[]{0.92f, 0.84f, 0.88f, 0.84f, 0.82f, 0.82f, 0.80f, 0.72f, 0.74f, 0.66f, 0.76f, 0.80f},
                new boolean[]{true, true, false, false, false, false, false, true, false, true, false, false},
                new int[]{
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_LEFT_OR_RIGHT, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[12],
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[]{false, false, false, false, false, false, false, true, false, true, false, false}
        );

        // 6. Dubstep: Gunfinger Deathstep (Relentless aggressive drops + razor distorted snare)
        addTunedDubstepWidePreset(list, model, "dubstep_deep_deathstep",
                "Dubstep: Gunfinger Deathstep",
                true, 1.30f, 42, 0.048f, 38, 145, false, 15.5f, false, 0.08f, false,
                new float[]{1.08f, 1.08f, 1.02f, 1.02f, 1.08f, 1.06f, 1.04f, 1.06f, 1.00f, 1.06f, 0.94f, 0.88f},
                new float[]{1.04f, 0.86f, 0.86f, 0.80f, 0.76f, 0.76f, 0.76f, 0.76f, 0.70f, 0.66f, 0.74f, 0.78f},
                new boolean[]{true, true, false, false, true, false, false, false, false, true, false, false},
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_LEFT_OR_RIGHT, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[12],
                new int[]{
                        AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[]{true, false, false, false, true, false, false, false, false, true, false, false}
        );

        // 7. Dubstep: Neurohop & Glitch Bass (Syncopated neuro-glitch across 4 dedicated non-overlapping zones)
        addTunedDubstepWidePreset(list, model, "dubstep_deep_glitch",
                "Dubstep: Neurohop & Glitch Bass",
                true, 1.30f, 48, 0.042f, 38, 165, false, 15.5f, false, 0.08f, false,
                new float[]{1.04f, 1.06f, 1.02f, 1.06f, 1.02f, 1.06f, 1.04f, 1.08f, 1.04f, 1.06f, 0.96f, 0.90f},
                new float[]{0.94f, 0.80f, 0.82f, 0.72f, 0.74f, 0.72f, 0.74f, 0.70f, 0.68f, 0.66f, 0.72f, 0.76f},
                new boolean[]{false, true, false, true, false, true, false, true, false, false, false, false},
                new int[]{
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_RIGHT,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[12],
                new int[]{
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[]{false, false, false, true, false, true, false, true, false, false, false, false}
        );

        // 8. Dubstep: Trench Minimalist (Surgical trench bounce: clean woody chop + sub + click)
        addTunedDubstepWidePreset(list, model, "dubstep_deep_trench",
                "Dubstep: Trench Minimalist",
                true, 1.30f, 56, 0.046f, 44, 190, false, 12.5f, false, 0.06f, false,
                new float[]{1.08f, 1.08f, 0.98f, 0.94f, 1.06f, 0.96f, 1.00f, 1.06f, 0.98f, 1.06f, 0.92f, 0.86f},
                new float[]{0.92f, 0.82f, 0.86f, 0.82f, 0.74f, 0.78f, 0.76f, 0.74f, 0.70f, 0.64f, 0.74f, 0.78f},
                new boolean[]{true, true, false, false, true, false, false, false, false, true, false, false},
                new int[]{
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_LEFT_OR_RIGHT, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[12],
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[]{false, false, false, false, true, false, false, false, false, true, false, false}
        );

        // 9. Dubstep: Space LFO Wobble (Continuous Level Follower! Tracks sustained LFO bass swells smoothly)
        addTunedDubstepWidePreset(list, model, "dubstep_deep_wobble",
                "Dubstep: Space LFO Wobble",
                false, 1.30f, 84, 0.038f, 46, 255, true, 11.5f, false, 0.08f, false,
                new float[]{1.04f, 1.06f, 1.06f, 1.04f, 1.04f, 1.00f, 1.04f, 0.98f, 0.96f, 0.94f, 0.88f, 0.84f},
                new float[]{0.92f, 0.78f, 0.74f, 0.72f, 0.72f, 0.74f, 0.70f, 0.76f, 0.76f, 0.76f, 0.78f, 0.80f},
                new boolean[]{false, true, false, true, false, false, true, false, false, false, false, false},
                new int[]{
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_LEFT_RIGHT, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[12],
                new int[]{
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[]{false, false, false, true, false, false, true, false, false, false, false, false}
        );

        // 10. Dubstep: Heavy Metalstep Slam (Breakdown sub slam + cracking snare + china cymbal)
        addTunedDubstepWidePreset(list, model, "dubstep_deep_metalstep",
                "Dubstep: Heavy Metalstep Slam",
                true, 1.30f, 48, 0.046f, 38, 165, false, 14.5f, false, 0.08f, false,
                new float[]{1.08f, 1.08f, 1.02f, 1.04f, 1.08f, 1.02f, 1.06f, 1.04f, 1.00f, 1.06f, 0.96f, 0.88f},
                new float[]{1.02f, 0.84f, 0.86f, 0.78f, 0.74f, 0.76f, 0.74f, 0.76f, 0.70f, 0.64f, 0.72f, 0.78f},
                new boolean[]{true, true, false, false, true, false, false, false, false, true, false, false},
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_LEFT_OR_RIGHT, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[12],
                new int[]{
                        AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[]{true, false, false, false, true, false, false, false, false, true, false, false}
        );


        // ==========================================
        // 2. HOUSE: 3 DEEP 12-BAND PRESETS
        // ==========================================

        // House 1: Deep Atmosphere 12-Band
        addDeepWidePreset(list, model, "House", "house_deep_tech",
                "House: Deep Atmosphere 12-Band",
                1.40f, 80, 0.07f, 32, 240, true, 13.0f, false, 0.10f, true,
                new float[]{1.50f, 1.45f, 1.35f, 1.20f, 1.25f, 1.35f, 1.30f, 1.40f, 1.30f, 1.25f, 1.10f, 1.00f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT, AudioAnalyzer.PATTERN_LEFT_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_LEFT, AudioAnalyzer.PATTERN_TOP_RIGHT, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new boolean[]{false, false, false, true, true, true, true, true, true, false, false, false}
        );

        // House 2: Minimal Dub Immersion
        addDeepWidePreset(list, model, "House", "house_deep_dub",
                "House: Minimal Dub Immersion",
                1.38f, 110, 0.08f, 40, 270, true, 11.0f, false, 0.08f, true,
                new float[]{1.80f, 1.65f, 1.30f, 1.10f, 1.20f, 1.30f, 1.25f, 1.35f, 1.10f, 1.05f, 0.90f, 0.80f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT_RIGHT, AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_TOP_LEFT,
                        AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[]{false, false, false, false, true, true, true, true, false, false, false, false}
        );

        // House 3: Melodic Organic Journey
        addDeepWidePreset(list, model, "House", "house_deep_organic",
                "House: Melodic Organic Journey",
                1.42f, 90, 0.06f, 35, 260, true, 12.0f, true, 0.12f, false,
                new float[]{1.35f, 1.30f, 1.30f, 1.35f, 1.45f, 1.55f, 1.50f, 1.45f, 1.40f, 1.35f, 1.25f, 1.15f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT, AudioAnalyzer.PATTERN_LEFT_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_LEFT, AudioAnalyzer.PATTERN_TOP_RIGHT, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE
                },
                new boolean[]{false, false, false, true, true, true, true, true, true, true, true, true}
        );


        // ==========================================
        // 3. TECHNO: 3 DEEP 12-BAND PRESETS
        // ==========================================

        // Techno 1: Deep Hypnotic Sub-Space
        addDeepWidePreset(list, model, "Techno", "techno_deep_hypnotic",
                "Techno: Deep Hypnotic Sub-Space",
                1.50f, 55, 0.11f, 26, 160, false, 14.0f, false, 0.10f, true,
                new float[]{1.85f, 1.70f, 1.50f, 1.15f, 1.05f, 1.10f, 1.20f, 1.35f, 1.30f, 1.35f, 1.15f, 1.05f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT, AudioAnalyzer.PATTERN_LEFT_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_LEFT, AudioAnalyzer.PATTERN_TOP_RIGHT, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new boolean[]{false, false, false, false, true, true, true, true, false, true, false, false}
        );

        // Techno 2: Modular Analog Resonance
        addDeepWidePreset(list, model, "Techno", "techno_deep_modular",
                "Techno: Modular Analog Resonance",
                1.48f, 65, 0.08f, 28, 180, false, 13.5f, true, 0.16f, true,
                new float[]{1.50f, 1.45f, 1.40f, 1.55f, 1.80f, 1.85f, 1.70f, 1.40f, 1.25f, 1.20f, 1.05f, 0.95f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT_RIGHT, AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_LEFT, AudioAnalyzer.PATTERN_TOP_RIGHT, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new boolean[]{false, false, false, true, true, true, true, true, false, false, false, false}
        );

        // Techno 3: Dub Techno Deep Chord
        addDeepWidePreset(list, model, "Techno", "techno_deep_dub",
                "Techno: Dub Techno Deep Chord",
                1.40f, 125, 0.07f, 40, 280, true, 10.5f, false, 0.08f, false,
                new float[]{1.75f, 1.60f, 1.35f, 1.25f, 1.45f, 1.55f, 1.40f, 1.30f, 1.15f, 1.10f, 1.00f, 0.90f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT_RIGHT, AudioAnalyzer.PATTERN_LEFT_RIGHT, AudioAnalyzer.PATTERN_LEFT_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_TOP_LEFT,
                        AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new boolean[]{false, false, false, true, true, true, true, true, false, false, false, false}
        );


        // ==========================================
        // 4. DRUM AND BASS: 3 DEEP 12-BAND PRESETS
        // ==========================================

        // DnB 1: Deep Liquid Atmosphere
        addDeepWidePreset(list, model, "Drum and Bass", "dnb_deep_liquid",
                "DnB: Deep Liquid Atmosphere",
                1.42f, 85, 0.06f, 32, 250, true, 13.0f, false, 0.10f, false,
                new float[]{1.70f, 1.60f, 1.35f, 1.25f, 1.40f, 1.55f, 1.50f, 1.45f, 1.30f, 1.20f, 1.10f, 1.00f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT, AudioAnalyzer.PATTERN_LEFT_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_LEFT, AudioAnalyzer.PATTERN_TOP_RIGHT, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new boolean[]{false, false, false, true, true, true, true, true, false, true, false, false}
        );

        // DnB 2: Halftime 170 Sub Bass
        addDeepWidePreset(list, model, "Drum and Bass", "dnb_deep_halftime",
                "DnB: Halftime 170 Sub Bass",
                1.48f, 65, 0.12f, 28, 180, false, 14.0f, false, 0.10f, true,
                new float[]{2.10f, 1.90f, 1.40f, 1.15f, 1.10f, 1.20f, 1.30f, 1.55f, 1.25f, 1.20f, 0.95f, 0.85f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT_RIGHT, AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT,
                        AudioAnalyzer.PATTERN_LEFT_RIGHT, AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_TOP_LEFT,
                        AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new boolean[]{false, false, false, false, false, true, true, true, false, true, false, false}
        );

        // DnB 3: Deep Neuro Glitch Flow
        addDeepWidePreset(list, model, "Drum and Bass", "dnb_deep_neuro",
                "DnB: Deep Neuro Glitch Flow",
                1.50f, 42, 0.10f, 22, 140, false, 15.0f, true, 0.15f, true,
                new float[]{1.60f, 1.55f, 1.50f, 1.70f, 1.85f, 1.80f, 1.65f, 1.55f, 1.35f, 1.25f, 1.05f, 0.95f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT_RIGHT, AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_LEFT, AudioAnalyzer.PATTERN_TOP_RIGHT, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new boolean[]{false, false, false, true, true, true, true, true, false, true, false, false}
        );


        // ==========================================
        // 5. TRANCE: 3 DEEP 12-BAND PRESETS
        // ==========================================

        // Trance 1: Deep Vocal Anthem
        addDeepWidePreset(list, model, "Trance", "trance_deep_vocal",
                "Trance: Deep Vocal Anthem",
                1.42f, 110, 0.05f, 38, 280, true, 12.5f, false, 0.10f, false,
                new float[]{1.35f, 1.30f, 1.35f, 1.30f, 1.50f, 1.75f, 1.80f, 1.65f, 1.50f, 1.40f, 1.30f, 1.20f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT, AudioAnalyzer.PATTERN_LEFT_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_LEFT, AudioAnalyzer.PATTERN_TOP_RIGHT, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new boolean[]{false, false, false, true, true, true, true, true, true, true, false, false}
        );

        // Trance 2: Goa Acid Horizon
        addDeepWidePreset(list, model, "Trance", "trance_deep_goa",
                "Trance: Goa Acid Horizon",
                1.46f, 50, 0.09f, 24, 150, false, 14.5f, false, 0.10f, true,
                new float[]{1.45f, 1.40f, 1.45f, 1.60f, 1.85f, 1.90f, 1.75f, 1.50f, 1.35f, 1.30f, 1.15f, 1.05f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT_RIGHT, AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_LEFT, AudioAnalyzer.PATTERN_TOP_RIGHT, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new boolean[]{false, false, false, true, true, true, true, true, false, true, false, false}
        );

        // Trance 3: Cinematic Orchestral Uplift
        addDeepWidePreset(list, model, "Trance", "trance_deep_cinematic",
                "Trance: Cinematic Orchestral Uplift",
                1.40f, 135, 0.05f, 45, 300, true, 10.0f, false, 0.08f, false,
                new float[]{1.50f, 1.45f, 1.35f, 1.35f, 1.55f, 1.70f, 1.75f, 1.65f, 1.55f, 1.45f, 1.35f, 1.25f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT, AudioAnalyzer.PATTERN_LEFT_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_LEFT, AudioAnalyzer.PATTERN_TOP_RIGHT, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE
                },
                new boolean[]{false, false, false, true, true, true, true, true, true, true, true, true}
        );


        // ==========================================
        // 6. HARD DANCE: 3 DEEP 12-BAND PRESETS
        // ==========================================

        // Hard Dance 1: Deep Reverse Bass
        addDeepWidePreset(list, model, "Hard Dance", "hard_deep_reverse",
                "Hardstyle: Deep Reverse Bass",
                1.48f, 48, 0.11f, 24, 160, false, 14.5f, false, 0.10f, true,
                new float[]{2.00f, 1.80f, 1.60f, 1.45f, 1.25f, 1.20f, 1.30f, 1.50f, 1.25f, 1.20f, 0.95f, 0.85f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT_RIGHT, AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_LEFT, AudioAnalyzer.PATTERN_TOP_RIGHT, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new boolean[]{false, false, false, true, true, true, true, true, false, true, false, false}
        );

        // Hard Dance 2: Frenchcore 200 Pulse
        addDeepWidePreset(list, model, "Hard Dance", "hard_deep_frenchcore",
                "Hardcore: Frenchcore 200 Pulse",
                1.52f, 36, 0.13f, 18, 120, false, 16.0f, false, 0.08f, true,
                new float[]{1.60f, 1.55f, 1.65f, 1.50f, 1.40f, 1.45f, 1.50f, 1.60f, 1.35f, 1.30f, 1.10f, 1.00f},
                new int[]{
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT_RIGHT, AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_LEFT, AudioAnalyzer.PATTERN_TOP_RIGHT, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new boolean[]{true, false, false, true, true, true, true, true, false, true, false, false}
        );

        // Hard Dance 3: Raw Industrial Kick-Drop
        addDeepWidePreset(list, model, "Hard Dance", "hard_deep_raw",
                "Hard Dance: Raw Industrial Kick-Drop",
                1.50f, 50, 0.12f, 25, 160, false, 14.5f, false, 0.10f, true,
                new float[]{1.85f, 1.75f, 1.70f, 1.60f, 1.50f, 1.45f, 1.40f, 1.55f, 1.25f, 1.15f, 0.95f, 0.85f},
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT_RIGHT, AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_LEFT, AudioAnalyzer.PATTERN_TOP_RIGHT, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new boolean[]{true, false, false, true, true, true, true, true, false, true, false, false}
        );


        // ==========================================
        // 7. SYNTHWAVE: 3 DEEP 12-BAND PRESETS
        // ==========================================

        // Synthwave 1: Deep Analog Synth Pluck
        addDeepWidePreset(list, model, "Synthwave", "synthwave_deep_analog",
                "Synthwave: Deep Analog Synth Pluck",
                1.42f, 95, 0.07f, 32, 260, true, 12.0f, false, 0.10f, false,
                new float[]{1.45f, 1.40f, 1.35f, 1.40f, 1.60f, 1.75f, 1.70f, 1.55f, 1.40f, 1.35f, 1.20f, 1.10f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT, AudioAnalyzer.PATTERN_LEFT_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_LEFT, AudioAnalyzer.PATTERN_TOP_RIGHT, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new boolean[]{false, false, false, true, true, true, true, true, false, true, false, false}
        );

        // Synthwave 2: Cyberpunk Midtempo 100
        addDeepWidePreset(list, model, "Synthwave", "synthwave_deep_midtempo",
                "Synthwave: Cyberpunk Midtempo 100",
                1.48f, 68, 0.10f, 30, 190, false, 13.5f, false, 0.10f, true,
                new float[]{1.90f, 1.75f, 1.55f, 1.60f, 1.75f, 1.70f, 1.60f, 1.50f, 1.25f, 1.20f, 1.00f, 0.90f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT_RIGHT, AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_LEFT, AudioAnalyzer.PATTERN_TOP_RIGHT, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new boolean[]{false, false, false, true, true, true, true, true, false, true, false, false}
        );

        // Synthwave 3: Chillwave Warm Sunset
        addDeepWidePreset(list, model, "Synthwave", "synthwave_deep_chill",
                "Synthwave: Chillwave Warm Sunset",
                1.38f, 130, 0.05f, 45, 290, true, 9.5f, false, 0.08f, false,
                new float[]{1.50f, 1.45f, 1.30f, 1.25f, 1.45f, 1.55f, 1.50f, 1.40f, 1.30f, 1.25f, 1.15f, 1.05f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT, AudioAnalyzer.PATTERN_LEFT_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_LEFT, AudioAnalyzer.PATTERN_TOP_RIGHT, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new boolean[]{false, false, false, true, true, true, true, true, true, false, false, false}
        );


        // ==========================================
        // 8. AMBIENT: 3 DEEP 12-BAND PRESETS
        // ==========================================

        // Ambient 1: 12-Band Drone Meditation
        addDeepWidePreset(list, model, "Ambient", "ambient_deep_drone",
                "Ambient: 12-Band Drone Meditation",
                1.32f, 220, 0.03f, 60, 350, true, 7.5f, true, 0.10f, false,
                new float[]{1.50f, 1.50f, 1.45f, 1.40f, 1.40f, 1.45f, 1.45f, 1.40f, 1.40f, 1.35f, 1.30f, 1.25f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT, AudioAnalyzer.PATTERN_LEFT_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_LEFT, AudioAnalyzer.PATTERN_TOP_RIGHT, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE
                },
                new boolean[]{false, false, false, true, true, true, true, true, true, true, true, true}
        );

        // Ambient 2: Sub-Harmonic Binaural
        addDeepWidePreset(list, model, "Ambient", "ambient_deep_binaural",
                "Ambient: Sub-Harmonic Binaural",
                1.34f, 180, 0.04f, 50, 320, true, 8.5f, false, 0.08f, false,
                new float[]{2.00f, 1.85f, 1.35f, 1.15f, 1.20f, 1.25f, 1.30f, 1.30f, 1.35f, 1.40f, 1.30f, 1.25f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT, AudioAnalyzer.PATTERN_LEFT_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_LEFT, AudioAnalyzer.PATTERN_TOP_RIGHT, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new boolean[]{false, false, false, true, true, true, true, true, false, true, false, false}
        );

        // Ambient 3: Cosmic Soundscape Echo
        addDeepWidePreset(list, model, "Ambient", "ambient_deep_cosmic",
                "Ambient: Cosmic Soundscape Echo",
                1.36f, 200, 0.04f, 55, 340, true, 8.0f, false, 0.08f, false,
                new float[]{1.40f, 1.35f, 1.30f, 1.35f, 1.50f, 1.60f, 1.65f, 1.55f, 1.50f, 1.45f, 1.40f, 1.35f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT, AudioAnalyzer.PATTERN_LEFT_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_LEFT, AudioAnalyzer.PATTERN_TOP_RIGHT, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE
                },
                new boolean[]{false, false, false, true, true, true, true, true, true, true, true, true}
        );
    }

    private static float tuneGain(float legacyGain) {
        return Math.max(0.90f, Math.min(1.14f, 0.96f + (legacyGain - 1.0f) * 0.14f));
    }

    private static float tuneGate(float legacyGate) {
        if (legacyGate <= 0.001f) return 0.032f;
        return Math.max(0.022f, Math.min(0.048f, 0.018f + legacyGate * 0.24f));
    }

    private static float computeLoudnessOffset(float legacySens, float legacyGate) {
        float off = (legacySens - 1.40f) * 0.85f + (legacyGate - 0.075f) * 0.90f;
        return Math.max(-0.10f, Math.min(0.10f, off));
    }

    private static float roundThresh(float v) {
        return Math.round(Math.max(0.42f, Math.min(1.12f, v)) * 100.0f) / 100.0f;
    }

    private static float[] computeModernNarrowThresholds(float loudnessOffset, boolean isContinuous) {
        float[] base = {0.88f, 0.76f, 0.68f, 0.60f};
        float[] out = new float[4];
        for (int i = 0; i < 4; i++) {
            float adj = isContinuous ? (i <= 1 ? 0.04f : -0.03f) : 0f;
            out[i] = roundThresh(base[i] + loudnessOffset + adj);
        }
        return out;
    }

    private static float[] computeModernWideThresholds(float loudnessOffset, boolean isContinuous) {
        float[] base = {
                0.92f, 0.78f, 0.80f, 0.74f, 0.68f, 0.70f,
                0.70f, 0.72f, 0.64f, 0.60f, 0.68f, 0.74f
        };
        float[] out = new float[12];
        for (int i = 0; i < 12; i++) {
            float adj = isContinuous ? (i <= 2 ? 0.04f : -0.03f) : 0f;
            out[i] = roundThresh(base[i] + loudnessOffset + adj);
        }
        return out;
    }

    private static void applyCleanDeepRoleRouting(
            AudioPreset p,
            boolean isNeo5,
            float[] legacyGains,
            float loudnessOffset,
            boolean isContinuous
    ) {
        boolean[] enabled = new boolean[12];
        int[] patterns = new int[12];
        boolean[] colorCycle = new boolean[12];
        Arrays.fill(patterns, AudioAnalyzer.PATTERN_OFF);

        // 1. Главная басовая полоса (обычно 60 Гц, либо 120 Гц / 30 Гц по акценту пресета)
        int b1 = 1;
        if (legacyGains[0] >= 1.95f && legacyGains[0] > legacyGains[1] * 1.08f) {
            b1 = 0;
        } else if (legacyGains[2] > legacyGains[1] * 1.05f && legacyGains[2] >= 1.45f) {
            b1 = 2;
        }

        // Опциональный суб-дроп 30 Гц только для действительно саб-тяжелых пресетов
        int b2 = (b1 != 0 && legacyGains[0] >= 1.75f && !isContinuous) ? 0 : -1;

        // 2. Главная мелодическая / снейр полоса (250 Гц .. 3.5 кГц)
        int m1 = 4;
        float bestM1 = -1f;
        for (int i = 3; i <= 7; i++) {
            if (legacyGains[i] > bestM1) {
                bestM1 = legacyGains[i];
                m1 = i;
            }
        }

        // 3. Главная полоса хай-хэтов / перкуссии (5 кГц .. 11 кГц)
        int h1 = 9;
        float bestH1 = -1f;
        for (int i = 8; i <= 10; i++) {
            if (legacyGains[i] > bestH1) {
                bestH1 = legacyGains[i];
                h1 = i;
            }
        }

        enabled[b1] = true;
        enabled[m1] = true;
        if (b2 != -1) {
            enabled[b2] = true;
            p.wideThresholds[b2] = roundThresh(p.wideThresholds[b2] + 0.06f);
        }

        if (isContinuous) {
            // Плавный вокал / эмбиент: 4 независимые зоны без наложений
            int m2 = -1;
            float bestM2 = -1f;
            for (int i = 3; i <= 7; i++) {
                if (Math.abs(i - m1) < 2) continue;
                if (legacyGains[i] > bestM2) {
                    bestM2 = legacyGains[i];
                    m2 = i;
                }
            }
            if (m2 == -1) m2 = (m1 <= 5) ? 6 : 4;
            enabled[m2] = true;
            enabled[h1] = true;

            if (isNeo5) {
                patterns[b1] = AudioAnalyzer.PATTERN_ALL;
                patterns[m1] = AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE;
                colorCycle[m1] = true;
                patterns[m2] = AudioAnalyzer.PATTERN_COLOR_CYCLE;
                colorCycle[m2] = true;
                patterns[h1] = AudioAnalyzer.PATTERN_COLOR_CYCLE;
                colorCycle[h1] = true;
            } else {
                patterns[b1] = AudioAnalyzer.PATTERN_BOTTOM;
                patterns[m1] = AudioAnalyzer.PATTERN_LEFT;
                patterns[m2] = AudioAnalyzer.PATTERN_RIGHT;
                patterns[h1] = AudioAnalyzer.PATTERN_TOP;
            }
        } else {
            boolean hasHiHat = (bestH1 >= 0.95f);
            if (hasHiHat) enabled[h1] = true;

            if (isNeo5) {
                patterns[b1] = AudioAnalyzer.PATTERN_ALL;
                if (b2 != -1) {
                    patterns[b2] = AudioAnalyzer.PATTERN_ALL;
                }
                patterns[m1] = AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE;
                colorCycle[m1] = true;
                if (hasHiHat) {
                    patterns[h1] = AudioAnalyzer.PATTERN_COLOR_CYCLE;
                    colorCycle[h1] = true;
                }
            } else {
                if (hasHiHat) {
                    patterns[b1] = AudioAnalyzer.PATTERN_BOTTOM;
                    if (b2 != -1) {
                        patterns[b2] = (loudnessOffset >= 0.04f) ? AudioAnalyzer.PATTERN_ALL : AudioAnalyzer.PATTERN_TOP_BOTTOM;
                    }
                    patterns[m1] = AudioAnalyzer.PATTERN_TOP;
                    patterns[h1] = AudioAnalyzer.PATTERN_LEFT_OR_RIGHT;
                } else {
                    patterns[b1] = AudioAnalyzer.PATTERN_TOP_BOTTOM;
                    if (b2 != -1) {
                        patterns[b2] = AudioAnalyzer.PATTERN_ALL;
                    }
                    patterns[m1] = AudioAnalyzer.PATTERN_LEFT_RIGHT;
                }
            }
        }

        p.wideEnabled = enabled;
        p.widePatterns = patterns;
        p.wideColorCycle = colorCycle;
        p.wideOrRandom = new boolean[12];
    }

    private static void addDeepWidePreset(
            List<AudioPreset> list,
            int model,
            String subgenre,
            String idSuffix,
            String name,
            float sens,
            int decayMs,
            float gateThresh,
            int minHoldMs,
            int maxHoldMs,
            boolean fInterp,
            float fInterpSpeed,
            boolean variation,
            float varDepth,
            boolean limiter,
            float[] wide12Gains,
            int[] gt5Patterns,
            int[] neo5Patterns,
            boolean[] neo5ColorCycle
    ) {
        boolean isNeo5 = (model == DeviceModelManager.MODEL_GT_NEO_5);
        String fullId = isNeo5 ? ("neo5_" + idSuffix) : idSuffix;

        boolean isContinuous = "Ambient".equals(subgenre)
                || "trance_deep_vocal".equals(idSuffix)
                || "test3_v1".equals(idSuffix);
        float loudnessOffset = computeLoudnessOffset(sens, gateThresh);

        AudioPreset p = new AudioPreset(fullId, name, true, model, subgenre);

        p.studioAnalysisMode = AudioAnalyzer.STUDIO_MODE_DEEP;
        p.spectrumMode = AudioAnalyzer.SPECTRUM_MODE_WIDE;
        p.fftSize = 2048;
        p.useTukeyWindow = false;
        p.patternIndex = AudioAnalyzer.PATTERN_ALL;
        p.sensitivity = 1.30f; // 1:1 WYSIWYG белая линия
        p.decayMs = Math.max(44, Math.min(isContinuous ? 120 : 96, decayMs));
        p.diagramIntervalMs = 10;
        p.spectrumVisualGain = 1.00f;
        p.enableBandThreshold = true;
        p.enableBluetoothDelay = false;
        p.bluetoothDelayMs = 150;
        p.enableOnset = !isContinuous;
        p.enableLoudnessGate = true;
        p.loudnessGateThreshold = tuneGate(gateThresh);
        p.enableMinHoldTime = true;
        p.minHoldTimeMs = mapToMinHoldRange(minHoldMs);
        p.enableMaxHoldTime = true;
        p.maxHoldTimeMs = Math.max(145, Math.min(isContinuous ? 310 : 240, maxHoldMs));
        p.enableFInterp = isContinuous || fInterp;
        p.fInterpSpeed = fInterpSpeed;
        p.enableRandomVariation = false;
        p.randomVariationDepth = 0.08f;
        p.enableLimiter = false;

        // Narrow fallback если пользователь переключит режим на 4 полосы
        p.narrowGains = new float[]{
                tuneGain(wide12Gains[0]),
                tuneGain(wide12Gains[1]),
                tuneGain(wide12Gains[5]),
                tuneGain(wide12Gains[9])
        };
        p.narrowThresholds = computeModernNarrowThresholds(loudnessOffset, isContinuous);
        p.narrowEnabled = new boolean[]{true, true, true, true};
        p.narrowPatterns = isNeo5 ?
                new int[]{AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE} :
                new int[]{AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_LEFT_OR_RIGHT};
        p.narrowColorCycle = isNeo5 ? new boolean[]{false, false, true, true} : new boolean[]{false, false, false, false};
        p.narrowOrRandom = new boolean[]{false, false, false, false};

        // Wide spectrum 12 полос: ровные гейны, честные пороги 0..200% и 3-4 чистые непересекающиеся роли
        float[] tunedWide = new float[12];
        for (int i = 0; i < 12; i++) {
            tunedWide[i] = tuneGain(wide12Gains[i]);
        }
        p.wideGains = tunedWide;
        p.wideThresholds = computeModernWideThresholds(loudnessOffset, isContinuous);
        applyCleanDeepRoleRouting(p, isNeo5, wide12Gains, loudnessOffset, isContinuous);

        list.add(p);
    }

    private static void addSubgenre(
            List<AudioPreset> list,
            int model,
            String subgenre,
            String idPrefix,
            String s1Name, String s2Name, String s3Name,
            float sens, int decay,
            float subG, float kickG, float snareG, float trebleG,
            boolean isFastTempo
    ) {
        boolean isNeo5 = (model == DeviceModelManager.MODEL_GT_NEO_5);
        String pfx = isNeo5 ? ("neo5_" + idPrefix + "_") : (idPrefix + "_");
        boolean isAmbient = "Ambient".equals(subgenre);

        // 1. Style 1 - Core Balanced Stage (Deep 12-band or Fast 4-band)
        AudioPreset p1 = new AudioPreset(pfx + "style1", s1Name, true, model, subgenre);
        configurePreset(p1, model, isFastTempo ? AudioAnalyzer.STUDIO_MODE_FAST : AudioAnalyzer.STUDIO_MODE_DEEP,
                isFastTempo ? AudioAnalyzer.SPECTRUM_MODE_NARROW : AudioAnalyzer.SPECTRUM_MODE_WIDE,
                sens, decay, true, isAmbient ? 0.04f : 0.08f, isFastTempo ? 28 : 36, isFastTempo ? 190 : 230,
                isAmbient, 12.0f, false, 0.08f, false,
                subG, kickG, snareG, trebleG, isAmbient ? 5 : 1);
        list.add(p1);

        // 2. Style 2 - Stereo Stage / Atmospheric (Deep 12-band 4-zone stereo choreography)
        AudioPreset p2 = new AudioPreset(pfx + "style2", s2Name, true, model, subgenre);
        configurePreset(p2, model, AudioAnalyzer.STUDIO_MODE_DEEP, AudioAnalyzer.SPECTRUM_MODE_WIDE,
                sens * 1.02f, (int) (decay * 1.20f), true, isAmbient ? 0.03f : 0.065f, 34, 245,
                true, 11.5f, false, 0.08f, false,
                subG * 1.04f, kickG * 0.96f, snareG * 1.08f, trebleG * 1.15f, isAmbient ? 5 : 2);
        list.add(p2);

        // 3. Style 3 - Drive / High Energy (Fast 4-band punchy club/stage drive)
        AudioPreset p3 = new AudioPreset(pfx + "style3", s3Name, true, model, subgenre);
        configurePreset(p3, model, AudioAnalyzer.STUDIO_MODE_FAST, AudioAnalyzer.SPECTRUM_MODE_NARROW,
                sens * 1.04f, Math.max(44, (int) (decay * 0.84f)), true, 0.085f, 26, 175,
                false, 14.0f, false, 0.08f, false,
                subG * 1.08f, kickG * 1.14f, snareG * 1.12f, trebleG * 1.04f, 3);
        list.add(p3);

        // 4. Beat Tracker - Razor Sharp Attack & Drum Sniper (Fast 4-band)
        AudioPreset p4 = new AudioPreset(pfx + "beat", subgenre + ": Бит-Трекер", true, model, subgenre);
        int beatDecay = Math.max(44, Math.min(56, decay - 18));
        configurePreset(p4, model, AudioAnalyzer.STUDIO_MODE_FAST, AudioAnalyzer.SPECTRUM_MODE_NARROW,
                sens * 1.08f, beatDecay, true, 0.105f, 24, 155,
                false, 15.0f, false, 0.06f, false,
                subG * 1.20f, kickG * 1.25f, snareG * 1.20f, trebleG * 0.85f, 4);
        list.add(p4);

        // 5. Melody Tracker - Expressive Vocals & Lead Tracking (Deep 12-band Continuous Follower!)
        AudioPreset p5 = new AudioPreset(pfx + "melody", subgenre + ": Мелоди-Трекер", true, model, subgenre);
        int melodyDecay = Math.max(84, Math.min(115, decay + 28));
        configurePreset(p5, model, AudioAnalyzer.STUDIO_MODE_DEEP, AudioAnalyzer.SPECTRUM_MODE_WIDE,
                sens * 0.98f, melodyDecay, true, 0.045f, 40, 275,
                true, 12.0f, false, 0.08f, false,
                subG * 0.78f, kickG * 0.82f, snareG * 1.30f, trebleG * 1.35f, 5);
        list.add(p5);
    }

    private static void configurePreset(
            AudioPreset p, int model, int studioMode, int specMode,
            float sens, int decayMs, boolean gate, float gateThresh,
            int minHoldMs, int maxHoldMs,
            boolean fInterp, float fInterpSpeed,
            boolean variation, float varDepth,
            boolean limiter,
            float subG, float kickG, float snareG, float trebleG,
            int roleType
    ) {
        boolean isNeo5 = (model == DeviceModelManager.MODEL_GT_NEO_5);
        boolean isContinuous = (roleType == 5);
        float loudnessOffset = computeLoudnessOffset(sens, gateThresh);

        p.studioAnalysisMode = studioMode;
        p.spectrumMode = specMode;
        p.fftSize = (studioMode == AudioAnalyzer.STUDIO_MODE_DEEP) ? 2048 : 1024;
        p.useTukeyWindow = false;
        p.patternIndex = AudioAnalyzer.PATTERN_ALL;
        p.sensitivity = 1.30f; // 1:1 WYSIWYG белая линия совпадает с процентом порога
        p.decayMs = Math.max(44, Math.min(isContinuous ? 115 : 92, decayMs));
        p.diagramIntervalMs = 10;
        p.spectrumVisualGain = 1.00f;
        p.enableBandThreshold = true;
        p.enableBluetoothDelay = false;
        p.bluetoothDelayMs = 150;
        // Мелоди-Трекер и Эмбиент работают в плавном режиме слежения за уровнем (enableOnset = false)
        p.enableOnset = !isContinuous;
        p.enableLoudnessGate = gate;
        p.loudnessGateThreshold = tuneGate(gateThresh);
        p.enableMinHoldTime = true;
        p.minHoldTimeMs = mapToMinHoldRange(minHoldMs);
        p.enableMaxHoldTime = true;
        p.maxHoldTimeMs = Math.max(145, Math.min(isContinuous ? 290 : 235, maxHoldMs));
        p.enableFInterp = isContinuous || fInterp;
        p.fInterpSpeed = fInterpSpeed;
        p.enableRandomVariation = false;
        p.randomVariationDepth = 0.08f;
        p.enableLimiter = false;

        float tSub = tuneGain(subG);
        float tKick = tuneGain(kickG);
        float tSnare = tuneGain(snareG);
        float tTreb = tuneGain(trebleG);

        // Narrow 4 полосы
        p.narrowGains = new float[]{tSub, tKick, tSnare, tTreb};
        p.narrowThresholds = computeModernNarrowThresholds(loudnessOffset, isContinuous);
        if (roleType == 4) {
            p.narrowThresholds[0] = roundThresh(p.narrowThresholds[0] + 0.08f);
            p.narrowThresholds[1] = roundThresh(p.narrowThresholds[1] + 0.04f);
            p.narrowThresholds[2] = roundThresh(p.narrowThresholds[2] + 0.04f);
            p.narrowEnabled = new boolean[]{true, true, true, false};
        } else {
            p.narrowEnabled = new boolean[]{true, true, true, true};
        }
        p.narrowOrRandom = new boolean[]{false, false, false, false};

        // Wide 12 полос
        p.wideGains = new float[]{
                tSub, tKick, tKick * 0.98f, tSnare * 0.98f,
                tSnare, tSnare, tSnare * 1.01f, tTreb * 0.98f,
                tTreb, tTreb * 1.02f, tTreb * 0.96f, tTreb * 0.92f
        };
        p.wideThresholds = computeModernWideThresholds(loudnessOffset, isContinuous);
        p.wideOrRandom = new boolean[12];
        p.wideEnabled = new boolean[12];
        p.widePatterns = new int[12];
        Arrays.fill(p.widePatterns, AudioAnalyzer.PATTERN_OFF);
        p.narrowColorCycle = new boolean[4];
        p.wideColorCycle = new boolean[12];

        // Выбор характерной средней и басовой полосы под профиль жанра
        boolean subHeavy = (subG >= 1.48f);
        int mainMidBand = (snareG >= kickG * 1.02f) ? 5 : 4; // 1 кГц для вокальных/мелодических или 500 Гц для снейра

        if (isNeo5) {
            // Realme GT Neo 5 / GT 3: единая RGB зона без строба
            if (roleType == 4) { // Бит-Трекер
                p.narrowPatterns = new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF
                };
                p.narrowColorCycle[1] = true;
                p.narrowColorCycle[2] = true;

                p.wideEnabled[0] = true;
                p.wideEnabled[1] = true;
                p.wideEnabled[4] = true;
                p.widePatterns[0] = AudioAnalyzer.PATTERN_ALL;
                p.widePatterns[1] = AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE;
                p.wideColorCycle[1] = true;
                p.widePatterns[4] = AudioAnalyzer.PATTERN_COLOR_CYCLE;
                p.wideColorCycle[4] = true;
            } else if (roleType == 5) { // Мелоди-Трекер
                p.narrowPatterns = new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE
                };
                p.narrowColorCycle[2] = true;
                p.narrowColorCycle[3] = true;

                p.wideEnabled[1] = true;
                p.wideEnabled[4] = true;
                p.wideEnabled[5] = true;
                p.wideEnabled[6] = true;
                p.widePatterns[1] = AudioAnalyzer.PATTERN_ALL;
                p.widePatterns[4] = AudioAnalyzer.PATTERN_COLOR_CYCLE;
                p.wideColorCycle[4] = true;
                p.widePatterns[5] = AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE;
                p.wideColorCycle[5] = true;
                p.widePatterns[6] = AudioAnalyzer.PATTERN_COLOR_CYCLE;
                p.wideColorCycle[6] = true;
            } else if (roleType == 2) { // Атмосферный / Стерео
                p.narrowPatterns = new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE
                };
                p.narrowColorCycle[2] = true;
                p.narrowColorCycle[3] = true;

                p.wideEnabled[1] = true;
                p.wideEnabled[4] = true;
                p.wideEnabled[6] = true;
                p.wideEnabled[9] = true;
                p.widePatterns[1] = AudioAnalyzer.PATTERN_ALL;
                p.widePatterns[4] = AudioAnalyzer.PATTERN_COLOR_CYCLE;
                p.wideColorCycle[4] = true;
                p.widePatterns[6] = AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE;
                p.wideColorCycle[6] = true;
                p.widePatterns[9] = AudioAnalyzer.PATTERN_COLOR_CYCLE;
                p.wideColorCycle[9] = true;
            } else { // Style 1 & Style 3 Drive
                p.narrowPatterns = new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE
                };
                p.narrowColorCycle[2] = true;
                p.narrowColorCycle[3] = true;

                if (subHeavy) {
                    p.wideEnabled[0] = true;
                    p.widePatterns[0] = AudioAnalyzer.PATTERN_ALL;
                }
                p.wideEnabled[1] = true;
                p.wideEnabled[mainMidBand] = true;
                p.wideEnabled[9] = true;
                p.widePatterns[1] = AudioAnalyzer.PATTERN_ALL;
                p.widePatterns[mainMidBand] = AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE;
                p.wideColorCycle[mainMidBand] = true;
                p.widePatterns[9] = AudioAnalyzer.PATTERN_COLOR_CYCLE;
                p.wideColorCycle[9] = true;
            }
        } else {
            // Realme GT 5: строгая непересекающаяся раскладка ролей по 4 физическим глифам
            if (roleType == 4) { // Бит-Трекер: 30 Гц дроп -> Все, Бочка -> Низ, Снейр -> Верх, Хэты выкл
                p.narrowPatterns = new int[]{
                        AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_BOTTOM,
                        AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_OFF
                };
                p.wideEnabled[0] = true;
                p.wideEnabled[1] = true;
                p.wideEnabled[4] = true;
                p.wideThresholds[0] = roundThresh(p.wideThresholds[0] + 0.08f);
                p.widePatterns[0] = AudioAnalyzer.PATTERN_ALL;
                p.widePatterns[1] = AudioAnalyzer.PATTERN_BOTTOM;
                p.widePatterns[4] = AudioAnalyzer.PATTERN_TOP;
            } else if (roleType == 5) { // Мелоди-Трекер: 60 Гц -> Низ, 500 Гц -> Лево, 1 кГц -> Верх, 2 кГц -> Право
                p.narrowPatterns = new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM,
                        AudioAnalyzer.PATTERN_BOTTOM,
                        AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT_OR_RIGHT
                };
                p.wideEnabled[1] = true;
                p.wideEnabled[4] = true;
                p.wideEnabled[5] = true;
                p.wideEnabled[6] = true;
                p.widePatterns[1] = AudioAnalyzer.PATTERN_BOTTOM;
                p.widePatterns[4] = AudioAnalyzer.PATTERN_LEFT;
                p.widePatterns[5] = AudioAnalyzer.PATTERN_TOP;
                p.widePatterns[6] = AudioAnalyzer.PATTERN_RIGHT;
            } else if (roleType == 2) { // Атмосферный стерео: 60 Гц -> Низ, 500 Гц -> Лево, 2 кГц -> Право, 8 кГц -> Верх
                p.narrowPatterns = new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM,
                        AudioAnalyzer.PATTERN_BOTTOM,
                        AudioAnalyzer.PATTERN_LEFT_OR_RIGHT,
                        AudioAnalyzer.PATTERN_TOP
                };
                p.wideEnabled[1] = true;
                p.wideEnabled[4] = true;
                p.wideEnabled[6] = true;
                p.wideEnabled[9] = true;
                p.widePatterns[1] = AudioAnalyzer.PATTERN_BOTTOM;
                p.widePatterns[4] = AudioAnalyzer.PATTERN_LEFT;
                p.widePatterns[6] = AudioAnalyzer.PATTERN_RIGHT;
                p.widePatterns[9] = AudioAnalyzer.PATTERN_TOP;
            } else if (roleType == 3) { // Драйв: Суб-дроп -> Все, Кик -> Низ, Снейр/Лид -> Верх, Хэты -> Лево/Право по очереди
                p.narrowThresholds[0] = roundThresh(p.narrowThresholds[0] + 0.06f);
                p.narrowPatterns = new int[]{
                        AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_BOTTOM,
                        AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT_OR_RIGHT
                };
                p.wideEnabled[0] = true;
                p.wideEnabled[1] = true;
                p.wideEnabled[mainMidBand] = true;
                p.wideEnabled[9] = true;
                p.wideThresholds[0] = roundThresh(p.wideThresholds[0] + 0.06f);
                p.widePatterns[0] = AudioAnalyzer.PATTERN_ALL;
                p.widePatterns[1] = AudioAnalyzer.PATTERN_BOTTOM;
                p.widePatterns[mainMidBand] = AudioAnalyzer.PATTERN_TOP;
                p.widePatterns[9] = AudioAnalyzer.PATTERN_LEFT_OR_RIGHT;
            } else { // Style 1: Баланс — 60 Гц -> Низ, Снейр/Мелодия -> Верх, 8 кГц Хэты -> Лево/Право по очереди + опц. Суб 30 Гц -> Верх+Низ
                p.narrowPatterns = new int[]{
                        AudioAnalyzer.PATTERN_TOP_BOTTOM,
                        AudioAnalyzer.PATTERN_BOTTOM,
                        AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT_OR_RIGHT
                };
                if (subHeavy) {
                    p.wideEnabled[0] = true;
                    p.wideThresholds[0] = roundThresh(p.wideThresholds[0] + 0.06f);
                    p.widePatterns[0] = AudioAnalyzer.PATTERN_TOP_BOTTOM;
                }
                p.wideEnabled[1] = true;
                p.wideEnabled[mainMidBand] = true;
                p.wideEnabled[9] = true;
                p.widePatterns[1] = AudioAnalyzer.PATTERN_BOTTOM;
                p.widePatterns[mainMidBand] = AudioAnalyzer.PATTERN_TOP;
                p.widePatterns[9] = AudioAnalyzer.PATTERN_LEFT_OR_RIGHT;
            }
        }
    }

    private static void buildTestingCatalog(List<AudioPreset> list, int model) {
        boolean isNeo5 = (model == DeviceModelManager.MODEL_GT_NEO_5);

        // =========================================================================
        // TRACK 1: Bad Computer - 32n (Chiptune Complextro / Electro House 128 BPM)
        // =========================================================================

        // Test 1: Вариант 1 (Глубокий 12-полосный — Комплексный баланс)
        addDeepWidePreset(list, model, "Testing", "test1_v1",
                "Test 1: Вариант 1",
                1.46f, 58, 0.08f, 26, 190, true, 14.0f, false, 0.10f, true,
                new float[]{1.85f, 1.70f, 1.45f, 1.30f, 1.60f, 1.75f, 1.65f, 1.45f, 1.35f, 1.40f, 1.25f, 1.15f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT, AudioAnalyzer.PATTERN_LEFT_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_LEFT, AudioAnalyzer.PATTERN_TOP_RIGHT, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new boolean[]{false, false, false, true, true, true, true, true, false, true, false, false}
        );

        // Test 1: Вариант 2 (Простой 4-полосный — Бит-Драйв и 16-е доли)
        addNarrowPreset(list, model, "Testing", "test1_v2",
                "Test 1: Вариант 2",
                AudioAnalyzer.STUDIO_MODE_FAST, 1.50f, 42, 0.10f, 22, 140,
                false, 15.0f, false, 0.08f, true,
                new float[]{1.60f, 1.50f, 1.40f, 1.10f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT_RIGHT, AudioAnalyzer.PATTERN_TOP
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE
                },
                new boolean[]{false, false, true, true}
        );

        // Test 1: Вариант 3 (Глубокий 4-полосный — Мелодический синтезатор)
        addNarrowPreset(list, model, "Testing", "test1_v3",
                "Test 1: Вариант 3",
                AudioAnalyzer.STUDIO_MODE_DEEP, 1.42f, 75, 0.06f, 32, 240,
                true, 13.0f, true, 0.12f, false,
                new float[]{1.45f, 1.35f, 1.50f, 1.30f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP_BOTTOM,
                        AudioAnalyzer.PATTERN_LEFT_RIGHT, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE
                },
                new boolean[]{false, false, true, true}
        );


        // =========================================================================
        // TRACK 2: Crankdat, Sofi - Whiplash (Heavy Bass House / Hybrid Trap / Dubstep)
        // =========================================================================

        // Test 2: Вариант 1 (Глубокий 12-полосный — Дроповый слэм)
        addDeepWidePreset(list, model, "Testing", "test2_v1",
                "Test 2: Вариант 1",
                1.50f, 46, 0.11f, 24, 150, false, 14.5f, false, 0.10f, true,
                new float[]{2.25f, 1.95f, 1.55f, 1.65f, 1.90f, 1.95f, 1.80f, 1.60f, 1.25f, 1.15f, 0.85f, 0.75f},
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT_RIGHT, AudioAnalyzer.PATTERN_LEFT_RIGHT, AudioAnalyzer.PATTERN_LEFT_RIGHT,
                        AudioAnalyzer.PATTERN_LEFT_RIGHT, AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_TOP_LEFT,
                        AudioAnalyzer.PATTERN_TOP_RIGHT, AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new boolean[]{true, false, false, true, true, true, true, true, false, true, false, false}
        );

        // Test 2: Вариант 2 (Глубокий 12-полосный — Саб Фокус 30 Гц)
        addDeepWidePreset(list, model, "Testing", "test2_v2",
                "Test 2: Вариант 2",
                1.46f, 62, 0.10f, 30, 210, false, 12.0f, false, 0.08f, true,
                new float[]{2.40f, 2.15f, 1.40f, 1.20f, 1.35f, 1.50f, 1.60f, 1.40f, 1.10f, 1.05f, 0.80f, 0.70f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT, AudioAnalyzer.PATTERN_LEFT_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_TOP_LEFT,
                        AudioAnalyzer.PATTERN_TOP_RIGHT, AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[]{false, false, false, false, true, true, true, false, false, true, false, false}
        );

        // Test 2: Вариант 3 (Простой 4-полосный — Бит-Слэм и Атака)
        addNarrowPreset(list, model, "Testing", "test2_v3",
                "Test 2: Вариант 3",
                AudioAnalyzer.STUDIO_MODE_FAST, 1.54f, 38, 0.12f, 20, 130,
                false, 15.5f, false, 0.08f, true,
                new float[]{1.80f, 1.60f, 1.50f, 1.00f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT_RIGHT, AudioAnalyzer.PATTERN_TOP
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF
                },
                new boolean[]{false, true, true, false}
        );


        // =========================================================================
        // TRACK 3: Rain Paris - Enemy (Modern Rock / Dark Pop / Alt Vocal Power)
        // =========================================================================

        // Test 3: Вариант 1 (Глубокий 12-полосный — Вокальный фокус)
        addDeepWidePreset(list, model, "Testing", "test3_v1",
                "Test 3: Вариант 1",
                1.42f, 115, 0.05f, 38, 280, true, 12.0f, false, 0.10f, false,
                new float[]{1.35f, 1.30f, 1.25f, 1.40f, 1.65f, 1.85f, 1.80f, 1.60f, 1.45f, 1.40f, 1.30f, 1.20f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT, AudioAnalyzer.PATTERN_LEFT_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_LEFT, AudioAnalyzer.PATTERN_TOP_RIGHT, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new boolean[]{false, false, false, true, true, true, true, true, true, true, false, false}
        );

        // Test 3: Вариант 2 (Глубокий 12-полосный — Стена звука и гитары)
        addDeepWidePreset(list, model, "Testing", "test3_v2",
                "Test 3: Вариант 2",
                1.45f, 90, 0.07f, 32, 240, true, 13.0f, true, 0.12f, true,
                new float[]{1.60f, 1.55f, 1.50f, 1.65f, 1.75f, 1.70f, 1.65f, 1.55f, 1.35f, 1.25f, 1.10f, 1.00f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT_RIGHT, AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_LEFT, AudioAnalyzer.PATTERN_TOP_RIGHT, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new boolean[]{false, false, false, true, true, true, true, true, false, true, false, false}
        );

        // Test 3: Вариант 3 (Глубокий 4-полосный — Рок-Ударные и Акустика)
        addNarrowPreset(list, model, "Testing", "test3_v3",
                "Test 3: Вариант 3",
                AudioAnalyzer.STUDIO_MODE_DEEP, 1.44f, 78, 0.07f, 30, 220,
                true, 12.5f, false, 0.10f, true,
                new float[]{1.40f, 1.55f, 1.50f, 1.20f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT_RIGHT, AudioAnalyzer.PATTERN_TOP
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE
                },
                new boolean[]{false, false, true, true}
        );


        // =========================================================================
        // TRACK 4: Telomic, Sam M - Underwater (Liquid DnB / Soulful 174 BPM)
        // =========================================================================

        // Test 4: Вариант 1 (Глубокий 12-полосный — Скользящий Саб и Воздух)
        addDeepWidePreset(list, model, "Testing", "test4_v1",
                "Test 4: Вариант 1",
                1.44f, 72, 0.06f, 30, 220, true, 13.5f, false, 0.10f, false,
                new float[]{2.10f, 1.90f, 1.35f, 1.20f, 1.40f, 1.55f, 1.50f, 1.45f, 1.40f, 1.35f, 1.25f, 1.15f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT, AudioAnalyzer.PATTERN_LEFT_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_LEFT, AudioAnalyzer.PATTERN_TOP_RIGHT, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new boolean[]{false, false, false, true, true, true, true, true, false, true, false, false}
        );

        // Test 4: Вариант 2 (Глубокий 12-полосный — Быстрый Брейкбит 174 BPM)
        addDeepWidePreset(list, model, "Testing", "test4_v2",
                "Test 4: Вариант 2",
                1.48f, 50, 0.09f, 22, 150, false, 15.0f, false, 0.08f, true,
                new float[]{1.80f, 1.70f, 1.50f, 1.35f, 1.45f, 1.55f, 1.50f, 1.65f, 1.50f, 1.40f, 1.20f, 1.10f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_LEFT_RIGHT, AudioAnalyzer.PATTERN_LEFT, AudioAnalyzer.PATTERN_RIGHT,
                        AudioAnalyzer.PATTERN_TOP_LEFT, AudioAnalyzer.PATTERN_TOP_RIGHT, AudioAnalyzer.PATTERN_TOP,
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE,
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL
                },
                new boolean[]{false, false, false, true, true, true, true, true, false, true, false, false}
        );

        // Test 4: Вариант 3 (Глубокий 4-полосный — Атмосферное погружение)
        addNarrowPreset(list, model, "Testing", "test4_v3",
                "Test 4: Вариант 3",
                AudioAnalyzer.STUDIO_MODE_DEEP, 1.38f, 130, 0.04f, 45, 300,
                true, 10.0f, true, 0.12f, false,
                new float[]{1.70f, 1.30f, 1.40f, 1.35f},
                new int[]{
                        AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP_BOTTOM,
                        AudioAnalyzer.PATTERN_LEFT_RIGHT, AudioAnalyzer.PATTERN_ALL
                },
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL,
                        AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_COLOR_CYCLE
                },
                new boolean[]{false, false, true, true}
        );
    }

    private static void addNarrowPreset(
            List<AudioPreset> list,
            int model,
            String subgenre,
            String idSuffix,
            String name,
            int studioMode,
            float sens,
            int decayMs,
            float gateThresh,
            int minHoldMs,
            int maxHoldMs,
            boolean fInterp,
            float fInterpSpeed,
            boolean variation,
            float varDepth,
            boolean limiter,
            float[] narrow4Gains,
            int[] gt5Patterns,
            int[] neo5Patterns,
            boolean[] neo5ColorCycle
    ) {
        boolean isNeo5 = (model == DeviceModelManager.MODEL_GT_NEO_5);
        String fullId = isNeo5 ? ("neo5_" + idSuffix) : idSuffix;
        boolean isContinuous = "test4_v3".equals(idSuffix);
        boolean isBeatSlam = "test2_v3".equals(idSuffix);
        float loudnessOffset = computeLoudnessOffset(sens, gateThresh);

        AudioPreset p = new AudioPreset(fullId, name, true, model, subgenre);

        p.studioAnalysisMode = studioMode;
        p.spectrumMode = AudioAnalyzer.SPECTRUM_MODE_NARROW;
        p.fftSize = (studioMode == AudioAnalyzer.STUDIO_MODE_DEEP) ? 2048 : 1024;
        p.useTukeyWindow = false;
        p.patternIndex = AudioAnalyzer.PATTERN_ALL;
        p.sensitivity = 1.30f;
        p.decayMs = Math.max(44, Math.min(isContinuous ? 115 : 92, decayMs));
        p.diagramIntervalMs = 10;
        p.spectrumVisualGain = 1.00f;
        p.enableBandThreshold = true;
        p.enableBluetoothDelay = false;
        p.bluetoothDelayMs = 150;
        p.enableOnset = !isContinuous;
        p.enableLoudnessGate = true;
        p.loudnessGateThreshold = tuneGate(gateThresh);
        p.enableMinHoldTime = true;
        p.minHoldTimeMs = mapToMinHoldRange(minHoldMs);
        p.enableMaxHoldTime = true;
        p.maxHoldTimeMs = Math.max(145, Math.min(isContinuous ? 290 : 230, maxHoldMs));
        p.enableFInterp = isContinuous || fInterp;
        p.fInterpSpeed = fInterpSpeed;
        p.enableRandomVariation = false;
        p.randomVariationDepth = 0.08f;
        p.enableLimiter = false;

        float[] tunedNarrow = new float[4];
        for (int i = 0; i < 4; i++) {
            tunedNarrow[i] = tuneGain(narrow4Gains[i]);
        }
        p.narrowGains = tunedNarrow;
        p.narrowThresholds = computeModernNarrowThresholds(loudnessOffset, isContinuous);
        p.narrowEnabled = isBeatSlam ? new boolean[]{true, true, true, false} : new boolean[]{true, true, true, true};
        if (isNeo5) {
            p.narrowPatterns = neo5Patterns;
            p.narrowColorCycle = neo5ColorCycle;
        } else {
            p.narrowPatterns = isBeatSlam ?
                    new int[]{AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_OFF} :
                    new int[]{AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_LEFT_OR_RIGHT};
            p.narrowColorCycle = new boolean[]{false, false, false, false};
        }
        p.narrowOrRandom = new boolean[]{false, false, false, false};

        // Wide fallback 12 полос
        p.wideGains = new float[]{
                tunedNarrow[0], tunedNarrow[1], tunedNarrow[1] * 0.98f, tunedNarrow[2] * 0.98f,
                tunedNarrow[2], tunedNarrow[2], tunedNarrow[2] * 1.01f, tunedNarrow[3] * 0.98f,
                tunedNarrow[3], tunedNarrow[3] * 1.02f, tunedNarrow[3] * 0.96f, tunedNarrow[3] * 0.92f
        };
        p.wideThresholds = computeModernWideThresholds(loudnessOffset, isContinuous);
        p.wideEnabled = new boolean[]{true, true, false, false, true, false, false, false, false, !isBeatSlam, false, false};
        p.widePatterns = isNeo5 ?
                new int[]{
                        AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_ALL, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_FLASH_AND_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_COLOR_CYCLE, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                } :
                new int[]{
                        AudioAnalyzer.PATTERN_TOP_BOTTOM, AudioAnalyzer.PATTERN_BOTTOM, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_TOP, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF,
                        AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_LEFT_OR_RIGHT, AudioAnalyzer.PATTERN_OFF, AudioAnalyzer.PATTERN_OFF
                };
        p.wideColorCycle = isNeo5 ?
                new boolean[]{false, false, false, false, true, false, false, false, false, !isBeatSlam, false, false} :
                new boolean[12];
        p.wideOrRandom = new boolean[12];

        list.add(p);
    }

    private static int mapToMinHoldRange(int originalMs) {
        // Crisp 38..68 ms range keeps fast beats cleanly separated while avoiding micro-blinks
        if (originalMs <= 22) return 38;
        if (originalMs >= 45) return 66;
        float norm = (originalMs - 22f) / 23f;
        return Math.round(38f + norm * 28f);
    }
}
