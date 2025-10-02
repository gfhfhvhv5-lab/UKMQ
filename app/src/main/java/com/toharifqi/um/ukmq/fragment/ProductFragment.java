package com.toharifqi.um.ukmq.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.ProductActivity;
import com.toharifqi.um.ukmq.R;
import com.toharifqi.um.ukmq.adapter.ProductAdapter;
import com.toharifqi.um.ukmq.helpers.Config;
import com.toharifqi.um.ukmq.model.ProductModel;

import java.util.ArrayList;
import java.util.List;

public class ProductFragment extends Fragment implements ProductAdapter.OnItemClickListener {
    private static final String TAG = "ProductFragment";

    private ViewPager2 viewPagerProduct;
    private ProductAdapter productAdapter;
    private List<ProductModel> productList;

    private ShimmerFrameLayout shimmerLayout;
    private LinearLayout emptyStateProduct;

    private DatabaseReference productsRef;
    private ValueEventListener valueEventListener;

    public ProductFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_product, container, false);

        // MENGGUNAKAN PATH YANG BENAR: "products"
        productsRef = FirebaseDatabase.getInstance().getReference("products");

        shimmerLayout = view.findViewById(R.id.shimmer_product);
        viewPagerProduct = view.findViewById(R.id.productViewPager);
        emptyStateProduct = view.findViewById(R.id.empty_state_product);

        productList = new ArrayList<>();
        productAdapter = new ProductAdapter(getContext(), productList, this);
        viewPagerProduct.setAdapter(productAdapter);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: Memuat produk...");
        loadProductsFromFirebase();
    }

    private void loadProductsFromFirebase() {
        showShimmer(true);

        if (valueEventListener != null) {
            productsRef.removeEventListener(valueEventListener);
        }

        valueEventListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                productList.clear();
                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        ProductModel product = snapshot.getValue(ProductModel.class);
                        if (product != null) {
                            product.setProductId(snapshot.getKey());
                            productList.add(product);
                        }
                    }
                    Log.d(TAG, "onDataChange: Berhasil memuat " + productList.size() + " produk dari path '/products'.");
                } else {
                    Log.d(TAG, "onDataChange: Tidak ada data di path '/products'.");
                }

                if (isAdded()) {
                    updateUI();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                if (isAdded()) {
                    Log.e(TAG, "onCancelled: Gagal memuat produk.", databaseError.toException());
                    showShimmer(false);
                    Toast.makeText(getContext(), "Gagal memuat data.", Toast.LENGTH_SHORT).show();
                }
            }
        };

        productsRef.addValueEventListener(valueEventListener);
    }

    private void updateUI() {
        showShimmer(false);
        if (productList.isEmpty()) {
            viewPagerProduct.setVisibility(View.GONE);
            emptyStateProduct.setVisibility(View.VISIBLE);
        } else {
            viewPagerProduct.setVisibility(View.VISIBLE);
            emptyStateProduct.setVisibility(View.GONE);
        }
        productAdapter.notifyDataSetChanged();
        Log.d(TAG, "updateUI: Tampilan diperbarui, jumlah produk: " + productList.size());
    }

    private void showShimmer(boolean show) {
        if (show) {
            shimmerLayout.startShimmer();
            shimmerLayout.setVisibility(View.VISIBLE);
            viewPagerProduct.setVisibility(View.GONE);
            emptyStateProduct.setVisibility(View.GONE);
        } else {
            shimmerLayout.stopShimmer();
            shimmerLayout.setVisibility(View.GONE);
        }
    }

    @Override
    public void onItemClick(ProductModel product) {
        Log.d(TAG, "onItemClick: Produk diklik: " + product.getNamaProduk());
        Intent intent = new Intent(getContext(), ProductActivity.class);
        intent.putExtra(Config.PRODUCT_MODEL, product);
        startActivity(intent);
    }

    @Override
    public void onPause() {
        super.onPause();
        if (valueEventListener != null) {
            productsRef.removeEventListener(valueEventListener);
            Log.d(TAG, "onPause: Firebase listener dihapus.");
        }
        shimmerLayout.stopShimmer();
    }
}
