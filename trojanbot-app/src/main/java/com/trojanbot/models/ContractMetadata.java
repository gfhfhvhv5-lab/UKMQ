package com.trojanbot.models;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ContractMetadata {
    @JsonProperty("source_verified")
    private boolean sourceVerified = false;
    
    @JsonProperty("has_source_code")
    private boolean hasSourceCode = false;
    
    @JsonProperty("source_url")
    private String sourceUrl;
    
    public ContractMetadata() {}
    
    public ContractMetadata(boolean sourceVerified, boolean hasSourceCode, String sourceUrl) {
        this.sourceVerified = sourceVerified;
        this.hasSourceCode = hasSourceCode;
        this.sourceUrl = sourceUrl;
    }
    
    // Getters and setters
    public boolean isSourceVerified() { return sourceVerified; }
    public void setSourceVerified(boolean sourceVerified) { this.sourceVerified = sourceVerified; }
    
    public boolean isHasSourceCode() { return hasSourceCode; }
    public void setHasSourceCode(boolean hasSourceCode) { this.hasSourceCode = hasSourceCode; }
    
    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }
}
