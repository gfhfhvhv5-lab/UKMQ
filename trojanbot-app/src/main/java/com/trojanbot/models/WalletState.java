package com.trojanbot.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import javax.validation.constraints.*;
import java.util.List;
import java.util.ArrayList;

public class WalletState {
    @JsonProperty("wallet_id")
    @NotNull
    private String walletId;

    @JsonProperty("balance_usd")
    @DecimalMin(value = "0.0")
    private double balanceUsd;

    @JsonProperty("open_positions")
    private List<Position> openPositions = new ArrayList<>();

    @JsonProperty("max_allocation_per_trade_usd")
    @DecimalMin(value = "0.0")
    private double maxAllocationPerTradeUsd;

    // Constructors
    public WalletState() {}

    public WalletState(String walletId, double balanceUsd, double maxAllocationPerTradeUsd) {
        this.walletId = walletId;
        this.balanceUsd = balanceUsd;
        this.maxAllocationPerTradeUsd = maxAllocationPerTradeUsd;
    }

    // Getters and setters
    public String getWalletId() { return walletId; }
    public void setWalletId(String walletId) { this.walletId = walletId; }

    public double getBalanceUsd() { return balanceUsd; }
    public void setBalanceUsd(double balanceUsd) { this.balanceUsd = balanceUsd; }

    public List<Position> getOpenPositions() { return openPositions; }
    public void setOpenPositions(List<Position> openPositions) { this.openPositions = openPositions; }

    public double getMaxAllocationPerTradeUsd() { return maxAllocationPerTradeUsd; }
    public void setMaxAllocationPerTradeUsd(double maxAllocationPerTradeUsd) { this.maxAllocationPerTradeUsd = maxAllocationPerTradeUsd; }
}
