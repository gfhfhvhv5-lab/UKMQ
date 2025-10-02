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
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BantuanActivity extends AppCompatActivity {

    private RecyclerView recyclerViewBantuan;
    private BantuanAdapter bantuanAdapter;
    private List<BantuanItem> bantuanItemList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bantuan);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setTitle("Bantuan");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Menampilkan tombol kembali
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        recyclerViewBantuan = findViewById(R.id.recyclerViewBantuan);
        recyclerViewBantuan.setLayoutManager(new LinearLayoutManager(this));

        bantuanItemList = new ArrayList<>();
        // Contoh data placeholder
        bantuanItemList.add(new BantuanItem(
                "Bagaimana cara berinvestasi di platform ini?",
                "Anda dapat berinvestasi dengan memilih proyek yang tersedia di bagian 'Penawaran Projek', lalu klik 'Investasi Sekarang' dan ikuti langkah-langkah pembayaran."
        ));
        bantuanItemList.add(new BantuanItem(
                "Apakah saya perlu mendaftar untuk melihat produk?",
                "Ya, Anda perlu mendaftar dan masuk untuk dapat melihat detail produk dan melakukan transaksi atau investasi."
        ));
        bantuanItemList.add(new BantuanItem(
                "Bagaimana cara mengajukan proyek UMKM saya?",
                "Setelah masuk sebagai UMKM, Anda bisa mengajukan proyek melalui menu 'Tambah Proyek' dan mengisi semua informasi yang diperlukan."
        ));
        bantuanItemList.add(new BantuanItem(
                "Metode pembayaran apa saja yang diterima?",
                "Saat ini kami menerima pembayaran melalui transfer bank (BCA, Mandiri) dan dompet digital (OVO, GoPay)."
        ));
        bantuanItemList.add(new BantuanItem(
                "Apa yang harus saya lakukan jika lupa kata sandi?",
                "Anda bisa menggunakan fitur 'Lupa Kata Sandi' di halaman login untuk mengatur ulang kata sandi Anda melalui email terdaftar."
        ));


        bantuanAdapter = new BantuanAdapter(bantuanItemList);
        recyclerViewBantuan.setAdapter(bantuanAdapter);
    }

    // Model data untuk item bantuan
    public static class BantuanItem {
        String question;
        String answer;
        boolean isExpanded; // Status untuk expand/collapse

        public BantuanItem(String question, String answer) {
            this.question = question;
            this.answer = answer;
            this.isExpanded = false; // Awalnya tidak diperluas
        }

        public String getQuestion() { return question; }
        public String getAnswer() { return answer; }
        public boolean isExpanded() { return isExpanded; }
        public void setExpanded(boolean expanded) { isExpanded = expanded; }
    }

    // Adapter untuk RecyclerView
    public class BantuanAdapter extends RecyclerView.Adapter<BantuanAdapter.BantuanViewHolder> {

        private List<BantuanItem> bantuanItemList;

        public BantuanAdapter(List<BantuanItem> bantuanItemList) {
            this.bantuanItemList = bantuanItemList;
        }

        @NonNull
        @Override
        public BantuanViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_bantuan, parent, false);
            return new BantuanViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull BantuanViewHolder holder, int position) {
            BantuanItem item = bantuanItemList.get(position);
            holder.textViewQuestion.setText(item.getQuestion());
            holder.textViewAnswer.setText(item.getAnswer());
            holder.textViewAnswer.setVisibility(item.isExpanded() ? View.VISIBLE : View.GONE);

            holder.itemView.setOnClickListener(v -> {
                item.setExpanded(!item.isExpanded()); // Toggle status expanded
                notifyItemChanged(position); // Perbarui item di RecyclerView
            });
        }

        @Override
        public int getItemCount() {
            return bantuanItemList.size();
        }

        public class BantuanViewHolder extends RecyclerView.ViewHolder {
            TextView textViewQuestion;
            TextView textViewAnswer;

            public BantuanViewHolder(@NonNull View itemView) {
                super(itemView);
                textViewQuestion = itemView.findViewById(R.id.textViewQuestion);
                textViewAnswer = itemView.findViewById(R.id.textViewAnswer);
            }
        }
    }
}
