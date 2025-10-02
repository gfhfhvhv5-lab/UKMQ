package com.toharifqi.um.ukmq.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide; // Pastikan dependensi Glide ditambahkan
import com.toharifqi.um.ukmq.R; // Pastikan resource layout ini ada
import com.toharifqi.um.ukmq.model.CartItem; // Pastikan model CartItem ada

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class OrderDetailAdapter extends RecyclerView.Adapter<OrderDetailAdapter.OrderDetailViewHolder> {

    private Context context;
    private List<CartItem> itemList;

    public OrderDetailAdapter(Context context, List<CartItem> itemList) {
        this.context = context;
        this.itemList = itemList;
    }

    @NonNull
    @Override
    public OrderDetailViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Ganti R.layout.item_order_detail dengan nama file layout Anda untuk detail item
        View view = LayoutInflater.from(context).inflate(R.layout.item_order_detail, parent, false);
        return new OrderDetailViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderDetailViewHolder holder, int position) {
        CartItem item = itemList.get(position);

        // Tampilkan data item ke ViewHolder
        holder.textItemName.setText(item.getProductName()); // Asumsi CartItem punya getProductName()
        holder.textItemQuantity.setText("x" + item.getQuantity()); // Asumsi CartItem punya getQuantity()

        // Format harga item
        double itemPrice = item.getPrice() * item.getQuantity(); // Hitung total harga untuk item ini
        holder.textItemPrice.setText("Rp " + formatPrice(itemPrice));

        // Tampilkan gambar produk jika ada (sesuaikan dengan model CartItem Anda)
        // Contoh jika CartItem punya getProductImageUrl()
        if (item.getProductImageUrl() != null && !item.getProductImageUrl().isEmpty()) {
            Glide.with(context)
                    .load(item.getProductImageUrl())
                    .placeholder(R.drawable.placeholder_image) // Gambar placeholder
                    .error(R.drawable.error_image) // Gambar error
                    .into(holder.imageItem);
        } else {
            // Set gambar default jika URL gambar kosong atau null
            holder.imageItem.setImageResource(R.drawable.default_product_image);
        }
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    // ViewHolder untuk setiap item detail pesanan
    public static class OrderDetailViewHolder extends RecyclerView.ViewHolder {
        TextView textItemName;
        TextView textItemQuantity;
        TextView textItemPrice;
        ImageView imageItem;

        public OrderDetailViewHolder(@NonNull View itemView) {
            super(itemView);
            // Inisialisasi view dari layout item_order_detail
            textItemName = itemView.findViewById(R.id.text_item_name); // Sesuaikan ID
            textItemQuantity = itemView.findViewById(R.id.text_item_quantity); // Sesuaikan ID
            textItemPrice = itemView.findViewById(R.id.text_item_price); // Sesuaikan ID
            imageItem = itemView.findViewById(R.id.image_item); // Sesuaikan ID
        }
    }

    // Helper method untuk memformat harga
    private String formatPrice(double price) {
        NumberFormat formatter = NumberFormat.getNumberInstance(new Locale("id", "ID"));
        formatter.setMinimumFractionDigits(0);
        formatter.setMaximumFractionDigits(0);
        return formatter.format(price).replace(",", ".");
    }
}

// Catatan Penting:
// 1. Pastikan Anda memiliki file layout `item_order_detail.xml` di `res/layout/`.
// 2. Layout `item_order_detail.xml` harus berisi TextView dengan ID `text_item_name`, `text_item_quantity`, `text_item_price`, dan ImageView dengan ID `image_item`.
// 3. Sesuaikan getter di model `CartItem` (misalnya `getProductName()`, `getQuantity()`, `getPrice()`, `getProductImageUrl()`) agar cocok dengan struktur data Anda. Jika `CartItem` tidak memiliki `getProductImageUrl()`, Anda mungkin perlu mengambil URL gambar dari `ProductModel` terkait jika tersedia.
// 4. Pastikan dependensi Glide sudah ditambahkan di `app/build.gradle`.
// 5. Pastikan Anda memiliki gambar placeholder dan error di `res/drawable/` (misalnya `placeholder_image.png`, `error_image.png`, `default_product_image.png`).
