package com.toharifqi.um.ukmq.model;

import android.os.Parcel;
import android.os.Parcelable;

public class CartItem implements Parcelable {
    private String productId;     // <<< COCOKKAN NAMA FIELD INI DENGAN KEY DI FIREBASE (di dalam setiap item di Map 'items')
    private String productName;   // <<< COCOKKAN NAMA FIELD INI DENGAN KEY DI FIREBASE
    private long price;           // <<< COCOKKAN NAMA FIELD INI DENGAN KEY DI FIREBASE (harga satuan)
    private int quantity;         // <<< COCOKKAN NAMA FIELD INI DENGAN KEY DI FIREBASE
    private String imageUrl;      // <<< COCOKKAN NAMA FIELD INI DENGAN KEY DI FIREBASE
    private String sellerId;      // <<< COCOKKAN NAMA FIELD INI DENGAN KEY DI FIREBASE

    // Constructor default (diperlukan oleh Firebase)
    public CartItem() {
    }

    // Constructor lain jika ada
    public CartItem(String productId, String productName, long price, int quantity, String imageUrl, String sellerId) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
        this.imageUrl = imageUrl;
        this.sellerId = sellerId;
    }

    // --- Getters & Setters (Pastikan ada untuk semua field yang ingin dibaca/ditulis Firebase) ---
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public long getPrice() { return price; }
    public void setPrice(long price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getSellerId() { return sellerId; }
    public void setSellerId(String sellerId) { this.sellerId = sellerId; }

    // --- Parcelable Implementation ---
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
