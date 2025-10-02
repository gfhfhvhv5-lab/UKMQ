package com.toharifqi.um.ukmq;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
// import androidx.core.content.ContextCompat; // Tidak lagi dibutuhkan secara langsung di sini

import android.app.ProgressDialog;
// import android.content.Intent; // Tidak lagi dibutuhkan
// import android.net.Uri; // Tidak lagi dibutuhkan
import android.os.Bundle;
// import android.provider.MediaStore; // Tidak lagi dibutuhkan
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
// import android.widget.ImageView; // Tidak lagi dibutuhkan

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

// import com.google.android.gms.tasks.Continuation; // Tidak lagi dibutuhkan
// import com.google.android.gms.tasks.OnCompleteListener; // Sebagian tidak lagi dibutuhkan
// import com.google.android.gms.tasks.Task; // Sebagian tidak lagi dibutuhkan
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
// import com.google.firebase.storage.FirebaseStorage; // Tidak lagi dibutuhkan
// import com.google.firebase.storage.StorageReference; // Tidak lagi dibutuhkan
// import com.google.firebase.storage.StorageTask; // Tidak lagi dibutuhkan
// import com.google.firebase.storage.UploadTask; // Tidak lagi dibutuhkan
import com.toharifqi.um.ukmq.helpers.Config;
import com.toharifqi.um.ukmq.model.ProjectModel;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

import es.dmoral.toasty.Toasty;

public class AddProject extends AppCompatActivity {

    Toolbar mToolbar;

    // private static final String TAG = "AddProjectActivity"; 
    private static final String REQUIRED = "Mohon masukkan data dengan benar.";
    private DatabaseReference mDatabaseReference;
    // private StorageReference storageReference; // Tidak lagi dibutuhkan
    private FirebaseAuth fAuth;

    private TextInputLayout textProjectName, textProjectPrice, textProjectReturn, textProjectDesc;

    // private ImageView projectPic; // Tidak lagi dibutuhkan
    // private Uri projectPicUri; // Tidak lagi dibutuhkan

    Button addProjectBtn;
    public ProgressDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_project);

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

        textProjectName = findViewById(R.id.project_name);
        textProjectPrice = findViewById(R.id.project_price);
        textProjectReturn = findViewById(R.id.project_return);
        textProjectDesc = findViewById(R.id.project_desc);

        // projectPic = findViewById(R.id.project_image); // Tidak lagi dibutuhkan
        // projectPic.setOnClickListener(v -> captureImage()); // Tidak lagi dibutuhkan

        addProjectBtn = findViewById(R.id.add_project);
        addProjectBtn.setOnClickListener(v -> submitPost());
    }

    private void setEditingEnabled(boolean enabled) {
        addProjectBtn.setVisibility(enabled ? View.VISIBLE : View.GONE);
    }

    private void showDialogNoInput() {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle("Oops...")
                .setMessage("Masukkan data project Anda dengan benar. Pastikan tidak ada data yang kosong.")
                .setPositiveButton("OK", (dialogInterface, which) -> {
                    dialogInterface.dismiss();
                })
                .setCancelable(true)
                .show();
    }

    private void submitPost() {
        final String projectName = Objects.requireNonNull(textProjectName.getEditText()).getText().toString().trim();
        final String projectPriceStr = Objects.requireNonNull(textProjectPrice.getEditText()).getText().toString().trim();
        final String projectReturnStr = Objects.requireNonNull(textProjectReturn.getEditText()).getText().toString().trim();
        final String projectDesc = Objects.requireNonNull(textProjectDesc.getEditText()).getText().toString().trim();

        // boolean isNullPhotoUrl = projectPicUri == null; // Tidak lagi dibutuhkan
        int projectPrice;
        int projectReturn;

        if (TextUtils.isEmpty(projectName)) {
            textProjectName.setError(REQUIRED);
            showDialogNoInput();
            return;
        } else {
            textProjectName.setError(null);
        }

        if (TextUtils.isEmpty(projectPriceStr)) {
            textProjectPrice.setError(REQUIRED);
            showDialogNoInput();
            return;
        } else {
            try {
                projectPrice = Integer.parseInt(projectPriceStr);
                if (projectPrice <= 0) throw new NumberFormatException("Harga harus lebih dari 0");
                textProjectPrice.setError(null);
            } catch (NumberFormatException e) {
                textProjectPrice.setError("Harga tidak valid.");
                showDialogNoInput();
                return;
            }
        }

        if (TextUtils.isEmpty(projectReturnStr)) {
            textProjectReturn.setError(REQUIRED);
            showDialogNoInput();
            return;
        } else {
            try {
                projectReturn = Integer.parseInt(projectReturnStr);
                if (projectReturn <= 0) throw new NumberFormatException("Return harus lebih dari 0");
                textProjectReturn.setError(null);
            } catch (NumberFormatException e) {
                textProjectReturn.setError("Persentase return tidak valid.");
                showDialogNoInput();
                return;
            }
        }

        if (TextUtils.isEmpty(projectDesc)) {
            textProjectDesc.setError(REQUIRED);
            showDialogNoInput();
            return;
        } else {
            textProjectDesc.setError(null);
        }

        // Pemeriksaan isNullPhotoUrl dihilangkan
        // if (isNullPhotoUrl) { 
        //     Toasty.error(getApplicationContext(), Config.IMAGE_URL_NULL_MESSAGE, Toasty.LENGTH_SHORT, true).show();
        //     showDialogNoInput();
        //     return;
        // }

        dialog = new ProgressDialog(AddProject.this);
        dialog.setMessage("Menambahkan data project baru. Mohon tunggu ...");
        dialog.setCancelable(false);
        dialog.show();

        setEditingEnabled(false);
        // Panggil writeNewPost tanpa projectPicUri
        writeNewPost(projectName, projectPrice, projectReturn, projectDesc);
    }

    // Ubah parameter writeNewPost untuk tidak menerima Uri projectPicUri
    private void writeNewPost(final String projectName,
                              final int projectPrice, final int projectReturn, final String projectDesc) {
        String charRandom = generateString();
        String projectCodeNoSpaces = projectName.replace(" ", "");
        final String projectId = projectCodeNoSpaces.concat("-").concat(charRandom);
        final String userId = Objects.requireNonNull(fAuth.getCurrentUser()).getUid();

        // Logika unggah gambar ke Firebase Storage dihilangkan
        // String uniqueKey = mDatabaseReference.child("projects").push().getKey(); ... dst

        // Langsung buat ProjectModel dengan URL gambar kosong atau placeholder
        // dan simpan ke Realtime Database
        String photoUrlPlaceholder = ""; // Atau null, tergantung definisi ProjectModel Anda
        String city = Config.userKecamatan + ", " + Config.userKabupaten;
        ProjectModel project = new ProjectModel(photoUrlPlaceholder, projectName, Config.userNamaUsaha, city,
                userId, projectId, projectDesc, projectPrice, projectReturn);

        Map<String, Object> postValues = project.addProject();
        Map<String, Object> childUpdates = new HashMap<>();
        childUpdates.put("/projects/" + projectId, postValues); 

        mDatabaseReference.updateChildren(childUpdates)
            .addOnSuccessListener(aVoid -> {
                if (dialog != null && dialog.isShowing()) dialog.dismiss();
                setEditingEnabled(true);
                Toasty.success(getApplicationContext(), Config.PROJECT_ADD_SUCCESS_MSG, Toasty.LENGTH_SHORT, true).show();
                finish();
            })
            .addOnFailureListener(e -> {
                if (dialog != null && dialog.isShowing()) dialog.dismiss();
                setEditingEnabled(true);
                Toasty.error(getApplicationContext(), "Gagal menyimpan data proyek: " + e.getMessage(), Toasty.LENGTH_LONG, true).show();
            });
    }

    private String generateString() {
        char[] chars = "QWERTYUIOPASDFGHJKLZXCVBNMqwertyuiopasdfghjklzxcvbnm1234567890".toCharArray();
        StringBuilder stringBuilder = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < 5; i++) {
            char c = chars[random.nextInt(chars.length)];
            stringBuilder.append(c);
        }
        return stringBuilder.toString();
    }

    // Metode captureImage() tidak lagi dibutuhkan
    // private void captureImage() { ... }

    // Metode onActivityResult() tidak lagi dibutuhkan
    // @Override
    // protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) { ... }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
