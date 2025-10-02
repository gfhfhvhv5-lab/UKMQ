package com.toharifqi.um.ukmq.fragment;

import android.os.Bundle;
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
import androidx.viewpager.widget.ViewPager;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.R;
import com.toharifqi.um.ukmq.adapter.ProductAdapter;
import com.toharifqi.um.ukmq.adapter.ShimmerProductAdapter;
import com.toharifqi.um.ukmq.listener.IFirebaseLoadDoneProduct;
import com.toharifqi.um.ukmq.model.ProductModel;

import java.util.ArrayList;
import java.util.List;

public class ProductFragment extends Fragment implements IFirebaseLoadDoneProduct {
    ViewPager viewPagerProduct;
    ProductAdapter productAdapter;
    ShimmerFrameLayout shimmerLayout;
    RecyclerView shimmerProductRecyclerView;
    LinearLayout emptyStateProduct; // Deklarasi LinearLayout untuk empty state

    IFirebaseLoadDoneProduct iFirebaseLoadDone;

    ValueEventListener valueEventListener = new ValueEventListener() {
        @Override
        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
            List<ProductModel> productList = new ArrayList<>();
            for (DataSnapshot productSnapshot:dataSnapshot.getChildren())
                productList.add(productSnapshot.getValue(ProductModel.class));
            iFirebaseLoadDone.onFirebaseLoadSuccess(productList);
        }

        @Override
        public void onCancelled(@NonNull DatabaseError databaseError) {
            iFirebaseLoadDone.onFirebaseLoadFailed(databaseError.getMessage());
        }
    };

    Query query;
    View view;

    public ProductFragment(){

    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_product, container, false);
        query = FirebaseDatabase.getInstance().getReference("products");

        iFirebaseLoadDone = this;

        shimmerLayout = view.findViewById(R.id.shimmer_product);
        shimmerProductRecyclerView = view.findViewById(R.id.shimmerProductRecyclerView);
        viewPagerProduct = (ViewPager) view.findViewById(R.id.productViewPager);
        emptyStateProduct = view.findViewById(R.id.empty_state_product); // Inisialisasi emptyStateProduct

        // Setup Shimmer RecyclerView
        shimmerProductRecyclerView.setHasFixedSize(true);
        shimmerProductRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        shimmerProductRecyclerView.setAdapter(new ShimmerProductAdapter(3)); // Menampilkan 3 item shimmer

        loadProduct();

        viewPagerProduct.setPadding(20,0,540,0);
        viewPagerProduct.setPageMargin(18);
        viewPagerProduct.setOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {

            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });

        return view;
    }

    private void loadProduct() {
        shimmerLayout.startShimmer(); // Mulai animasi shimmer
        shimmerLayout.setVisibility(View.VISIBLE);
        viewPagerProduct.setVisibility(View.GONE); // Sembunyikan ViewPager saat loading
        emptyStateProduct.setVisibility(View.GONE); // Sembunyikan empty state saat loading
        query.addValueEventListener(valueEventListener);
    }

    @Override
    public void onFirebaseLoadSuccess(List<ProductModel> productList) {
        shimmerLayout.stopShimmer(); // Hentikan animasi shimmer
        shimmerLayout.setVisibility(View.GONE);

        if (productList.isEmpty()) {
            emptyStateProduct.setVisibility(View.VISIBLE); // Tampilkan empty state jika daftar kosong
            viewPagerProduct.setVisibility(View.GONE);
        } else {
            productAdapter = new ProductAdapter(productList, getContext());
            viewPagerProduct.setAdapter(productAdapter);
            viewPagerProduct.setVisibility(View.VISIBLE); // Tampilkan ViewPager
            emptyStateProduct.setVisibility(View.GONE); // Sembunyikan empty state
        }
    }

    @Override
    public void onFirebaseLoadFailed(String message) {
        shimmerLayout.stopShimmer(); // Hentikan animasi shimmer juga saat gagal
        shimmerLayout.setVisibility(View.GONE);
        viewPagerProduct.setVisibility(View.GONE);
        emptyStateProduct.setVisibility(View.VISIBLE); // Tampilkan empty state saat gagal memuat
        Toast.makeText(getContext(), ""+message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroy() {
        query.removeEventListener(valueEventListener);
        super.onDestroy();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (shimmerLayout != null) {
            shimmerLayout.startShimmer();
        }
        // Saat onResume, kita perlu memastikan state yang benar ditampilkan
        // Jika data sudah dimuat sebelumnya, kita tidak ingin shimmer muncul lagi kecuali ada refresh data
        // Ini bisa diatasi dengan memanggil loadProduct() lagi atau memeriksa kondisi data
        // Untuk saat ini, kita biarkan saja startShimmer() agar tetap konsisten dengan implementasi sebelumnya
        query.addValueEventListener(valueEventListener);
    }

    @Override
    public void onStop() {
        if (shimmerLayout != null) {
            shimmerLayout.stopShimmer();
        }
        query.removeEventListener(valueEventListener);
        super.onStop();
    }
}
