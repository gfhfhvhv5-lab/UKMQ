package com.toharifqi.um.ukmq.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.toharifqi.um.ukmq.ProductActivity;
import com.toharifqi.um.ukmq.R;
import com.toharifqi.um.ukmq.helpers.Config;
import com.toharifqi.um.ukmq.model.ProductModel;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ProductGridAdapter extends RecyclerView.Adapter<ProductGridAdapter.MyViewHolder> {
    private Context context;
    private List<ProductModel> productList;

    public ProductGridAdapter(Context context, List<ProductModel> productList) {
        this.context = context;
        this.productList = productList;
    }

    @NonNull
    @Override
    public ProductGridAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        LayoutInflater inflater = LayoutInflater.from(context);
        // Menggunakan layout baru untuk item produk
        view = inflater.inflate(R.layout.item_product_grid, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductGridAdapter.MyViewHolder holder, int position) {

        ProductModel product = productList.get(position);

        Glide.with(context).load(product.getImageUrl()).into(holder.productImage);
        holder.productName.setText(product.getNamaProduk());

        holder.productPrice.setText(product.getFormattedPrice());

        // Dihapus karena getter getProductCity() tidak ditemukan di ProductModel
        // holder.productCity.setText(product.getProductCity()); 

        holder.productDescription.setText(product.getDeskripsi());
        holder.productStock.setText("Stok: " + product.getStok());


        holder.cardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, ProductActivity.class);
                intent.putExtra(Config.PRODUCT_MODEL, product);
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        ImageView productImage;
        CardView cardView;
        TextView productName, productPrice, productCity, productDescription, productStock; // Added productDescription, productStock

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            cardView = itemView.findViewById(R.id.product_card); // ID diperbaiki di sini
            productImage = itemView.findViewById(R.id.product_image);
            productName = itemView.findViewById(R.id.product_name);
            productPrice = itemView.findViewById(R.id.product_price);
            productCity = itemView.findViewById(R.id.product_city); // Perhatikan: TextView ini mungkin tidak akan terisi jika getProductCity() dihapus
            productDescription = itemView.findViewById(R.id.product_description); // Initialize new TextView
            productStock = itemView.findViewById(R.id.product_stock);           // Initialize new TextView
        }
    }
}
