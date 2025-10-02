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

public class HistoryTransaksiActivity extends AppCompatActivity {

    private RecyclerView recyclerViewHistoryTransaksi;
    private TransaksiAdapter transaksiAdapter;
    private List<Transaksi> transaksiList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history_transaksi);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setTitle("History Transaksi");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Menampilkan tombol kembali
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        recyclerViewHistoryTransaksi = findViewById(R.id.recyclerViewHistoryTransaksi);
        recyclerViewHistoryTransaksi.setLayoutManager(new LinearLayoutManager(this));

        transaksiList = new ArrayList<>();
        // Contoh data placeholder
        transaksiList.add(new Transaksi("27 September 2025", "Pembelian Kopi Arabica", "+ Rp 35.000", "Selesai"));
        transaksiList.add(new Transaksi("26 September 2025", "Penjualan Produk Kerajinan Tangan", "- Rp 120.000", "Selesai"));
        transaksiList.add(new Transaksi("25 September 2025", "Pembelian Bahan Baku", "+ Rp 75.000", "Selesai"));
        transaksiList.add(new Transaksi("24 September 2025", "Pendanaan Proyek UKM Z", "- Rp 500.000", "Tertunda"));
        transaksiList.add(new Transaksi("23 September 2025", "Penarikan Dana", "+ Rp 200.000", "Selesai"));
        transaksiList.add(new Transaksi("22 September 2025", "Pembelian Produk Fashion", "+ Rp 90.000", "Selesai"));
        transaksiList.add(new Transaksi("21 September 2025", "Investasi Proyek UKM Y", "- Rp 1.000.000", "Selesai"));


        transaksiAdapter = new TransaksiAdapter(transaksiList);
        recyclerViewHistoryTransaksi.setAdapter(transaksiAdapter);
    }

    // Model data untuk transaksi
    public static class Transaksi {
        String date;
        String description;
        String amount;
        String status;

        public Transaksi(String date, String description, String amount, String status) {
            this.date = date;
            this.description = description;
            this.amount = amount;
            this.status = status;
        }

        public String getDate() { return date; }
        public String getDescription() { return description; }
        public String getAmount() { return amount; }
        public String getStatus() { return status; }
    }

    // Adapter untuk RecyclerView
    public class TransaksiAdapter extends RecyclerView.Adapter<TransaksiAdapter.TransaksiViewHolder> {

        private List<Transaksi> transaksiList;

        public TransaksiAdapter(List<Transaksi> transaksiList) {
            this.transaksiList = transaksiList;
        }

        @NonNull
        @Override
        public TransaksiViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history_transaksi, parent, false);
            return new TransaksiViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull TransaksiViewHolder holder, int position) {
            Transaksi transaksi = transaksiList.get(position);
            holder.textViewTransactionDate.setText(transaksi.getDate());
            holder.textViewTransactionDescription.setText(transaksi.getDescription());
            holder.textViewTransactionAmount.setText(transaksi.getAmount());
            holder.textViewTransactionStatus.setText("Status: " + transaksi.getStatus());

            // Ubah warna teks jumlah berdasarkan jenis transaksi
            if (transaksi.getAmount().startsWith("+")) {
                holder.textViewTransactionAmount.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            } else if (transaksi.getAmount().startsWith("-")) {
                holder.textViewTransactionAmount.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            } else {
                holder.textViewTransactionAmount.setTextColor(getResources().getColor(android.R.color.black));
            }

            holder.itemView.setOnClickListener(v -> {
                Toast.makeText(v.getContext(), "Detail transaksi: " + transaksi.getDescription(), Toast.LENGTH_SHORT).show();
                // TODO: Tambahkan Intent untuk membuka detail transaksi jika ada
            });
        }

        @Override
        public int getItemCount() {
            return transaksiList.size();
        }

        public class TransaksiViewHolder extends RecyclerView.ViewHolder {
            TextView textViewTransactionDate;
            TextView textViewTransactionDescription;
            TextView textViewTransactionAmount;
            TextView textViewTransactionStatus;

            public TransaksiViewHolder(@NonNull View itemView) {
                super(itemView);
                textViewTransactionDate = itemView.findViewById(R.id.textViewTransactionDate);
                textViewTransactionDescription = itemView.findViewById(R.id.textViewTransactionDescription);
                textViewTransactionAmount = itemView.findViewById(R.id.textViewTransactionAmount);
                textViewTransactionStatus = itemView.findViewById(R.id.textViewTransactionStatus);
            }
        }
    }
}
