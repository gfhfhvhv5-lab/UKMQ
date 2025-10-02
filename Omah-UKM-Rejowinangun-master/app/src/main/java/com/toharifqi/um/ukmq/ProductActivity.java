package com.toharifqi.um.ukmq;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.helpers.Config;
import com.toharifqi.um.ukmq.model.CartItem;
import com.toharifqi.um.ukmq.model.ProductModel;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Objects;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProductActivity extends AppCompatActivity {
    private ProductModel productModel;
    private DatabaseReference userDb;
    private DatabaseReference cartRef;
    private Button btnAddToCart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product);

        //get product model from adapter
        productModel = getIntent().getExtras().getParcelable(Config.PRODUCT_MODEL);

        //fab
        final FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        //views
        ImageView productImage = findViewById(R.id.product_image);
        TextView productName = findViewById(R.id.product_name);
        TextView productPrice = findViewById(R.id.product_price);
        TextView productStock = findViewById(R.id.product_stock);
        TextView productCat = findViewById(R.id.product_cat);
        TextView productDesc = findViewById(R.id.product_desc);
        TextView productCity = findViewById(R.id.product_city);
        TextView productCorp = findViewById(R.id.product_corp);
        final CircleImageView imageCorp = findViewById(R.id.image_corp); // Deklarasi instance CircleImageView
        btnAddToCart = findViewById(R.id.btn_add_to_cart); // Asumsi ID tombol di layout

        if (productModel != null) {
            // Firebase references
            userDb = FirebaseDatabase.getInstance().getReference("users").child(productModel.getProductId());
            String userId = FirebaseAuth.getInstance().getCurrentUser() != null ? FirebaseAuth.getInstance().getCurrentUser().getUid() : null;
            if (userId != null) {
                cartRef = FirebaseDatabase.getInstance().getReference("carts").child(userId).child("items").child(productModel.getProductId());
            }

            userDb.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    String profilPic = dataSnapshot.child("profilPicture").getValue(String.class);
                    if (profilPic != null && !profilPic.isEmpty()){
                        Glide.with(ProductActivity.this).load(profilPic).into(imageCorp);
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {

                }
            });

            String price = NumberFormat.getNumberInstance(Locale.GERMAN).format(productModel.getHarga());
            Glide.with(ProductActivity.this).load(productModel.getImageUrl()).into(productImage);
            productName.setText(productModel.getNamaProduk());
            productPrice.setText("Rp. " + price);
            productStock.setText("Stock: " + productModel.getStok() + "pcs");
            productCat.setText("Kategori: " + productModel.getKategori());
            productDesc.setText(productModel.getDeskripsi());
            // Komentari baris ini karena getProductCity() tidak ada di ProductModel
            // productCity.setText(productModel.getProductCity()); 
            // Komentari baris ini karena getProductCode() tidak ada di ProductModel
            // productCorp.setText(productModel.getProductCode());
        } else {
            Toast.makeText(this, "Produk tidak ditemukan.", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Setup listener untuk tombol Tambah ke Keranjang
        setupAddToCartButton();
    }

    private void setupAddToCartButton() {
        btnAddToCart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (productModel == null) {
                    Toast.makeText(ProductActivity.this, "Produk tidak valid.", Toast.LENGTH_SHORT).show();
                    return;
                }

                FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                if (currentUser == null) {
                    Toast.makeText(ProductActivity.this, "Silakan login untuk menambahkan ke keranjang.", Toast.LENGTH_SHORT).show();
                    // TODO: Arahkan ke halaman login jika perlu
                    return;
                }

                // Cek ketersediaan stok jika perlu, di sini kita anggap stok selalu ada untuk penambahan pertama
                if (productModel.getStok() <= 0) {
                     Toast.makeText(ProductActivity.this, "Stok produk habis.", Toast.LENGTH_SHORT).show();
                     return;
                }

                addToCart();
            }
        });
    }

    private void addToCart() {
        if (productModel == null || cartRef == null) return;

        // Membuat objek CartItem untuk ditambahkan ke keranjang
        // Kuantitas awal adalah 1
        CartItem cartItem = new CartItem(
                productModel.getProductId(),
                productModel.getNamaProduk(),
                productModel.getHarga(),
                1, // Kuantitas awal
                productModel.getImageUrl()
        );

        // Menambahkan atau memperbarui item di keranjang Firebase
        cartRef.setValue(cartItem).addOnSuccessListener(aVoid -> {
            Toast.makeText(ProductActivity.this, "Produk ditambahkan ke keranjang", Toast.LENGTH_SHORT).show();
        }).addOnFailureListener(e -> {
            Toast.makeText(ProductActivity.this, "Gagal menambahkan produk ke keranjang: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    public void toCheckOut(View view){
        if (productModel != null) {
            Intent intent = new Intent(ProductActivity.this, CheckInvestActivity.class);
            intent.putExtra(Config.CHECKOUT_NAME, productModel.getNamaProduk());
            startActivity(intent);
        }
    }

    public void toProfil(View view){
        if (productModel != null) {
            Intent intent = new Intent(ProductActivity.this, ProfilActivity.class);
            intent.putExtra(Config.USER_ID, productModel.getProductId());
            startActivity(intent);
        }
    }

    public void startChatWithUmkm(View view) {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Anda perlu login untuk memulai chat.", Toast.LENGTH_SHORT).show();
            // Opsional: Arahkan ke halaman login
            // startActivity(new Intent(ProductActivity.this, LoginActivity.class));
            return;
        }

        if (productModel == null) {
            Toast.makeText(this, "Informasi UMKM tidak tersedia.", Toast.LENGTH_SHORT).show();
            return;
        }

        String umkmId = productModel.getProductId(); // ID UMKM adalah productId
        // Perbaikan: Menggunakan productId sebagai umkmName karena getProductCode() tidak tersedia
        String umkmName = productModel.getProductId(); 

        if (currentUser.getUid().equals(umkmId)) {
            Toast.makeText(this, "Anda tidak bisa chat dengan diri sendiri.", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(ProductActivity.this, ChatActivity.class);
        intent.putExtra("receiverId", umkmId);
        intent.putExtra("receiverName", umkmName);
        startActivity(intent);
    }
}
