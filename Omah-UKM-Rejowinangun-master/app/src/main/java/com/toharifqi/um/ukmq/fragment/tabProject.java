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

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.R;
import com.toharifqi.um.ukmq.adapter.ProjectGridAdapter;
import com.toharifqi.um.ukmq.listener.IFirebaseLoadDoneProject;
import com.toharifqi.um.ukmq.model.ProjectModel;

import java.util.ArrayList;
import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 * create an instance of this fragment.
 */
public class tabProject extends Fragment implements IFirebaseLoadDoneProject {
    private RecyclerView projectRecyclerView;
    private ProjectGridAdapter projectGridAdapter;
    private ImageView emptyImage;

    // Declare the listener as a member variable so it can be accessed and removed later
    private ValueEventListener projectValueEventListener;
    private Query projectQuery;

    DatabaseReference projectDb;
    FirebaseUser fUser;

    IFirebaseLoadDoneProject iFirebaseLoadDone;

    public tabProject() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Initialize Firebase components and Query here
        projectDb = FirebaseDatabase.getInstance().getReference("projects");
        fUser = FirebaseAuth.getInstance().getCurrentUser();
        if (fUser != null) {
            projectQuery = projectDb.orderByChild("projectUserId").equalTo(fUser.getUid());
        }
        iFirebaseLoadDone = this;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tab_project, container, false);

        projectRecyclerView = view.findViewById(R.id.recyclerview_id);
        projectRecyclerView.setLayoutManager(new GridLayoutManager(getActivity(), 2));
        emptyImage = view.findViewById(R.id.empty_image);

        // If query is null (user not logged in), handle accordingly
        if (projectQuery == null) {
            emptyImage.setVisibility(View.VISIBLE);
            // Optionally show a message or disable RecyclerView
        } else {
            // Add the listener only if the query is valid
            addProjectListener();
        }

        return view;
    }

    private void addProjectListener() {
        // Define the listener here to ensure it's created fresh each time addProjectListener is called if needed
        projectValueEventListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                List<ProjectModel> projectList = new ArrayList<>();
                if (!dataSnapshot.exists()) {
                    emptyImage.setVisibility(View.VISIBLE);
                } else {
                    for (DataSnapshot projectSnapshot : dataSnapshot.getChildren()) {
                        ProjectModel project = projectSnapshot.getValue(ProjectModel.class);
                        if (project != null) {
                            projectList.add(project);
                        }
                    }
                    if (projectList.isEmpty()) {
                        emptyImage.setVisibility(View.VISIBLE);
                    } else {
                        emptyImage.setVisibility(View.GONE);
                    }
                    if (iFirebaseLoadDone != null) {
                        iFirebaseLoadDone.onFirebaseLoadSuccess(projectList);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                if (iFirebaseLoadDone != null) {
                    iFirebaseLoadDone.onFirebaseLoadFailed(databaseError.getMessage());
                }
                emptyImage.setVisibility(View.VISIBLE);
            }
        };
        // Add the listener to the query
        if (projectQuery != null) {
            projectQuery.addValueEventListener(projectValueEventListener);
        }
    }

    // Method to remove the listener
    private void removeProjectListener() {
        if (projectQuery != null && projectValueEventListener != null) {
            projectQuery.removeEventListener(projectValueEventListener);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Re-add the listener if it was removed, to handle cases where fragment becomes visible again
        if (projectQuery != null && projectValueEventListener != null) {
            // Check if listener is already attached to avoid duplicates, though addValueEventListener usually handles this.
            // A safer approach might be to always remove and re-add, or use a flag.
            // For simplicity, let's re-add. If issues arise, a flag can be used.
             addProjectListener(); // Re-add listener
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        // Remove the listener when the fragment is no longer active to prevent background updates
        removeProjectListener();
    }

    @Override
    public void onDestroy() {
        // Remove the listener to prevent memory leaks
        removeProjectListener();
        super.onDestroy();
    }

    @Override
    public void onFirebaseLoadSuccess(List<ProjectModel> projectList) {
        // Perbaikan: Buat adapter baru atau perbarui jika ada, lalu panggil notifyDataSetChanged
        if (getActivity() != null) { // Cek getActivity() null
            // Selalu buat adapter baru untuk memastikan data terbaru dan adapter terpasang
            projectGridAdapter = new ProjectGridAdapter(getActivity(), projectList);
            projectRecyclerView.setAdapter(projectGridAdapter);
            // Notifikasi adapter bahwa data telah berubah (meskipun adapter baru, ini praktik yang baik)
            projectGridAdapter.notifyDataSetChanged(); 
        }
    }

    @Override
    public void onFirebaseLoadFailed(String message) {
        if (getActivity() != null) { // Cek getActivity() null
            Toast.makeText(getActivity(), "" + message, Toast.LENGTH_SHORT).show();
            emptyImage.setVisibility(View.VISIBLE);
        }
    }
}
