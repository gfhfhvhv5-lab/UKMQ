package com.trojanbot.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

public class AdvisoryOutput {
    private final String type = "advisory";

    @NotNull
    private String token;

    @JsonProperty("risk_score")
    @DecimalMin(value = "0.0")
    @DecimalMax(value = "1.0")
    private double riskScore;

    private List<String> flags;

    @DecimalMin(value = "-1.0")
    @DecimalMax(value = "1.0")
    private double sentiment;

    @NotNull
    private String recommendation;

    @JsonProperty("recommended_order")
    private OrderSpec recommendedOrder;

    @DecimalMin(value = "0.0")
    @DecimalMax(value = "1.0")
    private double confidence;

    @NotNull
    private String explanation;

    private List<String> evidence;

    @JsonProperty("schema_version")
    private String schemaVersion = "1.1";

    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    private LocalDateTime timestamp;

    private Boolean fallback;

    // Constructors
    public AdvisoryOutput() {}

    public AdvisoryOutput(String token, double riskScore, List<String> flags, double sentiment,
                         String recommendation, double confidence, String explanation,
                         List<String> evidence, LocalDateTime timestamp) {
        this.token = token;
        this.riskScore = riskScore;
        this.flags = flags;
        this.sentiment = sentiment;
        this.recommendation = recommendation;
        this.confidence = confidence;
        this.explanation = explanation;
        this.evidence = evidence;
        this.timestamp = timestamp;
    }

    // Getters and setters
    public String getType() { return type; }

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

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public Boolean getFallback() { return fallback; }
    public void setFallback(Boolean fallback) { this.fallback = fallback; }
}
