package com.toharifqi.um.ukmq;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.model.ReviewModel;

public class AddReviewActivity extends AppCompatActivity {

    // --- PERBAIKAN: Menambahkan konstanta yang hilang ---
    public static final String EXTRA_ORDER_ID = "extra_order_id";
    public static final String EXTRA_PRODUCT_ID = "extra_product_id";
    public static final String EXTRA_PRODUCT_NAME = "extra_product_name";
    public static final String EXTRA_IMAGE_URL = "extra_image_url";

    private RatingBar ratingBar;
    private EditText commentEditText;
    private Button submitButton;
    private ImageView productImageView;
    private TextView productNameTextView;

    private DatabaseReference userRef;
    private FirebaseAuth fAuth;

    private String orderId;
    private String productId;
    private String productName;
    private String imageUrl;
    private String currentUserName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_review);

        Toolbar toolbar = findViewById(R.id.toolbar_add_review);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Tulis Ulasan");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        ratingBar = findViewById(R.id.add_review_rating_bar);
        commentEditText = findViewById(R.id.add_review_comment);
        submitButton = findViewById(R.id.submit_review_button);
        productImageView = findViewById(R.id.add_review_product_image);
        productNameTextView = findViewById(R.id.add_review_product_name);

        fAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = fAuth.getCurrentUser();

        // --- PERBAIKAN: Mengambil semua data dari Intent ---
        orderId = getIntent().getStringExtra(EXTRA_ORDER_ID);
        productId = getIntent().getStringExtra(EXTRA_PRODUCT_ID);
        productName = getIntent().getStringExtra(EXTRA_PRODUCT_NAME);
        imageUrl = getIntent().getStringExtra(EXTRA_IMAGE_URL);

        if (currentUser == null || productId == null || orderId == null) {
            Toast.makeText(this, "Error: Data tidak lengkap untuk memberi ulasan.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        productNameTextView.setText(productName);
        Glide.with(this).load(imageUrl).placeholder(R.drawable.placeholder_image).into(productImageView);

        userRef = FirebaseDatabase.getInstance().getReference("users").child(currentUser.getUid());
        loadUserName();

        submitButton.setOnClickListener(v -> submitReview());
    }

    private void loadUserName() {
        userRef.child("userName").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                currentUserName = dataSnapshot.getValue(String.class);
                if (currentUserName == null || currentUserName.isEmpty()) currentUserName = "Pengguna Anonim";
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                currentUserName = "Pengguna Anonim";
            }
        });
    }

    private void submitReview() {
        float rating = ratingBar.getRating();
        String comment = commentEditText.getText().toString().trim();

        if (rating == 0) {
            Toast.makeText(this, "Peringkat tidak boleh kosong.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (comment.isEmpty()) {
            Toast.makeText(this, "Komentar tidak boleh kosong.", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser currentUser = fAuth.getCurrentUser();
        if (currentUser == null || currentUserName == null) return;

        String userId = currentUser.getUid();
        long timestamp = System.currentTimeMillis();

        ReviewModel review = new ReviewModel(userId, currentUserName, rating, comment, timestamp, productId, productName);

        // --- PERBAIKAN: Menggunakan ID & path database yang KONSISTEN ---
        String reviewId = orderId + "_" + productId;

        DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();

        // Path 1: Untuk pengecekan di halaman detail pesanan
        DatabaseReference productReviewRef = rootRef.child("reviews").child(productId).child(reviewId);
        // Path 2: Untuk halaman "Ulasan Saya"
        DatabaseReference userReviewRef = rootRef.child("user-reviews").child(userId).child(reviewId);

        productReviewRef.setValue(review);
        userReviewRef.setValue(review).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(AddReviewActivity.this, "Ulasan berhasil dikirim!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(AddReviewActivity.this, "Gagal mengirim ulasan.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
