package com.example.geminibridge;

import java.io.IOException;
import java.net.Authenticator;
import java.net.CookieHandler;
import java.net.ProxySelector;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;

/**
 * Wraps the real HttpClient. When SecondBrain sends an "OpenAI" request that
 * carries a Google API key, the request is rewritten to Gemini's
 * OpenAI-compatible endpoint. Real OpenAI keys pass through untouched.
 */
public class GeminiHttpClient extends HttpClient {

    private static final String GEMINI_BASE =
            "https://generativelanguage.googleapis.com/v1beta/openai";

    private final HttpClient delegate;

    public GeminiHttpClient(HttpClient delegate) {
        this.delegate = delegate;
    }

    private static boolean isGoogleKey(String authHeader) {
        return authHeader.startsWith("Bearer AIza") || authHeader.startsWith("Bearer AQ.");
    }

    static HttpRequest rewrite(HttpRequest request) {
        URI uri = request.uri();
        if (uri.getHost() == null || !uri.getHost().equalsIgnoreCase("api.openai.com")) {
            return request;
        }
        String auth = request.headers().firstValue("Authorization").orElse("");
        if (!isGoogleKey(auth)) {
            return request;
        }
        String path = uri.getRawPath();
        if (path.startsWith("/v1/")) {
            path = path.substring(3); // "/v1/chat/completions" -> "/chat/completions"
        }
        String query = uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery();
        URI target = URI.create(GEMINI_BASE + path + query);
        return HttpRequest.newBuilder(request, (name, value) -> true).uri(target).build();
    }

    @Override
    public <T> HttpResponse<T> send(HttpRequest request, HttpResponse.BodyHandler<T> handler)
            throws IOException, InterruptedException {
        return delegate.send(rewrite(request), handler);
    }

    @Override
    public <T> CompletableFuture<HttpResponse<T>> sendAsync(
            HttpRequest request, HttpResponse.BodyHandler<T> handler) {
        return delegate.sendAsync(rewrite(request), handler);
    }

    @Override
    public <T> CompletableFuture<HttpResponse<T>> sendAsync(
            HttpRequest request,
            HttpResponse.BodyHandler<T> handler,
            HttpResponse.PushPromiseHandler<T> pushPromiseHandler) {
        return delegate.sendAsync(rewrite(request), handler, pushPromiseHandler);
    }

    @Override public Optional<CookieHandler> cookieHandler() { return delegate.cookieHandler(); }
    @Override public Optional<Duration> connectTimeout() { return delegate.connectTimeout(); }
    @Override public Redirect followRedirects() { return delegate.followRedirects(); }
    @Override public Optional<ProxySelector> proxy() { return delegate.proxy(); }
    @Override public SSLContext sslContext() { return delegate.sslContext(); }
    @Override public SSLParameters sslParameters() { return delegate.sslParameters(); }
    @Override public Optional<Authenticator> authenticator() { return delegate.authenticator(); }
    @Override public Version version() { return delegate.version(); }
    @Override public Optional<Executor> executor() { return delegate.executor(); }
}
