package com.trojanbot.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

public class NormalizedTokenEvent {
    @JsonProperty("token_address")
    private String tokenAddress;
    
    private String chain;
    private String symbol;
    private String pair;
    
    @JsonProperty("first_seen")
    private Instant firstSeen;
    
    @JsonProperty("liquidity_usd")
    private double liquidityUsd;
    
    @JsonProperty("volume_24h_usd")
    private double volume24hUsd;
    
    @JsonProperty("contract_metadata")
    private ContractMetadata contractMetadata;
    
    public NormalizedTokenEvent() {}
    
    public NormalizedTokenEvent(String tokenAddress, String chain, String symbol, String pair,
                              Instant firstSeen, double liquidityUsd, double volume24hUsd,
                              ContractMetadata contractMetadata) {
        this.tokenAddress = tokenAddress;
        this.chain = chain;
        this.symbol = symbol;
        this.pair = pair;
        this.firstSeen = firstSeen;
        this.liquidityUsd = liquidityUsd;
        this.volume24hUsd = volume24hUsd;
        this.contractMetadata = contractMetadata;
    }
    
    // Getters and setters
    public String getTokenAddress() { return tokenAddress; }
    public void setTokenAddress(String tokenAddress) { this.tokenAddress = tokenAddress; }
    
    public String getChain() { return chain; }
    public void setChain(String chain) { this.chain = chain; }
    
    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }
    
    public String getPair() { return pair; }
    public void setPair(String pair) { this.pair = pair; }
    
    public Instant getFirstSeen() { return firstSeen; }
    public void setFirstSeen(Instant firstSeen) { this.firstSeen = firstSeen; }
    
    public double getLiquidityUsd() { return liquidityUsd; }
    public void setLiquidityUsd(double liquidityUsd) { this.liquidityUsd = liquidityUsd; }
    
    public double getVolume24hUsd() { return volume24hUsd; }
    public void setVolume24hUsd(double volume24hUsd) { this.volume24hUsd = volume24hUsd; }
    
    public ContractMetadata getContractMetadata() { return contractMetadata; }
    public void setContractMetadata(ContractMetadata contractMetadata) { this.contractMetadata = contractMetadata; }
}
