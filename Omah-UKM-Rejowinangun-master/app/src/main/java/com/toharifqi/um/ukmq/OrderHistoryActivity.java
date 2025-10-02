package com.toharifqi.um.ukmq;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.adapter.OrderAdapter; // Pastikan path adapter ini benar
import com.toharifqi.um.ukmq.model.OrderModel; // Pastikan path model ini benar

import java.util.ArrayList;
import java.util.List;

public class OrderHistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private OrderAdapter orderAdapter;
    private List<OrderModel> orderList;
    private DatabaseReference ordersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history); // Pastikan layout ini ada

        recyclerView = findViewById(R.id.recycler_view_order_history); // Pastikan ID ini ada di layout
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        orderList = new ArrayList<>();
        // Menggunakan lambda expression untuk listener klik item.
        // Pastikan OrderAdapter Anda mendukung ini atau gunakan implementasi interface OnOrderClickListener
        orderAdapter = new OrderAdapter(this, orderList, order -> {
            Intent intent = new Intent(OrderHistoryActivity.this, OrderDetailActivity.class); // Pastikan OrderDetailActivity ada
            intent.putExtra("orderId", order.getOrderId()); // Pastikan OrderModel punya getOrderId()
            startActivity(intent);
        });
        recyclerView.setAdapter(orderAdapter);

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        // Referensi ke node 'orders' di database
        ordersRef = FirebaseDatabase.getInstance().getReference("orders");

        loadOrderHistory(userId);
    }

    private void loadOrderHistory(String userId) {
        // Query untuk mengambil semua pesanan milik user ini
        ordersRef.orderByChild("userId").equalTo(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                orderList.clear();
                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        OrderModel order = snapshot.getValue(OrderModel.class);
                        if (order != null) {
                            orderList.add(order);
                        }
                    }
                }
                orderAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(OrderHistoryActivity.this, "Gagal memuat riwayat pesanan: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
