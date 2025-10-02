package com.toharifqi.um.ukmq.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.toharifqi.um.ukmq.R;
import com.toharifqi.um.ukmq.model.CartItem;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private Context context;
    private List<CartItem> cartItemList;
    private CartActionListener listener;
    private DatabaseReference cartRef;
    private boolean showControls;

    public interface CartActionListener {
        void onQuantityChanged();
        void onItemRemoved();
    }

    public CartAdapter(Context context, List<CartItem> cartItemList, CartActionListener listener, boolean showControls) {
        this.context = context;
        this.cartItemList = cartItemList;
        this.listener = listener;
        this.showControls = showControls;

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String userId = currentUser.getUid();
            cartRef = FirebaseDatabase.getInstance().getReference("carts").child(userId);
        } else {
            cartRef = null;
        }
    }
    
    public CartAdapter(Context context, List<CartItem> cartItemList, CartActionListener listener) {
        this(context, cartItemList, listener, true);
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // PERBAIKAN FATAL: Menggunakan nama layout yang benar 'list_item_cart.xml'
        View view = LayoutInflater.from(context).inflate(R.layout.list_item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem cartItem = cartItemList.get(position);
        holder.bind(cartItem);
    }

    @Override
    public int getItemCount() {
        return cartItemList.size();
    }

    private void updateCartItemInFirebase(CartItem item) {
        if (cartRef != null) {
            cartRef.child(item.getProductId()).setValue(item)
                .addOnSuccessListener(aVoid -> {
                    if (listener != null) listener.onQuantityChanged();
                });
        }
    }

    private void removeItemFromFirebase(CartItem item) {
        if (cartRef != null) {
            cartRef.child(item.getProductId()).removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Item dihapus", Toast.LENGTH_SHORT).show();
                });
        }
    }

    public class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView productImage;
        TextView productName, productPrice, quantity;
        ImageButton btnIncrease, btnDecrease, btnRemove;
        View quantityControls;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.image_product_cart);
            productName = itemView.findViewById(R.id.text_product_name_cart);
            productPrice = itemView.findViewById(R.id.text_product_price_cart);
            quantity = itemView.findViewById(R.id.text_quantity_cart);
            btnIncrease = itemView.findViewById(R.id.btn_increase_quantity);
            btnDecrease = itemView.findViewById(R.id.btn_decrease_quantity);
            btnRemove = itemView.findViewById(R.id.btn_remove_item);
            quantityControls = itemView.findViewById(R.id.quantity_controls); 
        }

        void bind(final CartItem cartItem) {
            productName.setText(cartItem.getProductName());
            productPrice.setText(NumberFormat.getCurrencyInstance(new Locale("id", "ID")).format(cartItem.getPrice()));
            quantity.setText(String.valueOf(cartItem.getQuantity()));

            Glide.with(context).load(cartItem.getImageUrl()).placeholder(R.drawable.placeholder_image).into(productImage);

            if (showControls) {
                if(quantityControls != null) quantityControls.setVisibility(View.VISIBLE);
                if(btnRemove != null) btnRemove.setVisibility(View.VISIBLE);

                btnIncrease.setOnClickListener(v -> {
                    int newQuantity = cartItem.getQuantity() + 1;
                    cartItem.setQuantity(newQuantity);
                    updateCartItemInFirebase(cartItem);
                });

                btnDecrease.setOnClickListener(v -> {
                    if (cartItem.getQuantity() > 1) {
                        int newQuantity = cartItem.getQuantity() - 1;
                        cartItem.setQuantity(newQuantity);
                        updateCartItemInFirebase(cartItem);
                    } else {
                        removeItemFromFirebase(cartItem);
                    }
                });

                btnRemove.setOnClickListener(v -> removeItemFromFirebase(cartItem));
            } else {
                if(quantityControls != null) quantityControls.setVisibility(View.GONE);
                if(btnRemove != null) btnRemove.setVisibility(View.GONE);
            }
        }
    }
}
