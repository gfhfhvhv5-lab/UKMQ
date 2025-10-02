package com.toharifqi.um.ukmq.model;

public class HistoryItemModel {
    private String orderId;
    private String productName;
    private long orderDateMillis;
    private double totalPrice;
    private String status;
    private String productImageUrl; // Opsional

    // Diperlukan konstruktor kosong untuk Firebase Realtime Database
    public HistoryItemModel() {
    }

    public HistoryItemModel(String orderId, String productName, long orderDateMillis, double totalPrice, String status, String productImageUrl) {
        this.orderId = orderId;
        this.productName = productName;
        this.orderDateMillis = orderDateMillis;
        this.totalPrice = totalPrice;
        this.status = status;
        this.productImageUrl = productImageUrl;
    }

    // Getter dan Setter
    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public long getOrderDateMillis() {
        return orderDateMillis;
    }

    public void setOrderDateMillis(long orderDateMillis) {
        this.orderDateMillis = orderDateMillis;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getProductImageUrl() {
        return productImageUrl;
    }

    public void setProductImageUrl(String productImageUrl) {
        this.productImageUrl = productImageUrl;
    }
}
