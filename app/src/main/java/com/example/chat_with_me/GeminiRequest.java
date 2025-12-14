package com.example.chat_with_me;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class GeminiRequest {
    @SerializedName("contents")
    public List<Content> contents;

    @SerializedName("generationConfig")
    public GenerationConfig generationConfig;

    // Constructor
    public GeminiRequest(List<Content> contents, GenerationConfig generationConfig) {
        this.contents = contents;
        this.generationConfig = generationConfig;
    }

    // Inner classes with proper annotations
    public static class Content {
        @SerializedName("parts")
        public List<Part> parts;

        @SerializedName("role")
        public String role;

        public Content(String role, List<Part> parts) {
            this.role = role;
            this.parts = parts;
        }
    }

    public static class Part {
        @SerializedName("text")
        public String text;

        public Part(String text) {
            this.text = text;
        }
    }

    public static class GenerationConfig {
        @SerializedName("temperature")
        public float temperature;

        @SerializedName("topK")
        public int topK;

        @SerializedName("topP")
        public float topP;

        @SerializedName("maxOutputTokens")
        public int maxOutputTokens;

        public GenerationConfig(float temperature, int topK, float topP, int maxOutputTokens) {
            this.temperature = temperature;
            this.topK = topK;
            this.topP = topP;
            this.maxOutputTokens = maxOutputTokens;
        }
    }
}