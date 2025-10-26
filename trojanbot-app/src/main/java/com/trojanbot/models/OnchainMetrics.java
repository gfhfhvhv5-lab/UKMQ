package com.trojanbot.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

public class OnchainMetrics {
    @JsonProperty("unique_lp_providers")
    private int uniqueLpProviders;
    
    @JsonProperty("top_holder_percentage")
    private double topHolderPercentage;
    
    @JsonProperty("owner_address")
    private String ownerAddress;
    
    @JsonProperty("is_liquidity_locked")
    private boolean isLiquidityLocked;
    
    @JsonProperty("rug_flag_score")
    private Double rugFlagScore = 0.0;
    
    @JsonProperty("liquidity_changes")
    private List<Map<String, Object>> liquidityChanges = new ArrayList<>();
    
    public OnchainMetrics() {}
    
    public OnchainMetrics(int uniqueLpProviders, double topHolderPercentage, String ownerAddress,
                         boolean isLiquidityLocked, Double rugFlagScore, List<Map<String, Object>> liquidityChanges) {
        this.uniqueLpProviders = uniqueLpProviders;
        this.topHolderPercentage = topHolderPercentage;
        this.ownerAddress = ownerAddress;
        this.isLiquidityLocked = isLiquidityLocked;
        this.rugFlagScore = rugFlagScore;
        this.liquidityChanges = liquidityChanges;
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
