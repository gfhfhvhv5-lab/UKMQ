package com.toharifqi.um.ukmq.adapter;


import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.model.CartItem;
import com.toharifqi.um.ukmq.model.OrderModel;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderDetailActivity extends AppCompatActivity {

    private TextView textOrderId;
    private TextView textOrderDate;
    private TextView textOrderAddress;
    private TextView textOrderPhoneNumber;
    private TextView textOrderStatus;
    private TextView textTotalPrice;
    private RecyclerView recyclerViewItems;
    private OrderDetailAdapter orderDetailAdapter;
    private List<CartItem> itemList;
    private String orderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        textOrderId = findViewById(R.id.text_order_id);
        textOrderDate = findViewById(R.id.text_order_date);
        textOrderAddress = findViewById(R.id.text_order_address);
        textOrderPhoneNumber = findViewById(R.id.text_order_phone_number);
        textOrderStatus = findViewById(R.id.text_order_status);
        textTotalPrice = findViewById(R.id.text_total_price);
        recyclerViewItems = findViewById(R.id.recycler_view_order_items);

        recyclerViewItems.setHasFixedSize(true);
        recyclerViewItems.setLayoutManager(new LinearLayoutManager(this));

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

    private void loadOrderDetail(String orderId) {
        DatabaseReference orderRef = FirebaseDatabase.getInstance().getReference("orders").child(orderId);

        orderRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                OrderModel order = dataSnapshot.getValue(OrderModel.class);
                if (order != null) {
                    displayOrderDetails(order);
                } else {
                    Toast.makeText(OrderDetailActivity.this, "Pesanan tidak ditemukan.", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(OrderDetailActivity.this, "Gagal memuat detail pesanan: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayOrderDetails(OrderModel order) {
        textOrderId.setText("ID Pesanan: " + order.getOrderId());

        String formattedDate = formatDate(order.getOrderTime());
        textOrderDate.setText("Tanggal: " + formattedDate);

        textOrderAddress.setText("Alamat: " + order.getAddress());
        textOrderPhoneNumber.setText("Telepon: " + order.getPhoneNumber());
        textOrderStatus.setText("Status: " + order.getOrderStatus());

        NumberFormat formatter = NumberFormat.getNumberInstance(new Locale("id", "ID"));
        formatter.setMinimumFractionDigits(0);
        formatter.setMaximumFractionDigits(0);
        String formattedPrice = formatter.format(order.getTotalPrice()).replace(",", ".");
        textTotalPrice.setText("Total: Rp " + formattedPrice);

        if (order.getItems() != null) {
            itemList.clear();
            itemList.addAll(order.getItems().values());
            orderDetailAdapter.notifyDataSetChanged();
        }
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
}
