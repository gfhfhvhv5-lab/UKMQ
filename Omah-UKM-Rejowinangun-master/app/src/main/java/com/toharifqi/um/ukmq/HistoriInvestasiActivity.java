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

public class HistoriInvestasiActivity extends AppCompatActivity {

    private RecyclerView recyclerViewHistoriInvestasi;
    private InvestasiAdapter investasiAdapter;
    private List<Investasi> investasiList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_histori_investasi);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setTitle("Histori Investasi");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Menampilkan tombol kembali
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        recyclerViewHistoriInvestasi = findViewById(R.id.recyclerViewHistoriInvestasi);
        recyclerViewHistoriInvestasi.setLayoutManager(new LinearLayoutManager(this));

        investasiList = new ArrayList<>();
        // Contoh data placeholder
        investasiList.add(new Investasi("Proyek UMKM Kopi Jaya", "Rp 10.000.000", "2025-09-01", "Aktif"));
        investasiList.add(new Investasi("Proyek Pengembangan Web UKM Baju", "Rp 7.500.000", "2025-08-15", "Selesai"));
        investasiList.add(new Investasi("Proyek Produksi Keripik Pedas", "Rp 3.000.000", "2025-07-20", "Aktif"));
        investasiList.add(new Investasi("Proyek Renovasi Toko UKM Furniture", "Rp 15.000.000", "2025-06-10", "Selesai"));
        investasiList.add(new Investasi("Proyek Pelatihan Karyawan UMKM Bakery", "Rp 2.000.000", "2025-05-05", "Dibatalkan"));


        investasiAdapter = new InvestasiAdapter(investasiList);
        recyclerViewHistoriInvestasi.setAdapter(investasiAdapter);
    }

    // Model data untuk investasi
    public static class Investasi {
        String projectName;
        String amount;
        String date;
        String status;

        public Investasi(String projectName, String amount, String date, String status) {
            this.projectName = projectName;
            this.amount = amount;
            this.date = date;
            this.status = status;
        }

        public String getProjectName() { return projectName; }
        public String getAmount() { return amount; }
        public String getDate() { return date; }
        public String getStatus() { return status; }
    }

    // Adapter untuk RecyclerView
    public class InvestasiAdapter extends RecyclerView.Adapter<InvestasiAdapter.InvestasiViewHolder> {

        private List<Investasi> investasiList;

        public InvestasiAdapter(List<Investasi> investasiList) {
            this.investasiList = investasiList;
        }

        @NonNull
        @Override
        public InvestasiViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_histori_investasi, parent, false);
            return new InvestasiViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull InvestasiViewHolder holder, int position) {
            Investasi investasi = investasiList.get(position);
            holder.textViewInvestasiProjectName.setText(investasi.getProjectName());
            holder.textViewInvestasiAmount.setText("Jumlah Investasi: " + investasi.getAmount());
            holder.textViewInvestasiDate.setText("Tanggal Investasi: " + investasi.getDate());
            holder.textViewInvestasiStatus.setText("Status: " + investasi.getStatus());

            holder.itemView.setOnClickListener(v -> {
                Toast.makeText(v.getContext(), "Detail investasi: " + investasi.getProjectName(), Toast.LENGTH_SHORT).show();
                // TODO: Tambahkan Intent untuk membuka detail investasi jika ada
            });
        }

        @Override
        public int getItemCount() {
            return investasiList.size();
        }

        public class InvestasiViewHolder extends RecyclerView.ViewHolder {
            TextView textViewInvestasiProjectName;
            TextView textViewInvestasiAmount;
            TextView textViewInvestasiDate;
            TextView textViewInvestasiStatus;

            public InvestasiViewHolder(@NonNull View itemView) {
                super(itemView);
                textViewInvestasiProjectName = itemView.findViewById(R.id.textViewInvestasiProjectName);
                textViewInvestasiAmount = itemView.findViewById(R.id.textViewInvestasiAmount);
                textViewInvestasiDate = itemView.findViewById(R.id.textViewInvestasiDate);
                textViewInvestasiStatus = itemView.findViewById(R.id.textViewInvestasiStatus);
            }
        }
    }
}
