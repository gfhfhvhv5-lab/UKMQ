package com.toharifqi.um.ukmq;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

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

public class DetailPesananActivity extends AppCompatActivity {

    private TextView textDetailOrderIdValue, textDetailBuyerNameValue, textDetailOrderDateValue, textDetailTotalPriceValue, textDetailOrderStatusValue;
    private RecyclerView recyclerViewItems;
    private Button btnPesananDiterima;
    private OrderDetailAdapter orderDetailAdapter;
    private List<CartItem> itemList;
    private DatabaseReference orderRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_pesanan);

        Toolbar toolbar = findViewById(R.id.toolbar_detail_pesanan);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        initializeViews();

        itemList = new ArrayList<>();
        orderDetailAdapter = new OrderDetailAdapter(this, itemList);
        recyclerViewItems.setAdapter(orderDetailAdapter);

        String currentOrderId = getIntent().getStringExtra(ProjekBerjalanActivity.EXTRA_ORDER_ID);
        if (currentOrderId != null && !currentOrderId.isEmpty()) {
            orderRef = FirebaseDatabase.getInstance().getReference("orders").child(currentOrderId);
            loadOrderDetails();
        } else {
            Toast.makeText(this, "Error: ID Pesanan tidak ditemukan.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initializeViews() {
        textDetailOrderIdValue = findViewById(R.id.text_detail_order_id_value);
        textDetailBuyerNameValue = findViewById(R.id.text_detail_buyer_name_value);
        textDetailOrderDateValue = findViewById(R.id.text_detail_order_date_value);
        textDetailTotalPriceValue = findViewById(R.id.text_detail_total_price_value);
        textDetailOrderStatusValue = findViewById(R.id.text_detail_order_status_value);
        btnPesananDiterima = findViewById(R.id.btn_pesanan_diterima);
        recyclerViewItems = findViewById(R.id.recycler_view_ordered_items);
        recyclerViewItems.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewItems.setHasFixedSize(true);
    }

    private void loadOrderDetails() {
        orderRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    OrderModel order = dataSnapshot.getValue(OrderModel.class);
                    if (order != null) {
                        order.setOrderId(dataSnapshot.getKey());
                        displayOrderDetails(order);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(DetailPesananActivity.this, "Gagal memuat detail pesanan.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayOrderDetails(OrderModel order) {
        textDetailOrderIdValue.setText(order.getOrderId());
        textDetailBuyerNameValue.setText(order.getUserId());
        textDetailOrderDateValue.setText(formatDate(order.getOrderTime()));
        textDetailTotalPriceValue.setText(formatPrice(order.getTotalPrice()));
        textDetailOrderStatusValue.setText(order.getOrderStatus());

        if (order.getItems() != null) {
            // --- PERBAIKAN FATAL ERROR ---
            // Mengganti pemanggilan metode yang salah dengan yang benar
            orderDetailAdapter.setOrderDetails(order.getOrderId(), order.getOrderStatus());
            itemList.clear();
            itemList.addAll(order.getItems().values());
            orderDetailAdapter.notifyDataSetChanged();
        }

        if ("Dikirim".equalsIgnoreCase(order.getOrderStatus())) {
            btnPesananDiterima.setVisibility(View.VISIBLE);
            btnPesananDiterima.setOnClickListener(v -> {
                orderRef.child("orderStatus").setValue("Selesai")
                    .addOnSuccessListener(aVoid -> Toast.makeText(DetailPesananActivity.this, "Terima kasih! Pesanan telah diselesaikan.", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(DetailPesananActivity.this, "Gagal menyelesaikan pesanan.", Toast.LENGTH_SHORT).show());
            });
        } else {
            btnPesananDiterima.setVisibility(View.GONE);
        }
    }

    private String formatDate(long timestamp) {
        return new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(new Date(timestamp));
    }

    private String formatPrice(double price) {
        return NumberFormat.getCurrencyInstance(new Locale("id", "ID")).format(price);
    }
}
