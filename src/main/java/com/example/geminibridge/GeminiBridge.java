package com.example.geminibridge;

import net.fabricmc.api.ModInitializer;

public class GeminiBridge implements ModInitializer {
    public static final String GEMINI_BASE =
            "https://generativelanguage.googleapis.com/v1beta/openai/";

    @Override
    public void onInitialize() {
        System.out.println("[GeminiBridge] Loaded: OpenAI requests will go to Gemini.");
    }
}
