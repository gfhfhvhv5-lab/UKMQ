package com.trojanbot.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import javax.validation.constraints.*;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

public class OnchainMetrics {
    @JsonProperty("unique_lp_providers")
    @Min(0)
    private int uniqueLpProviders;

    @JsonProperty("top_holder_percentage")
    @DecimalMin(value = "0.0")
    @DecimalMax(value = "100.0")
    private double topHolderPercentage;

    @JsonProperty("owner_address")
    private String ownerAddress;

    @JsonProperty("is_liquidity_locked")
    private boolean isLiquidityLocked;

    @JsonProperty("rug_flag_score")
    @DecimalMin(value = "0.0")
    @DecimalMax(value = "1.0")
    private Double rugFlagScore = 0.0;

    @JsonProperty("liquidity_changes")
    private List<Map<String, Object>> liquidityChanges = new ArrayList<>();

    // Constructors
    public OnchainMetrics() {}

    public OnchainMetrics(int uniqueLpProviders, double topHolderPercentage, String ownerAddress, boolean isLiquidityLocked) {
        this.uniqueLpProviders = uniqueLpProviders;
        this.topHolderPercentage = topHolderPercentage;
        this.ownerAddress = ownerAddress;
        this.isLiquidityLocked = isLiquidityLocked;
    }

    // Getters and setters
    public int getUniqueLpProviders() { return uniqueLpProviders; }
    public void setUniqueLpProviders(int uniqueLpProviders) { this.uniqueLpProviders = uniqueLpProviders; }

    public double getTopHolderPercentage() { return topHolderPercentage; }
    public void setTopHolderPercentage(double topHolderPercentage) { this.topHolderPercentage = topHolderPercentage; }

    public String getOwnerAddress() { return ownerAddress; }
    public void setOwnerAddress(String ownerAddress) { this.ownerAddress = ownerAddress; }

    public boolean isLiquidityLocked() { return isLiquidityLocked; }
    public void setLiquidityLocked(boolean liquidityLocked) { isLiquidityLocked = liquidityLocked; }

    public Double getRugFlagScore() { return rugFlagScore; }
    public void setRugFlagScore(Double rugFlagScore) { this.rugFlagScore = rugFlagScore; }

    public List<Map<String, Object>> getLiquidityChanges() { return liquidityChanges; }
    public void setLiquidityChanges(List<Map<String, Object>> liquidityChanges) { this.liquidityChanges = liquidityChanges; }
}
