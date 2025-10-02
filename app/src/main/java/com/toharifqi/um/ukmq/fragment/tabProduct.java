package com.toharifqi.um.ukmq.fragment;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.R;
import com.toharifqi.um.ukmq.adapter.ProductGridAdapter;
import com.toharifqi.um.ukmq.adapter.ShimmerProductGridAdapter;
import com.toharifqi.um.ukmq.listener.IFirebaseLoadDoneProduct;
import com.toharifqi.um.ukmq.model.ProductModel;

import java.util.ArrayList;
import java.util.List;

public class tabProduct extends Fragment implements IFirebaseLoadDoneProduct {
    private RecyclerView productRecyclerView;
    private ProductGridAdapter productGridAdapter;
    private ImageView emptyImage;
    private ShimmerFrameLayout shimmerProductGrid; // Deklarasi ShimmerFrameLayout
    private RecyclerView shimmerProductGridRecyclerView; // Deklarasi RecyclerView untuk shimmer

    IFirebaseLoadDoneProduct iFirebaseLoadDone;

    DatabaseReference productDb;
    FirebaseUser fUser;

    ValueEventListener valueEventListener = new ValueEventListener() {
        @Override
        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
            List<ProductModel> productList = new ArrayList<>();
            if (!dataSnapshot.exists()){
                emptyImage.setVisibility(View.VISIBLE);
                productRecyclerView.setVisibility(View.GONE);
            } else {
                emptyImage.setVisibility(View.GONE);
            }
            for (DataSnapshot productSnapshot:dataSnapshot.getChildren())
                productList.add(productSnapshot.getValue(ProductModel.class));
            iFirebaseLoadDone.onFirebaseLoadSuccess(productList);
        }

        @Override
        public void onCancelled(@NonNull DatabaseError databaseError) {
            iFirebaseLoadDone.onFirebaseLoadFailed(databaseError.getMessage());
        }
    };

    public tabProduct() {
        // Required empty public constructor
    }

    Query query;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tab_product, container, false);

        productDb = FirebaseDatabase.getInstance().getReference("products");
        fUser = FirebaseAuth.getInstance().getCurrentUser();
        query = productDb.orderByChild("productId").equalTo(fUser.getUid());

        emptyImage = view.findViewById(R.id.empty_image);
        productRecyclerView = view.findViewById(R.id.recyclerview_id);
        shimmerProductGrid = view.findViewById(R.id.shimmer_product_grid); // Inisialisasi ShimmerFrameLayout
        shimmerProductGridRecyclerView = view.findViewById(R.id.shimmerProductGridRecyclerView); // Inisialisasi RecyclerView shimmer

        iFirebaseLoadDone = this;

        // Setup Shimmer RecyclerView
        shimmerProductGridRecyclerView.setHasFixedSize(true);
        shimmerProductGridRecyclerView.setLayoutManager(new GridLayoutManager(getActivity(), 2));
        shimmerProductGridRecyclerView.setAdapter(new ShimmerProductGridAdapter(6)); // Menampilkan 6 item shimmer

        // Setup Product RecyclerView
        productRecyclerView.setHasFixedSize(true);
        productRecyclerView.setLayoutManager(new GridLayoutManager(getActivity(), 2));

        loadProduct();

        return view;
    }

    private void loadProduct() {
        shimmerProductGrid.startShimmer(); // Mulai animasi shimmer
        shimmerProductGrid.setVisibility(View.VISIBLE);
        productRecyclerView.setVisibility(View.GONE); // Sembunyikan RecyclerView produk saat loading
        emptyImage.setVisibility(View.GONE);
        query.addValueEventListener(valueEventListener);
    }

    @Override
    public void onFirebaseLoadSuccess(List<ProductModel> productList) {
        shimmerProductGrid.stopShimmer(); // Hentikan animasi shimmer
        shimmerProductGrid.setVisibility(View.GONE);
        if (productList.isEmpty()) {
            emptyImage.setVisibility(View.VISIBLE);
            productRecyclerView.setVisibility(View.GONE);
        } else {
            productGridAdapter = new ProductGridAdapter(getActivity(), productList);
            productRecyclerView.setAdapter(productGridAdapter);
            productRecyclerView.setVisibility(View.VISIBLE);
            emptyImage.setVisibility(View.GONE);
        }
    }

    @Override
    public void onFirebaseLoadFailed(String message) {
        shimmerProductGrid.stopShimmer(); // Hentikan animasi shimmer juga saat gagal
        shimmerProductGrid.setVisibility(View.GONE);
        emptyImage.setVisibility(View.VISIBLE); // Tampilkan emptyImage jika gagal memuat
        productRecyclerView.setVisibility(View.GONE);
        Toast.makeText(getActivity(), "" + message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroy() {
        query.removeEventListener(valueEventListener);
        super.onDestroy();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (shimmerProductGrid != null) {
            shimmerProductGrid.startShimmer();
        }
        query.addValueEventListener(valueEventListener);
    }

    @Override
    public void onStop() {
        if (shimmerProductGrid != null) {
            shimmerProductGrid.stopShimmer();
        }
        query.removeEventListener(valueEventListener);
        super.onStop();
    }
}
