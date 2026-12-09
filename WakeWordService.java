package com.jarvis.ai;

import android.app.Service;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.os.Handler;
import android.os.Looper;
import android.speech.SpeechRecognizer;
import android.speech.RecognizerIntent;
import android.speech.RecognitionListener;
import android.speech.SpeechRecognizer;
import android.content.pm.ServiceInfo;

import java.util.ArrayList;
import java.util.Locale;

public class WakeWordService extends Service {

    private SpeechRecognizer recognizer;
    private Intent speechIntent;
    private Handler handler;
    private boolean running = false;

    private static final String CHANNEL_ID = "jarvis_voice_channel";

    @Override
    public void onCreate() {
        super.onCreate();
        handler = new Handler(Looper.getMainLooper());
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        Notification notification = new Notification.Builder(this, CHANNEL_ID)
                .setContentTitle("JARVIS ULTRA")
                .setContentText("Voice assistant is listening")
                .setSmallIcon(android.R.drawable.ic_btn_speak_now)
                .build();

        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(1, notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE);
        } else {
            startForeground(1, notification);
        }

        if (!running) {
            running = true;
            startListening();
        }

        return START_STICKY;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "JARVIS Voice Service",
                    NotificationManager.IMPORTANCE_LOW
            );

            NotificationManager manager =
                    getSystemService(NotificationManager.class);

            manager.createNotificationChannel(channel);
        }
    }

    private void startListening() {
        if (!running) return;

        if (!SpeechRecognizer.isRecognitionAvailable(this)) return;

        if (recognizer != null) {
            recognizer.destroy();
        }

        recognizer = SpeechRecognizer.createSpeechRecognizer(this);

        speechIntent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        speechIntent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );
        speechIntent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "en-IN"
        );
        speechIntent.putExtra(
                RecognizerIntent.EXTRA_PARTIAL_RESULTS,
                false
        );

        recognizer.setRecognitionListener(new RecognitionListener() {

            @Override
            public void onReadyForSpeech(android.os.Bundle params) {}

            @Override
            public void onBeginningOfSpeech() {}

            @Override
            public void onRmsChanged(float rmsdB) {}

            @Override
            public void onBufferReceived(byte[] buffer) {}

            @Override
            public void onEndOfSpeech() {}

            @Override
            public void onError(int error) {
                restartListening();
            }

            @Override
            public void onResults(android.os.Bundle results) {
                ArrayList<String> matches =
                        results.getStringArrayList(
                                SpeechRecognizer.RESULTS_RECOGNITION
                        );

                if (matches != null && !matches.isEmpty()) {
                    String voice = matches.get(0).toLowerCase(Locale.ROOT);

                    if (voice.contains("hey jarvis")
                            || voice.contains("हे जार्विस")) {

                        Intent openApp = new Intent(
                                WakeWordService.this,
                                MainActivity.class
                        );

                        openApp.addFlags(
                                Intent.FLAG_ACTIVITY_NEW_TASK
                                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
                        );

                        startActivity(openApp);
                    }
                }

                restartListening();
            }

            @Override
            public void onPartialResults(android.os.Bundle partialResults) {}

            @Override
            public void onEvent(int eventType, android.os.Bundle params) {}
        });

        try {
            recognizer.startListening(speechIntent);
        } catch (Exception e) {
            restartListening();
        }
    }

    private void restartListening() {
        if (handler != null && running) {
            handler.postDelayed(this::startListening, 1200);
        }
    }

    @Override
    public void onDestroy() {
        running = false;

        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
        }

        if (recognizer != null) {
            recognizer.destroy();
            recognizer = null;
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
              }
