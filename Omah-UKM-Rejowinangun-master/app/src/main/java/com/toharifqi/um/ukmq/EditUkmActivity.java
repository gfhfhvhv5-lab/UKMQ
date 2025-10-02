package com.toharifqi.um.ukmq;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import com.github.javiersantos.materialstyleddialogs.MaterialStyledDialog;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageException;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.toharifqi.um.ukmq.helpers.Config;

import java.util.Objects;
import java.util.UUID;

import es.dmoral.toasty.Toasty;

public class EditUkmActivity extends AppCompatActivity {
    Toolbar mToolbar;

    private static final String TAG = "EditUkmActivity";
    private static final String REQUIRED = "Mohon masukkan data dengan benar.";
    private DatabaseReference userDb;

    TextInputLayout txtKodePu, txtNamaUsaha, txtNamaPemilik, txtNamaMerk, txtNoTelepon,
            txtPirt, txtBpom, txtHalal, txtSni, txtJalan, txtRt, txtKecamatan, txtKabupaten;

    private ImageView profilPic;
    private Uri profilPicUri;

    Button editProfilBtn;
    public ProgressDialog dialog;
    FirebaseAuth fAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_ukm);

        // Action Bar
        mToolbar = findViewById(R.id.toolbar);
        setSupportActionBar(mToolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.close);
        }

        fAuth = FirebaseAuth.getInstance();
        userDb = FirebaseDatabase.getInstance().getReference("users").child(Objects.requireNonNull(fAuth.getCurrentUser()).getUid());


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

        profilPic = findViewById(R.id.profil_image);
        profilPic.setOnClickListener(v -> captureImage());

        editProfilBtn = findViewById(R.id.edit_profil);
        editProfilBtn.setOnClickListener(v -> submitPost());

    }

    private void setEditingEnabled(boolean enabled) {
        editProfilBtn.setVisibility(enabled ? View.VISIBLE : View.GONE);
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


    private void submitPost() {
        dialog = ProgressDialog.show(EditUkmActivity.this, "",
                "Mengubah data profil UKM anda. Mohon tunggu ...", true);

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

        if (profilPicUri == null) {
            showDialogNoInput();
            Toasty.error(getApplicationContext(), "Mohon pilih gambar profil.", Toasty.LENGTH_SHORT, true).show();
            return;
        }

        setEditingEnabled(false);
        writeNewPost(kodePu, namaUsaha, namaPemilik, namaMerk, noTelepon, kodePirt, kodeBpom,
                kodeHalal, kodeSni, jalan, rtRw, kecamatan, kabupaten, profilPicUri);
    }

    private void writeNewPost(final String kodePu, final String namaUsaha,
                              final String namaPemilik, final String namaMerk, final String noTelepon,
                              final String kodePirt, final String kodeBpom, final String kodeHalal,
                              final String kodeSni, final String jalan, final String rtRw, final String kecamatan,
                              final String kabupaten, Uri profilPicUri) {

        String filename = UUID.randomUUID().toString();
        final StorageReference fileReference = FirebaseStorage.getInstance().getReference()
                .child("profil")
                .child(Objects.requireNonNull(fAuth.getCurrentUser()).getUid())
                .child(filename);

        UploadTask uploadTask = fileReference.putFile(profilPicUri);
        uploadTask.addOnSuccessListener(taskSnapshot -> fileReference.getDownloadUrl().addOnSuccessListener(downloadUri -> {
            // Got the download URL, now update the database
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
            userDb.child(Config.KABUPATEN).setValue(kabupaten);
            userDb.child(Config.PROFIL_PIC).setValue(downloadUri.toString()).addOnCompleteListener(task -> {
                dialog.dismiss();
                if (task.isSuccessful()) {
                    Toasty.success(getApplicationContext(), Config.PROFIL_EDIT_SUCCESS_MSG, Toasty.LENGTH_SHORT, true).show();
                    finish();
                } else {
                    handleFailure(task.getException());
                }
            });
        }).addOnFailureListener(this::handleFailure)).addOnFailureListener(this::handleFailure);
    }

    private void handleFailure(Exception e) {
        dialog.dismiss();
        setEditingEnabled(true);
        // Provide a more user-friendly message for common issues
        if (e instanceof StorageException) {
            int errorCode = ((StorageException) e).getErrorCode();
            if (errorCode == StorageException.ERROR_OBJECT_NOT_FOUND ||
                    errorCode == StorageException.ERROR_BUCKET_NOT_FOUND) {
                Toasty.error(getApplicationContext(), "Gagal mengunggah gambar: Lokasi penyimpanan tidak ditemukan.", Toasty.LENGTH_LONG, true).show();
            } else if (errorCode == StorageException.ERROR_PROJECT_NOT_FOUND) {
                Toasty.error(getApplicationContext(), "Gagal mengunggah gambar: Proyek Firebase tidak ditemukan.", Toasty.LENGTH_LONG, true).show();
            } else if (errorCode == StorageException.ERROR_QUOTA_EXCEEDED) {
                Toasty.error(getApplicationContext(), "Gagal mengunggah gambar: Kuota penyimpanan penuh.", Toasty.LENGTH_LONG, true).show();
            } else if (errorCode == StorageException.ERROR_NOT_AUTHENTICATED ||
                    errorCode == StorageException.ERROR_NOT_AUTHORIZED) {
                Toasty.error(getApplicationContext(), "Gagal mengunggah gambar: Anda tidak memiliki izin.", Toasty.LENGTH_LONG, true).show();
            } else {
                Toasty.error(getApplicationContext(), "Gagal menyimpan data: " + e.getMessage(), Toasty.LENGTH_LONG, true).show();
            }
        } else {
            Toasty.error(getApplicationContext(), "Gagal menyimpan data: " + e.getMessage(), Toasty.LENGTH_LONG, true).show();
        }
        Log.e(TAG, "Firebase operation failed", e);
    }

    private void captureImage() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(intent, Config.PHOTO_REQUEST_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Config.PHOTO_REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            profilPicUri = data.getData();
            profilPic.setImageURI(profilPicUri);
        }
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
                .onPositive((dialog, which) -> {
                })
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}