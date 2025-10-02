package com.toharifqi.um.ukmq;

import android.content.Intent;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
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
import java.util.Map;

public class ProjekBerjalanActivity extends AppCompatActivity {

    private static final String TAG = "ManajemenPesananAct";
    public static final String EXTRA_ORDER_ID = "EXTRA_ORDER_ID";

    private RecyclerView recyclerViewPesananMasuk;
    private PesananMasukAdapter pesananMasukAdapter;
    private List<OrderModel> pesananList;
    private DatabaseReference ordersRef;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_projek_berjalan);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        recyclerViewPesananMasuk = findViewById(R.id.recyclerViewProjekBerjalan);
        recyclerViewPesananMasuk.setLayoutManager(new LinearLayoutManager(this));

        pesananList = new ArrayList<>();
        pesananMasukAdapter = new PesananMasukAdapter(pesananList, this);
        recyclerViewPesananMasuk.setAdapter(pesananMasukAdapter);

        mAuth = FirebaseAuth.getInstance();
        ordersRef = FirebaseDatabase.getInstance().getReference("orders");

        loadPesananMasuk();
    }

    private void loadPesananMasuk() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;
        String currentUmkmId = currentUser.getUid();

        ordersRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                pesananList.clear();
                if (dataSnapshot.exists()) {
                    for (DataSnapshot orderSnapshot : dataSnapshot.getChildren()) {
                        OrderModel order = orderSnapshot.getValue(OrderModel.class);
                        if (order != null) {
                            order.setOrderId(orderSnapshot.getKey());
                            if (order.getItems() != null && !order.getItems().isEmpty()) {
                                for (CartItem cartItem : order.getItems().values()) {
                                    if (cartItem != null && currentUmkmId.equals(cartItem.getSellerId())) {
                                        pesananList.add(order);
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
                pesananMasukAdapter.notifyDataSetChanged();
                if (pesananList.isEmpty()) {
                    Toast.makeText(ProjekBerjalanActivity.this, "Tidak ada pesanan masuk.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e(TAG, "Gagal memuat pesanan: ", databaseError.toException());
            }
        });
    }

    // Adapter Class is now non-static and has access to Activity context
    public class PesananMasukAdapter extends RecyclerView.Adapter<PesananMasukAdapter.PesananViewHolder> {
        private List<OrderModel> pesananList;
        private android.content.Context context;

        public PesananMasukAdapter(List<OrderModel> pesananList, android.content.Context context) {
            this.pesananList = pesananList;
            this.context = context;
        }

        @NonNull
        @Override
        public PesananViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pesanan_masuk, parent, false);
            return new PesananViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull PesananViewHolder holder, int position) {
            OrderModel order = pesananList.get(position);
            holder.bind(order);
        }

        @Override
        public int getItemCount() {
            return pesananList.size();
        }

        private void updateOrderStatus(String orderId, String newStatus) {
            if (orderId == null || orderId.isEmpty()) return;
            ordersRef.child(orderId).child("orderStatus").setValue(newStatus)
                .addOnSuccessListener(aVoid -> Toast.makeText(context, "Status pesanan diperbarui ke " + newStatus, Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(context, "Gagal memperbarui status", Toast.LENGTH_SHORT).show());
        }

        // ViewHolder Class
        class PesananViewHolder extends RecyclerView.ViewHolder {
            TextView textOrderId, textBuyerName, textOrderDate, textOrderTotal, textOrderStatus;
            Button btnProses, btnKirim;
            View sellerActionLayout;

            public PesananViewHolder(@NonNull View itemView) {
                super(itemView);
                textOrderId = itemView.findViewById(R.id.text_order_id_value);
                textBuyerName = itemView.findViewById(R.id.text_buyer_name_value);
                textOrderDate = itemView.findViewById(R.id.text_order_date_value);
                textOrderTotal = itemView.findViewById(R.id.text_order_total_value);
                textOrderStatus = itemView.findViewById(R.id.text_order_status_value);
                btnProses = itemView.findViewById(R.id.btn_proses_pesanan);
                btnKirim = itemView.findViewById(R.id.btn_kirim_pesanan);
                sellerActionLayout = itemView.findViewById(R.id.seller_action_layout);
            }

            void bind(final OrderModel order) {
                textOrderId.setText(order.getOrderId());
                textBuyerName.setText(order.getUserId()); 
                textOrderDate.setText(new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(new Date(order.getOrderTime())));
                textOrderTotal.setText(NumberFormat.getCurrencyInstance(new Locale("id", "ID")).format(order.getTotalPrice()));
                textOrderStatus.setText(order.getOrderStatus());

                itemView.setOnClickListener(v -> {
                    if (order.getOrderId() != null && !order.getOrderId().isEmpty()) {
                        Intent intent = new Intent(v.getContext(), DetailPesananActivity.class);
                        intent.putExtra(EXTRA_ORDER_ID, order.getOrderId());
                        v.getContext().startActivity(intent);
                    }
                });

                // --- FINAL, ROBUST LOGIC ---
                String status = order.getOrderStatus();
                if (status != null) {
                    String trimmedStatus = status.trim();
                    if ("Pending".equalsIgnoreCase(trimmedStatus)) {
                        sellerActionLayout.setVisibility(View.VISIBLE);
                        btnProses.setVisibility(View.VISIBLE);
                        btnKirim.setVisibility(View.GONE);
                    } else if ("Diproses".equalsIgnoreCase(trimmedStatus)) {
                        sellerActionLayout.setVisibility(View.VISIBLE);
                        btnProses.setVisibility(View.GONE);
                        btnKirim.setVisibility(View.VISIBLE);
                    } else {
                        sellerActionLayout.setVisibility(View.GONE);
                    }
                } else {
                    sellerActionLayout.setVisibility(View.GONE);
                }

                btnProses.setOnClickListener(v -> updateOrderStatus(order.getOrderId(), "Diproses"));
                btnKirim.setOnClickListener(v -> updateOrderStatus(order.getOrderId(), "Dikirim"));
            }
        }
    }
}