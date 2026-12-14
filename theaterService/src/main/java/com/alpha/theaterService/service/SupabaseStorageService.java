
package com.alpha.theaterService.service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.alpha.theaterService.exception.SupabaseStorageException;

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

        this.supabaseUrl = supabaseUrl == null
                ? "" : supabaseUrl.replaceAll("/+$", "");

        this.serviceRoleKey = serviceRoleKey == null
                ? "" : serviceRoleKey;

        this.bucket = bucket == null || bucket.isBlank()
                ? "movie-media" : bucket.trim();
    }

    public boolean isConfigured() {
        return !supabaseUrl.isBlank() && !serviceRoleKey.isBlank();
    }

    public String uploadMovieImage(long movieId, String variant, byte[] webpBytes) {

        if (!isConfigured()) {
            throw new SupabaseStorageException(
                    "Supabase Storage is not configured.");
        }

        if (webpBytes == null || webpBytes.length == 0) {
            throw new IllegalArgumentException(
                    "Cannot upload an empty movie image.");
        }

        String version = UUID.randomUUID().toString();

        String objectPath = "movies/" + movieId + "/" + variant + ".webp";
        String encodedPath = encodePath(objectPath);

        // Browser cache duration: 7 days
        String uploadUrl = supabaseUrl
                + "/storage/v1/object/" + bucket + "/" + encodedPath
                + "?cacheControl=604800";

        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(uploadUrl))
                    .header("Authorization", "Bearer " + serviceRoleKey)
                    .header("apikey", serviceRoleKey)
                    .header("Content-Type", "image/webp")
                    .header("x-upsert", "true")
                    .POST(HttpRequest.BodyPublishers.ofByteArray(webpBytes))
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new SupabaseStorageException(
                        "Supabase Storage upload failed with HTTP "
                                + response.statusCode());
            }

            return supabaseUrl
                    + "/storage/v1/object/public/" + bucket + "/"
                    + encodedPath + "?v=" + version;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

            throw new SupabaseStorageException(
                    "Supabase Storage upload was interrupted.", e);

        } catch (java.io.IOException | IllegalArgumentException e) {
            throw new SupabaseStorageException(
                    "Could not complete Supabase Storage upload.", e);
        }
    }

    private String encodePath(String path) {
        return Arrays.stream(path.split("/"))
                .map(segment -> URLEncoder
                        .encode(segment, StandardCharsets.UTF_8)
                        .replace("+", "%20"))
                .collect(Collectors.joining("/"));
    }
}
