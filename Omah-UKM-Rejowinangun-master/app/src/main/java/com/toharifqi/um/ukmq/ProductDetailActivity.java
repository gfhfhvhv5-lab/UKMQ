package com.toharifqi.um.ukmq;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar; // Import Toolbar
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.toharifqi.um.ukmq.model.ProductModel; // Pastikan model ini ada dan Parcelable

public class ProductDetailActivity extends AppCompatActivity {

    // Konstanta untuk key Intent agar lebih aman
    public static final String EXTRA_PRODUCT_DATA = "product_data";
    public static final String EXTRA_PRODUCT_ID = "productId"; // Alternatif jika hanya kirim ID

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail); // Gunakan layout yang baru dibuat

        // --- Inisialisasi Views ---
        ImageView productImageView = findViewById(R.id.product_detail_image);
        TextView productNameView = findViewById(R.id.product_detail_name);
        TextView productPriceView = findViewById(R.id.product_detail_price);
        TextView productDescriptionView = findViewById(R.id.product_detail_description);
        Button btnAddToCart = findViewById(R.id.btn_add_to_cart_detail); // Tombol tambah ke keranjang
        Toolbar toolbar = findViewById(R.id.toolbar_product_detail); // Inisialisasi toolbar

        // --- Setup Toolbar ---
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Detail Produk");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Tampilkan tombol back
        toolbar.setNavigationOnClickListener(v -> onBackPressed()); // Handle klik tombol back

        // --- Ambil Data Produk dari Intent ---
        ProductModel product = getIntent().getParcelableExtra(EXTRA_PRODUCT_DATA);

        // Alternatif: Jika Anda mengirim productId saja
        // String productId = getIntent().getStringExtra(EXTRA_PRODUCT_ID);
        // if (productId != null && product == null) {
        //     // Panggil method untuk load detail produk dari Firebase berdasarkan productId
        //     // loadProductDetailFromFirebase(productId);
        //     // Untuk saat ini, kita asumsikan data sudah dikirim via Parcelable
        //     Toast.makeText(this, "Memuat detail produk dari ID...", Toast.LENGTH_SHORT).show();
        // }

        if (product != null) {
            // --- Tampilkan Data Produk ---
            productNameView.setText(product.getNamaProduk());
            productPriceView.setText(product.getFormattedPrice()); // Gunakan method format harga dari model
            productDescriptionView.setText(product.getDeskripsi());

            // Muat gambar menggunakan Glide
            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                Glide.with(this)
                        .load(product.getImageUrl())
                        .placeholder(R.drawable.placeholder_image) // Pastikan drawable ini ada
                        .error(R.drawable.error_placeholder)       // Pastikan drawable ini ada
                        .into(productImageView);
            } else {
                productImageView.setImageResource(R.drawable.placeholder_image); // Default jika tidak ada gambar
            }

            // --- Handle Tombol Tambah ke Keranjang ---
            btnAddToCart.setOnClickListener(v -> {
                // Logika untuk menambahkan produk ke keranjang
                // Anda bisa memanggil method di sini atau menggunakan listener/callback
                Toast.makeText(this, "Menambahkan " + product.getNamaProduk() + " ke keranjang (logika belum lengkap)", Toast.LENGTH_SHORT).show();
                // TODO: Implementasikan logika penambahan ke keranjang,
                // mungkin perlu akses ke Firebase Auth dan Database Reference di sini
                // atau memanggil method dari MainActivity/Activity induk jika menggunakan Fragment
            });

        } else {
            // Jika data produk tidak diterima
            Toast.makeText(this, "Gagal memuat detail produk.", Toast.LENGTH_SHORT).show();
            finish(); // Tutup activity jika data tidak ada
        }
    }

    // Jika Anda menggunakan pendekatan mengirim productId, Anda perlu method ini:
    /*
    private void loadProductDetailFromFirebase(String productId) {
        // Implementasi fetch detail produk dari Firebase menggunakan productId
        DatabaseReference productRef = FirebaseDatabase.getInstance().getReference("products").child(productId);
        productRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                ProductModel product = snapshot.getValue(ProductModel.class);
                if (product != null) {
                    // ProductModel harus punya productId yang diset dari key snapshot
                    if(product.getProductId() == null || product.getProductId().isEmpty()) {
                         product.setProductId(snapshot.getKey());
                    }
                    // Update UI dengan data produk yang baru dimuat
                    // ... (kode update UI seperti di atas) ...
                } else {
                    Toast.makeText(ProductDetailActivity.this, "Produk tidak ditemukan.", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ProductDetailActivity.this, "Gagal memuat produk: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
    */
}
