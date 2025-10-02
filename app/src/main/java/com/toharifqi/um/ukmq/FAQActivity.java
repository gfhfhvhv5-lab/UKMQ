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

public class FAQActivity extends AppCompatActivity {

    private RecyclerView recyclerViewFAQ;
    private FAQAdapter faqAdapter;
    private List<FAQItem> faqItemList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_faq);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setTitle("FAQ (Tanya Jawab)");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Menampilkan tombol kembali
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        recyclerViewFAQ = findViewById(R.id.recyclerViewFAQ);
        recyclerViewFAQ.setLayoutManager(new LinearLayoutManager(this));

        faqItemList = new ArrayList<>();
        // Contoh data placeholder
        faqItemList.add(new FAQItem(
                "Apa itu UMKMQ?",
                "UMKMQ adalah platform digital yang didedikasikan untuk menghubungkan Usaha Mikro, Kecil, dan Menengah (UMKM) dengan potensi investor dan pasar yang lebih luas. Kami memfasilitasi pendanaan proyek dan penjualan produk UMKM."
        ));
        faqItemList.add(new FAQItem(
                "Bagaimana cara UMKM mendaftar di UMKMQ?",
                "UMKM dapat mendaftar melalui aplikasi dengan memilih opsi pendaftaran UMKM, mengisi data usaha, dan mengunggah dokumen yang diperlukan untuk verifikasi. Proses verifikasi biasanya memakan waktu 1-3 hari kerja."
        ));
        faqItemList.add(new FAQItem(
                "Apakah ada biaya untuk menjadi investor?",
                "Tidak, pendaftaran sebagai investor di UMKMQ gratis. Anda hanya akan dikenakan biaya administrasi kecil saat melakukan investasi atau penarikan keuntungan, sesuai dengan kebijakan platform."
        ));
        faqItemList.add(new FAQItem(
                "Bagaimana proses pemilihan proyek untuk investasi?",
                "Setiap proyek UMKM yang diajukan akan melalui tahap kurasi ketat oleh tim kami untuk memastikan kelayakan dan potensi keberhasilan. Investor dapat meninjau detail proyek, laporan keuangan, dan perkiraan keuntungan sebelum memutuskan untuk berinvestasi."
        ));
        faqItemList.add(new FAQItem(
                "Apa yang terjadi jika proyek gagal?",
                "Investasi memiliki risiko. Kami berupaya meminimalkan risiko melalui seleksi proyek yang ketat. Namun, jika proyek gagal, investor mungkin kehilangan sebagian atau seluruh modal investasi. Detail risiko akan dijelaskan pada setiap profil proyek."
        ));


        faqAdapter = new FAQAdapter(faqItemList);
        recyclerViewFAQ.setAdapter(faqAdapter);
    }

    // Model data untuk item FAQ
    public static class FAQItem {
        String question;
        String answer;
        boolean isExpanded; // Status untuk expand/collapse

        public FAQItem(String question, String answer) {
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
    public class FAQAdapter extends RecyclerView.Adapter<FAQAdapter.FAQViewHolder> {

        private List<FAQItem> faqItemList;

        public FAQAdapter(List<FAQItem> faqItemList) {
            this.faqItemList = faqItemList;
        }

        @NonNull
        @Override
        public FAQViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_faq, parent, false);
            return new FAQViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull FAQViewHolder holder, int position) {
            FAQItem item = faqItemList.get(position);
            holder.textViewFAQQuestion.setText(item.getQuestion());
            holder.textViewFAQAnswer.setText(item.getAnswer());
            holder.textViewFAQAnswer.setVisibility(item.isExpanded() ? View.VISIBLE : View.GONE);

            holder.itemView.setOnClickListener(v -> {
                item.setExpanded(!item.isExpanded()); // Toggle status expanded
                notifyItemChanged(position); // Perbarui item di RecyclerView
            });
        }

        @Override
        public int getItemCount() {
            return faqItemList.size();
        }

        public class FAQViewHolder extends RecyclerView.ViewHolder {
            TextView textViewFAQQuestion;
            TextView textViewFAQAnswer;

            public FAQViewHolder(@NonNull View itemView) {
                super(itemView);
                textViewFAQQuestion = itemView.findViewById(R.id.textViewFAQQuestion);
                textViewFAQAnswer = itemView.findViewById(R.id.textViewFAQAnswer);
            }
        }
    }
}
