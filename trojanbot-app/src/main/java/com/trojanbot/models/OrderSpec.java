package com.trojanbot.models;

import com.fasterxml.jackson.annotation.JsonProperty;

public class OrderSpec {
    private String action;
    
    @JsonProperty("size_usd")
    private double sizeUsd;
    
    @JsonProperty("size_token")
    private Double sizeToken;
    
    @JsonProperty("slippage_pct")
    private Double slippagePct;
    
    @JsonProperty("execution_strategy")
    private String executionStrategy;
    
    public OrderSpec() {}
    
    public OrderSpec(String action, double sizeUsd, Double sizeToken, 
                    Double slippagePct, String executionStrategy) {
        this.action = action;
        this.sizeUsd = sizeUsd;
        this.sizeToken = sizeToken;
        this.slippagePct = slippagePct;
        this.executionStrategy = executionStrategy;
    }
    
    // Getters and setters
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    
    public double getSizeUsd() { return sizeUsd; }
    public void setSizeUsd(double sizeUsd) { this.sizeUsd = sizeUsd; }
    
    public Double getSizeToken() { return sizeToken; }
    public void setSizeToken(Double sizeToken) { this.sizeToken = sizeToken; }
    
    public Double getSlippagePct() { return slippagePct; }
    public void setSlippagePct(Double slippagePct) { this.slippagePct = slippagePct; }
    
    public String getExecutionStrategy() { return executionStrategy; }
    public void setExecutionStrategy(String executionStrategy) { this.executionStrategy = executionStrategy; }
}
