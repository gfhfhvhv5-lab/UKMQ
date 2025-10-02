package com.toharifqi.um.ukmq;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import com.toharifqi.um.ukmq.model.OrderModel;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class HistoryTransaksiActivity extends AppCompatActivity {

    private RecyclerView recyclerViewHistoryTransaksi;
    private TransaksiAdapter transaksiAdapter;
    private List<Transaksi> transaksiList;
    private DatabaseReference ordersRef;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history_transaksi);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setTitle("History Transaksi");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        recyclerViewHistoryTransaksi = findViewById(R.id.recyclerViewHistoryTransaksi);
        recyclerViewHistoryTransaksi.setLayoutManager(new LinearLayoutManager(this));

        transaksiList = new ArrayList<>();
        transaksiAdapter = new TransaksiAdapter(transaksiList);
        recyclerViewHistoryTransaksi.setAdapter(transaksiAdapter);

        mAuth = FirebaseAuth.getInstance();
        ordersRef = FirebaseDatabase.getInstance().getReference("orders");

        loadUserOrders();
    }

    private void loadUserOrders() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Anda harus login untuk melihat riwayat", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = currentUser.getUid();
        Query userOrdersQuery = ordersRef.orderByChild("userId").equalTo(userId);

        userOrdersQuery.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                transaksiList.clear();
                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        OrderModel order = snapshot.getValue(OrderModel.class);
                        if (order != null) {
                            String orderId = snapshot.getKey();
                            order.setOrderId(orderId);

                            // Adapt OrderModel to Transaksi model
                            transaksiList.add(new Transaksi(
                                    formatDate(order.getOrderTime()),
                                    "Pembelian dengan ID: " + orderId,
                                    "- " + formatCurrency(order.getTotalPrice()),
                                    order.getOrderStatus(),
                                    orderId
                            ));
                        }
                    }
                    // Sort transactions by date, newest first
                    Collections.reverse(transaksiList);
                    transaksiAdapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(HistoryTransaksiActivity.this, "Belum ada riwayat transaksi.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(HistoryTransaksiActivity.this, "Gagal memuat riwayat.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String formatDate(long timestamp) {
        return new SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale.getDefault()).format(new Date(timestamp));
    }

    private String formatCurrency(double price) {
        return NumberFormat.getCurrencyInstance(new Locale("id", "ID")).format(price);
    }

    // Model data untuk transaksi (ditambahkan orderId)
    public static class Transaksi {
        String date, description, amount, status, orderId;

        public Transaksi(String date, String description, String amount, String status, String orderId) {
            this.date = date;
            this.description = description;
            this.amount = amount;
            this.status = status;
            this.orderId = orderId;
        }

        public String getDate() { return date; }
        public String getDescription() { return description; }
        public String getAmount() { return amount; }
        public String getStatus() { return status; }
        public String getOrderId() { return orderId; }
    }

    // Adapter untuk RecyclerView (diperbarui dengan OnClickListener)
    public class TransaksiAdapter extends RecyclerView.Adapter<TransaksiAdapter.TransaksiViewHolder> {

        private List<Transaksi> transaksiList;

        public TransaksiAdapter(List<Transaksi> transaksiList) {
            this.transaksiList = transaksiList;
        }

        @NonNull
        @Override
        public TransaksiViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history_transaksi, parent, false);
            return new TransaksiViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull TransaksiViewHolder holder, int position) {
            Transaksi transaksi = transaksiList.get(position);
            holder.textViewTransactionDate.setText(transaksi.getDate());
            holder.textViewTransactionDescription.setText(transaksi.getDescription());
            holder.textViewTransactionAmount.setText(transaksi.getAmount());
            holder.textViewTransactionStatus.setText("Status: " + transaksi.getStatus());

            holder.textViewTransactionAmount.setTextColor(getResources().getColor(android.R.color.holo_red_dark));

            holder.itemView.setOnClickListener(v -> {
                // Buka DetailPesananActivity saat item diklik
                Intent intent = new Intent(v.getContext(), DetailPesananActivity.class);
                intent.putExtra(ProjekBerjalanActivity.EXTRA_ORDER_ID, transaksi.getOrderId());
                v.getContext().startActivity(intent);
            });
        }

        @Override
        public int getItemCount() {
            return transaksiList.size();
        }

        public class TransaksiViewHolder extends RecyclerView.ViewHolder {
            TextView textViewTransactionDate, textViewTransactionDescription, textViewTransactionAmount, textViewTransactionStatus;

            public TransaksiViewHolder(@NonNull View itemView) {
                super(itemView);
                textViewTransactionDate = itemView.findViewById(R.id.textViewTransactionDate);
                textViewTransactionDescription = itemView.findViewById(R.id.textViewTransactionDescription);
                textViewTransactionAmount = itemView.findViewById(R.id.textViewTransactionAmount);
                textViewTransactionStatus = itemView.findViewById(R.id.textViewTransactionStatus);
            }
        }
    }
}
