package com.toharifqi.um.ukmq;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.adapter.MyReviewAdapter;
import com.toharifqi.um.ukmq.model.ReviewModel;

import java.util.ArrayList;
import java.util.List;

public class MyReviewsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MyReviewAdapter adapter;
    private List<ReviewModel> reviewList;
    private DatabaseReference userReviewsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_reviews);

        Toolbar toolbar = findViewById(R.id.toolbar_my_reviews);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        recyclerView = findViewById(R.id.my_reviews_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        reviewList = new ArrayList<>();
        adapter = new MyReviewAdapter(this, reviewList);
        recyclerView.setAdapter(adapter);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String userId = currentUser.getUid();
            userReviewsRef = FirebaseDatabase.getInstance().getReference("user-reviews").child(userId);
            loadUserReviews();
        } else {
            Toast.makeText(this, "Anda harus login untuk melihat riwayat ulasan.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void loadUserReviews() {
        userReviewsRef.addValueEventListener(new ValueEventListener() {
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
                    Toast.makeText(MyReviewsActivity.this, "Menemukan " + reviewList.size() + " ulasan.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MyReviewsActivity.this, "Tidak ada riwayat ulasan yang ditemukan.", Toast.LENGTH_SHORT).show();
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(MyReviewsActivity.this, "Gagal memuat ulasan.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
