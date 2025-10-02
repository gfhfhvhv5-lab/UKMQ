package com.toharifqi.um.ukmq;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.github.javiersantos.materialstyleddialogs.MaterialStyledDialog;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.ProductListAdapter; // IMPORT DIPERBAIKI
import com.toharifqi.um.ukmq.helpers.Config;
import com.toharifqi.um.ukmq.model.ProductModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import es.dmoral.toasty.Toasty;

public class EditUkmActivity extends AppCompatActivity {
    private static final String TAG = "EditUkmActivity";
    private static final String REQUIRED = "Mohon masukkan data dengan benar.";

    // Views untuk Edit Profil
    private Toolbar mToolbar;
    private DatabaseReference userDb;
    private TextInputLayout txtKodePu, txtNamaUsaha, txtNamaPemilik, txtNamaMerk, txtNoTelepon,
            txtPirt, txtBpom, txtHalal, txtSni, txtJalan, txtRt, txtKecamatan, txtKabupaten;
    private Button editProfilBtn;
    private ProgressDialog dialog;
    private FirebaseAuth fAuth;

    // Views dan data untuk Daftar Produk
    private RecyclerView myProductsRecyclerView;
    private ProductListAdapter myProductsAdapter;
    private List<ProductModel> myProductList;
    private TextView textEmptyMyProducts;
    private DatabaseReference productsRef;
    private ValueEventListener myProductsListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_ukm);

        mToolbar = findViewById(R.id.toolbar);
        setSupportActionBar(mToolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.close);
        }

        fAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = fAuth.getCurrentUser();
        if (currentUser == null) {
            Toasty.error(this, "Pengguna tidak ditemukan, silakan login kembali.").show();
            finish();
            return;
        }
        userDb = FirebaseDatabase.getInstance().getReference("users").child(currentUser.getUid());
        // MENGGUNAKAN PATH YANG BENAR: "products"
        productsRef = FirebaseDatabase.getInstance().getReference("products");

        initProfileViews();
        initMyProductsViews();
    }

    private void initProfileViews(){
        txtKodePu = findViewById(R.id.text_kodepu);
        txtNamaUsaha = findViewById(R.id.text_namausaha);
        txtNamaPemilik = findViewById(R.id.text_namapemilik);
        txtNamaMerk = findViewById(R.id.text_namamerk);
        txtNoTelepon = findViewById(R.id.text_notelepon);
        txtPirt = findViewById(R.id.text_pirt);
        txtBpom = findViewById(R.id.text_bpom);
        txtHalal = findViewById(R.id.text_halal);
        txtSni = findViewById(R.id.text_sni);
        txtJalan = findViewById(R.id.text_jalan);
        txtRt = findViewById(R.id.text_rtrw);
        txtKecamatan = findViewById(R.id.text_kecamatan);
        txtKabupaten = findViewById(R.id.text_kabupaten);
        editProfilBtn = findViewById(R.id.edit_profil);
        editProfilBtn.setOnClickListener(v -> submitPost());
    }

    private void initMyProductsViews() {
        myProductsRecyclerView = findViewById(R.id.recycler_view_my_products);
        textEmptyMyProducts = findViewById(R.id.text_empty_my_products);
        myProductsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        myProductList = new ArrayList<>();
        myProductsAdapter = new ProductListAdapter(this, myProductList);
        myProductsRecyclerView.setAdapter(myProductsAdapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMyProducts();
    }

    private void loadMyProducts() {
        FirebaseUser currentUser = fAuth.getCurrentUser();
        if (currentUser == null) return;

        String currentUserId = currentUser.getUid();
        Log.d(TAG, "Memuat produk untuk penjualId: " + currentUserId);

        if (myProductsListener != null) {
            productsRef.removeEventListener(myProductsListener);
        }

        Query myProductsQuery = productsRef.orderByChild("penjualId").equalTo(currentUserId);

        myProductsListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                myProductList.clear();
                if (snapshot.exists()) {
                    for (DataSnapshot productSnapshot : snapshot.getChildren()) {
                        ProductModel product = productSnapshot.getValue(ProductModel.class);
                        if (product != null) {
                            product.setProductId(productSnapshot.getKey());
                            myProductList.add(product);
                        }
                    }
                    Log.d(TAG, "Ditemukan " + myProductList.size() + " produk untuk pengguna ini dari path '/products'.");
                } else {
                    Log.d(TAG, "Snapshot produk tidak ada untuk penjualId: " + currentUserId);
                }

                if (myProductList.isEmpty()) {
                    myProductsRecyclerView.setVisibility(View.GONE);
                    textEmptyMyProducts.setVisibility(View.VISIBLE);
                } else {
                    myProductsRecyclerView.setVisibility(View.VISIBLE);
                    textEmptyMyProducts.setVisibility(View.GONE);
                }
                myProductsAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Gagal memuat produk milik saya: ", error.toException());
                Toast.makeText(EditUkmActivity.this, "Gagal memuat produk Anda.", Toast.LENGTH_SHORT).show();
            }
        };
        myProductsQuery.addValueEventListener(myProductsListener);
    }

    private void submitPost() {
        dialog = ProgressDialog.show(EditUkmActivity.this, "", "Mengubah data profil UKM anda. Mohon tunggu ...", true);

        String kodePu = Objects.requireNonNull(txtKodePu.getEditText()).getText().toString();
        String namaUsaha = Objects.requireNonNull(txtNamaUsaha.getEditText()).getText().toString();
        String namaPemilik = Objects.requireNonNull(txtNamaPemilik.getEditText()).getText().toString();
        String namaMerk = Objects.requireNonNull(txtNamaMerk.getEditText()).getText().toString();
        String noTelepon = Objects.requireNonNull(txtNoTelepon.getEditText()).getText().toString();
        String kodePirt = Objects.requireNonNull(txtPirt.getEditText()).getText().toString();
        String kodeBpom = Objects.requireNonNull(txtBpom.getEditText()).getText().toString();
        String kodeHalal = Objects.requireNonNull(txtHalal.getEditText()).getText().toString();
        String kodeSni = Objects.requireNonNull(txtSni.getEditText()).getText().toString();
        String jalan = Objects.requireNonNull(txtJalan.getEditText()).getText().toString();
        String rtRw = Objects.requireNonNull(txtRt.getEditText()).getText().toString();
        String kecamatan = Objects.requireNonNull(txtKecamatan.getEditText()).getText().toString();
        String kabupaten = Objects.requireNonNull(txtKabupaten.getEditText()).getText().toString();

        if (!validateForm(kodePu, namaUsaha, namaPemilik, namaMerk, noTelepon, kodePirt, kodeBpom, kodeHalal, kodeSni, jalan, rtRw, kecamatan, kabupaten)) {
            showDialogNoInput();
            return;
        }

        setEditingEnabled(false);
        writeNewPost(kodePu, namaUsaha, namaPemilik, namaMerk, noTelepon, kodePirt, kodeBpom,
                kodeHalal, kodeSni, jalan, rtRw, kecamatan, kabupaten);
    }

    private void writeNewPost(final String kodePu, final String namaUsaha,
                              final String namaPemilik, final String namaMerk, final String noTelepon,
                              final String kodePirt, final String kodeBpom, final String kodeHalal,
                              final String kodeSni, final String jalan, final String rtRw, final String kecamatan,
                              final String kabupaten) {
        userDb.child(Config.KODE_PU).setValue(kodePu);
        userDb.child(Config.NAMA_USAHA).setValue(namaUsaha);
        userDb.child(Config.NAMA_PEMILIK).setValue(namaPemilik);
        userDb.child(Config.USER_NAME).setValue(namaPemilik);
        userDb.child(Config.NAMA_MERK).setValue(namaMerk);
        userDb.child(Config.NO_TELEPON).setValue(noTelepon);
        userDb.child(Config.IZIN_PIRT).setValue(kodePirt);
        userDb.child(Config.IZIN_BPOM).setValue(kodeBpom);
        userDb.child(Config.IZIN_HALAL).setValue(kodeHalal);
        userDb.child(Config.IZIN_SNI).setValue(kodeSni);
        userDb.child(Config.JALAN).setValue(jalan);
        userDb.child(Config.RT_RW).setValue(rtRw);
        userDb.child(Config.KECAMATAN).setValue(kecamatan);
        userDb.child(Config.KABUPATEN).setValue(kabupaten).addOnCompleteListener(task -> {
            dialog.dismiss();
            if (task.isSuccessful()) {
                Toasty.success(getApplicationContext(), Config.PROFIL_EDIT_SUCCESS_MSG, Toasty.LENGTH_SHORT, true).show();
                finish();
            } else {
                handleFailure(task.getException());
            }
        });
    }

    private void handleFailure(Exception e) {
        dialog.dismiss();
        setEditingEnabled(true);
        Toasty.error(getApplicationContext(), "Gagal menyimpan data: " + e.getMessage(), Toasty.LENGTH_LONG, true).show();
        Log.e(TAG, "Firebase operation failed", e);
    }

    private void setEditingEnabled(boolean enabled) {
        editProfilBtn.setEnabled(enabled);
    }

    private boolean validateForm(String... fields) {
        TextInputLayout[] layouts = {
                txtKodePu, txtNamaUsaha, txtNamaPemilik, txtNamaMerk, txtNoTelepon,
                txtPirt, txtBpom, txtHalal, txtSni, txtJalan, txtRt, txtKecamatan, txtKabupaten
        };
        boolean isValid = true;
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].isEmpty()) {
                layouts[i].setError(REQUIRED);
                isValid = false;
            } else {
                layouts[i].setError(null);
            }
        }
        return isValid;
    }

    private void showDialogNoInput() {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
        new MaterialStyledDialog.Builder(this)
                .setTitle("Oops...")
                .setDescription("Masukkan data Anda dengan benar. Pastikan tidak ada data yang kosong.")
                .setPositiveText("OK")
                .setHeaderDrawable(R.drawable.unavailable)
                .setCancelable(true)
                .onPositive((dialog, which) -> {})
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
    
    @Override
    protected void onStop() {
        super.onStop();
        if (myProductsListener != null) {
            // Gunakan referensi yang sama dengan yang digunakan untuk menambahkan listener
            Query myProductsQuery = productsRef.orderByChild("penjualId").equalTo(fAuth.getCurrentUser().getUid());
            myProductsQuery.removeEventListener(myProductsListener);
            Log.d(TAG, "Listener produk saya telah dihapus.");
        }
    }
}
