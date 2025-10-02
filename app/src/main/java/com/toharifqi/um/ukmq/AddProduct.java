package com.toharifqi.um.ukmq;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.app.ProgressDialog;
import android.content.Intent; // Akan dikomentari jika tidak ada lagi penggunaan setelah hapus captureImage
import android.net.Uri; // Akan dikomentari
import android.os.Bundle;
import android.provider.MediaStore; // Akan dikomentari
import android.util.Log; // Ditambahkan impor ini
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageView; // Akan dikomentari
import android.widget.Spinner;
import android.widget.Toast;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.github.javiersantos.materialstyleddialogs.MaterialStyledDialog;
// import com.google.android.gms.tasks.Continuation; // Akan dikomentari
// import com.google.android.gms.tasks.OnCompleteListener; // Akan dikomentari
// import com.google.android.gms.tasks.Task; // Akan dikomentari
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
// import com.google.firebase.storage.FirebaseStorage; // Akan dikomentari
// import com.google.firebase.storage.StorageReference; // Akan dikomentari
// import com.google.firebase.storage.StorageTask; // Akan dikomentari
// import com.google.firebase.storage.UploadTask; // Akan dikomentari
import com.toharifqi.um.ukmq.helpers.Config;
import com.toharifqi.um.ukmq.model.ProductModel;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import es.dmoral.toasty.Toasty;

public class AddProduct extends AppCompatActivity implements AdapterView.OnItemSelectedListener {

    Toolbar mToolbar;

    private static final String REQUIRED = "Mohon masukkan data dengan benar.";
    private DatabaseReference mDatabaseReference;
    // private StorageReference storageReference; // Dikomentari
    private FirebaseAuth fAuth;
    private String productCat;
    private Spinner categorySpinner;

    private TextInputLayout txtProductName, txtProductDesc, txtProductPrice, txtProductStock;

    // private ImageView productPic; // Dikomentari
    // private Uri productPicUri; // Dikomentari

    Button addProductBtn;
    public ProgressDialog dialog;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        mToolbar = findViewById(R.id.toolbar);
        setSupportActionBar(mToolbar);

        mDatabaseReference = FirebaseDatabase.getInstance().getReference();

        categorySpinner = findViewById(R.id.spinner_category);
        categorySpinner.setOnItemSelectedListener(this);
        txtProductName = findViewById(R.id.product_name);
        txtProductDesc = findViewById(R.id.product_desc);
        txtProductPrice = findViewById(R.id.product_price);
        txtProductStock = findViewById(R.id.product_stock);

        // productPic = findViewById(R.id.product_image); // Dikomentari
        // productPic.setOnClickListener(new View.OnClickListener() { // Dikomentari
        //     @Override
        //     public void onClick(View v) {
        //         captureImage();
        //     }
        // });

        addProductBtn = findViewById(R.id.add_product);

        if (getSupportActionBar() != null) { // Pemeriksaan null ditambahkan
            getSupportActionBar().setDisplayShowTitleEnabled(false);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.close);
        }

        addProductBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitPost();
            }
        });
        // mDatabaseReference = FirebaseDatabase.getInstance().getReference(); // Sudah diinisialisasi di atas
        fAuth = FirebaseAuth.getInstance();
    }

    private void setEditingEnabled(boolean enabled) {
        if (enabled) {
            addProductBtn.setVisibility(View.VISIBLE);
        } else {
            addProductBtn.setVisibility(View.GONE);
        }
    }

    private void submitPost() {
        dialog = ProgressDialog.show(AddProduct.this, "",
                "Menambahkan data produk baru. Mohon tunggu ...", true);

        final String productName = txtProductName.getEditText().getText().toString().trim();
        final String productDesc = txtProductDesc.getEditText().getText().toString().trim();
        
        int priceInput = 0;
        if (txtProductPrice.getEditText().getText().toString().isEmpty()){
            txtProductPrice.setError("Harga tidak boleh kosong.");
            dialog.dismiss();
            return;
        }
        try {
            priceInput = Integer.parseInt(txtProductPrice.getEditText().getText().toString());
        } catch (NumberFormatException e) {
            txtProductPrice.setError("Masukkan harga yang valid.");
            dialog.dismiss();
            return;
        }
        final int productPrice = priceInput;

        int stockInput = 0;
        if (txtProductStock.getEditText().getText().toString().isEmpty()){
            txtProductStock.setError("Stok tidak boleh kosong.");
            dialog.dismiss();
            return;
        }
        try {
            stockInput = Integer.parseInt(txtProductStock.getEditText().getText().toString());
        } catch (NumberFormatException e) {
            txtProductStock.setError("Masukkan stok yang valid.");
            dialog.dismiss();
            return;
        }
        final int productStock = stockInput;

        // boolean isNullPhotoUrl = productPicUri == null; // Dikomentari

        if (productName.isEmpty()){
            txtProductName.setError(REQUIRED);
            showDialogNoInput(); // Panggil setelah set error agar dialog muncul dengan info
        }else if (productCat == null || productCat.equals("-") || productCat.equals(getString(R.string.prompt_kategori))){
            // Perlu cara untuk memberitahu user memilih kategori, misal Toast atau error di Spinner
            Toast.makeText(this, "Pilih kategori produk.", Toast.LENGTH_SHORT).show();
            showDialogNoInput(); 
        }else if (productPrice <= 0){ // Harga sebaiknya lebih dari 0
            txtProductPrice.setError("Harga harus lebih dari 0.");
            showDialogNoInput();
        }else if (productStock < 0){ // Stok tidak boleh negatif
            txtProductStock.setError("Stok tidak boleh negatif.");
            showDialogNoInput();
        }else if (productDesc.isEmpty()){
            txtProductDesc.setError(REQUIRED);
            showDialogNoInput();
        // }else if(isNullPhotoUrl){ // Dikomentari
        //     showDialogNoInput();
        //     Toasty.error(getApplicationContext(), Config.IMAGE_URL_NULL_MESSAGE, Toasty.LENGTH_SHORT, true).show();
        }else{
            setEditingEnabled(false);
            writeNewPost(productName, productDesc, productCat, productPrice, productStock);
        }
    }

    private void writeNewPost(final String productName, final String productDesc, final String productCat,
                              final int productPrice, final int productStock) { // Uri productPicUri dihapus

        String charRandom = generateString();
        String productCodeNospaces = productName.replace(" ", "");
        final String productId = productCodeNospaces.concat("-" + charRandom).toLowerCase(); // ID produk sebaiknya lowercase
        final String productIdUser = fAuth.getCurrentUser().getUid();

        // final String uniqueKey = mDatabaseReference.push().getKey(); // Tidak digunakan untuk path produk
        // storageReference = FirebaseStorage.getInstance().getReference().child("product/"+uniqueKey).child(Config.STORAGE_PATH + productPicUri.getLastPathSegment()); // Dikomentari
        // StorageTask storageTask = storageReference.putFile(productPicUri); // Dikomentari
        // Task<Uri> uriTask=storageTask.continueWithTask(new Continuation<UploadTask.TaskSnapshot, Task<Uri>>() { // Dikomentari
        //     @Override
        //     public Task<Uri> then(@NonNull Task<UploadTask.TaskSnapshot> taskSnapshot) throws Exception {
        //         if(!taskSnapshot.isSuccessful()){
        //             throw taskSnapshot.getException();
        //         }
        //         return storageReference.getDownloadUrl();
        //     }
        // }).addOnCompleteListener(new OnCompleteListener<Uri>() { // Dikomentari
        //     @Override
        //     public void onComplete(@NonNull Task<Uri> task) {
        //         if(task.isSuccessful()){
        //             Uri downloadURi=task.getResult(); // Variabel ini tidak ada lagi
                    String imageUrl = ""; // Set imageUrl ke string kosong atau null

                    ProductModel product = new ProductModel(productId, productName, (long)productPrice, imageUrl, productStock, productDesc, productCat, productIdUser);

                    Map<String, Object> postValues = new HashMap<>();
                    postValues.put("productId", product.getProductId());
                    postValues.put("namaProduk", product.getNamaProduk());
                    postValues.put("harga", product.getHarga());
                    postValues.put("imageUrl", product.getImageUrl()); // Akan menyimpan string kosong
                    postValues.put("stok", product.getStok());
                    postValues.put("deskripsi", product.getDeskripsi());
                    postValues.put("kategori", product.getKategori());
                    postValues.put("penjualId", product.getPenjualId());
                    postValues.put("timestamp", System.currentTimeMillis()); // Tambahkan timestamp jika perlu


                    Map<String, Object> childUpdates = new HashMap<>();
                    childUpdates.put("/products/" + productId, postValues);

                    mDatabaseReference.updateChildren(childUpdates).addOnCompleteListener(taskDb -> {
                        dialog.dismiss();
                        setEditingEnabled(true);
                        if (taskDb.isSuccessful()) {
                            Toasty.success(getApplicationContext(), Config.BOOK_ADD_SUCCESS_MSG, Toasty.LENGTH_SHORT, true).show();
                            finish();
                        } else {
                            Toasty.error(getApplicationContext(), "Gagal menyimpan produk. Coba lagi.", Toasty.LENGTH_SHORT, true).show();
                            Log.e("AddProduct", "Failed to save product", taskDb.getException());
                        }
                    });

        //         } else {
        //             // Handle upload failure
        //             Toasty.error(getApplicationContext(), "Gagal mengunggah gambar. Coba lagi.", Toasty.LENGTH_SHORT, true).show();
        //             setEditingEnabled(true); // Aktifkan tombol lagi jika gagal
        //             dialog.dismiss();
        //         }
        //         // finish(); // Pindahkan finish ke dalam onComplete dari updateChildren
        //     }
        // });
    }

    private String generateString() {
        char[] chars = "QWERTYUIOPASDFGHJKLZXCVBNMqwertyuiopasdfghjklzxcvbnm1234567890".toCharArray();
        StringBuilder stringBuilder = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i< 5; i++){
            char c = chars[random.nextInt(chars.length)];
            stringBuilder.append(c);
        } return stringBuilder.toString().toLowerCase(); // sebaiknya ID juga lowercase
    }

    /* // Dikomentari
    private void captureImage() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(intent, Config.PHOTO_REQUEST_CODE);
    }
    */

    /* // Dikomentari
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode== Config.PHOTO_REQUEST_CODE && resultCode==RESULT_OK && data!=null){
            productPicUri=data.getData();
            productPic.setImageURI(productPicUri);
        }
    }
    */

    private void showDialogNoInput() {
        if (dialog != null && dialog.isShowing()) { // Pastikan dialog ada dan tampil sebelum dismiss
            dialog.dismiss();
        }
        new MaterialStyledDialog.Builder(this)
                .setTitle("Oops...")
                .setDescription("Masukkan data produk Anda dengan benar. Pastikan tidak ada data yang kosong dan kategori telah dipilih.")
                .setPositiveText("OK")
                .setHeaderDrawable(R.drawable.unavailable)
                .setCancelable(true)
                // .setScrollable(true) // Sudah default jika konten panjang
                .onPositive(new MaterialDialog.SingleButtonCallback() {
                    @Override
                    public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
                        // Tidak perlu aksi khusus di sini, dialog akan menutup sendiri
                    }
                }).show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
        if (position == 0) { // Asumsi item pertama adalah prompt seperti "-Pilih Kategori-"
            productCat = null; // Atau set ke nilai yang menandakan tidak valid
        } else {
            productCat = parent.getSelectedItem().toString();
        }
    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {
        productCat = null; // Atau set ke nilai yang menandakan tidak valid
    }
}
