package com.toharifqi.um.ukmq.model;

import java.util.List;
import java.util.Map;

public class OrderModel {
    private String orderId;
    private String userId;
    private String address;
    private String phoneNumber;
    private long orderTime;
    private double totalPrice;
    private Map<String, CartItem> items; // Menyimpan item pesanan
    private String orderStatus;

    // Constructor default (diperlukan oleh Firebase)
    public OrderModel() {
    }

    public OrderModel(String orderId, String userId, String address, String phoneNumber, long orderTime, double totalPrice, Map<String, CartItem> items, String orderStatus) {
        this.orderId = orderId;
        this.userId = userId;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.orderTime = orderTime;
        this.totalPrice = totalPrice;
        this.items = items;
        this.orderStatus = orderStatus;
    }

    // --- Getters ---
    public String getOrderId() { return orderId; }
    public String getUserId() { return userId; }
    public String getAddress() { return address; }
    public String getPhoneNumber() { return phoneNumber; }
    public long getOrderTime() { return orderTime; }
    public double getTotalPrice() { return totalPrice; }
    public Map<String, CartItem> getItems() { return items; }
    public String getOrderStatus() { return orderStatus; }

    // --- Setters ---
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public void setUserId(String userId) { this.userId = userId; }
    public void setAddress(String address) { this.address = address; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public void setOrderTime(long orderTime) { this.orderTime = orderTime; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
    public void setItems(Map<String, CartItem> items) { this.items = items; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }
}
