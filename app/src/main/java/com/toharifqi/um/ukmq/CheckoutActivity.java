package com.toharifqi.um.ukmq;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.adapter.CartAdapter;
import com.toharifqi.um.ukmq.model.CartItem;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CheckoutActivity extends AppCompatActivity implements CartAdapter.CartActionListener {

    private static final String TAG = "CheckoutActivity";

    private RecyclerView checkoutRecyclerView;
    private CartAdapter cartAdapter;
    private List<CartItem> cartItemList;
    
    private TextView tvTotalPayment;
    private RadioGroup rgPaymentMethod;
    private TextInputEditText etAddress;
    private Button btnCreateOrder;

    private FirebaseAuth fAuth;
    private DatabaseReference cartRef;
    private double totalPrice = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        fAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = fAuth.getCurrentUser();

        // Initialize Views
        checkoutRecyclerView = findViewById(R.id.checkout_recycler_view);
        tvTotalPayment = findViewById(R.id.tv_total_payment);
        rgPaymentMethod = findViewById(R.id.rg_payment_method);
        etAddress = findViewById(R.id.et_address);
        btnCreateOrder = findViewById(R.id.btn_create_order);

        // Setup RecyclerView
        checkoutRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        cartItemList = new ArrayList<>();
        // PERBAIKAN FINAL: Memanggil konstruktor yang benar dengan showControls = false
        cartAdapter = new CartAdapter(this, cartItemList, this, false);
        checkoutRecyclerView.setAdapter(cartAdapter);

        if (currentUser != null) {
            cartRef = FirebaseDatabase.getInstance().getReference("carts").child(currentUser.getUid());
            loadCartItems();
        } else {
            Toast.makeText(this, "Anda harus login untuk checkout", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnCreateOrder.setOnClickListener(v -> createOrder());
    }

    private void loadCartItems() {
        cartRef.addValueEventListener(new ValueEventListener() { 
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                cartItemList.clear();
                totalPrice = 0.0;
                if (dataSnapshot.exists()) {
                    for (DataSnapshot itemSnapshot : dataSnapshot.getChildren()) {
                        CartItem item = itemSnapshot.getValue(CartItem.class);
                        if (item != null) {
                            cartItemList.add(item);
                            totalPrice += item.getPrice() * item.getQuantity();
                        }
                    }
                } 
                
                if (cartItemList.isEmpty()){
                    Toast.makeText(CheckoutActivity.this, "Keranjang Anda kosong.", Toast.LENGTH_SHORT).show();
                    finish();
                }

                cartAdapter.notifyDataSetChanged();
                updateTotalPayment();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(CheckoutActivity.this, "Gagal memuat keranjang", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateTotalPayment() {
        tvTotalPayment.setText(NumberFormat.getCurrencyInstance(new Locale("id", "ID")).format(totalPrice));
    }

    @Override
    public void onQuantityChanged() {
        // Di halaman checkout, kita me-reload semua untuk memastikan konsistensi
        loadCartItems();
    }

    @Override
    public void onItemRemoved() {
        // Di halaman checkout, kita me-reload semua untuk memastikan konsistensi
        loadCartItems();
    }

    private void createOrder() {
        String shippingAddress = etAddress.getText().toString().trim();
        if (TextUtils.isEmpty(shippingAddress)) {
            etAddress.setError("Alamat tidak boleh kosong");
            return;
        }

        int checkedRadioButtonId = rgPaymentMethod.getCheckedRadioButtonId();
        if (checkedRadioButtonId == -1) {
            Toast.makeText(this, "Silakan pilih metode pembayaran.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (cartItemList.isEmpty()) {
            Toast.makeText(this, "Tidak ada item untuk di-checkout.", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser currentUser = fAuth.getCurrentUser();
        String userId = currentUser.getUid();

        DatabaseReference ordersRef = FirebaseDatabase.getInstance().getReference("orders");
        String orderId = ordersRef.push().getKey();

        Map<String, CartItem> itemsMap = new HashMap<>();
        for (CartItem item : cartItemList) {
            itemsMap.put(item.getProductId(), item);
        }

        Map<String, Object> orderDetails = new HashMap<>();
        orderDetails.put("userId", userId);
        orderDetails.put("address", shippingAddress);
        orderDetails.put("phoneNumber", ""); // Placeholder
        orderDetails.put("orderTime", System.currentTimeMillis());
        orderDetails.put("totalPrice", totalPrice);
        orderDetails.put("items", itemsMap);
        orderDetails.put("orderStatus", "Pending");
        orderDetails.put("orderType", "PRODUCT");

        if (orderId != null) {
            ordersRef.child(orderId).setValue(orderDetails).addOnSuccessListener(aVoid -> {
                cartRef.removeValue(); 
                Toast.makeText(CheckoutActivity.this, "Pesanan berhasil dibuat!", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(CheckoutActivity.this, OrderHistoryActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }).addOnFailureListener(e -> {
                Toast.makeText(CheckoutActivity.this, "Gagal membuat pesanan.", Toast.LENGTH_SHORT).show();
            });
        }
    }
}
