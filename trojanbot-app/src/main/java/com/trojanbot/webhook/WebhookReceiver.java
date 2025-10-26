package com.trojanbot.webhook;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.trojanbot.models.RawDexEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/webhooks")
public class WebhookReceiver {
    
    private static final Logger logger = LoggerFactory.getLogger(WebhookReceiver.class);
    
    @Value("${webhook.secret:changeme}")
    private String webhookSecret;
    
    @Autowired
    private StringRedisTemplate redisTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private boolean verifyHmac(String body, String signatureHeader, String secret) {
        if (signatureHeader == null || signatureHeader.isEmpty()) {
            return false;
        }
        
        String signature = signatureHeader;
        if (signature.startsWith("sha256=")) {
            signature = signature.substring(7);
        }
        
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(body.getBytes(StandardCharsets.UTF_8));
            
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                hexString.append(String.format("%02x", b));
            }
            
            String expected = hexString.toString();
            return expected.equals(signature);
            
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            logger.error("Failed to verify HMAC", e);
            return false;
        }
    }
    
    @PostMapping("/dex/token_new")
    public ResponseEntity<Map<String, String>> dexTokenNew(
            @RequestBody String body,
            @RequestHeader(value = "X-Hub-Signature", required = false) String signature) {
        
        if (!verifyHmac(body, signature, webhookSecret)) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Invalid signature");
            return ResponseEntity.status(401).body(error);
        }
        
        try {
            // Parse and validate the payload
            @SuppressWarnings("unchecked")
            Map<String, Object> payload = objectMapper.readValue(body, Map.class);
            
            // Basic validation by creating RawDexEvent object
            RawDexEvent event = objectMapper.convertValue(payload, RawDexEvent.class);
            
            // Enqueue to Redis stream for workers
            enqueueEvent("dex:token_new", payload);
            
            Map<String, String> response = new HashMap<>();
            response.put("status", "accepted");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Invalid payload", e);
            Map<String, String> error = new HashMap<>();
            error.put("error", "Invalid payload: " + e.getMessage());
            return ResponseEntity.status(400).body(error);
        }
    }
    
    private void enqueueEvent(String stream, Map<String, Object> payload) {
        try {
            // Use Redis XADD to append message; * lets Redis assign ID
            Map<String, String> fields = new HashMap<>();
            fields.put("payload", objectMapper.writeValueAsString(payload));
            
            redisTemplate.opsForStream().add(stream, fields);
            logger.info("Enqueued event to stream: {}", stream);
            
        } catch (Exception e) {
            logger.error("Failed to enqueue event to Redis stream", e);
        }
    }
}
