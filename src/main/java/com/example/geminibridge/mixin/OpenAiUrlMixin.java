package com.example.geminibridge.mixin;

import com.example.geminibridge.GeminiHttpClient;
import io.github.sashirestela.openai.SimpleOpenAI;
import java.net.http.HttpClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "me.sailex.secondbrain.llm.openai.OpenAiClient")
public class OpenAiUrlMixin {

    @Redirect(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Lio/github/sashirestela/openai/SimpleOpenAI$SimpleOpenAIBuilder;build()Lio/github/sashirestela/openai/SimpleOpenAI;"),
            remap = false)
    private SimpleOpenAI geminibridge$useGeminiClient(SimpleOpenAI.SimpleOpenAIBuilder builder) {
        return builder.httpClient(new GeminiHttpClient(HttpClient.newHttpClient())).build();
    }
}
