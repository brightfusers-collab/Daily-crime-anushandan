package com.dailycrime.assistant;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {

    String PAPER_URL = "https://www.crimeonusondhan.com";
    TextView status, heard;
    EditText input;
    TextToSpeech tts;
    SpeechRecognizer recognizer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 1);
        }

        tts = new TextToSpeech(this, statusCode -> {
            if (statusCode == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("bn", "BD"));
            }
        });

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(40, 40, 40, 40);
        root.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView title = new TextView(this);
        title.setText("ডেইলি ক্রাইম সহকারী");
        title.setTextSize(28);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        title.setBackgroundColor(Color.parseColor("#C62828"));
        title.setPadding(20, 30, 20, 30);
        root.addView(title);

        Button mic = new Button(this);
        mic.setText("🎤\nবলুন");
        mic.setTextSize(26);
        mic.setBackgroundColor(Color.parseColor("#2E7D32"));
        mic.setTextColor(Color.WHITE);
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(420, 420);
        mp.setMargins(0, 50, 0, 30);
        mic.setLayoutParams(mp);
        mic.setOnClickListener(v -> listen());
        root.addView(mic);

        status = new TextView(this);
        status.setText("মাইকে চাপ দিয়ে বাংলায় বলুন");
        status.setTextSize(19);
        status.setGravity(Gravity.CENTER);
        root.addView(status);

        heard = new TextView(this);
        heard.setTextSize(17);
        heard.setGravity(Gravity.CENTER);
        heard.setPadding(10, 20, 10, 20);
        root.addView(heard);

        input = new EditText(this);
        input.setHint("অথবা লিখুন: ফেসবুক খোলো");
        input.setTextSize(18);
        root.addView(input);

        Button runBtn = new Button(this);
        runBtn.setText("▶ কমান্ড চালান");
        runBtn.setTextSize(18);
        runBtn.setOnClickListener(v -> run(input.getText().toString()));
        root.addView(runBtn);

        String[][] btns = {
            {"📰 পত্রিকা খোলো", "পত্রিকা খোলো"},
            {"Facebook খোলো", "ফেসবুক খোলো"},
            {"WhatsApp খোলো", "হোয়াটসঅ্যাপ খোলো"},
            {"YouTube খোলো", "ইউটিউব খোলো"},
            {"📅 তারিখ ও সময়", "আজকে তারিখ কত"}
        };
        for (String[] b : btns) {
            Button btn = new Button(this);
            btn.setText(b[0]);
            btn.setTextSize(18);
            btn.setOnClickListener(v -> run(b[1]));
            root.addView(btn);
        }

        TextView help = new TextView(this);
        help.setText("\nযেভাবে বলবেন:\n"
            + "- ফেসবুক খোলো / পত্রিকা খোলো\n"
            + "- ইউটিউবে গান খোঁজো\n"
            + "- গুগলে আবহাওয়া খোঁজো\n"
            + "- কল করো 01898200668\n"
            + "- হোয়াটসঅ্যাপে পাঠাও আজকের পত্রিকা তৈরি\n"
            + "- নিউজ লেখো কাঞ্চনে দুর্ঘটনা\n"
            + "- আজকে তারিখ কত");
        help.setTextSize(16);
        root.addView(help);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    void say(String t) {
        status.setText(t);
        if (tts != null) tts.speak(t, TextToSpeech.QUEUE_FLUSH, null, "id1");
    }

    void listen() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            say("ভয়েস শোনা যাচ্ছে না, Google অ্যাপ চালু আছে কিনা দেখুন");
            return;
        }
        if (recognizer != null) recognizer.destroy();
        recognizer = SpeechRecognizer.createSpeechRecognizer(this);
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD");
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false);

        recognizer.setRecognitionListener(new RecognitionListener() {
            public void onReadyForSpeech(Bundle p) { status.setText("শুনছি... বলুন"); }
            public void onBeginningOfSpeech() {}
            public void onRmsChanged(float r) {}
            public void onBufferReceived(byte[] b) {}
            public void onEndOfSpeech() {}
            public void onError(int e) { say("শুনতে পাইনি, আবার বলুন"); }
            public void onResults(Bundle results) {
                ArrayList<String> list = results.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION);
                if (list != null && !list.isEmpty()) run(list.get(0));
            }
            public void onPartialResults(Bundle p) {}
            public void onEvent(int e, Bundle p) {}
        });
        recognizer.startListening(intent);
    }

    void openApp(String pkg, String url, String name) {
        say(name + " খুলছি");
        Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
        if (i != null) startActivity(i);
        else startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }

    void openUrl(String url) {
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }

    String bnToEn(String s) {
        String bn = "০১২৩৪৫৬৭৮৯";
        StringBuilder out = new StringBuilder();
        for (char c : s.toCharArray()) {
            int idx = bn.indexOf(c);
            out.append(idx >= 0 ? (char) ('0' + idx) : c);
        }
        return out.toString();
    }

    void run(String raw) {
        if (raw == null || raw.trim().isEmpty()) return;
        String t = raw.trim();
        heard.setText("আপনি বললেন: " + t);
        String num = bnToEn(t).replaceAll("[^0-9]", "");

        if (t.contains("কল") && num.length() >= 11) {
            say("কল করছি");
            openUrl("tel:" + num.substring(num.length() - 11));
            return;
        }
        if (t.contains("হোয়াটসঅ্যাপে পাঠাও")) {
            String msg = t.replace("হোয়াটসঅ্যাপে পাঠাও", "").trim();
            say("হোয়াটসঅ্যাপ খুলছি, কাকে পাঠাবেন বেছে নিন");
            openUrl("https://wa.me/?text=" + Uri.encode(msg));
            return;
        }
        if (t.contains("নিউজ লেখো") || t.contains("খবর লেখো")) {
            String body = t.replace("নিউজ লেখো", "").replace("খবর লেখো", "").trim();
            String date = new SimpleDateFormat("d MMMM yyyy", new Locale("bn", "BD"))
                    .format(new Date());
            String draft = body + "\n\nনিজস্ব প্রতিবেদক, ডেইলি ক্রাইম অনুসন্ধান: "
                    + body + "।\n\nবিস্তারিত আসছে...\nতারিখ: " + date;
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_TEXT, draft);
            say("নিউজের খসড়া তৈরি");
            startActivity(Intent.createChooser(share, "কোথায় পাঠাবেন"));
            return;
        }
        if (t.contains("ইউটিউবে")) {
            String q = t.replace("ইউটিউবে", "").replace("খোঁজো", "")
                    .replace("খোজো", "").replace("দেখাও", "").trim();
            say("ইউটিউবে খুঁজছি");
            openUrl("https://www.youtube.com/results?search_query=" + Uri.encode(q));
            return;
        }
        if (t.contains("গুগলে")) {
            String q = t.replace("গুগলে", "").replace("খোঁজো", "")
                    .replace("খোজো", "").replace("দেখাও", "").trim();
            say("গুগলে খুঁজছি");
            openUrl("https://www.google.com/search?q=" + Uri.encode(q));
            return;
        }
        if (t.contains("তারিখ") || t.contains("সময়") || t.contains("কয়টা বাজে")) {
            String d = new SimpleDateFormat("EEEE, d MMMM yyyy", new Locale("bn", "BD"))
                    .format(new Date());
            String time = new SimpleDateFormat("h:mm a", new Locale("bn", "BD"))
                    .format(new Date());
            say("আজ " + d + ", এখন সময় " + time);
            return;
        }
        if (t.contains("পত্রিকা")) { say("পত্রিকা খুলছি"); openUrl(PAPER_URL); return; }
        if (t.contains("ফেসবুক") || t.toLowerCase().contains("facebook")) {
            openApp("com.facebook.katana", "https://www.facebook.com", "ফেসবুক"); return;
        }
        if (t.contains("হোয়াটসঅ্যাপ") || t.toLowerCase().contains("whatsapp")) {
            openApp("com.whatsapp", "https://wa.me/", "হোয়াটসঅ্যাপ"); return;
        }
        if (t.contains("ইউটিউব") || t.toLowerCase().contains("youtube")) {
            openApp("com.google.android.youtube", "https://www.youtube.com", "ইউটিউব"); return;
        }
        if (t.contains("ব্লগার") || t.contains("নিউজ পোস্ট")) {
            say("ব্লগার খুলছি"); openUrl("https://www.blogger.com"); return;
        }
        if (t.contains("জিমেইল") || t.contains("ইমেইল")) {
            say("জিমেইল খুলছি"); openUrl("https://mail.google.com"); return;
        }
        say("বুঝতে পারিনি, গুগলে খুঁজে দিচ্ছি");
        openUrl("https://www.google.com/search?q=" + Uri.encode(t));
    }

    @Override
    protected void onDestroy() {
        if (tts != null) tts.shutdown();
        if (recognizer != null) recognizer.destroy();
        super.onDestroy();
    }
}
