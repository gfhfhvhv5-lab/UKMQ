package com.toharifqi.um.ukmq.model;

public class MessageModel {
    private String senderId;
    private String messageText;
    private long timestamp;

    public MessageModel() {
        // Diperlukan konstruktor kosong untuk Firebase
    }

    public MessageModel(String senderId, String messageText, long timestamp) {
        this.senderId = senderId;
        this.messageText = messageText;
        this.timestamp = timestamp;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getMessageText() {
        return messageText;
    }

    public void setMessageText(String messageText) {
        this.messageText = messageText;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
