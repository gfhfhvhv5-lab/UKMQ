package com.trojanbot.models;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Policy {
    @JsonProperty("max_allocation_pct")
    private double maxAllocationPct;
    
    @JsonProperty("daily_loss_limit_usd")
    private double dailyLossLimitUsd;
    
    @JsonProperty("max_concurrent_positions")
    private int maxConcurrentPositions;
    
    public Policy() {}
    
    public Policy(double maxAllocationPct, double dailyLossLimitUsd, int maxConcurrentPositions) {
        this.maxAllocationPct = maxAllocationPct;
        this.dailyLossLimitUsd = dailyLossLimitUsd;
        this.maxConcurrentPositions = maxConcurrentPositions;
    }
    
    // Getters and setters
    public double getMaxAllocationPct() { return maxAllocationPct; }
    public void setMaxAllocationPct(double maxAllocationPct) { this.maxAllocationPct = maxAllocationPct; }
    
    public double getDailyLossLimitUsd() { return dailyLossLimitUsd; }
    public void setDailyLossLimitUsd(double dailyLossLimitUsd) { this.dailyLossLimitUsd = dailyLossLimitUsd; }
    
    public int getMaxConcurrentPositions() { return maxConcurrentPositions; }
    public void setMaxConcurrentPositions(int maxConcurrentPositions) { this.maxConcurrentPositions = maxConcurrentPositions; }
}
