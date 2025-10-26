package com.trojanbot.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class ContractScanOutput {
    @JsonProperty("is_honeypot")
    private boolean isHoneypot;
    
    @JsonProperty("liquidity_locked")
    private boolean liquidityLocked;
    
    @JsonProperty("owner_controls")
    private List<String> ownerControls;
    
    private List<String> warnings;
    private double confidence;
    
    public ContractScanOutput() {}
    
    public ContractScanOutput(boolean isHoneypot, boolean liquidityLocked,
                             List<String> ownerControls, List<String> warnings, double confidence) {
        this.isHoneypot = isHoneypot;
        this.liquidityLocked = liquidityLocked;
        this.ownerControls = ownerControls;
        this.warnings = warnings;
        this.confidence = confidence;
    }
    
    // Getters and setters
    public boolean isHoneypot() { return isHoneypot; }
    public void setHoneypot(boolean honeypot) { isHoneypot = honeypot; }
    
    public boolean isLiquidityLocked() { return liquidityLocked; }
    public void setLiquidityLocked(boolean liquidityLocked) { this.liquidityLocked = liquidityLocked; }
    
    public List<String> getOwnerControls() { return ownerControls; }
    public void setOwnerControls(List<String> ownerControls) { this.ownerControls = ownerControls; }
    
    public List<String> getWarnings() { return warnings; }
    public void setWarnings(List<String> warnings) { this.warnings = warnings; }
    
    public double getConfidence() { return confidence; }
    public void setConfidence(double confidence) { this.confidence = confidence; }
}
