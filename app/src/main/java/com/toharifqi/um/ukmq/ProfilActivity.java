package com.toharifqi.um.ukmq;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.viewpager.widget.ViewPager;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabItem;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.adapter.ProfilTabAdapter;
import com.toharifqi.um.ukmq.helpers.Config;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProfilActivity extends AppCompatActivity {
    FirebaseAuth fAuth;
    DatabaseReference userDb;
    CircleImageView profilPhoto;
    TextView txtEmailUser, txtUserName, txtTipeAkun;

    //tab stuff
    private ViewPager viewPager;
    private TabItem tabProfil, tabProduk, tabProject;
    private ViewPager viewPagerTab;
    private TabLayout tabLayout;
    private ProfilTabAdapter profilTabAdapter;
    private Button editButton;
    private String currentUserType; // Instance variable to store user type

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profil);

        //fab
        final FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        fAuth = FirebaseAuth.getInstance();
        editButton = findViewById(R.id.edit_profile_btn);

        //data from product or project activity
        Bundle extras = getIntent().getExtras();
        String uId;

        if (extras ==  null){
            uId = fAuth.getUid();
        } else {
            uId = extras.getString(Config.USER_ID);
            editButton.setVisibility(View.GONE);
        }

        if (uId == null || uId.isEmpty()) {
            Toast.makeText(this, "User ID tidak ditemukan.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }


        //firebase initialization
        userDb = FirebaseDatabase.getInstance().getReference("users").child(uId);

        //initialization views
        txtUserName = findViewById(R.id.profil_username);
        txtEmailUser = findViewById(R.id.profil_email);
        txtTipeAkun = findViewById(R.id.profil_tipeakun);

        profilPhoto = findViewById(R.id.profil_photo);

        //checking what type of user
        userDb.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (!dataSnapshot.exists()){
                    Toast.makeText(ProfilActivity.this, "Data pengguna tidak ditemukan.", Toast.LENGTH_SHORT).show();
                    return; 
                }
                java.util.function.Function<String, String> getString = (child) -> {
                    Object valueObj = dataSnapshot.child(child).getValue();
                    String value = (valueObj == null) ? null : String.valueOf(valueObj);
                    return value != null ? value : "";
                };
                String tipeUserLocal = getString.apply("tipe_user");
                currentUserType = tipeUserLocal; // Store user type in instance variable
                Config.tipe_user = tipeUserLocal; // Update global Config as well
                
                String emailUser = getString.apply("email");
                String namaPemilik = getString.apply(Config.NAMA_PEMILIK);
                String profilPic = getString.apply(Config.PROFIL_PIC);

                txtUserName.setText(namaPemilik);
                txtEmailUser.setText(emailUser);

                if ("1".equals(tipeUserLocal)){
                    txtTipeAkun.setText("Akun UKM");
                } else if ("2".equals(tipeUserLocal)){
                    txtTipeAkun.setText("Akun Investor");
                } else {
                    txtTipeAkun.setText("Tipe Akun Tidak Diketahui");
                }
                if (!profilPic.isEmpty()){
                    Glide.with(ProfilActivity.this).load(profilPic).into(profilPhoto);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(ProfilActivity.this, "Gagal memuat data pengguna: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        //tabLayout
        tabLayout = (TabLayout) findViewById(R.id.tab_layout);
        tabProfil = (TabItem) findViewById(R.id.tabProfil);
        tabProduk = (TabItem) findViewById(R.id.tabProduk);
        tabProject = (TabItem) findViewById(R.id.tabProject);
        viewPager = findViewById(R.id.viewPagerProfile);

        profilTabAdapter = new ProfilTabAdapter(getSupportFragmentManager(), tabLayout.getTabCount());
        viewPager.setAdapter(profilTabAdapter);

        tabLayout.setOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                viewPager.setCurrentItem(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });

        viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(tabLayout));
    }

    public void toEditProfile (View view){
        // Use the instance variable currentUserType which is set by the listener
        // or fall back to Config.tipe_user if currentUserType is somehow null (though less likely now)
        String userTypeToUse = (currentUserType != null) ? currentUserType : Config.tipe_user;

        if (userTypeToUse == null) {
            Toast.makeText(this, "Tipe pengguna belum termuat. Mohon tunggu dan coba lagi.", Toast.LENGTH_SHORT).show();
            return;
        }

        if ("1".equals(userTypeToUse)){
            startActivity(new Intent(ProfilActivity.this, EditUkmActivity.class));
        } else if ("2".equals(userTypeToUse)) {
            startActivity(new Intent(ProfilActivity.this, EditInvestorActivity.class));
        } else {
            Toast.makeText(this, "Tipe pengguna tidak dikenal: " + userTypeToUse, Toast.LENGTH_SHORT).show();
        }
    }
}
