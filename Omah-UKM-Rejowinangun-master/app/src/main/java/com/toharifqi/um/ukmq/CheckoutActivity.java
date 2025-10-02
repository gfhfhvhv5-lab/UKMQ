package com.toharifqi.um.ukmq;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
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
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class CheckoutActivity extends AppCompatActivity {

    private static final String TAG = "CheckoutActivity";
    private EditText editTextAddress;
    private EditText editTextPhoneNumber;
    private TextView textViewTotalPrice;
    private Button buttonConfirmOrder;

    private DatabaseReference ordersRef;
    private DatabaseReference cartRef;
    private DatabaseReference productsRef;
    private String currentUserId;
    private double initialTotalPrice;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        editTextAddress = findViewById(R.id.edit_text_address);
        editTextPhoneNumber = findViewById(R.id.edit_text_phone_number);
        textViewTotalPrice = findViewById(R.id.text_total_price);
        buttonConfirmOrder = findViewById(R.id.button_confirm_order);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Anda harus login untuk melakukan checkout.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        currentUserId = currentUser.getUid();

        initialTotalPrice = getIntent().getDoubleExtra("totalPrice", 0.0);
        textViewTotalPrice.setText(formatCurrency(initialTotalPrice));

        ordersRef = FirebaseDatabase.getInstance().getReference("orders");
        cartRef = FirebaseDatabase.getInstance().getReference("carts").child(currentUserId).child("items");
        productsRef = FirebaseDatabase.getInstance().getReference("products");

        buttonConfirmOrder.setOnClickListener(v -> processOrder());
    }

    private void processOrder() {
        String address = editTextAddress.getText().toString().trim();
        String phoneNumber = editTextPhoneNumber.getText().toString().trim();

        if (address.isEmpty() || phoneNumber.isEmpty()) {
            Toast.makeText(this, "Mohon lengkapi alamat dan nomor telepon.", Toast.LENGTH_SHORT).show();
            return;
        }
        fetchCartItemsAndCreateOrder(address, phoneNumber);
    }

    private void fetchCartItemsAndCreateOrder(String address, String phoneNumber) {
        cartRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (!dataSnapshot.exists()) {
                    Toast.makeText(CheckoutActivity.this, "Keranjang Anda kosong.", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                Map<String, CartItem> itemsForOrder = new HashMap<>();
                double calculatedTotalPrice = 0.0;

                for (DataSnapshot itemSnapshot : dataSnapshot.getChildren()) {
                    CartItem cartItem = itemSnapshot.getValue(CartItem.class);
                    if (cartItem != null) {
                        itemsForOrder.put(cartItem.getProductId(), cartItem);
                        calculatedTotalPrice += cartItem.getPrice() * cartItem.getQuantity();
                    }
                }

                if (Math.abs(calculatedTotalPrice - initialTotalPrice) > 0.01) {
                    Toast.makeText(CheckoutActivity.this, "Terjadi perubahan harga. Silakan cek kembali keranjang Anda.", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                checkStockAndProceed(address, phoneNumber, itemsForOrder, calculatedTotalPrice);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e(TAG, "Failed to load cart items: " + databaseError.getMessage());
                Toast.makeText(CheckoutActivity.this, "Gagal memuat data keranjang.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkStockAndProceed(String address, String phoneNumber, Map<String, CartItem> orderedItems, double calculatedTotalPrice) {
        DatabaseReference[] productRefs = new DatabaseReference[orderedItems.size()];
        String[] productIds = new String[orderedItems.size()];
        CartItem[] cartItemsArray = orderedItems.values().toArray(new CartItem[0]);

        int index = 0;
        for (Map.Entry<String, CartItem> entry : orderedItems.entrySet()) {
            String productId = entry.getKey();
            productIds[index] = productId;
            productRefs[index] = productsRef.child(productId).child("stok");

            final int currentIndex = index;
            productRefs[index].addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    Integer currentStock = snapshot.getValue(Integer.class);
                    CartItem currentCartItem = cartItemsArray[currentIndex];

                    if (currentStock == null || currentStock < currentCartItem.getQuantity()) {
                        String productName = currentCartItem.getProductName() != null ? currentCartItem.getProductName() : "Produk";
                        Toast.makeText(CheckoutActivity.this, productName + " stok tidak mencukupi. Stok tersisa: " + (currentStock == null ? 0 : currentStock), Toast.LENGTH_LONG).show();
                        return;
                    }

                    if (currentIndex == productRefs.length - 1) {
                        createOrder(address, phoneNumber, orderedItems, calculatedTotalPrice);
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    Log.e(TAG, "Failed to get stock for product " + productIds[currentIndex] + ": " + databaseError.getMessage());
                    Toast.makeText(CheckoutActivity.this, "Gagal memeriksa stok produk.", Toast.LENGTH_SHORT).show();
                }
            });
            index++;
        }
        if (orderedItems.isEmpty()) {
            Toast.makeText(CheckoutActivity.this, "Keranjang kosong.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void createOrder(String address, String phoneNumber, Map<String, CartItem> items, double calculatedTotalPrice) {
        String orderId = UUID.randomUUID().toString();
        long orderTime = System.currentTimeMillis();

        OrderModel order = new OrderModel(orderId, currentUserId, address, phoneNumber, orderTime, calculatedTotalPrice, items, "PENDING");

        ordersRef.child(orderId).setValue(order)
                .addOnSuccessListener(aVoid -> {
                    clearCartAndHandleStock(items);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to save order: " + e.getMessage());
                    Toast.makeText(CheckoutActivity.this, "Gagal membuat pesanan.", Toast.LENGTH_SHORT).show();
                });
    }

    private void clearCartAndHandleStock(Map<String, CartItem> orderedItems) {
        cartRef.removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(CheckoutActivity.this, "Pesanan berhasil dibuat!", Toast.LENGTH_SHORT).show();
                    updateProductStock(orderedItems);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to clear cart: " + e.getMessage());
                    Toast.makeText(CheckoutActivity.this, "Pesanan dibuat, tapi gagal membersihkan keranjang.", Toast.LENGTH_SHORT).show();
                    updateProductStock(orderedItems);
                    finish();
                });
    }

    private void updateProductStock(Map<String, CartItem> orderedItems) {
        for (Map.Entry<String, CartItem> entry : orderedItems.entrySet()) {
            String productId = entry.getKey();
            CartItem cartItem = entry.getValue();
            int quantityOrdered = cartItem.getQuantity();

            productsRef.child(productId).child("stok").addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    Integer currentStock = snapshot.getValue(Integer.class);
                    if (currentStock != null) {
                        int newStock = currentStock - quantityOrdered;
                        if (newStock >= 0) {
                            productsRef.child(productId).child("stok").setValue(newStock);
                        } else {
                            Log.w(TAG, "Stock for product " + productId + " became negative after order.");
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    Log.e(TAG, "Failed to get stock for product " + productId + ": " + databaseError.getMessage());
                }
            });
        }
    }

    private String formatCurrency(double amount) {
        NumberFormat formatter = NumberFormat.getNumberInstance(new Locale("id", "ID"));
        formatter.setMinimumFractionDigits(0);
        formatter.setMaximumFractionDigits(0);
        return "Rp " + formatter.format(amount).replace(",", ".");
    }
}
