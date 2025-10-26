package com.trojanbot.webhook;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.trojanbot.models.RawDexEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/webhooks")
public class WebhookController {
    
    private static final Logger logger = LoggerFactory.getLogger(WebhookController.class);
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    
    @Value("${webhook.secret:changeme}")
    private String webhookSecret;
    
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    
    public WebhookController(RedisTemplate<String, Object> redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }
    
    @PostMapping("/dex/token_new")
    public ResponseEntity<Map<String, String>> handleDexTokenNew(
            HttpServletRequest request,
            @RequestHeader(value = "X-Hub-Signature", required = false) String signature) {
        
        try {
            // Read request body
            String body = request.getReader().lines().collect(Collectors.joining("\n"));
            
            // Verify HMAC signature
            if (!verifyHmac(body.getBytes(StandardCharsets.UTF_8), signature, webhookSecret)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid signature"));
            }
            
            // Parse and validate payload
            RawDexEvent event = objectMapper.readValue(body, RawDexEvent.class);
            
            // Convert to generic map for Redis storage
            @SuppressWarnings("unchecked")
            Map<String, Object> payload = objectMapper.readValue(body, Map.class);
            
            // Enqueue to Redis Stream asynchronously
            enqueueEvent("dex:token_new", payload);
            
            return ResponseEntity.ok(Map.of("status", "accepted"));
            
        } catch (IOException e) {
            logger.error("Failed to parse request body", e);
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Invalid JSON payload"));
        } catch (Exception e) {
            logger.error("Failed to process webhook", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Internal server error"));
        }
    }
    
    @PostMapping("/social/message")
    public ResponseEntity<Map<String, String>> handleSocialMessage(
            HttpServletRequest request,
            @RequestHeader(value = "X-Hub-Signature", required = false) String signature) {
        
        try {
            String body = request.getReader().lines().collect(Collectors.joining("\n"));
            
            if (!verifyHmac(body.getBytes(StandardCharsets.UTF_8), signature, webhookSecret)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid signature"));
            }
            
            @SuppressWarnings("unchecked")
            Map<String, Object> payload = objectMapper.readValue(body, Map.class);
            
            enqueueEvent("social:message", payload);
            
            return ResponseEntity.ok(Map.of("status", "accepted"));
            
        } catch (Exception e) {
            logger.error("Failed to process social webhook", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Internal server error"));
        }
    }
    
    /**
     * Verify HMAC signature
     */
    private boolean verifyHmac(byte[] body, String signatureHeader, String secret) {
        if (signatureHeader == null || signatureHeader.isEmpty()) {
            logger.warn("No signature provided in webhook request");
            return false;
        }
        
        try {
            String signature = signatureHeader;
            if (signature.startsWith("sha256=")) {
                signature = signature.substring(7);
            }
            
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            SecretKeySpec keySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM);
            mac.init(keySpec);
            byte[] expectedHmac = mac.doFinal(body);
            
            // Convert to hex string
            StringBuilder sb = new StringBuilder();
            for (byte b : expectedHmac) {
                sb.append(String.format("%02x", b));
            }
            String expectedSignature = sb.toString();
            
            // Constant-time comparison
            return constantTimeEquals(expectedSignature, signature);
            
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            logger.error("Failed to compute HMAC", e);
            return false;
        }
    }
    
    /**
     * Constant-time string comparison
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
     * Enqueue event to Redis Stream
     */
    private void enqueueEvent(String streamName, Map<String, Object> payload) {
        try {
            // Add timestamp
            Map<String, Object> enrichedPayload = new HashMap<>(payload);
            enrichedPayload.put("received_at", Instant.now().toString());
            
            // Use Redis XADD to append to stream
            redisTemplate.opsForStream().add(streamName, enrichedPayload);
            
            logger.info("Enqueued event to stream: {} with payload keys: {}", 
                       streamName, enrichedPayload.keySet());
            
        } catch (Exception e) {
            logger.error("Failed to enqueue event to Redis stream: {}", streamName, e);
            // In production, you might want to use a dead letter queue or retry mechanism
        }
    }
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok(Map.of(
            "status", "healthy",
            "timestamp", Instant.now().toString()
        ));
    }
}
