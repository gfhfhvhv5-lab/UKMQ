package com.toharifqi.um.ukmq.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.toharifqi.um.ukmq.ProductActivity;
import com.toharifqi.um.ukmq.R;
import com.toharifqi.um.ukmq.model.ProductModel;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductListAdapter extends RecyclerView.Adapter<ProductListAdapter.ViewHolder> implements Filterable {

    private Context context;
    private List<ProductModel> productList;
    private List<ProductModel> productListAll; // Daftar untuk menyimpan semua item asli

    public ProductListAdapter(Context context, List<ProductModel> productList) {
        this.context = context;
        this.productList = productList;
        this.productListAll = new ArrayList<>(productList); // Salin daftar asli
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product_grid, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ProductModel product = productList.get(position);

        holder.productName.setText(product.getNamaProduk());

        String price = NumberFormat.getNumberInstance(Locale.GERMAN).format(product.getHarga());
        holder.productPrice.setText("Rp. " + price);

        Glide.with(context)
                .load(product.getImageUrl())
                .placeholder(R.drawable.placeholder_image)
                .error(R.drawable.error_image)
                .into(holder.productImage);

        holder.cardView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ProductActivity.class);
            intent.putExtra("product", product); // Kirim seluruh objek ProductModel
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    // Metode untuk memperbarui daftar produk dan daftar cadangan
    public void updateList(List<ProductModel> newList) {
        this.productListAll = new ArrayList<>(newList);
        this.productList = new ArrayList<>(newList);
        notifyDataSetChanged();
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
                filteredList.addAll(productListAll);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();
                for (ProductModel item : productListAll) {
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

    public class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        ImageView productImage;
        TextView productName, productPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardview_product_grid);
            productImage = itemView.findViewById(R.id.product_image_grid);
            productName = itemView.findViewById(R.id.product_name_grid);
            productPrice = itemView.findViewById(R.id.product_price_grid);
        }
    }
}
