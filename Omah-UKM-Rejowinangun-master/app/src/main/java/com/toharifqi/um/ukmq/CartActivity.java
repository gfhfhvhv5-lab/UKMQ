package com.toharifqi.um.ukmq;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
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
import com.toharifqi.um.ukmq.adapter.CartAdapter;
import com.toharifqi.um.ukmq.model.CartItem;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CartActivity extends AppCompatActivity implements CartAdapter.CartActionListener {

    private RecyclerView recyclerViewCart;
    private CartAdapter cartAdapter;
    private List<CartItem> cartItemList;
    private TextView textViewTotalPrice;
    private Button buttonCheckout;
    private DatabaseReference cartRef;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        recyclerViewCart = findViewById(R.id.recycler_view_cart);
        textViewTotalPrice = findViewById(R.id.text_total_price);
        buttonCheckout = findViewById(R.id.button_checkout);

        recyclerViewCart.setHasFixedSize(true);
        recyclerViewCart.setLayoutManager(new LinearLayoutManager(this));

        cartItemList = new ArrayList<>();

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Anda harus login untuk melihat keranjang.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        currentUserId = currentUser.getUid();
        cartRef = FirebaseDatabase.getInstance().getReference("carts").child(currentUserId).child("items");

        cartAdapter = new CartAdapter(this, cartItemList, this);
        recyclerViewCart.setAdapter(cartAdapter);

        loadCartItems();

        buttonCheckout.setOnClickListener(v -> {
            if (cartItemList.isEmpty()) {
                Toast.makeText(this, "Keranjang masih kosong.", Toast.LENGTH_SHORT).show();
            } else {
                double totalPrice = parseCurrency(textViewTotalPrice.getText().toString());
                Intent intent = new Intent(CartActivity.this, CheckoutActivity.class);
                intent.putExtra("totalPrice", totalPrice);
                startActivity(intent);
            }
        });
    }

    private void loadCartItems() {
        cartRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                cartItemList.clear();
                double currentTotalPrice = 0.0;
                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        CartItem item = snapshot.getValue(CartItem.class);
                        if (item != null) {
                            cartItemList.add(item);
                            currentTotalPrice += item.getPrice() * item.getQuantity();
                        }
                    }
                }
                updateTotalPrice(currentTotalPrice);
                cartAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(CartActivity.this, "Gagal memuat keranjang: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateTotalPrice(double totalPrice) {
        textViewTotalPrice.setText(formatCurrency(totalPrice));
    }

    private String formatCurrency(double amount) {
        NumberFormat formatter = NumberFormat.getNumberInstance(new Locale("id", "ID"));
        formatter.setMinimumFractionDigits(0);
        formatter.setMaximumFractionDigits(0);
        return "Rp " + formatter.format(amount).replace(",", ".");
    }

    private double parseCurrency(String currencyString) {
        try {
            String cleanedString = currencyString.replaceAll("[Rp .]", "").trim();
            return Double.parseDouble(cleanedString);
        } catch (NumberFormatException e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    @Override
    public void onQuantityChanged() {
        double newTotalPrice = 0.0;
        for (CartItem item : cartItemList) {
            newTotalPrice += item.getPrice() * item.getQuantity();
        }
        updateTotalPrice(newTotalPrice);
    }

    @Override
    public void onItemRemoved() {
        double newTotalPrice = 0.0;
        for (CartItem item : cartItemList) {
            newTotalPrice += item.getPrice() * item.getQuantity();
        }
        updateTotalPrice(newTotalPrice);
    }
}
