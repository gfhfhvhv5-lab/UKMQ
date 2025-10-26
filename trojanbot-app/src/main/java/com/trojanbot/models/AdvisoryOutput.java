package com.trojanbot.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.List;

public class AdvisoryOutput {
    private String type = "advisory";
    private String token;
    
    @JsonProperty("risk_score")
    private double riskScore;
    
    private List<String> flags;
    private double sentiment;
    private String recommendation;
    
    @JsonProperty("recommended_order")
    private OrderSpec recommendedOrder;
    
    private double confidence;
    private String explanation;
    private List<String> evidence;
    
    @JsonProperty("schema_version")
    private String schemaVersion;
    
    private Instant timestamp;
    
    // Optional fallback flag
    private Boolean fallback;
    
    public AdvisoryOutput() {}
    
    public AdvisoryOutput(String token, double riskScore, List<String> flags, double sentiment,
                         String recommendation, OrderSpec recommendedOrder, double confidence,
                         String explanation, List<String> evidence, String schemaVersion,
                         Instant timestamp, Boolean fallback) {
        this.token = token;
        this.riskScore = riskScore;
        this.flags = flags;
        this.sentiment = sentiment;
        this.recommendation = recommendation;
        this.recommendedOrder = recommendedOrder;
        this.confidence = confidence;
        this.explanation = explanation;
        this.evidence = evidence;
        this.schemaVersion = schemaVersion;
        this.timestamp = timestamp;
        this.fallback = fallback;
    }
    
    // Getters and setters
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    
    public double getRiskScore() { return riskScore; }
    public void setRiskScore(double riskScore) { this.riskScore = riskScore; }
    
    public List<String> getFlags() { return flags; }
    public void setFlags(List<String> flags) { this.flags = flags; }
    
    public double getSentiment() { return sentiment; }
    public void setSentiment(double sentiment) { this.sentiment = sentiment; }
    
    public String getRecommendation() { return recommendation; }
    public void setRecommendation(String recommendation) { this.recommendation = recommendation; }
    
    public OrderSpec getRecommendedOrder() { return recommendedOrder; }
    public void setRecommendedOrder(OrderSpec recommendedOrder) { this.recommendedOrder = recommendedOrder; }
    
    public double getConfidence() { return confidence; }
    public void setConfidence(double confidence) { this.confidence = confidence; }
    
    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
    
    public List<String> getEvidence() { return evidence; }
    public void setEvidence(List<String> evidence) { this.evidence = evidence; }
    
    public String getSchemaVersion() { return schemaVersion; }
    public void setSchemaVersion(String schemaVersion) { this.schemaVersion = schemaVersion; }
    
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
    
    public Boolean getFallback() { return fallback; }
    public void setFallback(Boolean fallback) { this.fallback = fallback; }
}
