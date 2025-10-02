package com.toharifqi.um.ukmq.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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
    private DatabaseReference cartItemsRef;

    public interface CartActionListener {
        void onQuantityChanged();
        void onItemRemoved();
    }

    public CartAdapter(Context context, List<CartItem> cartItemList, CartActionListener listener) {
        this.context = context;
        this.cartItemList = cartItemList;
        this.listener = listener;

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String userId = currentUser.getUid();
            cartItemsRef = FirebaseDatabase.getInstance().getReference("carts").child(userId).child("items");
        } else {
            Toast.makeText(context, "Anda harus login untuk mengelola keranjang.", Toast.LENGTH_SHORT).show();
            cartItemsRef = null;
        }
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem cartItem = cartItemList.get(position);

        Glide.with(context).load(cartItem.getImageUrl()).placeholder(R.drawable.placeholder_image).error(R.drawable.placeholder_image).into(holder.productImage);

        holder.productName.setText(cartItem.getProductName());

        NumberFormat formatter = NumberFormat.getNumberInstance(new Locale("id", "ID"));
        formatter.setMinimumFractionDigits(0);
        formatter.setMaximumFractionDigits(0);
        String formattedPrice = formatter.format(cartItem.getPrice()).replace(",", ".");
        holder.productPrice.setText("Rp " + formattedPrice);

        holder.quantity.setText(String.valueOf(cartItem.getQuantity()));

        holder.btnIncreaseQuantity.setOnClickListener(v -> {
            if (cartItem.getQuantity() < 100) {
                int newQuantity = cartItem.getQuantity() + 1;
                cartItem.setQuantity(newQuantity);
                updateCartItemInFirebase(cartItem);
                holder.quantity.setText(String.valueOf(newQuantity));
                if (listener != null) listener.onQuantityChanged();
            } else {
                Toast.makeText(context, "Kuantitas maksimal adalah 100.", Toast.LENGTH_SHORT).show();
            }
        });

        holder.btnDecreaseQuantity.setOnClickListener(v -> {
            int currentQuantity = cartItem.getQuantity();
            if (currentQuantity > 1) {
                int newQuantity = currentQuantity - 1;
                cartItem.setQuantity(newQuantity);
                updateCartItemInFirebase(cartItem);
                holder.quantity.setText(String.valueOf(newQuantity));
                if (listener != null) listener.onQuantityChanged();
            } else {
                removeItemFromFirebase(cartItem);
            }
        });

        holder.btnRemoveItem.setOnClickListener(v -> {
            removeItemFromFirebase(cartItem);
        });
    }

    @Override
    public int getItemCount() {
        return cartItemList.size();
    }

    public class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView productImage;
        TextView productName;
        TextView productPrice;
        TextView quantity;
        ImageButton btnIncreaseQuantity;
        ImageButton btnDecreaseQuantity;
        ImageButton btnRemoveItem;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.image_product_cart);
            productName = itemView.findViewById(R.id.text_product_name_cart);
            productPrice = itemView.findViewById(R.id.text_product_price_cart);
            quantity = itemView.findViewById(R.id.text_quantity_cart);
            btnIncreaseQuantity = itemView.findViewById(R.id.btn_increase_quantity);
            btnDecreaseQuantity = itemView.findViewById(R.id.btn_decrease_quantity);
            btnRemoveItem = itemView.findViewById(R.id.btn_remove_item);
        }
    }

    private void removeItemFromFirebase(CartItem item) {
        if (cartItemsRef != null) {
            cartItemsRef.child(item.getProductId()).removeValue()
                    .addOnSuccessListener(aVoid -> {
                        if (listener != null) listener.onItemRemoved();
                        Toast.makeText(context, item.getProductName() + " dihapus dari keranjang.", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(context, "Gagal menghapus item: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        } else {
            int position = cartItemList.indexOf(item);
            if (position != -1) {
                cartItemList.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, cartItemList.size());
                if (listener != null) listener.onItemRemoved();
            }
        }
    }

    private void updateCartItemInFirebase(CartItem item) {
        if (cartItemsRef != null) {
            cartItemsRef.child(item.getProductId()).setValue(item)
                    .addOnSuccessListener(aVoid -> {
                        if (listener != null) listener.onQuantityChanged();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(context, "Gagal memperbarui kuantitas: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        } else {
            if (listener != null) listener.onQuantityChanged();
        }
    }
}
