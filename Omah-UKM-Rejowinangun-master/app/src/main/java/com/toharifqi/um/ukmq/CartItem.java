package com.toharifqi.um.ukmq.model;

import android.os.Parcel;
import android.os.Parcelable;

public class CartItem implements Parcelable {
    private String productId;
    private String productName;
    private long price; // Harga per item
    private int quantity;
    private String imageUrl;
    private String sellerId; // ID penjual, jika perlu

    // Constructor default (diperlukan oleh Firebase)
    public CartItem() {
    }

    // Constructor untuk membuat objek
    public CartItem(String productId, String productName, long price, int quantity, String imageUrl, String sellerId) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
        this.imageUrl = imageUrl;
        this.sellerId = sellerId;
    }

    // --- Getters ---
    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public long getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public String getImageUrl() { return imageUrl; }
    public String getSellerId() { return sellerId; }

    // --- Setters ---
    public void setProductId(String productId) { this.productId = productId; }
    public void setProductName(String productName) { this.productName = productName; }
    public void setPrice(long price) { this.price = price; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setSellerId(String sellerId) { this.sellerId = sellerId; }


    // --- Parcelable Implementation ---
    // (Implementasi Parcelable sama seperti ProductModel, sesuaikan fieldnya)
    protected CartItem(Parcel in) {
        productId = in.readString();
        productName = in.readString();
        price = in.readLong();
        quantity = in.readInt();
        imageUrl = in.readString();
        sellerId = in.readString();
    }

    public static final Creator<CartItem> CREATOR = new Creator<CartItem>() {
        @Override
        public CartItem createFromParcel(Parcel in) {
            return new CartItem(in);
        }

        @Override
        public CartItem[] newArray(int size) {
            return new CartItem[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(productId);
        dest.writeString(productName);
        dest.writeLong(price);
        dest.writeInt(quantity);
        dest.writeString(imageUrl);
        dest.writeString(sellerId);
    }
}
