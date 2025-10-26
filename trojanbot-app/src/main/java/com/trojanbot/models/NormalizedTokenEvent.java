package com.trojanbot.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

public class NormalizedTokenEvent {
    @NotNull
    @JsonProperty("token_address")
    private String tokenAddress;

    @NotNull
    private String chain;

    private String symbol;

    private String pair;

    @NotNull
    @JsonProperty("first_seen")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    private LocalDateTime firstSeen;

    @JsonProperty("liquidity_usd")
    @DecimalMin(value = "0.0")
    private double liquidityUsd;

    @JsonProperty("volume_24h_usd")
    @DecimalMin(value = "0.0")
    private double volume24hUsd;

    @JsonProperty("contract_metadata")
    private ContractMetadata contractMetadata;

    // Constructors
    public NormalizedTokenEvent() {}

    public NormalizedTokenEvent(String tokenAddress, String chain, String symbol, String pair,
                              LocalDateTime firstSeen, double liquidityUsd, double volume24hUsd,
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

    public LocalDateTime getFirstSeen() { return firstSeen; }
    public void setFirstSeen(LocalDateTime firstSeen) { this.firstSeen = firstSeen; }

    public double getLiquidityUsd() { return liquidityUsd; }
    public void setLiquidityUsd(double liquidityUsd) { this.liquidityUsd = liquidityUsd; }

    public double getVolume24hUsd() { return volume24hUsd; }
    public void setVolume24hUsd(double volume24hUsd) { this.volume24hUsd = volume24hUsd; }

    public ContractMetadata getContractMetadata() { return contractMetadata; }
    public void setContractMetadata(ContractMetadata contractMetadata) { this.contractMetadata = contractMetadata; }
}
