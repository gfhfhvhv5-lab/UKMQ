package com.toharifqi.um.ukmq.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.toharifqi.um.ukmq.ProjectActivity;
import com.toharifqi.um.ukmq.R;
import com.toharifqi.um.ukmq.helpers.Config;
import com.toharifqi.um.ukmq.model.ProjectModel;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ProjectGridAdapter extends RecyclerView.Adapter<ProjectGridAdapter.MyViewHolder> {
    private Context context;
    private List<ProjectModel> projectList;

    public ProjectGridAdapter(Context context, List<ProjectModel> projectList) {
        this.context = context;
        this.projectList = projectList;
    }

    @NonNull
    @Override
    public ProjectGridAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        LayoutInflater inflater = LayoutInflater.from(context);
        view = inflater.inflate(R.layout.item_project, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProjectGridAdapter.MyViewHolder holder, int position) {

        ProjectModel project = projectList.get(position);

        Glide.with(context).load(project.getProjectPic()).into(holder.projectImage);
        holder.projectName.setText(project.getProjectName());
        holder.projectCity.setText(project.getProjectCity());
        holder.projectCorp.setText(project.getProjectCode());

        String price = NumberFormat.getNumberInstance(Locale.GERMAN).format(project.getProjectPrice());
        holder.projectPrice.setText("Rp. " + price);

        holder.projectDescription.setText(project.getProjectDesc());
        holder.projectReturn.setText("Pengembalian: " + project.getProjectReturn() + "%");


        holder.investButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, ProjectActivity.class);
                intent.putExtra(Config.PROJECT_MODEL, project);
                context.startActivity(intent);
            }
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
