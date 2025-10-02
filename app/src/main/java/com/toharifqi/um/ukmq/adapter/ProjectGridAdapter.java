package com.toharifqi.um.ukmq.adapter;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.toharifqi.um.ukmq.CheckInvestActivity;
import com.toharifqi.um.ukmq.R;
import com.toharifqi.um.ukmq.model.ProjectModel;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ProjectGridAdapter extends RecyclerView.Adapter<ProjectGridAdapter.MyViewHolder> {
    private Context context;
    private List<ProjectModel> projectList;
    private static final String ADAPTER_TAG = "ProjectGridAdapter";

    public ProjectGridAdapter(Context context, List<ProjectModel> projectList) {
        this.context = context;
        this.projectList = projectList;
    }

    public void updateData(List<ProjectModel> newProjectList) {
        this.projectList.clear();
        this.projectList.addAll(newProjectList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProjectGridAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_project, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProjectGridAdapter.MyViewHolder holder, int position) {
        ProjectModel project = projectList.get(position);

        Glide.with(context).load(project.getProjectPic()).placeholder(R.drawable.placeholder_image).into(holder.projectImage);
        holder.projectName.setText(project.getProjectName());
        holder.projectCity.setText(project.getProjectCity());
        holder.projectCorp.setText(project.getProjectName()); // Nama usaha/pemilik proyek

        String price = NumberFormat.getNumberInstance(Locale.GERMAN).format(project.getProjectPrice());
        holder.projectPrice.setText("Rp " + price);

        holder.projectDescription.setText(project.getProjectDesc());
        holder.projectReturn.setText("Pengembalian: " + project.getProjectReturn() + "%");

        holder.investButton.setOnClickListener(v -> {
            // Menggunakan getProjectCode() yang sudah di-set dari key Firebase
            String projectId = project.getProjectCode(); 
            String projectName = project.getProjectName();
            int projectPrice = project.getProjectPrice();
            String projectImageUrl = project.getProjectPic();
            String projectSellerId = project.getProjectUserId();

            if (projectId == null || projectId.isEmpty()) {
                Log.e(ADAPTER_TAG, "onClick: Project ID is null or empty. Cannot proceed.");
                Toast.makeText(context, "Error: ID Proyek tidak valid.", Toast.LENGTH_SHORT).show();
                return;
            }

            Log.d(ADAPTER_TAG, "--- Mengirim data ke CheckInvestActivity ---");
            Log.d(ADAPTER_TAG, "Project ID: " + projectId);
            Log.d(ADAPTER_TAG, "Project Name: " + projectName);
            Log.d(ADAPTER_TAG, "Project Price: " + projectPrice);
            Log.d(ADAPTER_TAG, "Project Image URL: " + projectImageUrl);
            Log.d(ADAPTER_TAG, "Project Seller ID: " + projectSellerId);
            Log.d(ADAPTER_TAG, "----------------------------------------");

            Intent intent = new Intent(context, CheckInvestActivity.class);
            intent.putExtra(CheckInvestActivity.EXTRA_PROJECT_ID_KEY, projectId);
            intent.putExtra(CheckInvestActivity.EXTRA_PROJECT_NAME_KEY, projectName);
            intent.putExtra(CheckInvestActivity.EXTRA_PROJECT_TARGET_PRICE_KEY, projectPrice);
            intent.putExtra(CheckInvestActivity.EXTRA_PROJECT_IMAGE_URL_KEY, projectImageUrl);
            intent.putExtra(CheckInvestActivity.EXTRA_PROJECT_SELLER_ID_KEY, projectSellerId);
            
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return projectList.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        ImageView projectImage;
        CardView cardView;
        TextView projectName, projectCity, projectCorp, projectPrice, projectDescription, projectReturn;
        Button investButton;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.product_cardview);
            projectImage = itemView.findViewById(R.id.project_image);
            projectName = itemView.findViewById(R.id.project_name);
            projectCity = itemView.findViewById(R.id.project_city);
            projectCorp = itemView.findViewById(R.id.project_owner);
            projectPrice = itemView.findViewById(R.id.project_price);
            projectDescription = itemView.findViewById(R.id.project_description);
            projectReturn = itemView.findViewById(R.id.project_return);
            investButton = itemView.findViewById(R.id.invest_button);
        }
    }
}
