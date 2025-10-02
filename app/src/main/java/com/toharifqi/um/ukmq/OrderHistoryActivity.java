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
import com.toharifqi.um.ukmq.model.CartItem;
import com.toharifqi.um.ukmq.model.OrderModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class OrderHistoryActivity extends AppCompatActivity {
    private static final String TAG = "LogOrderHistoryActv";

    private RecyclerView recyclerView;
    private OrderAdapter orderAdapter;
    private List<OrderModel> orderList;
    private DatabaseReference ordersRef;
    private FirebaseAuth fAuth;
    private TextView textEmptyOrderHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);
        Log.d(TAG, "onCreate: Activity Dibuat");

        Toolbar toolbar = findViewById(R.id.toolbar_order_history);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Riwayat Pesanan Produk"); // Judul diubah agar lebih jelas
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        fAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = fAuth.getCurrentUser();

        if (currentUser == null) {
            Log.w(TAG, "onCreate: Pengguna tidak login, mengarahkan ke LoginActivity.");
            startActivity(new Intent(OrderHistoryActivity.this, LoginActivity.class));
            finish();
            return;
        }

        recyclerView = findViewById(R.id.recycler_view_order_history);
        textEmptyOrderHistory = findViewById(R.id.text_empty_order_history);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        orderList = new ArrayList<>();
        orderAdapter = new OrderAdapter(this, orderList, order -> {
            if (order.getOrderId() == null || order.getOrderId().isEmpty()) {
                Log.e(TAG, "AdapterClick: Order ID null/kosong.");
                return;
            }
            Log.d(TAG, "AdapterClick: Membuka OrderDetailActivity untuk orderId: " + order.getOrderId());
            Intent intent = new Intent(OrderHistoryActivity.this, OrderDetailActivity.class);
            intent.putExtra("orderId", order.getOrderId());
            startActivity(intent);
        });
        recyclerView.setAdapter(orderAdapter);
        ordersRef = FirebaseDatabase.getInstance().getReference("orders");
        loadOrderHistory(currentUser.getUid());
    }

    private void loadOrderHistory(String userId) {
        Log.d(TAG, "loadOrderHistory: Memuat riwayat pesanan PRODUK untuk userId: " + userId);
        Query userOrdersQuery = ordersRef.orderByChild("userId").equalTo(userId);

        userOrdersQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                Log.i(TAG, "onDataChange: DIPANGGIL. dataSnapshot.exists() = " + dataSnapshot.exists());
                orderList.clear();

                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        String orderKey = snapshot.getKey();
                        OrderModel order = snapshot.getValue(OrderModel.class);

                        if (order != null) {
                            // Filter untuk hanya menampilkan pesanan produk
                            if ("PRODUCT".equals(order.getOrderType()) || order.getOrderType() == null) { // Juga sertakan data lama yg tidak punya orderType
                                order.setOrderId(orderKey); // Set orderId dari key snapshot

                                Log.i(TAG, "  VALIDASI Order Produk (Key: " + orderKey + "):");
                                // ... (logging lainnya bisa ditambahkan jika perlu)

                                orderList.add(order);
                            } else {
                                Log.d(TAG, "  MELEWATI: Order dengan key " + orderKey + " bukan tipe PRODUK (tipe: " + order.getOrderType() + ").");
                            }
                        } else {
                            Log.w(TAG, "  OrderModel dari snapshot adalah NULL untuk key: " + orderKey);
                        }
                    }
                    if (!orderList.isEmpty()) {
                        Collections.sort(orderList, (o1, o2) -> Long.compare(o2.getOrderTime(), o1.getOrderTime()));
                    }
                } else {
                    Log.d(TAG, "onDataChange: Tidak ada data riwayat pesanan (dataSnapshot TIDAK ADA)." );
                }

                if (orderList.isEmpty()) {
                    recyclerView.setVisibility(View.GONE);
                    textEmptyOrderHistory.setVisibility(View.VISIBLE);
                    textEmptyOrderHistory.setText("Belum ada riwayat pesanan produk."); // Update teks
                } else {
                    recyclerView.setVisibility(View.VISIBLE);
                    textEmptyOrderHistory.setVisibility(View.GONE);
                }
                orderAdapter.notifyDataSetChanged();
                Log.d(TAG, "onDataChange: Adapter diberitahu. Jumlah item di adapter: " + orderAdapter.getItemCount());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e(TAG, "onCancelled: Gagal memuat riwayat pesanan: " + databaseError.getMessage(), databaseError.toException());
                Toast.makeText(OrderHistoryActivity.this, "Gagal memuat riwayat pesanan.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
