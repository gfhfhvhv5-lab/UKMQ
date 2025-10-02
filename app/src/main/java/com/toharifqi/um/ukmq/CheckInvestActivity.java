package com.toharifqi.um.ukmq;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.toharifqi.um.ukmq.model.CartItem;

import java.util.HashMap;
import java.util.Map;

public class CheckInvestActivity extends AppCompatActivity {
    private static final String TAG = "CheckInvestActivity";
    private Toolbar mToolbar;
    private Button btnKirim;
    private TextView tvCheckoutNameDisplay; // Akan menampilkan nama proyek

    private TextInputLayout tilBankAsal, tilNamaPemilik, tilNomorRekening, tilNominalTransaksi;
    private TextInputEditText etBankAsal, etNamaPemilik, etNomorRekening, etNominalTransaksi;

    // Data proyek yang diterima dari ProjectActivity
    private String receivedProjectId;       // dari projectModel.getProjectCode()
    private String receivedProjectName;     // dari projectModel.getProjectName()
    private int receivedProjectTargetPrice; // dari projectModel.getProjectPrice()
    private String receivedProjectImageUrl; // dari projectModel.getProjectPic()
    private String receivedProjectSellerId; // dari projectModel.getProjectUserId()


    // Kunci untuk Intent Extras
    public static final String EXTRA_PROJECT_ID_KEY = "EXTRA_PROJECT_ID_KEY";
    public static final String EXTRA_PROJECT_NAME_KEY = "EXTRA_PROJECT_NAME_KEY";
    public static final String EXTRA_PROJECT_TARGET_PRICE_KEY = "EXTRA_PROJECT_TARGET_PRICE_KEY";
    public static final String EXTRA_PROJECT_IMAGE_URL_KEY = "EXTRA_PROJECT_IMAGE_URL_KEY";
    public static final String EXTRA_PROJECT_SELLER_ID_KEY = "EXTRA_PROJECT_SELLER_ID_KEY";

    public static final String EXTRA_ORDER_ID = "EXTRA_ORDER_ID"; // Key untuk mengirim ke OrderDetailActivity

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_check_invest);
        Log.d(TAG, "onCreate: Activity Dimulai.");

        mToolbar = findViewById(R.id.toolbar);
        setSupportActionBar(mToolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.close);
        }

        tvCheckoutNameDisplay = findViewById(R.id.invest_name);
        Bundle extras = getIntent().getExtras();
        
        if (extras != null) {
            Log.d(TAG, "onCreate: Extras (data dari activity sebelumnya) TIDAK null.");
            receivedProjectId = extras.getString(EXTRA_PROJECT_ID_KEY);
            receivedProjectName = extras.getString(EXTRA_PROJECT_NAME_KEY);
            receivedProjectTargetPrice = extras.getInt(EXTRA_PROJECT_TARGET_PRICE_KEY, 0); // Ambil sebagai int
            receivedProjectImageUrl = extras.getString(EXTRA_PROJECT_IMAGE_URL_KEY);
            receivedProjectSellerId = extras.getString(EXTRA_PROJECT_SELLER_ID_KEY);

            Log.i(TAG, "onCreate: Diterima Project ID: " + receivedProjectId);
            Log.i(TAG, "onCreate: Diterima Project Name: " + receivedProjectName);
            Log.i(TAG, "onCreate: Diterima Project Target Price: " + receivedProjectTargetPrice);
            Log.i(TAG, "onCreate: Diterima Project Image URL: " + receivedProjectImageUrl);
            Log.i(TAG, "onCreate: Diterima Project Seller ID: " + receivedProjectSellerId);

            if (receivedProjectId == null || receivedProjectName == null) {
                Log.e(TAG, "onCreate: Project ID atau Project Name adalah null.");
                Toast.makeText(this, "Error Kritis: Data Proyek tidak lengkap.", Toast.LENGTH_LONG).show();
                finish();
                return;
            }

            if (tvCheckoutNameDisplay != null) {
                tvCheckoutNameDisplay.setText("Investasi pada: " + receivedProjectName);
            } else {
                 Log.w(TAG, "onCreate: tvCheckoutNameDisplay (R.id.invest_name) tidak ditemukan di layout.");
            }

        } else {
            Log.e(TAG, "onCreate: Extras (data dari activity sebelumnya) adalah NULL.");
            Toast.makeText(this, "Error Kritis: Tidak ada data Proyek yang dikirim.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        
        // Inisialisasi field input
        tilBankAsal = findViewById(R.id.check1);
        etBankAsal = (tilBankAsal != null) ? (TextInputEditText) tilBankAsal.getEditText() : null;
        tilNamaPemilik = findViewById(R.id.check2);
        etNamaPemilik = (tilNamaPemilik != null) ? (TextInputEditText) tilNamaPemilik.getEditText() : null;
        tilNomorRekening = findViewById(R.id.check3);
        etNomorRekening = (tilNomorRekening != null) ? (TextInputEditText) tilNomorRekening.getEditText() : null;
        tilNominalTransaksi = findViewById(R.id.check4);
        etNominalTransaksi = (tilNominalTransaksi != null) ? (TextInputEditText) tilNominalTransaksi.getEditText() : null;
        
        btnKirim = findViewById(R.id.checkout); // Tombol ini di XML activity_check_invest.xml adalah untuk 'Kirim'
        if (btnKirim != null) {
            btnKirim.setOnClickListener(v -> kirimKonfirmasiPembayaran());
        } else {
            Log.e(TAG, "Tombol KIRIM (R.id.checkout) tidak ditemukan di layout.");
        }
        Log.d(TAG, "onCreate: Inisialisasi UI Selesai.");
    }

    private void kirimKonfirmasiPembayaran() {
        Log.d(TAG, "kirimKonfirmasiPembayaran: Tombol KIRIM diklik.");

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Anda harus login untuk melakukan investasi.", Toast.LENGTH_LONG).show();
            Log.w(TAG, "kirimKonfirmasiPembayaran: Pengguna tidak login.");
            return;
        }
        String userId = currentUser.getUid();

        // Validasi input fields
        String bankAsal = (etBankAsal != null && etBankAsal.getText() != null) ? etBankAsal.getText().toString().trim() : "";
        String namaPemilik = (etNamaPemilik != null && etNamaPemilik.getText() != null) ? etNamaPemilik.getText().toString().trim() : "";
        String nomorRekening = (etNomorRekening != null && etNomorRekening.getText() != null) ? etNomorRekening.getText().toString().trim() : "";
        String nominalTransaksiStr = (etNominalTransaksi != null && etNominalTransaksi.getText() != null) ? etNominalTransaksi.getText().toString().trim() : "";

        boolean valid = true;
        if (TextUtils.isEmpty(bankAsal) && etBankAsal != null) {
            etBankAsal.setError("Bank asal tidak boleh kosong."); valid = false;
        }
        if (TextUtils.isEmpty(namaPemilik) && etNamaPemilik != null) {
            etNamaPemilik.setError("Nama pemilik tidak boleh kosong."); valid = false;
        }
        if (TextUtils.isEmpty(nomorRekening) && etNomorRekening != null) {
            etNomorRekening.setError("Nomor rekening tidak boleh kosong."); valid = false;
        }
        if (TextUtils.isEmpty(nominalTransaksiStr) && etNominalTransaksi != null) {
            etNominalTransaksi.setError("Nominal investasi tidak boleh kosong."); valid = false;
        }

        long nominalInvestasi = 0;
        if (valid) {
            try {
                // Hapus karakter non-numerik seperti titik atau koma jika ada, lalu parse
                String cleanNominal = nominalTransaksiStr.replaceAll("[^\\d]", "");
                nominalInvestasi = Long.parseLong(cleanNominal);
                if (nominalInvestasi <= 0) {
                    etNominalTransaksi.setError("Nominal investasi harus lebih dari 0.");
                    valid = false;
                }
            } catch (NumberFormatException e) {
                Log.e(TAG, "kirimKonfirmasiPembayaran: Format nominal investasi salah: " + nominalTransaksiStr, e);
                etNominalTransaksi.setError("Format nominal investasi salah.");
                valid = false;
            }
        }

        if (!valid) {
            Toast.makeText(this, "Harap perbaiki data yang salah.", Toast.LENGTH_LONG).show();
            return;
        }
        
        // Data Proyek yang diterima (sudah ada di field instance: receivedProjectId, receivedProjectName, dll.)
        // Data konfirmasi Pembayaran (bankAsal, namaPemilik, nomorRekening, nominalInvestasi)

        // 1. Buat CartItem untuk representasi investasi ini
        CartItem investmentItem = new CartItem();
        investmentItem.setProductId(receivedProjectId); // ID Proyek
        investmentItem.setProductName(receivedProjectName); // Nama Proyek
        investmentItem.setPrice(nominalInvestasi); // Jumlah yang diinvestasikan pengguna
        investmentItem.setQuantity(1);
        investmentItem.setImageUrl(receivedProjectImageUrl != null ? receivedProjectImageUrl : "");
        investmentItem.setSellerId(receivedProjectSellerId != null ? receivedProjectSellerId : ""); // ID Pemilik Proyek

        // 2. Buat Map untuk 'items'
        Map<String, CartItem> itemsMap = new HashMap<>();
        itemsMap.put(receivedProjectId, investmentItem); // Gunakan ID Proyek sebagai key item

        // 3. Susun orderDetails (atau investmentDetails)
        Map<String, Object> orderDetails = new HashMap<>();
        orderDetails.put("userId", userId); // ID Pengguna yang investasi
        orderDetails.put("address", ""); // Placeholder atau data pengguna jika relevan
        orderDetails.put("phoneNumber", ""); // Placeholder
        orderDetails.put("orderTime", System.currentTimeMillis());
        orderDetails.put("totalPrice", (double) nominalInvestasi); // Total yang diinvestasikan (sebagai double)
        orderDetails.put("items", itemsMap);
        orderDetails.put("orderStatus", "Diproses");
        orderDetails.put("orderType", "INVESTMENT"); // Menambahkan tipe investasi

        Log.i(TAG, "--- DETAIL INVESTASI UNTUK FIREBASE ---");
        Log.i(TAG, "User ID: " + userId);
        Log.i(TAG, "Project ID (in CartItem): " + receivedProjectId);
        Log.i(TAG, "Project Name (in CartItem): " + receivedProjectName);
        Log.i(TAG, "Amount Invested (in CartItem & totalPrice): " + nominalInvestasi);
        Log.i(TAG, "Status: " + orderDetails.get("orderStatus"));
        Log.i(TAG, "Order Type: " + orderDetails.get("orderType"));
        Log.i(TAG, "---------------------------------------------");

        DatabaseReference ordersRef = FirebaseDatabase.getInstance().getReference("orders");
        String newFirebaseOrderId = ordersRef.push().getKey();

        if (newFirebaseOrderId != null) {
            ordersRef.child(newFirebaseOrderId).setValue(orderDetails)
                .addOnSuccessListener(aVoid -> {
                    Log.i(TAG, "Investasi berhasil disimpan ke Firebase. Order/Investment ID: " + newFirebaseOrderId);
                    Toast.makeText(CheckInvestActivity.this, "Konfirmasi investasi Anda berhasil dikirim!", Toast.LENGTH_LONG).show();
                    
                    Intent orderDetailIntent = new Intent(CheckInvestActivity.this, OrderDetailActivity.class);
                    orderDetailIntent.putExtra(EXTRA_ORDER_ID, newFirebaseOrderId); // Mengirim ID Firebase yang BARU
                    startActivity(orderDetailIntent);
                    finish(); 
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Gagal menyimpan investasi ke Firebase: ", e);
                    Toast.makeText(CheckInvestActivity.this, "Gagal mengirim konfirmasi. Coba lagi.", Toast.LENGTH_SHORT).show();
                });
        } else {
            Log.e(TAG, "Tidak bisa mendapatkan ID unik baru dari Firebase untuk pesanan/investasi.");
            Toast.makeText(CheckInvestActivity.this, "Terjadi kesalahan sistem saat membuat ID. Coba lagi.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
