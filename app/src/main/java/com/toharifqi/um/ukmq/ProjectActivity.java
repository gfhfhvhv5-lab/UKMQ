package com.toharifqi.um.ukmq;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button; // Import Button
import android.widget.TextView;
import android.widget.Toast; // Import Toast

import com.bumptech.glide.Glide;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.helpers.Config;
import com.toharifqi.um.ukmq.model.ProjectModel; 

import java.text.NumberFormat;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProjectActivity extends AppCompatActivity { 
    ProjectModel productModel; 
    private DatabaseReference userDb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project); 

        final FloatingActionButton fab = findViewById(R.id.fab_back_button); 
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        TextView productSellerCity = findViewById(R.id.text_seller_city); 
        TextView productDetailDescription = findViewById(R.id.text_product_detail_description); 
        TextView productDetailName = findViewById(R.id.text_product_detail_name); 
        TextView productDetailPrice = findViewById(R.id.text_product_detail_price); 
        TextView productSellerName = findViewById(R.id.text_seller_name); 
        final CircleImageView imageSellerProfile = findViewById(R.id.image_seller_profile); 

        if (getIntent() != null && getIntent().getExtras() != null) {
            productModel = getIntent().getExtras().getParcelable(Config.PROJECT_MODEL);
        } else {
            productModel = null; // Ensure productModel is null if intent or extras are null
        }

        if (productModel != null) {
            String priceString = NumberFormat.getNumberInstance(Locale.GERMAN).format(productModel.getProjectPrice());

            userDb = FirebaseDatabase.getInstance().getReference("users").child(productModel.getProjectUserId());

            productSellerCity.setText(productModel.getProjectCity());
            productDetailDescription.setText(productModel.getProjectDesc());
            productDetailName.setText(productModel.getProjectName());
            productDetailPrice.setText("Rp. "+ priceString);
            
            if (productModel.getProjectCode() != null) {
                productSellerName.setText(productModel.getProjectCode());
            }

            userDb.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    if (dataSnapshot.exists()) {
                        String profilPic = dataSnapshot.child("profilPicture").getValue(String.class);
                        String actualSellerName = dataSnapshot.child("nama").getValue(String.class); 
                        if (actualSellerName != null && !actualSellerName.isEmpty()) { 
                           productSellerName.setText(actualSellerName);
                        } // Else, retain projectCode or a default name

                        if (profilPic != null && !profilPic.equals("")){
                            Glide.with(ProjectActivity.this).load(profilPic).into(imageSellerProfile);
                        } else {
                            imageSellerProfile.setImageResource(R.drawable.profile_placeholder); 
                        }
                    } else {
                         productSellerName.setText("Penjual tidak ditemukan");
                         imageSellerProfile.setImageResource(R.drawable.profile_placeholder);
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    productSellerName.setText("Gagal memuat info penjual");
                    imageSellerProfile.setImageResource(R.drawable.profile_placeholder);
                }
            });
        } else {
            productDetailName.setText("Data proyek tidak ditemukan");
            Toast.makeText(this, "Error: Data proyek tidak ditemukan.", Toast.LENGTH_LONG).show();
            // Optionally, disable buttons or finish activity
            // findViewById(R.id.ID_TOMBOL_INVESTASI_ANDA).setEnabled(false); // Ganti dengan ID tombol yang benar
        }
    }

    public void toCheckOut(View view){
        if (productModel != null) {
            Intent intent = new Intent(ProjectActivity.this, CheckInvestActivity.class);
            
            // Menggunakan konstanta key dari CheckInvestActivity
            intent.putExtra(CheckInvestActivity.EXTRA_PROJECT_ID_KEY, productModel.getProjectCode()); 
            intent.putExtra(CheckInvestActivity.EXTRA_PROJECT_NAME_KEY, productModel.getProjectName());
            intent.putExtra(CheckInvestActivity.EXTRA_PROJECT_TARGET_PRICE_KEY, productModel.getProjectPrice());
            intent.putExtra(CheckInvestActivity.EXTRA_PROJECT_IMAGE_URL_KEY, productModel.getProjectPic());
            intent.putExtra(CheckInvestActivity.EXTRA_PROJECT_SELLER_ID_KEY, productModel.getProjectUserId());
            
            startActivity(intent);
        } else {
            Toast.makeText(this, "Detail proyek tidak tersedia untuk investasi.", Toast.LENGTH_SHORT).show();
        }
    }

    public void toProfil(View view){
        if (productModel != null) {
            Intent intent = new Intent(ProjectActivity.this, ProfilActivity.class); 
            intent.putExtra(Config.USER_ID, productModel.getProjectUserId());
            startActivity(intent);
        } else {
            Toast.makeText(this, "Detail penjual proyek tidak tersedia.", Toast.LENGTH_SHORT).show();
        }
    }
}
