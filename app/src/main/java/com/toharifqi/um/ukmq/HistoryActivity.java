package com.toharifqi.um.ukmq;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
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
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.adapter.OrderAdapter;
import com.toharifqi.um.ukmq.model.OrderModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private static final String TAG = "HistoryActivity";

    private RecyclerView recyclerView;
    private OrderAdapter adapter;
    private List<OrderModel> investmentList;
    private TextView textEmptyHistory;
    private DatabaseReference ordersRef;
    private FirebaseAuth fAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        Toolbar toolbar = findViewById(R.id.toolbar_history);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Riwayat Investasi Proyek");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        recyclerView = findViewById(R.id.recyclerView_history);
        textEmptyHistory = findViewById(R.id.textView_empty_history);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        investmentList = new ArrayList<>();
        adapter = new OrderAdapter(this, investmentList, order -> {
            Intent intent = new Intent(HistoryActivity.this, CheckInvestActivity.class);
            intent.putExtra("orderId", order.getOrderId());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        fAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = fAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Silakan login terlebih dahulu", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ordersRef = FirebaseDatabase.getInstance().getReference("orders");
        loadInvestmentHistory(currentUser.getUid());
    }

    private void loadInvestmentHistory(String userId) {
        Query investmentQuery = ordersRef.orderByChild("userId").equalTo(userId);

        investmentQuery.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                investmentList.clear();
                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        OrderModel order = snapshot.getValue(OrderModel.class);
                        if (order != null && "INVESTMENT".equals(order.getOrderType())) {
                            order.setOrderId(snapshot.getKey());
                            investmentList.add(order);
                        }
                    }
                    if (!investmentList.isEmpty()) {
                         Collections.sort(investmentList, (o1, o2) -> Long.compare(o2.getOrderTime(), o1.getOrderTime()));
                    }
                }

                if (investmentList.isEmpty()) {
                    recyclerView.setVisibility(View.GONE);
                    textEmptyHistory.setVisibility(View.VISIBLE);
                    textEmptyHistory.setText("Belum ada riwayat investasi.");
                } else {
                    recyclerView.setVisibility(View.VISIBLE);
                    textEmptyHistory.setVisibility(View.GONE);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e(TAG, "Gagal memuat riwayat investasi: ", databaseError.toException());
                Toast.makeText(HistoryActivity.this, "Gagal memuat riwayat investasi.", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
