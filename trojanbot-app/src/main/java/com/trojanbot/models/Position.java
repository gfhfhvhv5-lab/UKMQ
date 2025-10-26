package com.trojanbot.models;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Position {
    private String token;
    
    @JsonProperty("amount_usd")
    private double amountUsd;
    
    public Position() {}
    
    public Position(String token, double amountUsd) {
        this.token = token;
        this.amountUsd = amountUsd;
    }
    
    // Getters and setters
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    
    public double getAmountUsd() { return amountUsd; }
    public void setAmountUsd(double amountUsd) { this.amountUsd = amountUsd; }
}
