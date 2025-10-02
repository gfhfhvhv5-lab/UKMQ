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

public class CartActivity extends AppCompatActivity implements CartAdapter.CartActionListener {

    private RecyclerView recyclerViewCart;
    private CartAdapter cartAdapter;
    private List<CartItem> cartItemList;
    private TextView textViewTotalPrice;
    private Button buttonCheckout;
    private DatabaseReference cartRef;
    private double currentTotalPrice = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        recyclerViewCart = findViewById(R.id.recycler_view_cart);
        textViewTotalPrice = findViewById(R.id.total_price_text);
        buttonCheckout = findViewById(R.id.checkout_button);

        recyclerViewCart.setHasFixedSize(true);
        recyclerViewCart.setLayoutManager(new LinearLayoutManager(this));

        cartItemList = new ArrayList<>();

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Anda harus login untuk melihat keranjang.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // PERBAIKAN FATAL: Path yang benar adalah ke root keranjang pengguna, bukan /items
        cartRef = FirebaseDatabase.getInstance().getReference("carts").child(currentUser.getUid());

        cartAdapter = new CartAdapter(this, cartItemList, this);
        recyclerViewCart.setAdapter(cartAdapter);

        loadCartItems();

        buttonCheckout.setOnClickListener(v -> {
            if (!cartItemList.isEmpty()) {
                startActivity(new Intent(CartActivity.this, CheckoutActivity.class));
            } else {
                Toast.makeText(this, "Keranjang masih kosong.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadCartItems() {
        cartRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                cartItemList.clear();
                currentTotalPrice = 0.0;
                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        CartItem item = snapshot.getValue(CartItem.class);
                        if (item != null) {
                            cartItemList.add(item);
                            currentTotalPrice += item.getPrice() * item.getQuantity();
                        }
                    }
                }
                updateTotalPriceUI(currentTotalPrice);
                cartAdapter.notifyDataSetChanged();
                
                findViewById(R.id.empty_cart_text).setVisibility(cartItemList.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(CartActivity.this, "Gagal memuat keranjang: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateTotalPriceUI(double totalPrice) {
        this.currentTotalPrice = totalPrice;
        if (textViewTotalPrice != null) {
            textViewTotalPrice.setText(NumberFormat.getCurrencyInstance(new Locale("id", "ID")).format(totalPrice));
        }
    }

    @Override
    public void onQuantityChanged() {
        // Listener ini dipanggil oleh adapter, kita panggil load untuk rekalkulasi
        loadCartItems();
    }

    @Override
    public void onItemRemoved() {
        // Listener ini dipanggil oleh adapter, kita panggil load untuk rekalkulasi
        loadCartItems();
    }
}
