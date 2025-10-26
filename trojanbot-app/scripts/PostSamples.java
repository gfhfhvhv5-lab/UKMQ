#!/usr/bin/env java --source 17

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class PostSamples {
    private static final String WEBHOOK_SECRET = "changeme"; // Replace with your actual secret
    private static final String WEBHOOK_URL = "http://localhost:8080/webhooks/dex/token_new";
    
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        HttpClient client = HttpClient.newHttpClient();
        
        // Read sample data
        List<String> lines = Files.readAllLines(Paths.get("test_data/dex_samples.jsonl"));
        
        for (String line : lines) {
            @SuppressWarnings("unchecked")
            Map<String, Object> payload = mapper.readValue(line, Map.class);
            
            String jsonPayload = mapper.writeValueAsString(payload);
            String signature = generateHmacSignature(jsonPayload, WEBHOOK_SECRET);
            
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(WEBHOOK_URL))
                    .header("Content-Type", "application/json")
                    .header("X-Hub-Signature", "sha256=" + signature)
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();
            
            try {
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                System.out.println("Response: " + response.statusCode() + " - " + response.body());
            } catch (Exception e) {
                System.err.println("Failed to send request: " + e.getMessage());
            }
        }
    }
    
    private static String generateHmacSignature(String data, String secret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        mac.init(secretKeySpec);
        byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        
        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            hexString.append(String.format("%02x", b));
        }
        
        return hexString.toString();
    }
}
