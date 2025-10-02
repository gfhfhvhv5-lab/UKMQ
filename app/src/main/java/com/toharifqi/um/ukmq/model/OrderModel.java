package com.toharifqi.um.ukmq.model;

import com.google.firebase.database.IgnoreExtraProperties;
import com.google.firebase.database.PropertyName;
import java.util.Map;

@IgnoreExtraProperties
public class OrderModel {
    
    private String orderId;
    private String userId;
    private String address;
    private String phoneNumber;
    private long orderTime;
    private double totalPrice;
    private Map<String, CartItem> items;
    private String orderStatus;
    private String orderType;

    public OrderModel() {
        // Diperlukan oleh Firebase
    }

    // Getters and Setters dengan anotasi PropertyName

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    @PropertyName("userId")
    public String getUserId() { return userId; }
    @PropertyName("userId")
    public void setUserId(String userId) { this.userId = userId; }

    @PropertyName("address")
    public String getAddress() { return address; }
    @PropertyName("address")
    public void setAddress(String address) { this.address = address; }

    @PropertyName("phoneNumber")
    public String getPhoneNumber() { return phoneNumber; }
    @PropertyName("phoneNumber")
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    @PropertyName("orderTime")
    public long getOrderTime() { return orderTime; }
    @PropertyName("orderTime")
    public void setOrderTime(long orderTime) { this.orderTime = orderTime; }

    @PropertyName("totalPrice")
    public double getTotalPrice() { return totalPrice; }
    @PropertyName("totalPrice")
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    @PropertyName("items")
    public Map<String, CartItem> getItems() { return items; }
    @PropertyName("items")
    public void setItems(Map<String, CartItem> items) { this.items = items; }

    @PropertyName("orderStatus")
    public String getOrderStatus() { return orderStatus; }
    @PropertyName("orderStatus")
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }

    @PropertyName("orderType")
    public String getOrderType() { return orderType; }
    @PropertyName("orderType")
    public void setOrderType(String orderType) { this.orderType = orderType; }
}
