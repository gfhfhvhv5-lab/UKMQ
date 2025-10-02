package com.toharifqi.um.ukmq;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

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

public class HistoriInvestasiActivity extends AppCompatActivity {
    private static final String TAG = "HistoriInvestasiActv"; // Tag baru untuk logging

    private RecyclerView recyclerView;
    private OrderAdapter orderAdapter; // Menggunakan kembali OrderAdapter
    private List<OrderModel> investmentList; // Menggunakan OrderModel
    private DatabaseReference ordersRef;
    private FirebaseAuth fAuth;
    private TextView textEmptyHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Menggunakan layout yang sama jika strukturnya mirip, atau buat layout baru yang sesuai
        setContentView(R.layout.activity_order_history); 
        Log.d(TAG, "onCreate: Activity Dibuat");

        Toolbar toolbar = findViewById(R.id.toolbar_order_history);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Riwayat Investasi");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        fAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = fAuth.getCurrentUser();

        if (currentUser == null) {
            Log.w(TAG, "onCreate: Pengguna tidak login, mengarahkan ke LoginActivity.");
            startActivity(new Intent(HistoriInvestasiActivity.this, LoginActivity.class));
            finish();
            return;
        }

        recyclerView = findViewById(R.id.recycler_view_order_history);
        textEmptyHistory = findViewById(R.id.text_empty_order_history);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        investmentList = new ArrayList<>();
        // Menggunakan kembali OrderAdapter
        orderAdapter = new OrderAdapter(this, investmentList, order -> {
            if (order.getOrderId() == null || order.getOrderId().isEmpty()) {
                Log.e(TAG, "AdapterClick: Order ID null/kosong.");
                return;
            }
            Log.d(TAG, "AdapterClick: Membuka OrderDetailActivity untuk orderId: " + order.getOrderId());
            Intent intent = new Intent(HistoriInvestasiActivity.this, OrderDetailActivity.class);
            intent.putExtra("orderId", order.getOrderId());
            startActivity(intent);
        });
        recyclerView.setAdapter(orderAdapter);
        ordersRef = FirebaseDatabase.getInstance().getReference("orders");
        loadInvestmentHistory(currentUser.getUid());
    }

    private void loadInvestmentHistory(String userId) {
        Log.d(TAG, "loadInvestmentHistory: Memuat riwayat INVESTASI untuk userId: " + userId);
        Query userOrdersQuery = ordersRef.orderByChild("userId").equalTo(userId);

        userOrdersQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                Log.i(TAG, "onDataChange: DIPANGGIL. dataSnapshot.exists() = " + dataSnapshot.exists());
                investmentList.clear();

                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        String orderKey = snapshot.getKey();
                        OrderModel order = snapshot.getValue(OrderModel.class);

                        if (order != null) {
                            // Filter untuk hanya menampilkan transaksi investasi
                            if ("INVESTMENT".equals(order.getOrderType())) {
                                order.setOrderId(orderKey); // Set orderId dari key snapshot
                                investmentList.add(order);
                                Log.d(TAG, "  DITEMUKAN: Order dengan key " + orderKey + " adalah tipe INVESTASI.");
                            } else {
                                Log.d(TAG, "  MELEWATI: Order dengan key " + orderKey + " bukan tipe INVESTASI (tipe: " + order.getOrderType() + ").");
                            }
                        } else {
                            Log.w(TAG, "  OrderModel dari snapshot adalah NULL untuk key: " + orderKey);
                        }
                    }
                    if (!investmentList.isEmpty()) {
                        Collections.sort(investmentList, (o1, o2) -> Long.compare(o2.getOrderTime(), o1.getOrderTime()));
                    }
                } else {
                    Log.d(TAG, "onDataChange: Tidak ada data riwayat transaksi sama sekali (dataSnapshot TIDAK ADA).");
                }

                if (investmentList.isEmpty()) {
                    recyclerView.setVisibility(View.GONE);
                    textEmptyHistory.setVisibility(View.VISIBLE);
                    textEmptyHistory.setText("Belum ada riwayat investasi."); // Update teks
                } else {
                    recyclerView.setVisibility(View.VISIBLE);
                    textEmptyHistory.setVisibility(View.GONE);
                }
                orderAdapter.notifyDataSetChanged();
                Log.d(TAG, "onDataChange: Adapter diberitahu. Jumlah item di adapter: " + orderAdapter.getItemCount());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e(TAG, "onCancelled: Gagal memuat riwayat investasi: " + databaseError.getMessage(), databaseError.toException());
                Toast.makeText(HistoriInvestasiActivity.this, "Gagal memuat riwayat investasi.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
