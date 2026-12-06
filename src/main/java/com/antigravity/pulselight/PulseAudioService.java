package com.antigravity.pulselight;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioPlaybackCaptureConfiguration;
import android.media.AudioRecord;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

public class PulseAudioService extends Service {
    private static final String TAG = "PulseAudioService";
    private static final String CHANNEL_ID = "pulse_audio_engine_channel";
    private static final int NOTIFICATION_ID = 4096;

    public static final String EXTRA_RESULT_CODE = "extra_result_code";
    public static final String EXTRA_RESULT_DATA = "extra_result_data";

    public interface OnAudioFrameListener {
        void onAudioFrame(AudioAnalyzer.AnalysisResult result, int currentColor);
    }

    private static volatile OnAudioFrameListener sFrameListener = null;

    public static void setFrameListener(OnAudioFrameListener listener) {
        sFrameListener = listener;
    }

    private static Intent sLastProjectionData = null;
    private static int sLastProjectionResultCode = Activity.RESULT_CANCELED;
    private static MediaProjection sActiveMediaProjection = null;

    public static boolean hasProjectionData() {
        return sActiveMediaProjection != null;
    }

    private AudioAnalyzer mAnalyzer;
    private MediaProjection mMediaProjection;
    private AudioRecord mAudioRecord;
    private Thread mCaptureThread;
    private volatile boolean mIsRunning = false;
    private volatile boolean mIsEngineEnabled = true;

    private int mCurrentBeatColor = GlyphColorManager.DEFAULT_BLUE;
    private int mPreviousActiveMask = 0;

    private HandlerThread mDelayThread = null;
    private Handler mDelayHandler = null;
    private volatile int mLastScheduledMask = 0;

    private static volatile PulseAudioService sInstance = null;

    public static PulseAudioService getInstance() {
        return sInstance;
    }

    public static boolean isRunning() {
        return sInstance != null && sInstance.mIsRunning;
    }

    public static boolean isEngineEnabled() {
        return sInstance != null && sInstance.mIsRunning && sInstance.mIsEngineEnabled;
    }

    public static void pauseEngine() {
        if (sInstance != null) {
            sInstance.mIsEngineEnabled = false;
            clearDelayQueue();
            RealmeGlyphDriver.turnOffImmediate();
            sInstance.mPreviousActiveMask = 0;
            sInstance.mLastScheduledMask = 0;
            AudioAnalyzer.setEngineEnabled(sInstance, false);
            PulseLightingCoordinator.updateAllTiles(sInstance);
            PulseLightingCoordinator.notifyEngineStateChanged(false);
        }
    }

    public static void resumeEngine() {
        if (sInstance != null) {
            sInstance.mIsEngineEnabled = true;
            AudioAnalyzer.setEngineEnabled(sInstance, true);
            PulseLightingCoordinator.updateAllTiles(sInstance);
            PulseLightingCoordinator.notifyEngineStateChanged(true);
        }
    }

    public static void startAutoCalibration(AudioAnalyzer.CalibrationCallback callback) {
        if (sInstance != null && sInstance.mAnalyzer != null) {
            sInstance.mAnalyzer.startAutoCalibration(callback);
        }
    }

    public static void startAutoCalibration(int durationMs, boolean calibGains, boolean calibThresholds,
                                            boolean calibSens, boolean calibLoudness, boolean calibDecay,
                                            AudioAnalyzer.CalibrationCallback callback) {
        startAutoCalibration(durationMs, calibGains, calibThresholds, calibSens, calibLoudness, calibDecay, true, callback);
    }

    public static void startAutoCalibration(int durationMs, boolean calibGains, boolean calibThresholds,
                                            boolean calibSens, boolean calibLoudness, boolean calibDecay,
                                            boolean calibMinHold, AudioAnalyzer.CalibrationCallback callback) {
        if (sInstance != null && sInstance.mAnalyzer != null) {
            sInstance.mAnalyzer.startAutoCalibration(durationMs, calibGains, calibThresholds, calibSens, calibLoudness, calibDecay, calibMinHold, callback);
        }
    }

    public static void startDeepAutoCalibration(int durationMs, int patternStyleIndex, AudioAnalyzer.CalibrationCallback callback) {
        if (sInstance != null && sInstance.mAnalyzer != null) {
            sInstance.mAnalyzer.startDeepAutoCalibration(durationMs, patternStyleIndex, callback);
        }
    }

    public static boolean isCalibrating() {
        return sInstance != null && sInstance.mAnalyzer != null && sInstance.mAnalyzer.isCalibrating();
    }

    public static void resetAnalyzerDefaults(Context context) {
        if (sInstance != null && sInstance.mAnalyzer != null) {
            sInstance.mAnalyzer.resetToDefaults(context);
        }
    }

    public static void randomizeAnalyzerConfig(Context context) {
        if (sInstance != null && sInstance.mAnalyzer != null) {
            sInstance.mAnalyzer.generateRandomConfig(context);
        }
    }

    public static AudioAnalyzer getAnalyzer() {
        return (sInstance != null) ? sInstance.mAnalyzer : null;
    }

    public static void reloadSettings(Context context) {
        if (sInstance != null && sInstance.mAnalyzer != null && context != null) {
            sInstance.mAnalyzer.loadSettings(context);
            if (!sInstance.mAnalyzer.isBluetoothDelayEnabled()) {
                clearDelayQueue();
            }
        }
    }

    public static void syncLiveParams(AudioAnalyzer uiAnalyzer) {
        if (sInstance != null && sInstance.mAnalyzer != null && uiAnalyzer != null) {
            sInstance.mAnalyzer.copyLiveParamsFrom(uiAnalyzer);
            if (!sInstance.mAnalyzer.isBluetoothDelayEnabled()) {
                clearDelayQueue();
            }
        }
    }

    public static void clearDelayQueue() {
        if (sInstance != null) {
            sInstance.mLastScheduledMask = 0;
            if (sInstance.mDelayHandler != null) {
                sInstance.mDelayHandler.removeCallbacksAndMessages(null);
                sInstance.mDelayHandler.post(() -> {
                    if (sInstance.mPreviousActiveMask != 0) {
                        RealmeGlyphDriver.turnOff();
                        sInstance.mPreviousActiveMask = 0;
                    }
                });
            }
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        sInstance = this;
        RealmeGlyphDriver.init(this);
        mAnalyzer = new AudioAnalyzer(this);
        mDelayThread = new HandlerThread("PulseDelayDispatcher");
        mDelayThread.start();
        mDelayHandler = new Handler(mDelayThread.getLooper());
        createNotificationChannel();
    }

    public static void startEngine(Context context) {
        Intent intent = new Intent(context, PulseAudioService.class);
        if (hasProjectionData()) {
            intent.putExtra(EXTRA_RESULT_CODE, sLastProjectionResultCode);
            intent.putExtra(EXTRA_RESULT_DATA, sLastProjectionData);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent);
        } else {
            context.startService(intent);
        }
        AudioAnalyzer.setEngineEnabled(context, true);
        PulseLightingCoordinator.updateAllTiles(context);
        PulseLightingCoordinator.notifyEngineStateChanged(true);
    }

    public static void startSystemAudioEngine(Context context, int resultCode, Intent data) {
        sLastProjectionResultCode = resultCode;
        sLastProjectionData = (Intent) data.clone();

        Intent intent = new Intent(context, PulseAudioService.class);
        intent.putExtra(EXTRA_RESULT_CODE, resultCode);
        intent.putExtra(EXTRA_RESULT_DATA, data);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent);
        } else {
            context.startService(intent);
        }
        AudioAnalyzer.setEngineEnabled(context, true);
        PulseLightingCoordinator.updateAllTiles(context);
        PulseLightingCoordinator.notifyEngineStateChanged(true);
    }

    public static void stopEngine(Context context) {
        sActiveMediaProjection = null;
        sLastProjectionData = null;
        sLastProjectionResultCode = Activity.RESULT_CANCELED;
        if (sInstance != null) {
            sInstance.mIsRunning = false;
            sInstance.mMediaProjection = null;
            sInstance.stopCaptureThreadInternal();
        }
        clearDelayQueue();
        Intent intent = new Intent(context, PulseAudioService.class);
        context.stopService(intent);
        if (sInstance != null) {
            sInstance.stopSelf();
        }
        AudioAnalyzer.setEngineEnabled(context, false);
        RealmeGlyphDriver.turnOffImmediate();
        PulseLightingCoordinator.updateAllTiles(context);
        PulseLightingCoordinator.notifyEngineStateChanged(false);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startAsForeground();

        int resultCode = intent != null ? intent.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED) : Activity.RESULT_CANCELED;
        Intent resultData = intent != null ? intent.getParcelableExtra(EXTRA_RESULT_DATA) : null;

        if (sActiveMediaProjection != null) {
            mMediaProjection = sActiveMediaProjection;
            Log.i(TAG, "Reusing existing active MediaProjection for engine restart");
        } else if (resultCode == Activity.RESULT_OK && resultData != null) {
            MediaProjectionManager mpm = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
            if (mpm != null) {
                try {
                    mMediaProjection = mpm.getMediaProjection(resultCode, resultData);
                    if (mMediaProjection != null) {
                        sActiveMediaProjection = mMediaProjection;
                        mMediaProjection.registerCallback(new MediaProjection.Callback() {
                            @Override
                            public void onStop() {
                                Log.i(TAG, "MediaProjection stopped by system");
                                sActiveMediaProjection = null;
                                mMediaProjection = null;
                                sLastProjectionData = null;
                                sLastProjectionResultCode = Activity.RESULT_CANCELED;
                                stopEngine(PulseAudioService.this);
                            }
                        }, new Handler(Looper.getMainLooper()));
                        Log.i(TAG, "MediaProjection successfully obtained for system audio capture!");
                    }
                } catch (Throwable t) {
                    Log.e(TAG, "Failed to obtain MediaProjection", t);
                }
            }
        }

        startCaptureThread();
        return START_STICKY;
    }

    private void startAsForeground() {
        Intent openAppIntent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0)
        );

        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder = new Notification.Builder(this, CHANNEL_ID);
        } else {
            builder = new Notification.Builder(this);
        }

        builder.setContentTitle("Pulse Light Hub")
                .setContentText("Аудио-движок активен • Системный звук")
                .setSmallIcon(R.drawable.ic_qs_engine)
                .setContentIntent(pendingIntent)
                .setOngoing(true);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            builder.setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_DEFERRED);
        }

        Notification notification = builder.build();
        if (Build.VERSION.SDK_INT >= 34) { // Android 14+
            try {
                startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);
            } catch (Throwable t) {
                Log.w(TAG, "startForeground with mediaProjection type failed: " + t);
                try {
                    startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
                } catch (Throwable t2) {
                    startForeground(NOTIFICATION_ID, notification);
                }
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Pulse Audio Engine",
                    NotificationManager.IMPORTANCE_MIN
            );
            channel.setDescription("Фоновый аудио-движок подсветки");
            channel.setShowBadge(false);
            channel.enableLights(false);
            channel.enableVibration(false);
            channel.setSound(null, null);
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) {
                nm.createNotificationChannel(channel);
            }
        }
    }

    private synchronized void startCaptureThread() {
        if (mIsRunning) {
            if (mMediaProjection != null && (mAudioRecord == null || mAudioRecord.getRecordingState() != AudioRecord.RECORDSTATE_RECORDING)) {
                stopCaptureThreadInternal();
            } else {
                return;
            }
        }
        if (mMediaProjection == null) {
            Log.w(TAG, "No MediaProjection available - capture loop cannot start");
            mIsRunning = false;
            return;
        }

        mIsRunning = true;
        mIsEngineEnabled = true;

        mCaptureThread = new Thread(() -> {
            mAnalyzer.loadSettings(PulseAudioService.this);

            if (mMediaProjection != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                runPlaybackCaptureLoop(mMediaProjection);
            }
        }, "PulseAudioSystemLoop");

        mCaptureThread.setPriority(Thread.MAX_PRIORITY);
        mCaptureThread.start();
    }

    private synchronized void stopCaptureThreadInternal() {
        mIsRunning = false;
        if (mCaptureThread != null) {
            mCaptureThread.interrupt();
            mCaptureThread = null;
        }
        releaseAudioRecord();
    }

    /**
     * Captures internal digital system audio via AudioPlaybackCapture.
     * ZERO microphone usage, ZERO ambient noise.
     */
    private void runPlaybackCaptureLoop(MediaProjection projection) {
        Log.i(TAG, "Starting AudioPlaybackCapture loop (pure digital system sound, zero microphone)...");
        int sampleRate = 44100;
        int channelConfig = AudioFormat.CHANNEL_IN_MONO;
        int audioEncoding = AudioFormat.ENCODING_PCM_16BIT;
        int minBuf = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioEncoding);
        int bufferSize = Math.max(minBuf, 2048);

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                AudioPlaybackCaptureConfiguration.Builder configBuilder =
                        new AudioPlaybackCaptureConfiguration.Builder(projection);
                configBuilder.addMatchingUsage(AudioAttributes.USAGE_MEDIA);
                configBuilder.addMatchingUsage(AudioAttributes.USAGE_GAME);
                configBuilder.addMatchingUsage(AudioAttributes.USAGE_UNKNOWN);
                AudioPlaybackCaptureConfiguration captureConfig = configBuilder.build();

                AudioFormat audioFormat = new AudioFormat.Builder()
                        .setEncoding(audioEncoding)
                        .setSampleRate(sampleRate)
                        .setChannelMask(channelConfig)
                        .build();

                mAudioRecord = new AudioRecord.Builder()
                        .setAudioPlaybackCaptureConfig(captureConfig)
                        .setAudioFormat(audioFormat)
                        .setBufferSizeInBytes(bufferSize)
                        .build();

                if (mAudioRecord.getState() != AudioRecord.STATE_INITIALIZED) {
                    Log.e(TAG, "AudioPlaybackCapture AudioRecord failed to initialize");
                    releaseAudioRecord();
                    return;
                }

                mAudioRecord.startRecording();
                Log.i(TAG, "AudioPlaybackCapture recording ACTIVE (low-latency buffer=" + bufferSize + " bytes)");

                // 512-sample hop at 44100 Hz = 11.6 ms (~86.1 Hz tracking rate with 50-75% STFT overlap)
                short[] pcmBuffer = new short[512];
                boolean wasSilent = false;

                while (mIsRunning) {
                    int read = mAudioRecord.read(pcmBuffer, 0, pcmBuffer.length);
                    if (read <= 0) {
                        Thread.sleep(5);
                        continue;
                    }

                    if (!mIsEngineEnabled && !isCalibrating()) {
                        continue;
                    }

                    // Calculate average amplitude to detect digital silence / pause
                    long sum = 0;
                    for (int i = 0; i < read; i++) {
                        sum += Math.abs(pcmBuffer[i]);
                    }
                    float avgAmp = (float) sum / read;

                    if (avgAmp < 8.0f) {
                        // Digital silence: keep draining AudioRecord with ZERO sleep so resume has 0 ms backlog!
                        if (!wasSilent) {
                            wasSilent = true;
                            routeAnalysisResult(mAnalyzer.processSilence());
                        } else {
                            routeAnalysisResult(mAnalyzer.getEmptyResult());
                        }
                        continue;
                    }

                    wasSilent = false;
                    AudioAnalyzer.AnalysisResult result = mAnalyzer.processPcm(pcmBuffer, read, sampleRate);
                    routeAnalysisResult(result);
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "PlaybackCapture error: " + t.getMessage(), t);
        } finally {
            releaseAudioRecord();
        }
    }

    private void routeAnalysisResult(AudioAnalyzer.AnalysisResult result) {
        if (result == null || mDelayHandler == null) return;

        if (!mIsEngineEnabled && !isCalibrating()) {
            if (mPreviousActiveMask != 0 || mLastScheduledMask != 0) {
                clearDelayQueue();
                RealmeGlyphDriver.turnOffImmediate();
                mPreviousActiveMask = 0;
                mLastScheduledMask = 0;
            }
            return;
        }

        boolean delayEnabled = mAnalyzer != null && mAnalyzer.isBluetoothDelayEnabled();
        int delayMs = (mAnalyzer != null) ? mAnalyzer.getBluetoothDelayMs() : 0;

        // Always copy mutable AnalysisResult before crossing thread boundaries
        final AudioAnalyzer.AnalysisResult snapshot = result.copy();

        // Digital silence optimization: avoid flooding delay handler with duplicate empty frames
        if (snapshot.activeLedMask == 0 && mLastScheduledMask == 0) {
            OnAudioFrameListener listener = sFrameListener;
            if (listener != null) {
                listener.onAudioFrame(snapshot, mCurrentBeatColor);
            }
            return;
        }

        mLastScheduledMask = snapshot.activeLedMask;

        if (delayEnabled && delayMs > 0) {
            mDelayHandler.postDelayed(() -> dispatchAnalysisResult(snapshot, true), delayMs);
        } else {
            // Zero-lag UI equalizer path: send frame directly to UI without waiting behind Binder IPC
            OnAudioFrameListener listener = sFrameListener;
            if (listener != null) {
                listener.onAudioFrame(snapshot, mCurrentBeatColor);
            }
            mDelayHandler.post(() -> dispatchAnalysisResult(snapshot, false));
        }
    }

    private void dispatchAnalysisResult(AudioAnalyzer.AnalysisResult result, boolean notifyUi) {
        if (!mIsEngineEnabled && !isCalibrating()) {
            if (mPreviousActiveMask != 0) {
                RealmeGlyphDriver.turnOffImmediate();
                mPreviousActiveMask = 0;
            }
            return;
        }

        int colorMode = GlyphColorManager.getColorMode(PulseAudioService.this);
        boolean isNeo5 = DeviceModelManager.isGtNeo5(PulseAudioService.this);

        int targetMask = result.activeLedMask;
        if (isNeo5) {
            targetMask = (targetMask != 0) ? RealmeGlyphDriver.LED_ALL : 0;
            result.activeLedMask = targetMask;
        }

        int newlyLitBits = targetMask & ~mPreviousActiveMask;
        boolean isNewBeatOrAddition = result.isBeat || (newlyLitBits != 0);
        boolean maskChanged = (targetMask != mPreviousActiveMask);

        if (result.isColorCycle) {
            if (isNeo5) {
                mCurrentBeatColor = GlyphColorManager.getRandomNeo5Color();
            } else {
                mCurrentBeatColor = GlyphColorManager.getNextRainbowColor();
            }
            GlyphColorManager.setUnifiedColor(PulseAudioService.this, mCurrentBeatColor);
        } else if (colorMode == GlyphColorManager.COLOR_MODE_RANDOM) {
            // Only pick a new rainbow color on genuine beat/onset or newly added LED, NEVER when an LED turns off!
            if (isNewBeatOrAddition && targetMask != 0) {
                mCurrentBeatColor = GlyphColorManager.getNextRainbowColor();
            }
        } else {
            mCurrentBeatColor = GlyphColorManager.getUnifiedColor(PulseAudioService.this);
        }
        int currentColor = mCurrentBeatColor;

        if ((result.isBeat || maskChanged) && targetMask != 0) {
            RealmeGlyphDriver.flashSegment(targetMask, currentColor, 0);
            mPreviousActiveMask = targetMask;
        } else if (result.isColorCycle && (targetMask != 0 || mPreviousActiveMask != 0)) {
            int activeMask = (targetMask != 0) ? targetMask : mPreviousActiveMask;
            RealmeGlyphDriver.flashSegment(activeMask, currentColor, 0);
        } else if (targetMask == 0 && mPreviousActiveMask != 0) {
            RealmeGlyphDriver.turnOff();
            mPreviousActiveMask = 0;
        }

        if (notifyUi) {
            OnAudioFrameListener listener = sFrameListener;
            if (listener != null) {
                listener.onAudioFrame(result, currentColor);
            }
        }
    }

    private void releaseAudioRecord() {
        try {
            if (mAudioRecord != null) {
                if (mAudioRecord.getRecordingState() == AudioRecord.RECORDSTATE_RECORDING) {
                    mAudioRecord.stop();
                }
                mAudioRecord.release();
                mAudioRecord = null;
            }
        } catch (Throwable ignored) {}
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        super.onTaskRemoved(rootIntent);
        Log.i(TAG, "Application swiped from Recents, keeping audio engine running in background...");
    }

    @Override
    public void onDestroy() {
        mIsRunning = false;
        mIsEngineEnabled = false;
        if (mCaptureThread != null) {
            mCaptureThread.interrupt();
            mCaptureThread = null;
        }
        if (mAnalyzer != null) {
            mAnalyzer.cancelCalibration();
        }
        clearDelayQueue();
        if (mDelayThread != null) {
            mDelayThread.quitSafely();
            mDelayThread = null;
            mDelayHandler = null;
        }
        releaseAudioRecord();
        sActiveMediaProjection = null;
        sLastProjectionData = null;
        sLastProjectionResultCode = Activity.RESULT_CANCELED;
        mMediaProjection = null;
        RealmeGlyphDriver.turnOff();
        sInstance = null;
        PulseLightingCoordinator.updateAllTiles(this);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
