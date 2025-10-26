package com.trojanbot.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import javax.validation.constraints.*;

public class Policy {
    @JsonProperty("max_allocation_pct")
    @DecimalMin(value = "0.0")
    @DecimalMax(value = "100.0")
    private double maxAllocationPct;

    @JsonProperty("daily_loss_limit_usd")
    @DecimalMin(value = "0.0")
    private double dailyLossLimitUsd;

    @JsonProperty("max_concurrent_positions")
    @Min(1)
    private int maxConcurrentPositions;

    // Constructors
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
