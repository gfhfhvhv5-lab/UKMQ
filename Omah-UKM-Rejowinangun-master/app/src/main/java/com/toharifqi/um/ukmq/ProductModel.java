package com.toharifqi.um.ukmq.model;

import android.os.Parcel;
import android.os.Parcelable;

import java.text.NumberFormat;
import java.util.Locale;

public class ProductModel implements Parcelable {
    private String productId;
    private String namaProduk;
    private long harga;
    private String imageUrl;
    private int stok;
    private String deskripsi;
    private String kategori;
    private String penjualId; // ID penjual

    // Constructor default (diperlukan oleh Firebase)
    public ProductModel() {
    }

    // Constructor untuk membuat objek
    public ProductModel(String productId, String namaProduk, long harga, String imageUrl, int stok, String deskripsi, String kategori, String penjualId) {
        this.productId = productId;
        this.namaProduk = namaProduk;
        this.harga = harga;
        this.imageUrl = imageUrl;
        this.stok = stok;
        this.deskripsi = deskripsi;
        this.kategori = kategori;
        this.penjualId = penjualId;
    }

    // --- Getters ---
    public String getProductId() { return productId; }
    public String getNamaProduk() { return namaProduk; }
    public long getHarga() { return harga; }
    public String getImageUrl() { return imageUrl; }
    public int getStok() { return stok; }
    public String getDeskripsi() { return deskripsi; }
    public String getKategori() { return kategori; }
    public String getPenjualId() { return penjualId; }

    // --- Setters ---
    public void setProductId(String productId) { this.productId = productId; }
    public void setNamaProduk(String namaProduk) { this.namaProduk = namaProduk; }
    public void setHarga(long harga) { this.harga = harga; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setStok(int stok) { this.stok = stok; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }
    public void setKategori(String kategori) { this.kategori = kategori; }
    public void setPenjualId(String penjualId) { this.penjualId = penjualId; }

    // Method helper untuk format harga ke Rupiah
    public String getFormattedPrice() {
        NumberFormat formatter = NumberFormat.getNumberInstance(new Locale("id", "ID"));
        formatter.setMinimumFractionDigits(0);
        formatter.setMaximumFractionDigits(0);
        return "Rp " + formatter.format(harga).replace(",", ".");
    }

    // --- Parcelable Implementation ---
    protected ProductModel(Parcel in) {
        productId = in.readString();
        namaProduk = in.readString();
        harga = in.readLong();
        imageUrl = in.readString();
        stok = in.readInt();
        deskripsi = in.readString();
        kategori = in.readString();
        penjualId = in.readString();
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

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(productId);
        dest.writeString(namaProduk);
        dest.writeLong(harga);
        dest.writeString(imageUrl);
        dest.writeInt(stok);
        dest.writeString(deskripsi);
        dest.writeString(kategori);
        dest.writeString(penjualId);
    }
}
