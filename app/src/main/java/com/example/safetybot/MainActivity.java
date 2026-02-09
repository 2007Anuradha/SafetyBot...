package com.example.safetybot;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    RecyclerView chatRecyclerView;
    EditText etMessage;
    ImageButton btnSend, btnMic;

    List<ChatMessage> messageList;
    ChatAdapter chatAdapter;

    private static final int VOICE_REQUEST_CODE = 100;
    private static final int CALL_PERMISSION_CODE = 101;
    private static final int LOCATION_PERMISSION_CODE = 102;

    // 📞 CHANGE TO REAL NUMBER
    private static final String GUARDIAN_NUMBER = "tel:9529721662";

    FusedLocationProviderClient fusedLocationClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        chatRecyclerView = findViewById(R.id.chatRecyclerView);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        btnMic = findViewById(R.id.btnMic);

        messageList = new ArrayList<>();
        chatAdapter = new ChatAdapter(messageList);

        chatRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        chatRecyclerView.setAdapter(chatAdapter);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        btnSend.setOnClickListener(v -> sendMessage());

        btnMic.setOnClickListener(v -> startVoiceInput());
    }

    // 🔥 MAIN MESSAGE LOGIC
    private void sendMessage() {
        String userMsg = etMessage.getText().toString().trim();
        if (userMsg.isEmpty()) return;

        messageList.add(new ChatMessage(userMsg, true));
        chatAdapter.notifyItemInserted(messageList.size() - 1);
        chatRecyclerView.scrollToPosition(messageList.size() - 1);
        etMessage.setText("");

        // 🚨 SOS CHECK
        if (isSOSMessage(userMsg)) {
            handleSOS();
            return;
        }

        // Typing indicator
        messageList.add(new ChatMessage("Typing...", false));
        int typingIndex = messageList.size() - 1;
        chatAdapter.notifyItemInserted(typingIndex);

        // 🤖 Gemini AI
        GeminiHelper.askGemini(userMsg, new GeminiHelper.GeminiCallback() {
            @Override
            public void onResponse(String response) {
                runOnUiThread(() -> {
                    messageList.set(typingIndex, new ChatMessage(response, false));
                    chatAdapter.notifyItemChanged(typingIndex);
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    messageList.set(
                            typingIndex,
                            new ChatMessage(
                                    "I’m here with you. If you’re in danger, type or say HELP.",
                                    false
                            )
                    );
                    chatAdapter.notifyItemChanged(typingIndex);
                });
            }
        });
    }

    // 🚨 SOS WORD DETECTION
    private boolean isSOSMessage(String msg) {
        msg = msg.toLowerCase();
        return msg.contains("help")
                || msg.contains("danger")
                || msg.contains("emergency")
                || msg.contains("save me");
    }

    // 🚨 SOS ACTIONS
    private void handleSOS() {
        messageList.add(new ChatMessage(
                "🚨 SOS ACTIVATED!\nCalling guardian & sharing location...",
                false
        ));
        chatAdapter.notifyItemInserted(messageList.size() - 1);

        callGuardian();
        shareLocation();
    }

    // 📞 CALL GUARDIAN
    private void callGuardian() {
        if (ActivityCompat.checkSelfPermission(
                this, Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CALL_PHONE},
                    CALL_PERMISSION_CODE
            );
            return;
        }

        Intent intent = new Intent(Intent.ACTION_CALL);
        intent.setData(Uri.parse(GUARDIAN_NUMBER));
        startActivity(intent);
    }

    // 📍 SHARE LOCATION
    private void shareLocation() {
        if (ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_CODE
            );
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        String link = "https://www.google.com/maps?q="
                                + location.getLatitude() + ","
                                + location.getLongitude();

                        messageList.add(new ChatMessage(
                                "📍 Live Location:\n" + link,
                                false
                        ));
                        chatAdapter.notifyItemInserted(messageList.size() - 1);
                    }
                });
    }

    // 🎙 VOICE INPUT
    private void startVoiceInput() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );
        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                Locale.getDefault()
        );
        intent.putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "Speak now..."
        );

        startActivityForResult(intent, VOICE_REQUEST_CODE);
    }

    // 🎤 VOICE RESULT
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == VOICE_REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            ArrayList<String> result =
                    data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);

            if (result != null && !result.isEmpty()) {
                etMessage.setText(result.get(0));
                btnSend.performClick(); // auto-send
            }
        }
    }

    // 🔑 PERMISSION RESULTS
    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == CALL_PERMISSION_CODE
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            callGuardian();
        }

        if (requestCode == LOCATION_PERMISSION_CODE
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            shareLocation();
        }
    }
}