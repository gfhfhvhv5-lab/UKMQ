package com.toharifqi.um.ukmq.model;

import android.os.Parcel;
import android.os.Parcelable;

public class ProductModel implements Parcelable {
    private String productId;
    private String namaProduk;
    private String deskripsi;
    private long harga;
    private int stok;
    private String kategori;
    private String imageUrl;
    private String penjualId;
    private long timestamp;

    public ProductModel() {
        // Diperlukan oleh Firebase
    }

    public ProductModel(String productId, String namaProduk, String deskripsi, long harga, int stok, String kategori, String imageUrl, String penjualId, long timestamp) {
        this.productId = productId;
        this.namaProduk = namaProduk;
        this.deskripsi = deskripsi;
        this.harga = harga;
        this.stok = stok;
        this.kategori = kategori;
        this.imageUrl = imageUrl;
        this.penjualId = penjualId;
        this.timestamp = timestamp;
    }

    protected ProductModel(Parcel in) {
        productId = in.readString();
        namaProduk = in.readString();
        deskripsi = in.readString();
        harga = in.readLong();
        stok = in.readInt();
        kategori = in.readString();
        imageUrl = in.readString();
        penjualId = in.readString();
        timestamp = in.readLong();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(productId);
        dest.writeString(namaProduk);
        dest.writeString(deskripsi);
        dest.writeLong(harga);
        dest.writeInt(stok);
        dest.writeString(kategori);
        dest.writeString(imageUrl);
        dest.writeString(penjualId);
        dest.writeLong(timestamp);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<ProductModel> CREATOR = new Creator<ProductModel>() {
        @Override
        public ProductModel createFromParcel(Parcel in) {
            return new ProductModel(in);
        }

        @Override
        public ProductModel[] newArray(int size) {
            return new ProductModel[size];
        }
    };

    // Getters and Setters
    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public void setNamaProduk(String namaProduk) {
        this.namaProduk = namaProduk;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public long getHarga() {
        return harga;
    }

    public void setHarga(long harga) {
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getPenjualId() {
        return penjualId;
    }

    public void setPenjualId(String penjualId) {
        this.penjualId = penjualId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
