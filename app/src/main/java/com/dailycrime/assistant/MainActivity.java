package com.dailycrime.assistant;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    // সার্ভার চালু হলে এখানে সার্ভারের ঠিকানা বসবে
    private static final String SERVER_URL = "https://YOUR-SERVER-URL/chat";

    private TextView statusText;
    private TextView resultText;
    private SpeechRecognizer recognizer;
    private TextToSpeech tts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(Color.parseColor("#020B16"));
        root.setPadding(40, 60, 40, 40);

        TextView title = new TextView(this);
        title.setText("ডেইলি ক্রাইম সহকারী");
        title.setTextColor(Color.parseColor("#00E5FF"));
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView mic = new TextView(this);
        mic.setText("🎙️");
        mic.setTextSize(70);
        mic.setGravity(Gravity.CENTER);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(Color.parseColor("#003B4D"));
        circle.setStroke(6, Color.parseColor("#00E5FF"));
        mic.setBackground(circle);
        LinearLayout.LayoutParams micParams = new LinearLayout.LayoutParams(420, 420);
        micParams.topMargin = 60;
        micParams.bottomMargin = 40;
        mic.setLayoutParams(micParams);
        mic.setOnClickListener(v -> startListening());
        root.addView(mic);

        statusText = new TextView(this);
        statusText.setText("মাইকে চাপ দিয়ে বাংলায় বলুন");
        statusText.setTextColor(Color.WHITE);
        statusText.setTextSize(18);
        statusText.setGravity(Gravity.CENTER);
        root.addView(statusText);

        resultText = new TextView(this);
        resultText.setText("");
        resultText.setTextColor(Color.parseColor("#B2EBF2"));
        resultText.setTextSize(17);
        resultText.setGravity(Gravity.CENTER);
        resultText.setPadding(10, 30, 10, 30);
        root.addView(resultText);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        row.addView(makeButton("ফেসবুক", v -> openApp("com.facebook.katana", "https://facebook.com")));
        row.addView(makeButton("হোয়াটসঅ্যাপ", v -> openApp("com.whatsapp", "https://whatsapp.com")));
        row.addView(makeButton("ইউটিউব", v -> openApp("com.google.android.youtube", "https://youtube.com")));
        row.addView(makeButton("পত্রিকা", v -> openUrl("https://www.prothomalo.com")));
        root.addView(row);

        setContentView(root);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("bn", "BD"));
            }
        });
    }

    private Button makeButton(String text, android.view.View.OnClickListener listener) {
        Button b = new Button(this);
        b.setText(text);
        b.setOnClickListener(listener);
        return b;
    }

    private void startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            statusText.setText("এই মোবাইলে ভয়েস সার্ভিস নাই");
            return;
        }
        if (recognizer != null) recognizer.destroy();
        recognizer = SpeechRecognizer.createSpeechRecognizer(this);
        recognizer.setRecognitionListener(new RecognitionListener() {
            public void onReadyForSpeech(Bundle p) { statusText.setText("শুনছি, বলুন..."); }
            public void onBeginningOfSpeech() {}
            public void onRmsChanged(float r) {}
            public void onBufferReceived(byte[] b) {}
            public void onEndOfSpeech() { statusText.setText("ভাবছি..."); }
            public void onError(int e) { statusText.setText("শুনতে পাইনি, আবার চাপ দিন"); }
            public void onResults(Bundle results) {
                ArrayList<String> list = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (list != null && !list.isEmpty()) handleCommand(list.get(0));
            }
            public void onPartialResults(Bundle p) {}
            public void onEvent(int t, Bundle p) {}
        });
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD");
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false);
        recognizer.startListening(intent);
    }

    private void handleCommand(String text) {
        resultText.setText("আপনি বললেন: " + text);
        String t = text.toLowerCase();
        if (t.contains("ফেসবুক") || t.contains("facebook")) {
            speak("ফেসবুক খুলছি");
            openApp("com.facebook.katana", "https://facebook.com");
        } else if (t.contains("হোয়াটসঅ্যাপ") || t.contains("whatsapp")) {
            speak("হোয়াটসঅ্যাপ খুলছি");
            openApp("com.whatsapp", "https://whatsapp.com");
        } else if (t.contains("ইউটিউব") || t.contains("youtube")) {
            speak("ইউটিউব খুলছি");
            openApp("com.google.android.youtube", "https://youtube.com");
        } else if (t.contains("পত্রিকা") || t.contains("খবর")) {
            speak("পত্রিকা খুলছি");
            openUrl("https://www.prothomalo.com");
        } else if (t.contains("সময়") || t.contains("কয়টা বাজে")) {
            String time = new SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(new Date());
            speak("এখন সময় " + time);
            resultText.setText("এখন সময় " + time);
        } else if (t.contains("তারিখ") || t.contains("আজ")) {
            String date = new SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH).format(new Date());
            speak("আজকের তারিখ " + date);
            resultText.setText("আজকের তারিখ " + date);
        } else {
            askAI(text);
        }
        statusText.setText("মাইকে চাপ দিয়ে বাংলায় বলুন");
    }

    private void askAI(String message) {
        if (SERVER_URL.contains("YOUR-SERVER-URL")) {
            String reply = "AI সার্ভার এখনো চালু হয়নি বস। সার্ভার চালু হলে আমি এই প্রশ্নের উত্তর দেবো।";
            resultText.setText(reply);
            speak(reply);
            return;
        }
        new Thread(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(SERVER_URL).openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                conn.setDoOutput(true);
                JSONObject body = new JSONObject();
                body.put("message", message);
                OutputStream os = conn.getOutputStream();
                os.write(body.toString().getBytes("UTF-8"));
                os.close();
                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                String reply = new JSONObject(sb.toString()).optString("reply", "উত্তর পাইনি");
                runOnUiThread(() -> {
                    resultText.setText(reply);
                    speak(reply);
                });
            } catch (Exception e) {
                runOnUiThread(() -> resultText.setText("সার্ভারে যোগাযোগ করা গেলো না"));
            }
        }).start();
    }

    private void speak(String text) {
        if (tts != null) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "reply");
    }

    private void openApp(String pkg, String fallbackUrl) {
        Intent intent = getPackageManager().getLaunchIntentForPackage(pkg);
        if (intent != null) startActivity(intent);
        else openUrl(fallbackUrl);
    }

    private void openUrl(String url) {
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }

    @Override
    protected void onDestroy() {
        if (recognizer != null) recognizer.destroy();
        if (tts != null) tts.shutdown();
        super.onDestroy();
    }
}
