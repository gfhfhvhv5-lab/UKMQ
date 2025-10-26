package com.trojanbot.ai;

import com.trojanbot.ai.GrokClient.GrokClientException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class GrokClientTest {
    
    private GrokClient grokClient;
    
    @BeforeEach
    public void setUp() {
        // Test with mock values
        grokClient = new GrokClient("http://localhost:8080", "test-key", "test-secret", 
                                    java.time.Duration.ofSeconds(5), 1);
    }
    
    @Test
    public void testCanonicalizeObject() {
        Map<String, Object> testObj = new HashMap<>();
        testObj.put("token", "0xabc123");
        testObj.put("action", "buy");
        testObj.put("confidence", 0.85);
        
        // Test that canonicalization is consistent
        String canonical1 = grokClient.signOutputPayload(testObj);
        String canonical2 = grokClient.signOutputPayload(testObj);
        
        assertEquals(canonical1, canonical2, "Canonicalization should be consistent");
        assertNotNull(canonical1);
        assertFalse(canonical1.isEmpty());
    }
    
    @Test
    public void testSignOutputPayload() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("type", "autonomous");
        payload.put("token", "0xtest");
        payload.put("action", "buy");
        
        String signature = grokClient.signOutputPayload(payload);
        
        assertNotNull(signature);
        assertFalse(signature.isEmpty());
        // HMAC SHA256 produces 64-character hex string
        assertEquals(64, signature.length());
    }
    
    @Test
    public void testConstructorWithNullValues() {
        // Test that constructor throws when required values are missing
        assertThrows(GrokClientException.class, () -> {
            new GrokClient(null, null, null, java.time.Duration.ofSeconds(30), 3);
        });
    }
    
    @Test 
    public void testSigningWithoutSecret() {
        GrokClient clientWithoutSecret = new GrokClient("http://localhost:8080", "test-key", null, 
                                                       java.time.Duration.ofSeconds(5), 1);
        
        Map<String, Object> payload = new HashMap<>();
        payload.put("test", "data");
        
        assertThrows(GrokClientException.class, () -> {
            clientWithoutSecret.signOutputPayload(payload);
        });
    }
}
