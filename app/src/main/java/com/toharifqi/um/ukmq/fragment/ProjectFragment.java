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
import com.toharifqi.um.ukmq.adapter.ProjectAdapter;
import com.toharifqi.um.ukmq.adapter.ShimmerProjectAdapter;
import com.toharifqi.um.ukmq.listener.IFirebaseLoadDoneProject;
import com.toharifqi.um.ukmq.model.ProjectModel;

import java.util.ArrayList;
import java.util.List;

public class ProjectFragment extends Fragment implements IFirebaseLoadDoneProject {
    ViewPager viewPagerProject;
    ProjectAdapter projectAdapter;
    ShimmerFrameLayout shimmerProject;
    RecyclerView shimmerRecyclerView;
    LinearLayout emptyStateProject; // Deklarasi LinearLayout untuk empty state

    IFirebaseLoadDoneProject iFirebaseLoadDone;

    ValueEventListener valueEventListener = new ValueEventListener() {
        @Override
        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
            List<ProjectModel> projectList = new ArrayList<>();
            for (DataSnapshot productSnapshot:dataSnapshot.getChildren())
                projectList.add(productSnapshot.getValue(ProjectModel.class));
            iFirebaseLoadDone.onFirebaseLoadSuccess(projectList);
        }

        @Override
        public void onCancelled(@NonNull DatabaseError databaseError) {
            iFirebaseLoadDone.onFirebaseLoadFailed(databaseError.getMessage());
        }
    };

    Query query;
    View view;

    public ProjectFragment(){

    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_project, container, false);
        query = FirebaseDatabase.getInstance().getReference("projects");

        shimmerProject = view.findViewById(R.id.shimmer_project);
        shimmerRecyclerView = view.findViewById(R.id.shimmerRecyclerView);
        viewPagerProject = view.findViewById(R.id.projectViewPager);
        emptyStateProject = view.findViewById(R.id.empty_state_project); // Inisialisasi emptyStateProject

        iFirebaseLoadDone = this;

        // Setup Shimmer RecyclerView
        shimmerRecyclerView.setHasFixedSize(true);
        shimmerRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        shimmerRecyclerView.setAdapter(new ShimmerProjectAdapter(3)); // Menampilkan 3 item shimmer

        loadProject();

        viewPagerProject.setPadding(20,0,200,0);
        viewPagerProject.setPageMargin(18);
        viewPagerProject.setOnPageChangeListener(new ViewPager.OnPageChangeListener() {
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

    private void loadProject() {
        shimmerProject.startShimmer(); // Mulai animasi shimmer
        shimmerProject.setVisibility(View.VISIBLE);
        viewPagerProject.setVisibility(View.GONE); // Sembunyikan ViewPager saat loading
        emptyStateProject.setVisibility(View.GONE); // Sembunyikan empty state saat loading
        query.addValueEventListener(valueEventListener);
    }

    @Override
    public void onFirebaseLoadSuccess(List<ProjectModel> projectList) {
        shimmerProject.stopShimmer(); // Hentikan animasi shimmer
        shimmerProject.setVisibility(View.GONE);

        if (projectList.isEmpty()) {
            emptyStateProject.setVisibility(View.VISIBLE); // Tampilkan empty state jika daftar kosong
            viewPagerProject.setVisibility(View.GONE);
        } else {
            projectAdapter = new ProjectAdapter(projectList, getContext());
            viewPagerProject.setAdapter(projectAdapter);
            viewPagerProject.setVisibility(View.VISIBLE); // Tampilkan ViewPager
            emptyStateProject.setVisibility(View.GONE); // Sembunyikan empty state
        }
    }

    @Override
    public void onFirebaseLoadFailed(String message) {
        shimmerProject.stopShimmer(); // Hentikan animasi shimmer juga saat gagal
        shimmerProject.setVisibility(View.GONE);
        viewPagerProject.setVisibility(View.GONE);
        emptyStateProject.setVisibility(View.VISIBLE); // Tampilkan empty state saat gagal memuat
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
        if (shimmerProject != null) {
            shimmerProject.startShimmer();
        }
        // Saat onResume, kita perlu memastikan state yang benar ditampilkan
        // Jika data sudah dimuat sebelumnya, kita tidak ingin shimmer muncul lagi kecuali ada refresh data
        // Ini bisa diatasi dengan memanggil loadProject() lagi atau memeriksa kondisi data
        // Untuk saat ini, kita biarkan saja startShimmer() agar tetap konsisten dengan implementasi sebelumnya
        query.addValueEventListener(valueEventListener);
    }

    @Override
    public void onStop() {
        if (shimmerProject != null) {
            shimmerProject.stopShimmer();
        }
        query.removeEventListener(valueEventListener);
        super.onStop();
    }
}
