package com.toharifqi.um.ukmq;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.ProductDetailActivity;
import com.toharifqi.um.ukmq.R;
import com.toharifqi.um.ukmq.model.CartItem;
import com.toharifqi.um.ukmq.model.ProductModel;

import java.util.ArrayList;
import java.util.List;

public class ProductListAdapter extends RecyclerView.Adapter<ProductListAdapter.ProductViewHolder> implements Filterable {

    private Context context;
    private List<ProductModel> productList;
    private List<ProductModel> productListFull;
    private DatabaseReference cartRef;
    private String currentUserId;

    public ProductListAdapter(Context context, List<ProductModel> productList) {
        this.context = context;
        this.productList = productList;
        this.productListFull = new ArrayList<>(productList);

        FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
        if (firebaseAuth.getCurrentUser() != null) {
            currentUserId = firebaseAuth.getCurrentUser().getUid();
            cartRef = FirebaseDatabase.getInstance().getReference("cart").child(currentUserId);
        }
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product_list, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        ProductModel product = productList.get(position);
        holder.productName.setText(product.getNamaProduk());
        holder.productPrice.setText(product.getFormattedPrice());

        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            Glide.with(context).load(product.getImageUrl()).placeholder(R.drawable.placeholder_image).into(holder.productImage);
        } else {
            holder.productImage.setImageResource(R.drawable.placeholder_image);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ProductDetailActivity.class);
            intent.putExtra("product_data", product);
            context.startActivity(intent);
        });

        holder.btnAddToCart.setOnClickListener(v -> {
            if (currentUserId == null) {
                Toast.makeText(context, "Silakan login untuk menambahkan ke keranjang.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (product.getStok() <= 0) {
                Toast.makeText(context, "Stok produk habis.", Toast.LENGTH_SHORT).show();
                return;
            }
            addToCart(product);
        });
    }

    private void addToCart(ProductModel product) {
        if (cartRef == null) return;
        String productId = product.getProductId();
        if (productId == null || productId.isEmpty()) {
            Toast.makeText(context, "Error: Product ID tidak valid.", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference productCartRef = cartRef.child(productId);
        productCartRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int currentQuantity = 0;
                if (snapshot.exists()) {
                    CartItem existingItem = snapshot.getValue(CartItem.class);
                    if (existingItem != null) {
                        currentQuantity = existingItem.getQuantity();
                    }
                }
                if (currentQuantity + 1 > product.getStok()) {
                    Toast.makeText(context, "Jumlah melebihi stok yang tersedia.", Toast.LENGTH_SHORT).show();
                    return;
                }
                CartItem newItem = new CartItem(productId, product.getNamaProduk(), product.getHarga(), currentQuantity + 1, product.getImageUrl(), product.getPenjualId());
                productCartRef.setValue(newItem)
                        .addOnSuccessListener(aVoid -> Toast.makeText(context, product.getNamaProduk() + " ditambahkan ke keranjang.", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e -> Toast.makeText(context, "Gagal menambahkan ke keranjang: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(context, "Gagal memuat keranjang: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    @Override
    public Filter getFilter() {
        return productFilter;
    }

    private final Filter productFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<ProductModel> filteredList = new ArrayList<>();
            if (constraint == null || constraint.length() == 0) {
                filteredList.addAll(productListFull);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();
                for (ProductModel item : productListFull) {
                    if (item.getNamaProduk().toLowerCase().contains(filterPattern)) {
                        filteredList.add(item);
                    }
                }
            }
            FilterResults results = new FilterResults();
            results.values = filteredList;
            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            productList.clear();
            productList.addAll((List) results.values);
            notifyDataSetChanged();
        }
    };

    public void updateList(List<ProductModel> newList) {
        this.productList = new ArrayList<>(newList);
        this.productListFull = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView productImage;
        TextView productName;
        TextView productPrice;
        Button btnAddToCart;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.product_image);
            productName = itemView.findViewById(R.id.product_name);
            productPrice = itemView.findViewById(R.id.product_price);
            btnAddToCart = itemView.findViewById(R.id.btn_add_to_cart);
        }
    }
}
