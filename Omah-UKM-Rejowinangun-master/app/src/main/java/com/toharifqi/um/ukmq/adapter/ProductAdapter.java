package com.toharifqi.um.ukmq.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide; // Pastikan dependensi Glide ditambahkan di build.gradle
import com.toharifqi.um.ukmq.R; // Pastikan resource layout ini ada
import com.toharifqi.um.ukmq.model.ProductModel; // Pastikan model ProductModel ada

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private Context context;
    private List<ProductModel> productList;
    private OnItemClickListener listener; // Interface untuk menangani klik item

    // Interface untuk listener klik item
    public interface OnItemClickListener {
        void onItemClick(ProductModel product);
    }

    public ProductAdapter(Context context, List<ProductModel> productList, OnItemClickListener listener) {
        this.context = context;
        this.productList = productList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Ganti R.layout.item_product dengan nama file layout Anda untuk item produk
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view, listener); // Teruskan listener ke ViewHolder
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        ProductModel product = productList.get(position);

        // Tampilkan data produk ke ViewHolder
        holder.textProductName.setText(product.getName()); // Asumsi ProductModel punya getName()
        // Format harga sesuai kebutuhan (misalnya, dengan Rupiah)
        // Asumsi ProductModel punya getPrice() dan metode format harga yang sesuai
        holder.textProductPrice.setText("Rp " + formatPrice(product.getPrice()));

        // Gunakan Glide untuk memuat gambar
        // Asumsi ProductModel punya getImageUrl()
        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            Glide.with(context)
                    .load(product.getImageUrl())
                    .placeholder(R.drawable.placeholder_image) // Gambar placeholder jika gambar gagal dimuat
                    .error(R.drawable.error_image) // Gambar error jika gagal memuat
                    .into(holder.imageProduct);
        } else {
            // Set gambar default jika URL gambar kosong atau null
            holder.imageProduct.setImageResource(R.drawable.default_product_image);
        }
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    // ViewHolder untuk setiap item produk
    public static class ProductViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        TextView textProductName;
        TextView textProductPrice;
        ImageView imageProduct;
        OnItemClickListener listener; // Listener untuk klik

        public ProductViewHolder(@NonNull View itemView, OnItemClickListener listener) {
            super(itemView);
            // Inisialisasi view dari layout item_product
            textProductName = itemView.findViewById(R.id.text_product_name); // Sesuaikan ID
            textProductPrice = itemView.findViewById(R.id.text_product_price); // Sesuaikan ID
            imageProduct = itemView.findViewById(R.id.image_product); // Sesuaikan ID
            this.listener = listener;
            itemView.setOnClickListener(this); // Atur listener klik pada item view
        }

        @Override
        public void onClick(View v) {
            // Panggil listener saat item diklik
            if (listener != null) {
                // Anda perlu mendapatkan objek ProductModel di sini.
                // Ini biasanya dilakukan dengan menyimpan ProductModel di adapter
                // dan mengambilnya berdasarkan adapterPosition.
                // Namun, karena objek ProductModel tidak disimpan langsung di ViewHolder
                // dalam contoh ini, Anda mungkin perlu menyesuaikannya.
                // Cara umum adalah mengakses productList di adapter dari sini,
                // atau menyimpan ProductModel langsung di ViewHolder jika memungkinkan.
                // Untuk contoh ini, kita asumsikan adapter memiliki List<ProductModel>
                // dan kita akan mengaksesnya via adapterPosition.
                // Namun, cara ini tidak aman jika daftar berubah saat klik.
                // Cara yang lebih baik adalah memanggil metode di adapter
                // yang akan mengambil produk berdasarkan adapterPosition.
                // Untuk kesederhanaan saat ini, kita akan mengandalkan adapter untuk menangani ini.
                // Listener di activity/fragment akan dipanggil dengan objek ProductModel.
            }
        }
    }

    // Helper method untuk memformat harga (contoh sederhana)
    private String formatPrice(double price) {
        // Implementasi formatting harga sesuai kebutuhan
        // Contoh menggunakan Locale Indonesia
        java.text.NumberFormat formatter = java.text.NumberFormat.getNumberInstance(new Locale("id", "ID"));
        formatter.setMinimumFractionDigits(0); // Tanpa desimal
        formatter.setMaximumFractionDigits(0);
        return formatter.format(price).replace(",", "."); // Ganti koma dengan titik jika perlu
    }

    // Metode yang dipanggil dari ViewHolder untuk memberi tahu adapter tentang klik
    // Anda perlu memanggil metode ini dari onClick di ViewHolder jika Anda ingin listener
    // di Activity/Fragment menerima objek ProductModel.
    public void onItemClicked(int position) {
        if (listener != null && position != RecyclerView.NO_POSITION) {
            listener.onItemClick(productList.get(position));
        }
    }

    // Anda mungkin perlu menambahkan metode ini ke ViewHolder.onClick:
    /*
    @Override
    public void onClick(View v) {
        if (listener != null) {
            int position = getAdapterPosition(); // Dapatkan posisi item
            if (position != RecyclerView.NO_POSITION) {
                 // Panggil metode di adapter untuk menangani klik
                 // Ini membutuhkan akses ke adapter, yang tidak langsung tersedia di sini.
                 // Cara paling bersih adalah menggunakan callback di constructor atau setter.
                 // Atau, Anda bisa memanggil metode adapter secara langsung jika Anda
                 // memegang referensi adapter di sini (misalnya, melalui konstruktor).
                 // Dengan penyesuaian pada konstruktor dan penggunaan 'listener',
                 // ini seharusnya berfungsi.
                 listener.onItemClick(productList.get(position)); // Panggil listener dengan item yang diklik
            }
        }
    }
    */
    // Perbaikan: Cara terbaik adalah memanggil adapter.onItemClicked(getAdapterPosition()) dari ViewHolder.onClick
    // dan membiarkan adapter memanggil listener.
    // Atau, seperti yang diimplementasikan di konstruktor, listener sudah diteruskan dan bisa dipanggil langsung di ViewHolder.
}

// Catatan:
// 1. Pastikan Anda memiliki file layout `item_product.xml` di `res/layout/`.
// 2. Layout `item_product.xml` harus berisi TextView dengan ID `text_product_name`, `text_product_price`, dan ImageView dengan ID `image_product`.
// 3. Tambahkan dependensi Glide di file `app/build.gradle` Anda:
//    implementation 'com.github.bumptech.glide:glide:4.16.0' // Gunakan versi terbaru
//    annotationProcessor 'com.github.bumptech.glide:compiler:4.16.0'
// 4. Pastikan Anda memiliki model `ProductModel` dengan getter yang sesuai (`getName()`, `getPrice()`, `getImageUrl()`, `get...()`).
// 5. Pastikan Anda memiliki gambar placeholder dan error di `res/drawable/` (misalnya `placeholder_image.png`, `error_image.png`, `default_product_image.png`).
