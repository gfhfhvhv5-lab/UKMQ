package com.toharifqi.um.ukmq;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
// import androidx.core.content.ContextCompat; // Tidak digunakan lagi

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
// import android.widget.ImageView; // Tidak digunakan lagi

// import com.afollestad.materialdialogs.DialogAction; // Tidak digunakan lagi
import com.github.javiersantos.materialstyleddialogs.MaterialStyledDialog;
// import com.google.android.gms.tasks.Continuation; // Tidak digunakan lagi
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
// import com.google.firebase.storage.FirebaseStorage; // Tidak digunakan lagi
// import com.google.firebase.storage.StorageReference; // Tidak digunakan lagi
// import com.google.firebase.storage.StorageTask; // Tidak digunakan lagi
// import com.google.firebase.storage.UploadTask; // Tidak digunakan lagi
import com.toharifqi.um.ukmq.helpers.Config;

import es.dmoral.toasty.Toasty;

public class EditInvestorActivity extends AppCompatActivity {
    Toolbar mToolbar;

    private static final String TAG = "EditInvestorActivity";
    private static final String REQUIRED = "Mohon masukkan data dengan benar.";
    private DatabaseReference mDatabaseReference, userDb;
    // private StorageReference storageReference; // Tidak digunakan lagi

    TextInputLayout txtNamaLengkap, txtNoTelepon, txtJalan, txtRtRw, txtKecamatan,
    txtKabupaten;

    // private ImageView profilPic; // Dihilangkan
    // private Uri profilPicUri; // Dihilangkan

    Button editProfilBtn;
    public ProgressDialog dialog;
    FirebaseAuth fAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_investor);

        mToolbar = findViewById(R.id.toolbar);
        setSupportActionBar(mToolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.close);
        }

        mDatabaseReference = FirebaseDatabase.getInstance().getReference();
        fAuth = FirebaseAuth.getInstance();
        if (fAuth.getCurrentUser() != null) {
            userDb = FirebaseDatabase.getInstance().getReference("users").child(fAuth.getCurrentUser().getUid());
        }

        txtNamaLengkap = findViewById(R.id.text_namalengkap);
        txtNoTelepon = findViewById(R.id.text_teleponinvest);
        txtJalan = findViewById(R.id.text_jalan);
        txtRtRw = findViewById(R.id.text_rtrw);
        txtKecamatan = findViewById(R.id.text_kecamatan);
        txtKabupaten = findViewById(R.id.text_kabupaten);
        
        // profilPic = findViewById(R.id.profil_image); // Dihilangkan
        // if (profilPic != null) { // Tambahkan null check jika ID masih ada di layout lain suatu saat
        //    profilPic.setOnClickListener(v -> captureImage()); // Dihilangkan
        // }
        
        editProfilBtn = findViewById(R.id.edit_profil_btn);
        if (editProfilBtn != null) {
            editProfilBtn.setOnClickListener(v -> submitPost());
        }
    }

    private void setEditingEnabled(boolean enabled) {
        if (editProfilBtn != null) {
            editProfilBtn.setVisibility(enabled ? View.VISIBLE : View.GONE);
        }
    }

    private void submitPost() {
        String namaLengkap = "";
        if (txtNamaLengkap != null && txtNamaLengkap.getEditText() != null) {
            namaLengkap = txtNamaLengkap.getEditText().getText().toString().trim();
        }
        String noTelepon = "";
        if (txtNoTelepon != null && txtNoTelepon.getEditText() != null) {
            noTelepon = txtNoTelepon.getEditText().getText().toString().trim();
        }
        String jalan = "";
        if (txtJalan != null && txtJalan.getEditText() != null) {
            jalan = txtJalan.getEditText().getText().toString().trim();
        }
        String rtRw = "";
        if (txtRtRw != null && txtRtRw.getEditText() != null) {
            rtRw = txtRtRw.getEditText().getText().toString().trim();
        }
        String kecamatan = "";
        if (txtKecamatan != null && txtKecamatan.getEditText() != null) {
            kecamatan = txtKecamatan.getEditText().getText().toString().trim();
        }
        String kabupaten = "";
        if (txtKabupaten != null && txtKabupaten.getEditText() != null) {
            kabupaten = txtKabupaten.getEditText().getText().toString().trim();
        }

        // boolean isNullPhotoUrl = profilPicUri == null; // Dihilangkan

        if (namaLengkap.isEmpty()){
            if (txtNamaLengkap != null) txtNamaLengkap.setError(REQUIRED);
            showDialogNoInput();            
            return;
        } else {
            if (txtNamaLengkap != null) txtNamaLengkap.setError(null);
        }
        
        if (noTelepon.isEmpty()){
            if (txtNoTelepon != null) txtNoTelepon.setError(REQUIRED);
            showDialogNoInput();
            return;
        } else {
            if (txtNoTelepon != null) txtNoTelepon.setError(null);
        }

        if (jalan.isEmpty()){
            if (txtJalan != null) txtJalan.setError(REQUIRED);
            showDialogNoInput();
            return;
        } else {
            if (txtJalan != null) txtJalan.setError(null);
        }

        if (rtRw.isEmpty()){
            if (txtRtRw != null) txtRtRw.setError(REQUIRED);
            showDialogNoInput();
            return;
        } else {
            if (txtRtRw != null) txtRtRw.setError(null);
        }

        if (kecamatan.isEmpty()){
            if (txtKecamatan != null) txtKecamatan.setError(REQUIRED);
            showDialogNoInput();
            return;
        } else {
            if (txtKecamatan != null) txtKecamatan.setError(null);
        }

        if (kabupaten.isEmpty()){
            if (txtKabupaten != null) txtKabupaten.setError(REQUIRED);
            showDialogNoInput();
            return;
        } else {
            if (txtKabupaten != null) txtKabupaten.setError(null);
        }
        
        // Pengecekan foto dihilangkan
        // if (isNullPhotoUrl){
        //    Toasty.error(getApplicationContext(), Config.IMAGE_URL_NULL_MESSAGE, Toasty.LENGTH_SHORT, true).show();
        //    showDialogNoInput();
        //    return;
        // }
        
        dialog = ProgressDialog.show(EditInvestorActivity.this, "",
        "Mengubah data profil. Mohon tunggu ...", true); // Pesan disesuaikan
        setEditingEnabled(false);
        // Memanggil writeNewPost TANPA profilPicUri
        writeNewPost(namaLengkap, noTelepon, jalan, rtRw, kecamatan, kabupaten);
    }

    // Metode writeNewPost disesuaikan TANPA parameter dan logika foto profil
    private void writeNewPost(final String namaLengkap, final String noTelepon, final String jalan,
                              final String rtRw, final String kecamatan, final String kabupaten) {
        if (fAuth.getCurrentUser() == null) {
            Toasty.error(getApplicationContext(), "User tidak terautentikasi.", Toasty.LENGTH_SHORT, true).show();
            if (dialog != null && dialog.isShowing()) dialog.dismiss();
            setEditingEnabled(true);
            return;
        }

        // Logika upload foto ke Firebase Storage DIHILANGKAN
        // storageReference = FirebaseStorage.getInstance().getReference().child("profil/").child(fAuth.getCurrentUser().getUid()).child(Config.STORAGE_PATH + profilPicUri.getLastPathSegment());
        // StorageTask<UploadTask.TaskSnapshot> storageTask = storageReference.putFile(profilPicUri);
        // Task<Uri> uriTask = storageTask.continueWithTask((Continuation<UploadTask.TaskSnapshot, Task<Uri>>) taskSnapshot -> {
        //     if (!taskSnapshot.isSuccessful()) {
        //         throw taskSnapshot.getException();
        //     }
        //     return storageReference.getDownloadUrl();
        // }).addOnCompleteListener(new OnCompleteListener<Uri>() {
        //     @Override
        //     public void onComplete(@NonNull Task<Uri> task) {
        //         if (dialog != null && dialog.isShowing()) dialog.dismiss();
        //         setEditingEnabled(true);
        //         if(task.isSuccessful()){
        //             Uri downloadUri = task.getResult();
        //             if (downloadUri == null) {
        //                 Toasty.error(getApplicationContext(), "Gagal mendapatkan URL gambar profil.", Toasty.LENGTH_SHORT, true).show();
        //                 return;
        //             }

        //             if (userDb != null) {
        //                 userDb.child(Config.USER_NAME).setValue(namaLengkap);
        //                 userDb.child(Config.NAMA_PEMILIK).setValue(namaLengkap);
        //                 userDb.child(Config.NO_TELEPON).setValue(noTelepon);
        //                 userDb.child(Config.JALAN).setValue(jalan);
        //                 userDb.child(Config.RT_RW).setValue(rtRw);
        //                 userDb.child(Config.KECAMATAN).setValue(kecamatan);
        //                 userDb.child(Config.KABUPATEN).setValue(kabupaten);
        //                 userDb.child(Config.PROFIL_PIC).setValue(downloadUri.toString()); // Baris ini juga dihilangkan
        //                 Toasty.success(getApplicationContext(), Config.PROFIL_EDIT_SUCCESS_MSG, Toasty.LENGTH_SHORT, true).show();
        //                 finish();
        //             } else {
        //                 Toasty.error(getApplicationContext(), "Referensi database user tidak ditemukan.", Toasty.LENGTH_SHORT, true).show();
        //             }
        //         } else {
        //             Toasty.error(getApplicationContext(), "Gagal mengunggah gambar profil: " + task.getException().getMessage(), Toasty.LENGTH_LONG, true).show();
        //         }
        //     }
        // });

        // Langsung update database tanpa foto
        if (userDb != null) {
            userDb.child(Config.USER_NAME).setValue(namaLengkap);
            userDb.child(Config.NAMA_PEMILIK).setValue(namaLengkap); // Asumsi NAMA_PEMILIK juga diisi namaLengkap untuk investor
            userDb.child(Config.NO_TELEPON).setValue(noTelepon);
            userDb.child(Config.JALAN).setValue(jalan);
            userDb.child(Config.RT_RW).setValue(rtRw);
            userDb.child(Config.KECAMATAN).setValue(kecamatan);
            userDb.child(Config.KABUPATEN).setValue(kabupaten);
            // userDb.child(Config.PROFIL_PIC).setValue(...); // TIDAK ADA UPDATE FOTO PROFIL
            
            // Tambahkan listener untuk mengetahui sukses atau gagalnya update data
            userDb.updateChildren(null).addOnCompleteListener(new OnCompleteListener<Void>() {
                @Override
                public void onComplete(@NonNull Task<Void> task) {
                    if (dialog != null && dialog.isShowing()) dialog.dismiss();
                    setEditingEnabled(true);
                    if (task.isSuccessful()) {
                        Toasty.success(getApplicationContext(), Config.PROFIL_EDIT_SUCCESS_MSG, Toasty.LENGTH_SHORT, true).show();
                        finish();
                    } else {
                        Toasty.error(getApplicationContext(), "Gagal memperbarui data profil: " + (task.getException() != null ? task.getException().getMessage() : "Unknown error"), Toasty.LENGTH_LONG, true).show();
                    }
                }
            });
        } else {
            Toasty.error(getApplicationContext(), "Referensi database user tidak ditemukan.", Toasty.LENGTH_SHORT, true).show();
            if (dialog != null && dialog.isShowing()) dialog.dismiss();
            setEditingEnabled(true);
        }
    }

    // Metode captureImage() dihilangkan/dikomentari
    // private void captureImage() {
    //     Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
    //     intent.setType("image/*");
    //     startActivityForResult(intent, Config.PHOTO_REQUEST_CODE);
    // }

    // Metode onActivityResult() dihilangkan/dikomentari
    // @Override
    // protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
    //     super.onActivityResult(requestCode, resultCode, data);
    //     if (requestCode == Config.PHOTO_REQUEST_CODE && resultCode == RESULT_OK && data != null && data.getData() != null){
    //         profilPicUri = data.getData();
    //         if (profilPic != null) { // Tambahkan null check
    //            profilPic.setImageURI(profilPicUri);
    //         }
    //     }
    // }

    private void showDialogNoInput() {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
        new MaterialStyledDialog.Builder(this)
                .setTitle("Oops...")
                .setDescription("Masukkan data Anda dengan benar. Pastikan tidak ada data yang kosong.")
                .setPositiveText("OK")
                .setHeaderColor(R.color.colorPrimary)
                .setCancelable(true)
                .setScrollable(true)
                .onPositive((dialog, which) -> {
                }).show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
