package com.toharifqi.um.ukmq.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.ProductDetailActivity; // Activity untuk detail produk
import com.toharifqi.um.ukmq.R;
import com.toharifqi.um.ukmq.model.ProductModel;
import com.toharifqi.um.ukmq.model.CartItem; // Model untuk item di keranjang

import java.util.ArrayList;
import java.util.List;

public class ProductListAdapter extends RecyclerView.Adapter<ProductListAdapter.ProductViewHolder> {

    private Context context;
    private List<ProductModel> productList; // List utama yang ditampilkan
    private List<ProductModel> filteredList; // List hasil filter untuk pencarian
    private DatabaseReference cartRef;
    private String currentUserId;

    public ProductListAdapter(Context context, List<ProductModel> productList) {
        this.context = context;
        this.productList = productList;
        // Pastikan list productList tidak null sebelum membuat filteredList
        if (productList != null) {
            this.filteredList = new ArrayList<>(productList); // Inisialisasi filteredList dengan data awal
        } else {
            this.filteredList = new ArrayList<>(); // Kosongkan jika productList null
        }


        // Inisialisasi Firebase Auth dan Database Reference untuk keranjang
        FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
        if (firebaseAuth.getCurrentUser() != null) {
            currentUserId = firebaseAuth.getCurrentUser().getUid();
            // Asumsi: Node 'cart' di Firebase untuk menyimpan item keranjang pengguna
            // Struktur: /cart/{userId}/{productId} = CartItem object
            cartRef = FirebaseDatabase.getInstance().getReference("cart").child(currentUserId);
        }
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product_list, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        // Gunakan filteredList untuk menampilkan item yang sesuai dengan filter
        ProductModel product = filteredList.get(position);

        // Tampilkan data produk
        holder.productName.setText(product.getNamaProduk());
        // Asumsi: ProductModel memiliki method getFormattedPrice()
        holder.productPrice.setText(product.getFormattedPrice());

        // Load gambar menggunakan Glide
        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            Glide.with(context).load(product.getImageUrl()).placeholder(R.drawable.placeholder_image).into(holder.productImage);
        } else {
            holder.productImage.setImageResource(R.drawable.placeholder_image); // Placeholder jika tidak ada gambar
        }

        // --- Event Listener untuk Klik Item (Navigasi ke Detail Produk) ---
        holder.itemView.setOnClickListener(v -> {
            // Pindahkan data produk ke ProductDetailActivity
            Intent intent = new Intent(context, ProductDetailActivity.class);
            intent.putExtra("product_data", product); // Pastikan ProductModel implements Serializable
            context.startActivity(intent);
        });

        // --- Event Listener untuk Tombol Tambah ke Keranjang ---
        holder.btnAddToCart.setOnClickListener(v -> {
            if (currentUserId == null) {
                Toast.makeText(context, "Silakan login untuk menambahkan ke keranjang.", Toast.LENGTH_SHORT).show();
                // Arahkan ke halaman login jika belum login
                return;
            }

            // Cek stok sebelum menambahkan
            if (product.getStok() <= 0) {
                Toast.makeText(context, "Stok produk habis.", Toast.LENGTH_SHORT).show();
                return;
            }

            addToCart(product);
        });
    }

    private void addToCart(ProductModel product) {
        if (cartRef == null) return; // Pastikan user sudah login dan cartRef terinisialisasi

        // Gunakan ID produk sebagai key di Firebase
        String productId = product.getProductId();
        if (productId == null || productId.isEmpty()) {
            Toast.makeText(context, "Error: Product ID tidak valid.", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference productCartRef = cartRef.child(productId);

        productCartRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int currentQuantity = 0;
                if (snapshot.exists()) {
                    // Jika produk sudah ada di keranjang, ambil jumlahnya
                    CartItem existingItem = snapshot.getValue(CartItem.class);
                    if (existingItem != null) {
                        currentQuantity = existingItem.getQuantity();
                    }
                }

                // Cek apakah penambahan kuantitas melebihi stok
                if (currentQuantity + 1 > product.getStok()) {
                    Toast.makeText(context, "Jumlah melebihi stok yang tersedia.", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Buat objek CartItem baru atau update yang sudah ada
                CartItem newItem = new CartItem();
                newItem.setProductId(productId);
                newItem.setProductName(product.getNamaProduk());
                newItem.setPrice(product.getHarga()); // Harga per item
                newItem.setQuantity(currentQuantity + 1);
                newItem.setImageUrl(product.getImageUrl());
                newItem.setSellerId(product.getPenjualId()); // Simpan juga ID penjual jika perlu

                // Simpan atau update di Firebase
                productCartRef.setValue(newItem)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(context, product.getNamaProduk() + " ditambahkan ke keranjang.", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(context, "Gagal menambahkan ke keranjang: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(context, "Gagal memuat keranjang: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }


    @Override
    public int getItemCount() {
        return filteredList.size(); // Kembalikan ukuran list yang difilter
    }

    // Method untuk memfilter list berdasarkan query pencarian
    public void filterList(List<ProductModel> filteredList) {
        this.filteredList = filteredList;
        notifyDataSetChanged(); // Perbarui tampilan RecyclerView
    }

    // ViewHolder
    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView productImage;
        TextView productName;
        TextView productPrice;
        Button btnAddToCart;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.product_image);
            productName = itemView.findViewById(R.id.product_name);
            productPrice = itemView.findViewById(R.id.product_price);
            btnAddToCart = itemView.findViewById(R.id.btn_add_to_cart);
        }
    }
}
