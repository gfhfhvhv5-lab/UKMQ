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
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.R;
import com.toharifqi.um.ukmq.adapter.ProjectGridAdapter;
import com.toharifqi.um.ukmq.model.ProjectModel;
import java.util.ArrayList;
import java.util.List;

public class tabProject extends Fragment {
    private RecyclerView projectRecyclerView;
    private ProjectGridAdapter projectGridAdapter;
    private ImageView emptyImage;

    private DatabaseReference projectsRef;
    private ValueEventListener projectsListener;

    public tabProject() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Inisialisasi referensi Firebase untuk memuat SEMUA proyek
        projectsRef = FirebaseDatabase.getInstance().getReference("projects");
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tab_project, container, false);

        projectRecyclerView = view.findViewById(R.id.recyclerview_id);
        projectRecyclerView.setLayoutManager(new GridLayoutManager(getActivity(), 2));
        emptyImage = view.findViewById(R.id.empty_image);

        // Inisialisasi adapter dengan list kosong
        projectGridAdapter = new ProjectGridAdapter(getActivity(), new ArrayList<>());
        projectRecyclerView.setAdapter(projectGridAdapter);

        // Definisikan listener di sini
        projectsListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                List<ProjectModel> projectList = new ArrayList<>();
                if (dataSnapshot.exists()) {
                    for (DataSnapshot projectSnapshot : dataSnapshot.getChildren()) {
                        ProjectModel project = projectSnapshot.getValue(ProjectModel.class);
                        if (project != null) {
                            // Menambahkan semua proyek yang aktif
                             projectList.add(project);
                        }
                    }
                }

                if (projectList.isEmpty()) {
                    emptyImage.setVisibility(View.VISIBLE);
                    projectRecyclerView.setVisibility(View.GONE);
                } else {
                    emptyImage.setVisibility(View.GONE);
                    projectRecyclerView.setVisibility(View.VISIBLE);
                }
                // Perbarui data di adapter
                projectGridAdapter.updateData(projectList);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(getActivity(), "Gagal memuat proyek.", Toast.LENGTH_SHORT).show();
                emptyImage.setVisibility(View.VISIBLE);
                projectRecyclerView.setVisibility(View.GONE);
            }
        };

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Tambahkan listener saat fragment aktif
        if (projectsRef != null && projectsListener != null) {
            projectsRef.addValueEventListener(projectsListener);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        // Hapus listener saat fragment tidak aktif untuk mencegah kebocoran memori
        if (projectsRef != null && projectsListener != null) {
            projectsRef.removeEventListener(projectsListener);
        }
    }
}
