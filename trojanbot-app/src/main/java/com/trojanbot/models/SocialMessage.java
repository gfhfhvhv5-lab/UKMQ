package com.trojanbot.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import javax.validation.constraints.*;
import java.time.LocalDateTime;

public class SocialMessage {
    @NotNull
    private String source;

    @NotNull
    private String id;

    @NotNull
    private String author;

    @NotNull
    private String text;

    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    private LocalDateTime timestamp;

    private Integer followers;

    private Boolean verified;

    private String lang;

    @JsonProperty("lang_confidence")
    @DecimalMin(value = "0.0")
    @DecimalMax(value = "1.0")
    private Double langConfidence;

    // Constructors
    public SocialMessage() {}

    public SocialMessage(String source, String id, String author, String text, LocalDateTime timestamp) {
        this.source = source;
        this.id = id;
        this.author = author;
        this.text = text;
        this.timestamp = timestamp;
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

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public Integer getFollowers() { return followers; }
    public void setFollowers(Integer followers) { this.followers = followers; }

    public Boolean getVerified() { return verified; }
    public void setVerified(Boolean verified) { this.verified = verified; }

    public String getLang() { return lang; }
    public void setLang(String lang) { this.lang = lang; }

    public Double getLangConfidence() { return langConfidence; }
    public void setLangConfidence(Double langConfidence) { this.langConfidence = langConfidence; }
}
