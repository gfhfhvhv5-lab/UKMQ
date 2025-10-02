package com.toharifqi.um.ukmq;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ProjekBerjalanActivity extends AppCompatActivity {

    private RecyclerView recyclerViewProjekBerjalan;
    private ProjekAdapter projekAdapter;
    private List<Projek> projekList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_projek_berjalan);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setTitle("Projek Berjalan");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Menampilkan tombol kembali
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        recyclerViewProjekBerjalan = findViewById(R.id.recyclerViewProjekBerjalan);
        recyclerViewProjekBerjalan.setLayoutManager(new LinearLayoutManager(this));

        projekList = new ArrayList<>();
        // Contoh data placeholder
        projekList.add(new Projek("Projek Pemasaran Digital UKM A", "https://picsum.photos/id/10/200/200", "Membantu UKM A meningkatkan jangkauan pasar melalui media sosial dan iklan online.", 75, "75% Selesai"));
        projekList.add(new Projek("Pengembangan Aplikasi Kasir UKM B", "https://picsum.photos/id/20/200/200", "Membuat aplikasi kasir berbasis Android untuk mempermudah transaksi dan pencatatan keuangan UKM B.", 50, "50% Selesai"));
        projekList.add(new Projek("Peningkatan Kualitas Produk UKM C", "https://picsum.photos/id/30/200/200", "Pendampingan untuk meningkatkan standar kualitas dan kemasan produk agar lebih bersaing.", 90, "90% Selesai"));
        projekList.add(new Projek("Pelatihan Manajemen Keuangan UKM D", "https://picsum.photos/id/40/200/200", "Memberikan pelatihan dasar manajemen keuangan untuk pemilik UKM D.", 25, "25% Selesai"));
        projekList.add(new Projek("Ekspansi Pasar UKM E ke Luar Kota", "https://picsum.photos/id/50/200/200", "Strategi dan implementasi untuk membawa produk UKM E ke pasar baru di kota lain.", 10, "10% Selesai"));


        projekAdapter = new ProjekAdapter(projekList);
        recyclerViewProjekBerjalan.setAdapter(projekAdapter);
    }

    // Model data untuk proyek
    public static class Projek {
        String title;
        String imageUrl;
        String description;
        int progress;
        String progressText;

        public Projek(String title, String imageUrl, String description, int progress, String progressText) {
            this.title = title;
            this.imageUrl = imageUrl;
            this.description = description;
            this.progress = progress;
            this.progressText = progressText;
        }

        public String getTitle() { return title; }
        public String getImageUrl() { return imageUrl; }
        public String getDescription() { return description; }
        public int getProgress() { return progress; }
        public String getProgressText() { return progressText; }
    }

    // Adapter untuk RecyclerView
    public class ProjekAdapter extends RecyclerView.Adapter<ProjekAdapter.ProjekViewHolder> {

        private List<Projek> projekList;

        public ProjekAdapter(List<Projek> projekList) {
            this.projekList = projekList;
        }

        @NonNull
        @Override
        public ProjekViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_projek_berjalan, parent, false);
            return new ProjekViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ProjekViewHolder holder, int position) {
            Projek projek = projekList.get(position);
            holder.textViewProjectTitle.setText(projek.getTitle());
            holder.textViewProjectDescription.setText(projek.getDescription());
            holder.progressBarProject.setProgress(projek.getProgress());
            holder.textViewProgressText.setText(projek.getProgressText());

            Glide.with(holder.itemView.getContext())
                    .load(projek.getImageUrl())
                    .placeholder(R.drawable.ic_launcher_background) // Ganti dengan placeholder yang sesuai
                    .error(R.drawable.ic_launcher_background) // Ganti dengan gambar error yang sesuai
                    .into(holder.imageViewProjectThumbnail);

            holder.itemView.setOnClickListener(v -> {
                Toast.makeText(v.getContext(), "Klik pada projek: " + projek.getTitle(), Toast.LENGTH_SHORT).show();
                // TODO: Tambahkan Intent untuk membuka detail projek jika ada
            });
        }

        @Override
        public int getItemCount() {
            return projekList.size();
        }

        public class ProjekViewHolder extends RecyclerView.ViewHolder {
            ImageView imageViewProjectThumbnail;
            TextView textViewProjectTitle;
            TextView textViewProjectDescription;
            ProgressBar progressBarProject;
            TextView textViewProgressText;

            public ProjekViewHolder(@NonNull View itemView) {
                super(itemView);
                imageViewProjectThumbnail = itemView.findViewById(R.id.imageViewProjectThumbnail);
                textViewProjectTitle = itemView.findViewById(R.id.textViewProjectTitle);
                textViewProjectDescription = itemView.findViewById(R.id.textViewProjectDescription);
                progressBarProject = itemView.findViewById(R.id.progressBarProject);
                textViewProgressText = itemView.findViewById(R.id.textViewProgressText);
            }
        }
    }
}
