package com.example.chat_with_me;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface ApiService {
    // Using gemini-1.5-flash model which is better for conversations
    @POST("v1beta/models/gemini-1.5-flash:generateContent")
    Call<GeminiResponse> generateContent(
            @Header("Content-Type") String contentType,
            @Header("x-goog-api-key") String apiKey,
            @Body GeminiRequest request
    );
}