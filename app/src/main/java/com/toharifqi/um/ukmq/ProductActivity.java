package com.toharifqi.um.ukmq;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.adapter.ReviewAdapter;
import com.toharifqi.um.ukmq.model.CartItem;
import com.toharifqi.um.ukmq.model.ProductModel;
import com.toharifqi.um.ukmq.model.ReviewModel;
import com.toharifqi.um.ukmq.model.UserModel;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProductActivity extends AppCompatActivity {

    private ImageView productImage;
    private TextView productName, productPrice, productStock, productCat, productDesc, productCorp, productCity;
    private CircleImageView imageCorp;
    private Button btnAddToCart, chatUmkmButton;
    private FloatingActionButton fab;

    private ProductModel productModel;
    private String productId;
    private String sellerId;

    private RecyclerView reviewsRecyclerView;
    private ReviewAdapter reviewAdapter;
    private List<ReviewModel> reviewList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product);

        productId = getIntent().getStringExtra("productId");

        initializeViews();
        setupClickListeners();

        if (productId != null && !productId.isEmpty()) {
            getProductDetails();
            loadReviews();
        } else {
            Toast.makeText(this, "ID Produk tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initializeViews() {
        productImage = findViewById(R.id.product_image);
        productName = findViewById(R.id.product_name);
        productPrice = findViewById(R.id.product_price);
        productStock = findViewById(R.id.product_stock);
        productCat = findViewById(R.id.product_cat);
        productDesc = findViewById(R.id.product_desc);
        productCorp = findViewById(R.id.product_corp);
        productCity = findViewById(R.id.product_city);
        imageCorp = findViewById(R.id.image_corp);
        btnAddToCart = findViewById(R.id.btn_add_to_cart);
        chatUmkmButton = findViewById(R.id.chatUmkmButton);
        fab = findViewById(R.id.fab);

        reviewsRecyclerView = findViewById(R.id.reviews_recycler_view);
        reviewsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        reviewList = new ArrayList<>();
        reviewAdapter = new ReviewAdapter(this, reviewList);
        reviewsRecyclerView.setAdapter(reviewAdapter);
    }

    private void setupClickListeners() {
        fab.setOnClickListener(v -> finish());
        btnAddToCart.setOnClickListener(v -> addToCart());
        chatUmkmButton.setOnClickListener(this::startChatWithUmkm);
    }

    private void getProductDetails() {
        DatabaseReference productRef = FirebaseDatabase.getInstance().getReference("products").child(productId);
        productRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    productModel = dataSnapshot.getValue(ProductModel.class);
                    if (productModel != null) {
                        productModel.setProductId(dataSnapshot.getKey());
                        sellerId = productModel.getPenjualId();
                        displayProductDetails();
                        getSellerDetails();
                    }
                } else {
                    Toast.makeText(ProductActivity.this, "Produk tidak lagi tersedia.", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(ProductActivity.this, "Gagal memuat produk", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayProductDetails() {
        productName.setText(productModel.getNamaProduk());
        productPrice.setText(formatCurrency(productModel.getHarga()));
        productStock.setText("Stok: " + productModel.getStok());
        productCat.setText("Kategori: " + productModel.getKategori());
        productDesc.setText(productModel.getDeskripsi());
        Glide.with(this).load(productModel.getImageUrl()).into(productImage);
    }

    private void getSellerDetails() {
        if (sellerId != null && !sellerId.isEmpty()) {
            DatabaseReference sellerRef = FirebaseDatabase.getInstance().getReference("users").child(sellerId);
            sellerRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    if (dataSnapshot.exists()) {
                        UserModel seller = dataSnapshot.getValue(UserModel.class);
                        if (seller != null) {
                            productCorp.setText(seller.getUserName());
                            productCity.setText(seller.getProfilKabupaten());
                            Glide.with(ProductActivity.this).load(seller.getProfilPicture()).placeholder(R.drawable.profile_placeholder).into(imageCorp);
                        }
                    }
                }
                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {}
            });
        }
    }

    private void loadReviews() {
        DatabaseReference reviewsRef = FirebaseDatabase.getInstance().getReference("reviews").child(productId);
        reviewsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                reviewList.clear();
                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        ReviewModel review = snapshot.getValue(ReviewModel.class);
                        if (review != null) {
                            reviewList.add(review);
                        }
                    }
                    reviewsRecyclerView.setVisibility(View.VISIBLE);
                } else {
                    reviewsRecyclerView.setVisibility(View.GONE);
                }
                reviewAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(ProductActivity.this, "Gagal memuat ulasan.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addToCart() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Anda harus login untuk menambahkan barang ke keranjang", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            return;
        }

        if (productModel == null) {
            Toast.makeText(this, "Gagal mendapatkan detail produk.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (productModel.getStok() <= 0) {
            Toast.makeText(this, "Maaf, stok produk habis.", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference cartRef = FirebaseDatabase.getInstance().getReference("carts")
                .child(currentUser.getUid())
                .child(productId);

        cartRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int quantity = 1;
                if(snapshot.exists()){
                    CartItem existingItem = snapshot.getValue(CartItem.class);
                    if (existingItem != null) {
                        quantity = existingItem.getQuantity() + 1;
                    }
                }

                // PERBAIKAN FATAL: Menggunakan konstruktor 5 parameter dari CartItem yang benar
                CartItem newItem = new CartItem(
                    productId,
                    productModel.getNamaProduk(),
                    productModel.getHarga(),      // price (long)
                    quantity,                   // quantity (int)
                    productModel.getImageUrl()
                );

                cartRef.setValue(newItem)
                    .addOnSuccessListener(aVoid -> Toast.makeText(ProductActivity.this, "Berhasil ditambahkan ke keranjang", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(ProductActivity.this, "Gagal menambahkan ke keranjang", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ProductActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void toCheckOut(View view) {
        if (productModel == null) return;
        if (productModel.getStok() <= 0) {
            Toast.makeText(this, "Maaf, stok produk habis.", Toast.LENGTH_SHORT).show();
            return;
        }
        addToCart();
        startActivity(new Intent(this, CartActivity.class));
    }

    public void toProfil(View view) {
        if(sellerId != null && !sellerId.isEmpty()){
            Intent intent = new Intent(this, ProfilActivity.class);
            intent.putExtra("userId", sellerId);
            startActivity(intent);
        }
    }

    public void startChatWithUmkm(View view) {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Anda harus login untuk memulai chat", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            return;
        }

        if (sellerId != null && !sellerId.equals(currentUser.getUid())) {
            Intent intent = new Intent(this, ChatActivity.class);
            intent.putExtra("receiverId", sellerId);
            intent.putExtra("receiverName", productCorp.getText().toString());
            startActivity(intent);
        } else if (sellerId != null && sellerId.equals(currentUser.getUid())){
            Toast.makeText(this, "Anda tidak dapat chat dengan diri sendiri", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Penjual tidak ditemukan", Toast.LENGTH_SHORT).show();
        }
    }

    private String formatCurrency(double price) {
        return NumberFormat.getCurrencyInstance(new Locale("id", "ID")).format(price);
    }
}
