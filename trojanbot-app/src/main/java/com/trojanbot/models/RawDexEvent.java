package com.trojanbot.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;
import java.util.HashMap;

public class RawDexEvent {
    @JsonProperty("token_address")
    private String tokenAddress;
    
    private String chain;
    private String pair;
    
    @JsonProperty("tx_hash")
    private String txHash;
    
    @JsonProperty("base_amount")
    private double baseAmount;
    
    @JsonProperty("quote_amount")
    private double quoteAmount;
    
    private String timestamp;
    
    @JsonProperty("raw_metadata")
    private Map<String, Object> rawMetadata = new HashMap<>();
    
    public RawDexEvent() {}
    
    public RawDexEvent(String tokenAddress, String chain, String pair, String txHash,
                      double baseAmount, double quoteAmount, String timestamp,
                      Map<String, Object> rawMetadata) {
        this.tokenAddress = tokenAddress;
        this.chain = chain;
        this.pair = pair;
        this.txHash = txHash;
        this.baseAmount = baseAmount;
        this.quoteAmount = quoteAmount;
        this.timestamp = timestamp;
        this.rawMetadata = rawMetadata;
    }
    
    // Getters and setters
    public String getTokenAddress() { return tokenAddress; }
    public void setTokenAddress(String tokenAddress) { this.tokenAddress = tokenAddress; }
    
    public String getChain() { return chain; }
    public void setChain(String chain) { this.chain = chain; }
    
    public String getPair() { return pair; }
    public void setPair(String pair) { this.pair = pair; }
    
    public String getTxHash() { return txHash; }
    public void setTxHash(String txHash) { this.txHash = txHash; }
    
    public double getBaseAmount() { return baseAmount; }
    public void setBaseAmount(double baseAmount) { this.baseAmount = baseAmount; }
    
    public double getQuoteAmount() { return quoteAmount; }
    public void setQuoteAmount(double quoteAmount) { this.quoteAmount = quoteAmount; }
    
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    
    public Map<String, Object> getRawMetadata() { return rawMetadata; }
    public void setRawMetadata(Map<String, Object> rawMetadata) { this.rawMetadata = rawMetadata; }
}
