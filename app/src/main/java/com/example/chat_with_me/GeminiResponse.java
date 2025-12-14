package com.example.chat_with_me;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class GeminiResponse {
    @SerializedName("candidates")
    public List<Candidate> candidates;

    public String getResponseText() {
        try {
            if (candidates != null && !candidates.isEmpty()) {
                Candidate candidate = candidates.get(0);
                if (candidate != null && candidate.content != null &&
                        candidate.content.parts != null && !candidate.content.parts.isEmpty()) {

                    Part part = candidate.content.parts.get(0);
                    if (part != null && part.text != null) {
                        return part.text.trim();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // Inner classes
    public static class Candidate {
        @SerializedName("content")
        public Content content;

        @SerializedName("finishReason")
        public String finishReason;
    }

    public static class Content {
        @SerializedName("parts")
        public List<Part> parts;

        @SerializedName("role")
        public String role;
    }

    public static class Part {
        @SerializedName("text")
        public String text;
    }
}