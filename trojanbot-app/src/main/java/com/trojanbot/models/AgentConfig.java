package com.trojanbot.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import javax.validation.constraints.*;

public class AgentConfig {
    @NotNull
    private String mode; // autonomous|advisory

    @JsonProperty("risk_profile")
    @NotNull
    private String riskProfile; // conservative|balanced|aggressive

    @NotNull
    private Policy policy;

    // Constructors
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
