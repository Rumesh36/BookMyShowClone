package com.alpha.theaterService.service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Stores public movie artwork in Supabase Storage.
 * The service-role key is read only from the Theater Service environment;
 * it must never be exposed to the React application.
 */
@Service
public class SupabaseStorageService {

    private final String supabaseUrl;
    private final String serviceRoleKey;
    private final String bucket;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public SupabaseStorageService(
            @Value("${SUPABASE_URL:}") String supabaseUrl,
            @Value("${SUPABASE_SERVICE_ROLE_KEY:}") String serviceRoleKey,
            @Value("${SUPABASE_STORAGE_BUCKET:movie-media}") String bucket) {
        this.supabaseUrl = supabaseUrl == null ? "" : supabaseUrl.replaceAll("/+$", "");
        this.serviceRoleKey = serviceRoleKey == null ? "" : serviceRoleKey;
        this.bucket = bucket == null || bucket.isBlank() ? "movie-media" : bucket.trim();
    }

    public boolean isConfigured() {
        return !supabaseUrl.isBlank() && !serviceRoleKey.isBlank();
    }

    public String uploadMovieImage(long movieId, String variant, byte[] webpBytes) {
        if (!isConfigured()) {
            throw new IllegalStateException(
                    "Supabase Storage is not configured. Set SUPABASE_URL and SUPABASE_SERVICE_ROLE_KEY on Theater Service.");
        }
        if (webpBytes == null || webpBytes.length == 0) {
            throw new IllegalArgumentException("Cannot upload an empty movie image.");
        }

        String version = UUID.randomUUID().toString();
        String objectPath = "movies/" + movieId + "/" + variant + ".webp";
        String encodedPath = encodePath(objectPath);
        String uploadUrl = supabaseUrl + "/storage/v1/object/" + bucket + "/" + encodedPath + "?cacheControl=3600";

        HttpRequest request = HttpRequest.newBuilder(URI.create(uploadUrl))
                .header("Authorization", "Bearer " + serviceRoleKey)
                .header("apikey", serviceRoleKey)
                .header("Content-Type", "image/webp")
                .header("x-upsert", "true")
                .POST(HttpRequest.BodyPublishers.ofByteArray(webpBytes))
                .build();

        try {
            HttpResponse<String> response = httpClient.send(
                    request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException(
                        "Supabase Storage upload failed with HTTP " + response.statusCode()
                                + ": " + response.body());
            }
            return supabaseUrl + "/storage/v1/object/public/" + bucket + "/" + encodedPath + "?v=" + version;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Supabase Storage upload was interrupted.", e);
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Could not connect to Supabase Storage.", e);
        }
    }

    private String encodePath(String path) {
        return java.util.Arrays.stream(path.split("/"))
                .map(segment -> URLEncoder.encode(segment, StandardCharsets.UTF_8).replace("+", "%20"))
                .collect(java.util.stream.Collectors.joining("/"));
    }
}
