package com.example.safetybot;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class GeminiHelper {

    private static final String API_KEY =
            "AIzaSyBwpyL0Gdh_hgobcQozRlIQodNZRFiRsXw";

    private static final String API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key="
                    + API_KEY;

    public interface GeminiCallback {
        void onResponse(String response);
        void onError(String error);
    }

    public static void askGemini(String userMessage, GeminiCallback callback) {

        new Thread(() -> {
            try {
                URL url = new URL(API_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JSONObject text = new JSONObject();
                text.put("text", userMessage);

                JSONArray parts = new JSONArray();
                parts.put(text);

                JSONObject content = new JSONObject();
                content.put("parts", parts);

                JSONArray contents = new JSONArray();
                contents.put(content);

                JSONObject body = new JSONObject();
                body.put("contents", contents);

                OutputStream os = conn.getOutputStream();
                os.write(body.toString().getBytes());
                os.close();

                InputStream stream = conn.getResponseCode() == 200
                        ? conn.getInputStream()
                        : conn.getErrorStream();

                BufferedReader reader =
                        new BufferedReader(new InputStreamReader(stream));

                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                JSONObject json = new JSONObject(response.toString());

                String aiText = json
                        .getJSONArray("candidates")
                        .getJSONObject(0)
                        .getJSONObject("content")
                        .getJSONArray("parts")
                        .getJSONObject(0)
                        .getString("text");

                callback.onResponse(aiText);

            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        }).start();
    }
}