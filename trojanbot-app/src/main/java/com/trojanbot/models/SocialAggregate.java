package com.trojanbot.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;

public class SocialAggregate {
    @JsonProperty("source_stats")
    private Map<String, Object> sourceStats = new HashMap<>();
    
    @JsonProperty("overall_sentiment")
    private double overallSentiment; // -1..1
    
    @JsonProperty("top_posts")
    private List<SocialMessage> topPosts = new ArrayList<>();
    
    @JsonProperty("source_confidence")
    private Map<String, Double> sourceConfidence = new HashMap<>();
    
    public SocialAggregate() {}
    
    public SocialAggregate(Map<String, Object> sourceStats, double overallSentiment,
                          List<SocialMessage> topPosts, Map<String, Double> sourceConfidence) {
        this.sourceStats = sourceStats;
        this.overallSentiment = overallSentiment;
        this.topPosts = topPosts;
        this.sourceConfidence = sourceConfidence;
    }
    
    // Getters and setters
    public Map<String, Object> getSourceStats() { return sourceStats; }
    public void setSourceStats(Map<String, Object> sourceStats) { this.sourceStats = sourceStats; }
    
    public double getOverallSentiment() { return overallSentiment; }
    public void setOverallSentiment(double overallSentiment) { this.overallSentiment = overallSentiment; }
    
    public List<SocialMessage> getTopPosts() { return topPosts; }
    public void setTopPosts(List<SocialMessage> topPosts) { this.topPosts = topPosts; }
    
    public Map<String, Double> getSourceConfidence() { return sourceConfidence; }
    public void setSourceConfidence(Map<String, Double> sourceConfidence) { this.sourceConfidence = sourceConfidence; }
}
