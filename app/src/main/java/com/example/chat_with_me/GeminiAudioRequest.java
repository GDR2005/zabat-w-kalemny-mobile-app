package com.example.chat_with_me;

import java.util.List;

public class GeminiAudioRequest {
    private List<AudioContent> contents;
    private GenerationConfig generationConfig;

    public GeminiAudioRequest(List<AudioContent> contents, GenerationConfig generationConfig) {
        this.contents = contents;
        this.generationConfig = generationConfig;
    }

    public static class AudioContent {
        private List<AudioPart> parts;
        public AudioContent(List<AudioPart> parts) { this.parts = parts; }
    }

    public static class AudioPart {
        private InlineData inlineData;
        public AudioPart(InlineData inlineData) { this.inlineData = inlineData; }
    }

    public static class InlineData {
        private String mimeType;
        private String data; // Base64 encoded audio data

        public InlineData(String mimeType, String data) {
            this.mimeType = mimeType;
            this.data = data;
        }
    }

    public static class GenerationConfig {
        private double temperature = 0.7;
        private int maxOutputTokens = 500;

        public GenerationConfig(double temperature, int maxOutputTokens) {
            this.temperature = temperature;
            this.maxOutputTokens = maxOutputTokens;
        }
    }
}