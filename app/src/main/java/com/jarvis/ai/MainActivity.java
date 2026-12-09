
package com.jarvis.ai;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.RecognitionListener;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.net.Uri;

import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;
import java.io.*;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {

    private LinearLayout chatLayout;
    private EditText input;
    private ScrollView scrollView;
    private TextToSpeech tts;
    private SpeechRecognizer speechRecognizer;

    private static final String API_URL =
        "https://jarvis-ai-brain.yaseenshaikh4456.workers.dev/api/chat";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.rgb(3, 8, 23));
        getWindow().setNavigationBarColor(Color.rgb(3, 8, 23));

        buildInterface();

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("hi", "IN"));
            }
        });

        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
            speechRecognizer.setRecognitionListener(new RecognitionListener() {
                @Override public void onReadyForSpeech(Bundle params) {}
                @Override public void onBeginningOfSpeech() {}
                @Override public void onRmsChanged(float rmsdB) {}
                @Override public void onBufferReceived(byte[] buffer) {}
                @Override public void onEndOfSpeech() {}

                @Override
                public void onError(int error) {
                    addMessage("JARVIS", "आवाज़ समझ नहीं आई। दोबारा कोशिश करें।");
                }

                @Override
                public void onResults(Bundle results) {
                    ArrayList<String> data =
                        results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);

                    if (data != null && !data.isEmpty()) {
                        input.setText(data.get(0));
                        sendMessage();
                    }
                }

                @Override public void onPartialResults(Bundle partialResults) {}
                @Override public void onEvent(int eventType, Bundle params) {}
            });
        }
    }

    private void buildInterface() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18, 18, 18, 12);
        root.setBackgroundColor(Color.rgb(3, 8, 23));

        TextView title = new TextView(this);
        title.setText("JARVIS ULTRA");
        title.setTextColor(Color.rgb(0, 190, 255));
        title.setTextSize(25);
        title.setGravity(Gravity.CENTER);
        title.setPadding(8, 15, 8, 8);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Your Personal AI Assistant");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(5, 0, 5, 15);
        root.addView(subtitle);

        scrollView = new ScrollView(this);
        chatLayout = new LinearLayout(this);
        chatLayout.setOrientation(LinearLayout.VERTICAL);
        chatLayout.setPadding(5, 10, 5, 10);

        scrollView.addView(chatLayout);
        root.addView(scrollView,
            new LinearLayout.LayoutParams(
                -1, 0, 1
            )
        );

        TextView quickTitle = new TextView(this);
        quickTitle.setText("QUICK ACTIONS");
        quickTitle.setTextColor(Color.rgb(0, 190, 255));
        quickTitle.setPadding(5, 8, 5, 8);
        root.addView(quickTitle);

        LinearLayout quickRow = new LinearLayout(this);
        quickRow.setOrientation(LinearLayout.HORIZONTAL);

        addQuickButton(quickRow, "YouTube", v -> openApp("com.google.android.youtube"));
        addQuickButton(quickRow, "WhatsApp", v -> openApp("com.whatsapp"));
        addQuickButton(quickRow, "Google", v -> openGoogle());

        root.addView(quickRow);

        LinearLayout inputRow = new LinearLayout(this);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);
        inputRow.setPadding(0, 12, 0, 5);

        input = new EditText(this);
        input.setHint("Ask JARVIS anything...");
        input.setHintTextColor(Color.GRAY);
        input.setTextColor(Color.WHITE);
        input.setSingleLine(true);
        input.setBackgroundColor(Color.rgb(20, 32, 55));

        inputRow.addView(input,
            new LinearLayout.LayoutParams(0, 55, 1)
        );

        Button mic = new Button(this);
        mic.setText("🎙");
        mic.setOnClickListener(v -> startVoice());
        inputRow.addView(mic);

        Button send = new Button(this);
        send.setText("SEND");
        send.setOnClickListener(v -> sendMessage());
        inputRow.addView(send);

        root.addView(inputRow);
        setContentView(root);

        addMessage("JARVIS", "Hello! How can I help?");
    }

    private void addQuickButton(
        LinearLayout row, String text, View.OnClickListener listener
    ) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(11);
        button.setOnClickListener(listener);

        row.addView(button,
            new LinearLayout.LayoutParams(0, 48, 1)
        );
    }

    private void addMessage(String sender, String message) {
        TextView text = new TextView(this);
        text.setText(sender + ": " + message);
        text.setTextColor(Color.WHITE);
        text.setTextSize(15);
        text.setPadding(12, 12, 12, 12);
        text.setBackgroundColor(Color.rgb(17, 31, 54));

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 5, 0, 8);

        chatLayout.addView(text, params);
        scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));
    }

    private void sendMessage() {
        String message = input.getText().toString().trim();

        if (message.isEmpty()) return;

        input.setText("");
        addMessage("YOU", message);

        String lower = message.toLowerCase(Locale.ROOT);

        if (lower.contains("open youtube") ||
            lower.contains("youtube kholo")) {
            openApp("com.google.android.youtube");
            return;
        }

        if (lower.contains("open whatsapp") ||
            lower.contains("whatsapp kholo")) {
            openApp("com.whatsapp");
            return;
        }

        if (lower.contains("call ")) {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            startActivity(intent);
            return;
        }

        if (lower.contains("google search")) {
            openGoogle();
            return;
        }

        askAI(message);
    }

    private void askAI(String prompt) {
        addMessage("JARVIS", "Thinking...");

        new Thread(() -> {
            HttpURLConnection connection = null;

            try {
                URL url = new URL(API_URL);
                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setConnectTimeout(20000);
                connection.setReadTimeout(20000);
                connection.setDoOutput(true);
                connection.setRequestProperty(
                    "Content-Type", "application/json"
                );

                JSONObject request = new JSONObject();
                request.put("prompt",
                    "Reply naturally and briefly by default. " +
                    "For greetings, answer in one short sentence. " +
                    "Give details only when asked. User message: " + prompt
                );

                OutputStream output = connection.getOutputStream();
                output.write(request.toString().getBytes("UTF-8"));
                output.close();

                InputStream stream =
                    connection.getResponseCode() < 400
                    ? connection.getInputStream()
                    : connection.getErrorStream();

                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(stream)
                );

                StringBuilder result = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }

                reader.close();

                JSONObject response =
                    new JSONObject(result.toString());

                String reply = response.optString("response");

                if (reply.isEmpty()) reply = response.optString("reply");
                if (reply.isEmpty()) reply = response.optString("answer");
                if (reply.isEmpty()) reply = response.optString("result");
                if (reply.isEmpty()) reply = response.optString("text");
                if (reply.isEmpty()) reply = response.optString("output");

                if (reply.isEmpty()) {
                    reply = "Sorry, I could not understand the response.";
                }

                final String finalReply = reply;

                runOnUiThread(() -> {
                    addMessage("JARVIS", finalReply);

                    if (tts != null) {
                        tts.speak(finalReply,
                            TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply");
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                    addMessage("JARVIS",
                        "Connection problem. Please try again.")
                );
            } finally {
                if (connection != null) connection.disconnect();
            }
        }).start();
    }

    private void startVoice() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                new String[]{Manifest.permission.RECORD_AUDIO}, 10
            );
            return;
        }

        if (speechRecognizer == null) {
            addMessage("JARVIS", "Voice recognition is not available.");
            return;
        }

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN");
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN");

        speechRecognizer.startListening(intent);
    }

    private void openApp(String packageName) {
        Intent intent = getPackageManager()
            .getLaunchIntentForPackage(packageName);

        if (intent != null) {
            startActivity(intent);
        } else {
            addMessage("JARVIS", "App is not installed.");
        }
    }

    private void openGoogle() {
        Intent intent = new Intent(
            Intent.ACTION_WEB_SEARCH
        );
        intent.putExtra("query", "Google");
        startActivity(intent);
    }

    @Override
    public void onRequestPermissionsResult(
        int requestCode, String[] permissions, int[] grantResults
    ) {
        super.onRequestPermissionsResult(
            requestCode, permissions, grantResults
        );

        if (requestCode == 10 &&
            grantResults.length > 0 &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startVoice();
        }
    }

    @Override
    protected void onDestroy() {
        if (speechRecognizer != null) {
            speechRecognizer.destroy();
        }

        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }

        super.onDestroy();
    }
          }
            
