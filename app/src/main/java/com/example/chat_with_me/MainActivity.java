package com.example.chat_with_me;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.Manifest;
import android.content.pm.PackageManager;
import android.media.MediaRecorder;
import android.graphics.Color;
import android.util.Log;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private Button recordButton;
    private TextView statusText;
    private Spinner languageSpinner;
    private LinearLayout transcriptContainer;
    private ScrollView scrollView;
    private boolean isRecording = false;
    private MediaRecorder mediaRecorder;
    private String audioFilePath;

    // Language data
    private Map<String, String> languages = new HashMap<String, String>() {{
        put("English", "🇺🇸");
        put("Spanish", "🇪🇸");
        put("French", "🇫🇷");
        put("German", "🇩🇪");
        put("Italian", "🇮🇹");
        put("Japanese", "🇯🇵");
    }};

    // Store conversation history as messages (not strings)
    private List<Map<String, String>> conversationHistory = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI elements
        recordButton = findViewById(R.id.recordButton);
        statusText = findViewById(R.id.statusText);
        languageSpinner = findViewById(R.id.languageSpinner);
        transcriptContainer = findViewById(R.id.transcriptContainer);
        scrollView = findViewById(R.id.scrollView);

        // Setup language spinner
        List<String> languageList = new ArrayList<>(languages.keySet());
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                languageList
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        languageSpinner.setAdapter(adapter);

        // Request microphone permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.RECORD_AUDIO},
                    1);
        }

        // Request write external storage permission for audio file
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    3);
        }

        // Record button click listener
        recordButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isRecording) {
                    stopRecording();
                } else {
                    startRecording();
                }
            }
        });

        // Language selection listener
        languageSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedLang = parent.getItemAtPosition(position).toString();
                String flag = languages.get(selectedLang);
                statusText.setText("Selected: " + flag + " " + selectedLang);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // Add welcome message
        addMessageToTranscript("AI Tutor", "Hello! I'm your language tutor. Select a language and start speaking!");
    }

    private void startRecording() {
        try {
            // Initialize MediaRecorder
            mediaRecorder = new MediaRecorder();
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);

            // Create temporary file for recording
            File cacheDir = getExternalCacheDir();
            if (cacheDir != null) {
                if (!cacheDir.exists()) {
                    cacheDir.mkdirs();
                }
                audioFilePath = cacheDir.getAbsolutePath() + "/audio_record.mp4";
            } else {
                audioFilePath = getCacheDir().getAbsolutePath() + "/audio_record.mp4";
            }

            mediaRecorder.setOutputFile(audioFilePath);
            mediaRecorder.prepare();
            mediaRecorder.start();

            isRecording = true;
            recordButton.setText("Stop Recording");
            statusText.setText("Recording... Speak now!");
            recordButton.setBackgroundColor(Color.parseColor("#ef4444"));

        } catch (IOException e) {
            Toast.makeText(this, "Recording failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            Log.e("Recording", "Error: ", e);
            resetRecordingState();
        }
    }

    private void stopRecording() {
        if (mediaRecorder != null) {
            try {
                mediaRecorder.stop();
            } catch (RuntimeException e) {
                Log.e("Recording", "Stop failed: " + e.getMessage());
            } finally {
                mediaRecorder.release();
                mediaRecorder = null;
            }
        }

        isRecording = false;
        recordButton.setText("Start Recording");
        statusText.setText("Processing...");
        recordButton.setBackgroundColor(Color.parseColor("#22c55e"));

        // Simulate conversation (replace with actual speech-to-text later)
        simulateConversation();
    }

    private void resetRecordingState() {
        isRecording = false;
        recordButton.setText("Start Recording");
        statusText.setText("Ready");
        recordButton.setBackgroundColor(Color.parseColor("#22c55e"));
        if (mediaRecorder != null) {
            mediaRecorder.release();
            mediaRecorder = null;
        }
    }

    private void simulateConversation() {
        String userMessage = "Hello, how are you?";
        addMessageToTranscript("You", userMessage);

        // Store in conversation history
        Map<String, String> userMsg = new HashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", userMessage);
        conversationHistory.add(userMsg);

        // Call Gemini API
        callGeminiAPI(userMessage);
    }

    private void callGeminiAPI(String userMessage) {
        String selectedLanguage = languageSpinner.getSelectedItem().toString();

        // Create system instruction
        String systemInstruction = "You are a helpful, friendly, and patient language tutor helping a student learn " +
                selectedLanguage + ". Speak naturally but clearly. If they make mistakes, gently correct them. " +
                "Keep the conversation engaging and suitable for a learner. Respond in " + selectedLanguage + ". " +
                "Keep your response under 3 sentences.";

        // Build the full prompt with system instruction
        StringBuilder fullPrompt = new StringBuilder();
        fullPrompt.append(systemInstruction).append("\n\n");

        // Add conversation history (last 5 messages)
        int startIdx = Math.max(0, conversationHistory.size() - 5);
        for (int i = startIdx; i < conversationHistory.size(); i++) {
            Map<String, String> msg = conversationHistory.get(i);
            fullPrompt.append(msg.get("role")).append(": ").append(msg.get("content")).append("\n");
        }

        fullPrompt.append("User: ").append(userMessage).append("\nAI Tutor:");

        // Create API request
        GeminiRequest request = createGeminiRequest(fullPrompt.toString());

        // Show loading
        statusText.setText("Thinking...");

        // Get API key securely
        String apiKey = "AIzaSyC70EZXcV9kp2HlFmcRmOYh9qRhYjF7fBk";
        if (apiKey == null || apiKey.isEmpty() || apiKey.contains("YOUR_API_KEY")) {
            runOnUiThread(() -> {
                Toast.makeText(this, "API key not configured. Please add your Gemini API key.", Toast.LENGTH_LONG).show();
                statusText.setText("API Key Missing");

                // Fallback to mock response
                String mockResponse = getMockResponse(selectedLanguage);
                addMessageToTranscript("AI Tutor", mockResponse);

                Map<String, String> aiMsg = new HashMap<>();
                aiMsg.put("role", "assistant");
                aiMsg.put("content", mockResponse);
                conversationHistory.add(aiMsg);
            });
            return;
        }

        // Make API call
        try {
            ApiService apiService = ApiClient.getApiService();
            Call<GeminiResponse> call = apiService.generateContent(
                    "application/json",
                    apiKey,
                    request
            );

            call.enqueue(new Callback<GeminiResponse>() {
                @Override
                public void onResponse(Call<GeminiResponse> call, Response<GeminiResponse> response) {
                    Log.d("API_RESPONSE", "Response code: " + response.code());

                    if (response.isSuccessful() && response.body() != null) {
                        String aiResponse = response.body().getResponseText();

                        if (aiResponse != null && !aiResponse.isEmpty()) {
                            runOnUiThread(() -> {
                                addMessageToTranscript("AI Tutor", aiResponse);
                                statusText.setText("Ready to practice");

                                // Store AI response in history
                                Map<String, String> aiMsg = new HashMap<>();
                                aiMsg.put("role", "assistant");
                                aiMsg.put("content", aiResponse);
                                conversationHistory.add(aiMsg);
                            });
                        } else {
                            handleApiError("Empty response from API", selectedLanguage);
                        }
                    } else {
                        String errorMsg = "API Error: " + response.code();
                        if (response.errorBody() != null) {
                            try {
                                errorMsg += " - " + response.errorBody().string();
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        }
                        handleApiError(errorMsg, selectedLanguage);
                    }
                }

                @Override
                public void onFailure(Call<GeminiResponse> call, Throwable t) {
                    String errorMsg = "Network Error: " + t.getMessage();
                    Log.e("API_ERROR", "Failure: ", t);
                    handleApiError(errorMsg, selectedLanguage);
                }
            });
        } catch (Exception e) {
            Log.e("API_ERROR", "Exception: ", e);
            handleApiError("Exception: " + e.getMessage(), selectedLanguage);
        }
    }

    private void handleApiError(String errorMsg, String selectedLanguage) {
        runOnUiThread(() -> {
            Toast.makeText(MainActivity.this, errorMsg, Toast.LENGTH_LONG).show();
            statusText.setText("Error - Using mock response");
            Log.e("API_ERROR", errorMsg);

            // Fallback to mock response
            String mockResponse = getMockResponse(selectedLanguage);
            addMessageToTranscript("AI Tutor", mockResponse);

            Map<String, String> aiMsg = new HashMap<>();
            aiMsg.put("role", "assistant");
            aiMsg.put("content", mockResponse);
            conversationHistory.add(aiMsg);
        });
    }

    private GeminiRequest createGeminiRequest(String prompt) {
        // Create part
        GeminiRequest.Part part = new GeminiRequest.Part(prompt);
        List<GeminiRequest.Part> parts = Arrays.asList(part);

        // Create content (role should be "user" for prompt)
        GeminiRequest.Content content = new GeminiRequest.Content("user", parts);
        List<GeminiRequest.Content> contents = Arrays.asList(content);

        // Create generation config - adjusted for better conversation
        GeminiRequest.GenerationConfig config = new GeminiRequest.GenerationConfig(
                0.8f,  // temperature - slightly higher for more varied responses
                40,    // topK
                0.95f, // topP
                300    // maxOutputTokens - shorter for conversation
        );

        return new GeminiRequest(contents, config);
    }

    private String getMockResponse(String language) {
        Map<String, String> mockResponses = new HashMap<>();
        mockResponses.put("English", "Hello! I'm doing well, thank you for asking! How are you today?");
        mockResponses.put("Spanish", "¡Hola! Estoy bien, gracias por preguntar. ¿Cómo estás tú hoy?");
        mockResponses.put("French", "Bonjour ! Je vais bien, merci de demander. Comment allez-vous aujourd'hui ?");
        mockResponses.put("German", "Hallo! Mir geht es gut, danke der Nachfrage. Wie geht es dir heute?");
        mockResponses.put("Italian", "Ciao! Sto bene, grazie per aver chiesto. Come stai oggi?");
        mockResponses.put("Japanese", "こんにちは！元気です、ありがとうございます。今日はどうですか？");

        return mockResponses.getOrDefault(language, "Hello! How can I help you practice today?");
    }

    private void addMessageToTranscript(String sender, String message) {
        runOnUiThread(() -> {
            TextView messageView = new TextView(this);
            messageView.setText(sender + ": " + message);
            messageView.setPadding(30, 16, 30, 16);
            messageView.setTextSize(16);
            messageView.setLineSpacing(0, 1.1f);

            // Create rounded background
            android.graphics.drawable.GradientDrawable background = new android.graphics.drawable.GradientDrawable();
            background.setCornerRadius(25);

            if (sender.equals("You")) {
                background.setColor(Color.parseColor("#3b82f6")); // Blue
                messageView.setGravity(Gravity.END);
                messageView.setBackground(background);
                messageView.setTextColor(Color.WHITE);
            } else {
                background.setColor(Color.parseColor("#10b981")); // Green
                messageView.setGravity(Gravity.START);
                messageView.setBackground(background);
                messageView.setTextColor(Color.WHITE);
            }

            // Add margins
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(16, 12, 16, 12);

            // Set gravity based on sender
            if (sender.equals("You")) {
                params.gravity = Gravity.END;
            } else {
                params.gravity = Gravity.START;
            }
            messageView.setLayoutParams(params);

            transcriptContainer.addView(messageView);

            // Scroll to bottom
            scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaRecorder != null) {
            mediaRecorder.release();
        }
    }
}