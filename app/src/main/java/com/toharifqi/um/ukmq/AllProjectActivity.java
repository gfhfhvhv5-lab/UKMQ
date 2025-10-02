package com.toharifqi.um.ukmq;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.adapter.ProjectGridAdapter;
import com.toharifqi.um.ukmq.model.ProjectModel;

import java.util.ArrayList;
import java.util.List;

import dmax.dialog.SpotsDialog;

public class AllProjectActivity extends AppCompatActivity {
    private static final String TAG = "AllProjectActivity";

    private RecyclerView projectRecyclerView;
    private ProjectGridAdapter projectGridAdapter;
    private List<ProjectModel> projectList;
    private TextView textEmptyProjects;

    private AlertDialog loadingDialog;
    private DatabaseReference projectDbRef;
    private ValueEventListener valueEventListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_project);

        Toolbar mToolbar = findViewById(R.id.toolbar);
        setSupportActionBar(mToolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Semua Penawaran Proyek");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        mToolbar.setNavigationOnClickListener(v -> onBackPressed());

        // MENGGUNAKAN PATH YANG BENAR: "projects"
        projectDbRef = FirebaseDatabase.getInstance().getReference("projects"); 

        loadingDialog = new SpotsDialog.Builder().setContext(this).setMessage("Memuat proyek...").build();

        textEmptyProjects = findViewById(R.id.text_empty_view);
        projectRecyclerView = findViewById(R.id.recyclerview_id);
        projectRecyclerView.setHasFixedSize(true);
        projectRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        projectList = new ArrayList<>();
        projectGridAdapter = new ProjectGridAdapter(this, projectList);
        projectRecyclerView.setAdapter(projectGridAdapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProjectsFromFirebase();
    }

    private void loadProjectsFromFirebase() {
        loadingDialog.show();

        if (valueEventListener != null) {
            projectDbRef.removeEventListener(valueEventListener);
        }

        valueEventListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                projectList.clear();
                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        String projectKey = snapshot.getKey();
                        ProjectModel project = snapshot.getValue(ProjectModel.class);
                        if (project != null) {
                            project.setProjectCode(projectKey); // Menggunakan setProjectCode
                            projectList.add(project);
                        }
                    }
                    Log.d(TAG, "Berhasil memuat " + projectList.size() + " proyek dari path '/projects'.");
                } else {
                    Log.d(TAG, "Tidak ada data di path '/projects'.");
                }

                if (projectList.isEmpty()) {
                    projectRecyclerView.setVisibility(View.GONE);
                    textEmptyProjects.setVisibility(View.VISIBLE);
                } else {
                    projectRecyclerView.setVisibility(View.VISIBLE);
                    textEmptyProjects.setVisibility(View.GONE);
                }
                
                projectGridAdapter.notifyDataSetChanged();
                if (loadingDialog.isShowing()) {
                    loadingDialog.dismiss();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e(TAG, "Gagal memuat proyek dari Firebase: ", databaseError.toException());
                if (loadingDialog.isShowing()) {
                    loadingDialog.dismiss();
                }
                Toast.makeText(AllProjectActivity.this, "Gagal memuat data.", Toast.LENGTH_SHORT).show();
            }
        };
        
        projectDbRef.addValueEventListener(valueEventListener);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (valueEventListener != null) {
            projectDbRef.removeEventListener(valueEventListener);
            Log.d(TAG, "ValueEventListener untuk proyek dihapus di onStop.");
        }
    }
}
