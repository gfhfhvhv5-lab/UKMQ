package com.toharifqi.um.ukmq;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.adapter.ProductListAdapter;
import com.toharifqi.um.ukmq.model.ProductModel;

import java.util.ArrayList;
import java.util.List;

public class AllProductActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProductListAdapter adapter;
    private List<ProductModel> productList;
    private ProgressBar progressBar;
    private ImageView emptyImage;
    private SearchView searchView; // SearchView

    private DatabaseReference productsRef;
    private ValueEventListener productsListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_product);

        // --- Inisialisasi Views ---
        // Pastikan R.id.recycler_view_all_product ada di layout activity_all_product.xml
        recyclerView = findViewById(R.id.recycler_view_all_product);
        progressBar = findViewById(R.id.progress_bar_all_product);
        emptyImage = findViewById(R.id.empty_product_image);
        // Pastikan ID search_product_edittext ada di layout activity_all_product.xml
        searchView = findViewById(R.id.search_product_edittext); // Inisialisasi SearchView

        // --- Setup Toolbar ---
        // Perbaikan: Menggunakan ID toolbar yang benar dari layout XML
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Semua Produk");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Tampilkan tombol back
        toolbar.setNavigationOnClickListener(v -> onBackPressed()); // Handle klik tombol back

        // --- Setup RecyclerView ---
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2)); // 2 kolom grid
        productList = new ArrayList<>();
        // Pastikan adapter dibuat DAN ditetapkan ke RecyclerView
        adapter = new ProductListAdapter(this, productList);
        recyclerView.setAdapter(adapter);

        // --- Inisialisasi Database ---
        productsRef = FirebaseDatabase.getInstance().getReference("products"); // Sesuaikan dengan nama node Anda

        // --- Setup SearchView ---
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterProducts(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterProducts(newText);
                return true;
            }
        });

        loadProducts();
    }

    private void loadProducts() {
        progressBar.setVisibility(View.VISIBLE);
        emptyImage.setVisibility(View.GONE);
        // recyclerView.setVisibility(View.GONE); // Sembunyikan dulu sebelum data dimuat

        productsListener = productsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<ProductModel> loadedProducts = new ArrayList<>(); // Gunakan list baru
                for (DataSnapshot productSnapshot : snapshot.getChildren()) {
                    ProductModel product = productSnapshot.getValue(ProductModel.class);
                    if (product != null) {
                        // Penting: Pastikan ProductModel Anda memiliki productId jika Anda ingin menggunakannya
                        // Jika productId tidak disimpan di data, Anda bisa set dari key:
                         if(product.getProductId() == null || product.getProductId().isEmpty()) {
                            product.setProductId(productSnapshot.getKey()); // Set productId dari key Firebase
                         }
                        loadedProducts.add(product);
                    }
                }

                // Perbarui list produk yang ada
                productList.clear();
                productList.addAll(loadedProducts);

                // Perbarui adapter
                // Cara yang lebih aman adalah membuat adapter baru atau menggunakan method updateData di adapter
                adapter = new ProductListAdapter(AllProductActivity.this, productList);
                recyclerView.setAdapter(adapter);
                adapter.notifyDataSetChanged(); // Notifikasi bahwa data telah berubah

                // Tampilkan/sembunyikan elemen UI berdasarkan hasil
                progressBar.setVisibility(View.GONE);
                if (productList.isEmpty()) {
                    emptyImage.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    recyclerView.setVisibility(View.VISIBLE);
                    emptyImage.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(AllProductActivity.this, "Gagal memuat produk: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                emptyImage.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            }
        });
    }

    // Method untuk filter produk berdasarkan teks pencarian
    private void filterProducts(String query) {
        List<ProductModel> filteredList = new ArrayList<>();
        String lowerCaseQuery = query.toLowerCase();

        for (ProductModel product : productList) {
            // Menggunakan getter yang benar dari ProductModel
            boolean nameMatch = product.getNamaProduk() != null && product.getNamaProduk().toLowerCase().contains(lowerCaseQuery);
            boolean categoryMatch = product.getKategori() != null && product.getKategori().toLowerCase().contains(lowerCaseQuery);
            boolean descriptionMatch = product.getDeskripsi() != null && product.getDeskripsi().toLowerCase().contains(lowerCaseQuery);

            if (nameMatch || categoryMatch || descriptionMatch) {
                filteredList.add(product);
            }
        }
        // Update adapter dengan hasil filter
        if (adapter != null) {
             adapter.filterList(filteredList); // Pastikan ProductListAdapter memiliki metode filterList
        }
    }

    // Jangan lupa untuk menghapus listener saat Activity dihancurkan
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (productsListener != null && productsRef != null) {
            productsRef.removeEventListener(productsListener);
        }
    }
}
