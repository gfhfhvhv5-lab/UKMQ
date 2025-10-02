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
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class NewsActivity extends AppCompatActivity {

    private RecyclerView recyclerViewNews;
    private NewsAdapter newsAdapter;
    private List<NewsItem> newsItemList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_news);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setTitle("Berita UMKM"); // Judul diubah
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Menampilkan tombol kembali
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        recyclerViewNews = findViewById(R.id.recyclerViewNews);
        recyclerViewNews.setLayoutManager(new LinearLayoutManager(this));

        newsItemList = new ArrayList<>();
        // Data berita yang lebih relevan untuk UMKMQ (sudah sesuai)
        newsItemList.add(new NewsItem(
                "UMKM Lokal Raih Pendanaan Impian Melalui Platform UMKMQ",
                "https://picsum.photos/id/201/200/200", // Contoh URL gambar
                "Kisah sukses sebuah UMKM kerajinan tangan yang berhasil mendapatkan investasi besar setelah mempresentasikan proyeknya di UMKMQ."
        ));
        newsItemList.add(new NewsItem(
                "Strategi Pemasaran Digital Efektif untuk UMKM di Tahun 2025",
                "https://picsum.photos/id/202/200/200", // Contoh URL gambar
                "Para ahli membagikan tips dan trik terbaru untuk UMKM agar dapat bersaing dan meningkatkan penjualan di pasar online yang semakin kompetitif."
        ));
        newsItemList.add(new NewsItem(
                "Fitur Baru UMKMQ: Laporan Keuangan Interaktif untuk Investor",
                "https://picsum.photos/id/203/200/200", // Contoh URL gambar
                "Platform UMKMQ meluncurkan fitur inovatif yang memungkinkan investor memantau kinerja keuangan proyek yang didanai secara real-time dan transparan."
       ));
        newsItemList.add(new NewsItem(
                "Produk UMKM Unggulan Tembus Pasar Ekspor dengan Dukungan UMKMQ",
                "https://picsum.photos/id/204/200/200", // Contoh URL gambar
                "Beberapa produk UMKM binaan UMKMQ kini berhasil menembus pasar internasional, membuktikan kualitas dan potensi UMKM Indonesia."
        ));
        newsItemList.add(new NewsItem(
                "Webinar Gratis: Mengelola Risiko Investasi di Sektor UMKM",
                "https://picsum.photos/id/205/200/200", // Contoh URL gambar
                "Daftar sekarang untuk webinar eksklusif yang akan membahas cara mengidentifikasi dan mengelola risiko saat berinvestasi di proyek-proyek UMKM."
        ));
        newsItemList.add(new NewsItem(
                "UMKM Q-Awards: Apresiasi Bagi Pelaku Usaha Berprestasi",
                "https://picsum.photos/id/206/200/200", // Contoh URL gambar
                "UMKMQ mengumumkan penghargaan tahunan untuk UMKM terbaik dalam berbagai kategori, mendorong inovasi dan keunggulan bisnis."
        ));

        newsAdapter = new NewsAdapter(newsItemList);
        recyclerViewNews.setAdapter(newsAdapter);
    }

    // Model data untuk item berita
    public static class NewsItem {
        String title;
        String imageUrl;
        String description;

        public NewsItem(String title, String imageUrl, String description) {
            this.title = title;
            this.imageUrl = imageUrl;
            this.description = description;
        }

        public String getTitle() { return title; }
        public String getImageUrl() { return imageUrl; }
        public String getDescription() { return description; }
    }

    // Adapter untuk RecyclerView
    public class NewsAdapter extends RecyclerView.Adapter<NewsAdapter.NewsViewHolder> {

        private List<NewsItem> newsItemList;

        public NewsAdapter(List<NewsItem> newsItemList) {
            this.newsItemList = newsItemList;
        }

        @NonNull
        @Override
        public NewsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_news, parent, false);
            return new NewsViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull NewsViewHolder holder, int position) {
            NewsItem item = newsItemList.get(position);
            holder.textViewNewsTitle.setText(item.getTitle());
            holder.textViewNewsDescription.setText(item.getDescription());

            Glide.with(holder.itemView.getContext())
                    .load(item.getImageUrl())
                    .placeholder(R.drawable.ic_launcher_background) // Ganti dengan placeholder yang sesuai
                    .error(R.drawable.ic_launcher_background) // Ganti dengan gambar error yang sesuai
                    .into(holder.imageViewNewsThumbnail);

            holder.itemView.setOnClickListener(v -> {
                Toast.makeText(v.getContext(), "Membaca berita: " + item.getTitle(), Toast.LENGTH_SHORT).show();
                // TODO: Tambahkan Intent untuk membuka detail berita jika ada
            });
        }

        @Override
        public int getItemCount() {
            return newsItemList.size();
        }

        public class NewsViewHolder extends RecyclerView.ViewHolder {
            ImageView imageViewNewsThumbnail;
            TextView textViewNewsTitle;
            TextView textViewNewsDescription;

            public NewsViewHolder(@NonNull View itemView) {
                super(itemView);
                imageViewNewsThumbnail = itemView.findViewById(R.id.imageViewNewsThumbnail);
                textViewNewsTitle = itemView.findViewById(R.id.textViewNewsTitle);
                textViewNewsDescription = itemView.findViewById(R.id.textViewNewsDescription);
            }
        }
    }
}
