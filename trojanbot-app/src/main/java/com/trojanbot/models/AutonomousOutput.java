package com.trojanbot.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.List;

public class AutonomousOutput {
    private String type = "autonomous";
    private String token;
    private String action;
    private OrderSpec order;
    
    @JsonProperty("risk_score")
    private double riskScore;
    
    private double confidence;
    private String explanation;
    
    @JsonProperty("audit_trail")
    private List<String> auditTrail;
    
    private String signature;
    
    @JsonProperty("schema_version")
    private String schemaVersion;
    
    private Instant timestamp;
    
    public AutonomousOutput() {}
    
    public AutonomousOutput(String token, String action, OrderSpec order, double riskScore,
                          double confidence, String explanation, List<String> auditTrail,
                          String signature, String schemaVersion, Instant timestamp) {
        this.token = token;
        this.action = action;
        this.order = order;
        this.riskScore = riskScore;
        this.confidence = confidence;
        this.explanation = explanation;
        this.auditTrail = auditTrail;
        this.signature = signature;
        this.schemaVersion = schemaVersion;
        this.timestamp = timestamp;
    }
    
    // Getters and setters
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    
    public OrderSpec getOrder() { return order; }
    public void setOrder(OrderSpec order) { this.order = order; }
    
    public double getRiskScore() { return riskScore; }
    public void setRiskScore(double riskScore) { this.riskScore = riskScore; }
    
    public double getConfidence() { return confidence; }
    public void setConfidence(double confidence) { this.confidence = confidence; }
    
    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
    
    public List<String> getAuditTrail() { return auditTrail; }
    public void setAuditTrail(List<String> auditTrail) { this.auditTrail = auditTrail; }
    
    public String getSignature() { return signature; }
    public void setSignature(String signature) { this.signature = signature; }
    
    public String getSchemaVersion() { return schemaVersion; }
    public void setSchemaVersion(String schemaVersion) { this.schemaVersion = schemaVersion; }
    
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
}
