package com.trojanbot.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import javax.validation.constraints.*;

public class Position {
    @NotNull
    private String token;

    @JsonProperty("amount_usd")
    @DecimalMin(value = "0.0")
    private double amountUsd;

    // Constructors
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
