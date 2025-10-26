package com.trojanbot.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

public class SocialMessage {
    private String source;
    private String id;
    private String author;
    private String text;
    private Instant timestamp;
    private Integer followers;
    private Boolean verified;
    private String lang;
    
    @JsonProperty("lang_confidence")
    private Double langConfidence;
    
    public SocialMessage() {}
    
    public SocialMessage(String source, String id, String author, String text, Instant timestamp,
                        Integer followers, Boolean verified, String lang, Double langConfidence) {
        this.source = source;
        this.id = id;
        this.author = author;
        this.text = text;
        this.timestamp = timestamp;
        this.followers = followers;
        this.verified = verified;
        this.lang = lang;
        this.langConfidence = langConfidence;
    }
    
    // Getters and setters
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
    
    public Integer getFollowers() { return followers; }
    public void setFollowers(Integer followers) { this.followers = followers; }
    
    public Boolean getVerified() { return verified; }
    public void setVerified(Boolean verified) { this.verified = verified; }
    
    public String getLang() { return lang; }
    public void setLang(String lang) { this.lang = lang; }
    
    public Double getLangConfidence() { return langConfidence; }
    public void setLangConfidence(Double langConfidence) { this.langConfidence = langConfidence; }
}
