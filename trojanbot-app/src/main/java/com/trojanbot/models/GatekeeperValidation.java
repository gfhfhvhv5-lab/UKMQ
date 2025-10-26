package com.trojanbot.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

public class GatekeeperValidation {
    private boolean validated;
    private List<String> reasons;
    
    @JsonProperty("signed_order")
    private Map<String, Object> signedOrder;
    
    public GatekeeperValidation() {}
    
    public GatekeeperValidation(boolean validated, List<String> reasons, Map<String, Object> signedOrder) {
        this.validated = validated;
        this.reasons = reasons;
        this.signedOrder = signedOrder;
    }
    
    // Getters and setters
    public boolean isValidated() { return validated; }
    public void setValidated(boolean validated) { this.validated = validated; }
    
    public List<String> getReasons() { return reasons; }
    public void setReasons(List<String> reasons) { this.reasons = reasons; }
    
    public Map<String, Object> getSignedOrder() { return signedOrder; }
    public void setSignedOrder(Map<String, Object> signedOrder) { this.signedOrder = signedOrder; }
}
