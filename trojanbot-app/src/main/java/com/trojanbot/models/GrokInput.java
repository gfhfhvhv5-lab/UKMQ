package com.trojanbot.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

public class GrokInput {
    @JsonProperty("token_event")
    private NormalizedTokenEvent tokenEvent;
    
    @JsonProperty("social_aggregate")
    private SocialAggregate socialAggregate;
    
    @JsonProperty("onchain_metrics")
    private OnchainMetrics onchainMetrics;
    
    @JsonProperty("wallet_state")
    private WalletState walletState;
    
    @JsonProperty("historical_signals")
    private List<Map<String, Object>> historicalSignals = new ArrayList<>();
    
    @JsonProperty("agent_config")
    private AgentConfig agentConfig;
    
    public GrokInput() {}
    
    public GrokInput(NormalizedTokenEvent tokenEvent, SocialAggregate socialAggregate,
                     OnchainMetrics onchainMetrics, WalletState walletState,
                     List<Map<String, Object>> historicalSignals, AgentConfig agentConfig) {
        this.tokenEvent = tokenEvent;
        this.socialAggregate = socialAggregate;
        this.onchainMetrics = onchainMetrics;
        this.walletState = walletState;
        this.historicalSignals = historicalSignals;
        this.agentConfig = agentConfig;
    }
    
    // Getters and setters
    public NormalizedTokenEvent getTokenEvent() { return tokenEvent; }
    public void setTokenEvent(NormalizedTokenEvent tokenEvent) { this.tokenEvent = tokenEvent; }
    
    public SocialAggregate getSocialAggregate() { return socialAggregate; }
    public void setSocialAggregate(SocialAggregate socialAggregate) { this.socialAggregate = socialAggregate; }
    
    public OnchainMetrics getOnchainMetrics() { return onchainMetrics; }
    public void setOnchainMetrics(OnchainMetrics onchainMetrics) { this.onchainMetrics = onchainMetrics; }
    
    public WalletState getWalletState() { return walletState; }
    public void setWalletState(WalletState walletState) { this.walletState = walletState; }
    
    public List<Map<String, Object>> getHistoricalSignals() { return historicalSignals; }
    public void setHistoricalSignals(List<Map<String, Object>> historicalSignals) { this.historicalSignals = historicalSignals; }
    
    public AgentConfig getAgentConfig() { return agentConfig; }
    public void setAgentConfig(AgentConfig agentConfig) { this.agentConfig = agentConfig; }
}
