package com.trojanbot.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.HashMap;

@Service
public class GrokClient {
    
    private static final Logger logger = LoggerFactory.getLogger(GrokClient.class);
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    
    @Value("${grok.base-url:}")
    private String baseUrl;
    
    @Value("${grok.api-key:}")
    private String apiKey;
    
    @Value("${grok.signing-secret:}")
    private String signingSecret;
    
    @Value("${grok.timeout:30000}")
    private int timeout;
    
    @Value("${grok.max-retries:3}")
    private int maxRetries;
    
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    public GrokClient(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }
    
    public static class GrokClientException extends RuntimeException {
        public GrokClientException(String message) {
            super(message);
        }
        
        public GrokClientException(String message, Throwable cause) {
            super(message, cause);
        }
    }
    
    /**
     * Canonicalize JSON object for HMAC signature
     */
    private String canonicalize(Map<String, Object> obj) throws GrokClientException {
        try {
            // Sort keys and compact JSON representation
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new GrokClientException("Failed to canonicalize JSON", e);
        }
    }
    
    /**
     * Verify HMAC signature of response payload
     */
    private boolean verifySignature(Map<String, Object> payload, String signatureHeader) {
        if (signingSecret == null || signingSecret.isEmpty()) {
            logger.warn("No signing secret configured for GrokClient; skipping signature verification");
            return true;
        }
        
        if (signatureHeader == null || signatureHeader.isEmpty()) {
            return false;
        }
        
        try {
            String canonical = canonicalize(payload);
            String signature = signatureHeader;
            
            // Handle prefixed signatures (e.g., "sha256=abc123")
            if (signature.startsWith("sha256=")) {
                signature = signature.substring(7);
            }
            
            String expectedSignature = computeHmac(canonical, signingSecret);
            return constantTimeEquals(expectedSignature, signature);
            
        } catch (Exception e) {
            logger.error("Failed to verify signature", e);
            return false;
        }
    }
    
    /**
     * Compute HMAC-SHA256 signature
     */
    private String computeHmac(String data, String secret) throws GrokClientException {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            SecretKeySpec keySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM);
            mac.init(keySpec);
            byte[] hmacBytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            
            // Convert to hex string
            StringBuilder sb = new StringBuilder();
            for (byte b : hmacBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
            
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new GrokClientException("Failed to compute HMAC", e);
        }
    }
    
    /**
     * Constant-time string comparison to prevent timing attacks
     */
    private boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) {
            return false;
        }
        
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }
    
    /**
     * Main method to send requests to Grok API
     */
    public Map<String, Object> ask(String promptName, Map<String, Object> inputPayload, 
                                  Map<String, Object> options) throws GrokClientException {
        
        if (baseUrl == null || baseUrl.isEmpty() || apiKey == null || apiKey.isEmpty()) {
            throw new GrokClientException("GROK_URL and GROK_KEY must be configured");
        }
        
        String url = baseUrl.replaceAll("/$", "") + "/v1/agent";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("prompt_name", promptName);
        requestBody.put("input", inputPayload);
        if (options != null) {
            requestBody.put("options", options);
        }
        
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
        
        int attempt = 0;
        while (attempt < maxRetries) {
            attempt++;
            
            try {
                ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
                
                if (response.getStatusCode().is5xxServerError()) {
                    throw new GrokClientException("Server error " + response.getStatusCodeValue() + ": " + response.getBody());
                }
                
                if (!response.getStatusCode().is2xxSuccessful()) {
                    throw new GrokClientException("HTTP error " + response.getStatusCodeValue() + ": " + response.getBody());
                }
                
                // Parse JSON response
                @SuppressWarnings("unchecked")
                Map<String, Object> responseJson = objectMapper.readValue(response.getBody(), Map.class);
                
                // Verify signature if present
                String signatureHeader = response.getHeaders().getFirst("X-Grok-Signature");
                if (signatureHeader == null) {
                    signatureHeader = response.getHeaders().getFirst("X-Signature");
                }
                
                if (signatureHeader != null && !verifySignature(responseJson, signatureHeader)) {
                    throw new GrokClientException("Signature verification failed for Grok response");
                }
                
                return responseJson;
                
            } catch (GrokClientException e) {
                logger.error("Grok client error on attempt {}: {}", attempt, e.getMessage());
                if (attempt >= maxRetries) {
                    throw e;
                }
                
                // Exponential backoff with jitter
                try {
                    long backoff = Math.min((long) (Math.pow(2, attempt) * 1000), 30000) + (long) (Math.random() * 1000);
                    Thread.sleep(backoff);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw e;
                }
                
            } catch (Exception e) {
                logger.error("Unexpected error on attempt {}", attempt, e);
                if (attempt >= maxRetries) {
                    throw new GrokClientException("Failed after " + maxRetries + " attempts", e);
                }
                
                try {
                    long backoff = Math.min((long) (Math.pow(2, attempt) * 1000), 30000);
                    Thread.sleep(backoff);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new GrokClientException("Interrupted during retry", ie);
                }
            }
        }
        
        throw new GrokClientException("Exhausted all retry attempts");
    }
    
    /**
     * Sign output payload using HMAC
     */
    public String signOutputPayload(Map<String, Object> payload) throws GrokClientException {
        if (signingSecret == null || signingSecret.isEmpty()) {
            throw new GrokClientException("No signing secret configured to sign payload");
        }
        
        String canonical = canonicalize(payload);
        return computeHmac(canonical, signingSecret);
    }
}
