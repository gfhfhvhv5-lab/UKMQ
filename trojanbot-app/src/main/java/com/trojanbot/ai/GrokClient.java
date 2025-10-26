package com.trojanbot.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class GrokClient {
    private static final Logger logger = LoggerFactory.getLogger(GrokClient.class);
    
    private final String baseUrl;
    private final String apiKey;
    private final String signingSecret;
    private final Duration timeout;
    private final int maxRetries;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    
    public GrokClient() {
        this(null, null, null, Duration.ofSeconds(30), 3);
    }
    
    public GrokClient(String baseUrl, String apiKey, String signingSecret, Duration timeout, int maxRetries) {
        this.baseUrl = Optional.ofNullable(baseUrl).orElse(System.getenv("GROK_URL"));
        this.apiKey = Optional.ofNullable(apiKey).orElse(System.getenv("GROK_KEY"));
        this.signingSecret = Optional.ofNullable(signingSecret).orElse(System.getenv("GROK_SIGNING_SECRET"));
        this.timeout = timeout;
        this.maxRetries = maxRetries;
        
        if (this.baseUrl == null || this.apiKey == null) {
            throw new GrokClientException("GROK_URL and GROK_KEY must be provided");
        }
        
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(timeout)
                .build();
                
        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
    }
    
    private String canonicalize(Map<String, Object> obj) {
        try {
            return objectMapper
                    .writerWithDefaultPrettyPrinter()
                    .writeValueAsString(obj)
                    .replaceAll("\\s", ""); // Remove whitespace for canonical form
        } catch (Exception e) {
            throw new GrokClientException("Failed to canonicalize object", e);
        }
    }
    
    private boolean verifySignature(Map<String, Object> payload, String signatureHeader) {
        if (signingSecret == null) {
            logger.warn("No signing secret configured for GrokClient; skipping signature verification");
            return true;
        }
        
        if (signatureHeader == null) {
            return false;
        }
        
        String signature = signatureHeader;
        if (signature.startsWith("sha256=")) {
            signature = signature.substring(7);
        }
        
        try {
            String canonical = canonicalize(payload);
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(signingSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(canonical.getBytes(StandardCharsets.UTF_8));
            
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                hexString.append(String.format("%02x", b));
            }
            
            String expected = hexString.toString();
            return expected.equals(signature);
            
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new GrokClientException("Failed to verify signature", e);
        }
    }
    
    public Map<String, Object> ask(String promptName, Map<String, Object> inputPayload, Map<String, Object> options) {
        String url = baseUrl.replaceAll("/$", "") + "/v1/agent";
        
        Map<String, Object> body = new HashMap<>();
        body.put("prompt_name", promptName);
        body.put("input", inputPayload);
        if (options != null) {
            body.put("options", options);
        }
        
        int attempt = 0;
        while (true) {
            attempt++;
            try {
                String jsonBody = objectMapper.writeValueAsString(body);
                
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .header("Authorization", "Bearer " + apiKey)
                        .header("Content-Type", "application/json")
                        .timeout(timeout)
                        .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                        .build();
                
                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                
                if (response.statusCode() >= 500) {
                    throw new GrokClientException("Server error " + response.statusCode() + ": " + response.body());
                }
                
                if (response.statusCode() >= 400) {
                    throw new GrokClientException("Client error " + response.statusCode() + ": " + response.body());
                }
                
                @SuppressWarnings("unchecked")
                Map<String, Object> responseJson = objectMapper.readValue(response.body(), Map.class);
                
                // Optional signature verification
                String sigHeader = response.headers()
                        .firstValue("X-Grok-Signature")
                        .or(() -> response.headers().firstValue("X-Signature"))
                        .orElse(null);
                        
                if (sigHeader != null && !verifySignature(responseJson, sigHeader)) {
                    throw new GrokClientException("Signature verification failed for Grok response");
                }
                
                return responseJson;
                
            } catch (IOException | InterruptedException e) {
                logger.error("Grok client ask error", e);
                if (attempt >= maxRetries) {
                    throw new GrokClientException("Failed after " + maxRetries + " attempts", e);
                }
                
                try {
                    long backoff = Math.min((long) Math.pow(2, attempt) * 1000, 30000) + (100L * attempt);
                    Thread.sleep(backoff);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new GrokClientException("Interrupted during backoff", ie);
                }
            }
        }
    }
    
    public String signOutputPayload(Map<String, Object> payload) {
        if (signingSecret == null) {
            throw new GrokClientException("No signing secret configured to sign payload");
        }
        
        try {
            String canonical = canonicalize(payload);
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(signingSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(canonical.getBytes(StandardCharsets.UTF_8));
            
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                hexString.append(String.format("%02x", b));
            }
            
            return hexString.toString();
            
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new GrokClientException("Failed to sign payload", e);
        }
    }
    
    public static class GrokClientException extends RuntimeException {
        public GrokClientException(String message) {
            super(message);
        }
        
        public GrokClientException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
