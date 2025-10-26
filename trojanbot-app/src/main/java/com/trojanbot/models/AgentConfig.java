package com.trojanbot.models;

import com.fasterxml.jackson.annotation.JsonProperty;

public class AgentConfig {
    private String mode; // autonomous|advisory
    
    @JsonProperty("risk_profile")
    private String riskProfile; // conservative|balanced|aggressive
    
    private Policy policy;
    
    public AgentConfig() {}
    
    public AgentConfig(String mode, String riskProfile, Policy policy) {
        this.mode = mode;
        this.riskProfile = riskProfile;
        this.policy = policy;
    }
    
    // Getters and setters
    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
    
    public String getRiskProfile() { return riskProfile; }
    public void setRiskProfile(String riskProfile) { this.riskProfile = riskProfile; }
    
    public Policy getPolicy() { return policy; }
    public void setPolicy(Policy policy) { this.policy = policy; }
}
