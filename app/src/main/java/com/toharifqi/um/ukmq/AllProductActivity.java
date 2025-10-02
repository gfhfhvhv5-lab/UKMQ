package com.toharifqi.um.ukmq;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.ProductListAdapter;
import com.toharifqi.um.ukmq.model.ProductModel;

import java.util.ArrayList;
import java.util.List;

public class AllProductActivity extends AppCompatActivity {

    private static final String TAG = "AllProductActivity";

    private RecyclerView recyclerView;
    private ProductListAdapter adapter;
    private List<ProductModel> productList;
    private ProgressBar progressBar;
    private ImageView emptyImage;
    private SearchView searchView;

    private DatabaseReference productsRef;
    private ValueEventListener productsListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_product);

        recyclerView = findViewById(R.id.recycler_view_all_product);
        progressBar = findViewById(R.id.progress_bar_all_product);
        emptyImage = findViewById(R.id.empty_product_image);
        searchView = findViewById(R.id.search_product_edittext);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Semua Produk");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        productList = new ArrayList<>();
        adapter = new ProductListAdapter(this, productList);
        recyclerView.setAdapter(adapter);

        productsRef = FirebaseDatabase.getInstance().getReference("products");

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.getFilter().filter(newText);
                return true;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }

    private void loadProducts() {
        progressBar.setVisibility(View.VISIBLE);
        emptyImage.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);

        productsListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                productList.clear();
                if (snapshot.exists()) {
                    for (DataSnapshot productSnapshot : snapshot.getChildren()) {
                        ProductModel product = productSnapshot.getValue(ProductModel.class);
                        if (product != null) {
                            product.setProductId(productSnapshot.getKey());
                            productList.add(product);
                        }
                    }
                    Log.d(TAG, "Berhasil memuat " + productList.size() + " produk dari path '/products'.");
                } else {
                    Log.d(TAG, "Tidak ada data di path '/products'.");
                }

                if (productList.isEmpty()) {
                    emptyImage.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    emptyImage.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                }
                adapter.updateList(productList);
                progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                emptyImage.setVisibility(View.VISIBLE);
                Toast.makeText(AllProductActivity.this, "Gagal memuat produk: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Gagal memuat produk dari Firebase", error.toException());
            }
        };
        productsRef.addValueEventListener(productsListener);
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (productsListener != null) {
            productsRef.removeEventListener(productsListener);
        }
    }
}
