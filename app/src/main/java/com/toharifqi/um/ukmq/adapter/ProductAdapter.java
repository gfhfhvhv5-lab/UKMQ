package com.toharifqi.um.ukmq.adapter;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast; // Pastikan Toast diimpor

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.toharifqi.um.ukmq.CheckoutActivity;
import com.toharifqi.um.ukmq.R;
import com.toharifqi.um.ukmq.model.ProductModel;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private static final String TAG = "ProductAdapter";
    private Context context;
    private List<ProductModel> productList;
    private OnItemClickListener listener;

    public static final String EXTRA_PRODUCT_ID = "PRODUCT_ID";
    public static final String EXTRA_PRODUCT_NAME = "PRODUCT_NAME";
    public static final String EXTRA_PRODUCT_PRICE = "PRODUCT_PRICE";
    public static final String EXTRA_PRODUCT_IMAGE_URL = "PRODUCT_IMAGE_URL";

    public interface OnItemClickListener {
        void onItemClick(ProductModel product);
    }

    public ProductAdapter(Context context, List<ProductModel> productList, OnItemClickListener listener) {
        this.context = context;
        this.productList = productList;
        this.listener = listener;
        Log.d(TAG, "Adapter created/updated. Product list size: " + (this.productList != null ? this.productList.size() : "null"));
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Log.d(TAG, "onCreateViewHolder called");
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        // productList tidak lagi dioper ke ViewHolder constructor untuk tujuan klik tombol beli
        return new ProductViewHolder(view, listener, context); 
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        if (this.productList == null || position < 0 || position >= this.productList.size()) {
            Log.e(TAG, "onBindViewHolder: Invalid position or null productList. Position: " + position);
            // Set ke tampilan default jika data tidak valid
            holder.textProductName.setText("Error Data");
            holder.textProductPrice.setText("Rp -");
            if (holder.imageProduct != null) holder.imageProduct.setImageResource(R.drawable.default_product_image);
            holder.boundProduct = null; // Pastikan boundProduct null jika data tidak valid
            return;
        }
        ProductModel productToBind = this.productList.get(position);
        if (productToBind == null) {
            Log.e(TAG, "onBindViewHolder: Product at position " + position + " is null.");
            holder.textProductName.setText("Produk Null");
            holder.textProductPrice.setText("Rp -");
            if (holder.imageProduct != null) holder.imageProduct.setImageResource(R.drawable.default_product_image);
            holder.boundProduct = null; // Pastikan boundProduct null
            return;
        }
        
        // SET boundProduct DI SINI
        holder.boundProduct = productToBind;

        Log.d(TAG, "onBindViewHolder - Pos: " + position + ", Binding Name: " + productToBind.getNamaProduk() + ", ID: " + productToBind.getProductId());

        holder.textProductName.setText(productToBind.getNamaProduk());
        holder.textProductPrice.setText(productToBind.getFormattedPrice());

        if (productToBind.getImageUrl() != null && !productToBind.getImageUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(productToBind.getImageUrl())
                    .placeholder(R.drawable.placeholder_image)
                    .error(R.drawable.error_image)
                    .into(holder.imageProduct);
        } else {
            holder.imageProduct.setImageResource(R.drawable.default_product_image);
        }
    }

    @Override
    public int getItemCount() {
        return this.productList != null ? this.productList.size() : 0;
    }

    // --- ViewHolder Class --- 
    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView textProductName;
        TextView textProductPrice;
        ImageView imageProduct;
        MaterialButton buttonBuyProduct;
        
        private ProductModel boundProduct; // Produk yang terikat ke ViewHolder ini
        private Context viewHolderContext;
        private OnItemClickListener itemClickListenerRef;

        // Konstruktor diubah: tidak lagi menerima List<ProductModel> productListFromAdapter
        public ProductViewHolder(@NonNull View itemView, final OnItemClickListener itemClickListener, Context contextFromAdapter) {
            super(itemView);
            this.viewHolderContext = contextFromAdapter;
            this.itemClickListenerRef = itemClickListener;

            textProductName = itemView.findViewById(R.id.product_name);
            textProductPrice = itemView.findViewById(R.id.product_price);
            imageProduct = itemView.findViewById(R.id.product_image);
            buttonBuyProduct = itemView.findViewById(R.id.button_buy_product);

            Log.d(TAG, "ProductViewHolder created.");

            // Listener untuk seluruh item view (jika OnItemClickListener digunakan)
            itemView.setOnClickListener(v -> {
                if (itemClickListenerRef != null && boundProduct != null) {
                    Log.d(TAG, "itemView Click - Name (from boundProduct): " + boundProduct.getNamaProduk());
                    itemClickListenerRef.onItemClick(boundProduct);
                } else if (boundProduct == null) {
                    Log.w(TAG, "itemView Click - boundProduct is null.");
                }
            });

            if (buttonBuyProduct != null) {
                buttonBuyProduct.setOnClickListener(v -> {
                    Log.d(TAG, "BuyButton Click Attempt.");
                    // Gunakan boundProduct yang sudah diset saat onBindViewHolder
                    if (this.boundProduct != null) {
                        ProductModel clickedProduct = this.boundProduct; // DATA DIAMBIL DARI SINI

                        Log.i(TAG, "--- BuyButton Click Actual (using boundProduct) ---");
                        Log.i(TAG, "Sending - Product ID: " + clickedProduct.getProductId());
                        Log.i(TAG, "Sending - Product Name: " + clickedProduct.getNamaProduk());
                        Log.i(TAG, "Sending - Product Price (long): " + clickedProduct.getHarga());
                        Log.i(TAG, "Sending - Product Image URL: " + clickedProduct.getImageUrl());
                        Log.i(TAG, "------------------------------------------------------");

                        Intent intent = new Intent(this.viewHolderContext, CheckoutActivity.class);
                        intent.putExtra(EXTRA_PRODUCT_ID, clickedProduct.getProductId());
                        intent.putExtra(EXTRA_PRODUCT_NAME, clickedProduct.getNamaProduk());
                        intent.putExtra(EXTRA_PRODUCT_PRICE, clickedProduct.getHarga()); 
                        intent.putExtra(EXTRA_PRODUCT_IMAGE_URL, clickedProduct.getImageUrl());
                                                
                        this.viewHolderContext.startActivity(intent);
                    } else {
                        Log.e(TAG, "BuyButton Click: Failed. boundProduct is NULL.");
                        android.widget.Toast.makeText(this.viewHolderContext, "Produk tidak tersedia atau error.", android.widget.Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                Log.e(TAG, "ProductViewHolder: button_buy_product (MaterialButton) is NULL!");
            }
        }
    }
}
