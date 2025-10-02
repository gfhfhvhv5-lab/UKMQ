package com.toharifqi.um.ukmq;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.adapter.OrderDetailAdapter;
import com.toharifqi.um.ukmq.model.CartItem;
import com.toharifqi.um.ukmq.model.OrderModel;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderDetailActivity extends AppCompatActivity {

    private TextView textOrderId, textOrderDate, textOrderAddress, textOrderPhoneNumber, textOrderStatus, textTotalPrice;
    private RecyclerView recyclerViewItems;
    private OrderDetailAdapter orderDetailAdapter;
    private List<CartItem> itemList;
    private String orderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        initializeViews();

        itemList = new ArrayList<>();
        orderDetailAdapter = new OrderDetailAdapter(this, itemList);
        recyclerViewItems.setAdapter(orderDetailAdapter);

        orderId = getIntent().getStringExtra("orderId");
        if (orderId != null && !orderId.isEmpty()) {
            loadOrderDetail(orderId);
        } else {
            Toast.makeText(this, "ID Pesanan tidak valid.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initializeViews() {
        textOrderId = findViewById(R.id.text_order_id);
        textOrderDate = findViewById(R.id.text_order_date);
        textOrderAddress = findViewById(R.id.text_order_address);
        textOrderPhoneNumber = findViewById(R.id.text_order_phone_number);
        textOrderStatus = findViewById(R.id.text_order_status);
        textTotalPrice = findViewById(R.id.text_total_price);
        recyclerViewItems = findViewById(R.id.recycler_view_order_items);

        recyclerViewItems.setHasFixedSize(true);
        recyclerViewItems.setLayoutManager(new LinearLayoutManager(this));
    }

    private void loadOrderDetail(String orderId) {
        DatabaseReference orderRef = FirebaseDatabase.getInstance().getReference("orders").child(orderId);

        orderRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                OrderModel order = dataSnapshot.getValue(OrderModel.class);
                if (order != null) {
                    // PERBAIKAN BUG: Set orderId dari key snapshot ke model
                    order.setOrderId(dataSnapshot.getKey());
                    displayOrderDetails(order);
                } else {
                    Toast.makeText(OrderDetailActivity.this, "Pesanan tidak ditemukan.", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(OrderDetailActivity.this, "Gagal memuat detail: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayOrderDetails(@NonNull OrderModel order) {
        textOrderId.setText("ID Pesanan: " + order.getOrderId());
        textOrderDate.setText("Tanggal: " + formatDate(order.getOrderTime()));
        textOrderAddress.setText("Alamat: " + order.getAddress());
        textOrderPhoneNumber.setText("Telepon: " + order.getPhoneNumber());
        textOrderStatus.setText("Status: " + order.getOrderStatus());
        textTotalPrice.setText("Total: " + formatPrice(order.getTotalPrice()));

        // --- PERBAIKAN FATAL ERROR & PIPELINE ---
        // Memanggil metode 'setOrderDetails' yang benar, bukan 'setOrderStatus' yang sudah dihapus.
        // Ini mengirimkan ID dan Status ke adapter untuk logika tombol ulasan.
        orderDetailAdapter.setOrderDetails(order.getOrderId(), order.getOrderStatus());

        if (order.getItems() != null) {
            itemList.clear();
            itemList.addAll(order.getItems().values());
        } else {
            itemList.clear();
        }
        orderDetailAdapter.notifyDataSetChanged();
    }

    private String formatDate(long timestamp) {
        try {
            Date date = new Date(timestamp);
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
            return sdf.format(date);
        } catch (Exception e) {
            e.printStackTrace();
            return "Tanggal tidak valid";
        }
    }

    private String formatPrice(double price) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        return formatter.format(price);
    }
}
