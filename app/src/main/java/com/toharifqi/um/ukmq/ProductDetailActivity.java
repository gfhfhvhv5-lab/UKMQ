package com.toharifqi.um.ukmq;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.adapter.ReviewAdapter;
import com.toharifqi.um.ukmq.model.ProductModel;
import com.toharifqi.um.ukmq.model.ReviewModel;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ProductDetailActivity extends AppCompatActivity {

    public static final String EXTRA_PRODUCT_DATA = "product_data";
    private static final String TAG = "ProductDetailActivity";

    private ReviewAdapter reviewAdapter;
    private List<ReviewModel> reviewList;
    private DatabaseReference reviewsRef;
    private RatingBar averageRatingBar;
    private TextView ratingCountTextView;

    private FirebaseAuth fAuth;
    private ProductModel product;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        ImageView productImageView = findViewById(R.id.product_detail_image);
        TextView productNameView = findViewById(R.id.product_detail_name);
        TextView productPriceView = findViewById(R.id.product_detail_price);
        TextView productDescriptionView = findViewById(R.id.product_detail_description);
        Button btnAddToCart = findViewById(R.id.btn_add_to_cart_detail);
        Toolbar toolbar = findViewById(R.id.toolbar_product_detail);
        averageRatingBar = findViewById(R.id.product_detail_rating_bar);
        ratingCountTextView = findViewById(R.id.product_detail_rating_count);
        RecyclerView reviewsRecyclerView = findViewById(R.id.reviews_recycler_view);

        fAuth = FirebaseAuth.getInstance();

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Detail Produk");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        reviewsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        reviewList = new ArrayList<>();
        reviewAdapter = new ReviewAdapter(this, reviewList);
        reviewsRecyclerView.setAdapter(reviewAdapter);

        product = getIntent().getParcelableExtra(EXTRA_PRODUCT_DATA);

        if (product != null) {
            productNameView.setText(product.getNamaProduk());
            productPriceView.setText(NumberFormat.getCurrencyInstance(new Locale("id", "ID")).format(product.getHarga()));
            productDescriptionView.setText(product.getDeskripsi());

            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                Glide.with(this).load(product.getImageUrl()).placeholder(R.drawable.placeholder_image).into(productImageView);
            }

            if (product.getProductId() != null && !product.getProductId().isEmpty()) {
                reviewsRef = FirebaseDatabase.getInstance().getReference("reviews").child(product.getProductId());
                loadReviews();
            }

            btnAddToCart.setOnClickListener(v -> addToCart());
        } else {
            Toast.makeText(this, "Gagal memuat detail produk.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void addToCart() {
        FirebaseUser currentUser = fAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Anda harus login untuk menambahkan item.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            return;
        }

        if (product == null || product.getProductId() == null || product.getPenjualId() == null || product.getPenjualId().isEmpty()) {
            Toast.makeText(this, "Tidak dapat menambahkan, data produk atau penjual tidak lengkap.", Toast.LENGTH_LONG).show();
            return;
        }

        DatabaseReference cartItemRef = FirebaseDatabase.getInstance().getReference("carts").child(currentUser.getUid()).child(product.getProductId());

        cartItemRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    Integer currentQuantity = dataSnapshot.child("quantity").getValue(Integer.class);
                    int newQuantity = (currentQuantity != null ? currentQuantity : 0) + 1;
                    cartItemRef.child("quantity").setValue(newQuantity)
                        .addOnSuccessListener(aVoid -> Toast.makeText(ProductDetailActivity.this, "Kuantitas diperbarui", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e -> Toast.makeText(ProductDetailActivity.this, "Gagal memperbarui kuantitas", Toast.LENGTH_SHORT).show());
                } else {
                    Map<String, Object> cartItemMap = new HashMap<>();
                    cartItemMap.put("productId", product.getProductId());
                    cartItemMap.put("productName", product.getNamaProduk());
                    cartItemMap.put("price", product.getHarga());
                    cartItemMap.put("quantity", 1);
                    cartItemMap.put("imageUrl", product.getImageUrl());
                    cartItemMap.put("sellerId", product.getPenjualId());

                    cartItemRef.setValue(cartItemMap)
                        .addOnSuccessListener(aVoid -> Toast.makeText(ProductDetailActivity.this, "Ditambahkan ke keranjang", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e -> Toast.makeText(ProductDetailActivity.this, "Gagal menambahkan", Toast.LENGTH_SHORT).show());
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e(TAG, "Gagal menambahkan ke keranjang", databaseError.toException());
                Toast.makeText(ProductDetailActivity.this, "Gagal akses database.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadReviews() {
        if (reviewsRef == null) return;
        reviewsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                reviewList.clear();
                float totalRating = 0;
                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        ReviewModel review = snapshot.getValue(ReviewModel.class);
                        if (review != null) {
                            reviewList.add(review);
                            totalRating += review.getRating();
                        }
                    }
                }
                if (!reviewList.isEmpty()) {
                    float averageRating = totalRating / reviewList.size();
                    averageRatingBar.setRating(averageRating);
                    ratingCountTextView.setText("(" + reviewList.size() + ")");
                } else {
                    averageRatingBar.setRating(0);
                    ratingCountTextView.setText("(0)");
                }
                reviewAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(ProductDetailActivity.this, "Gagal memuat ulasan.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}