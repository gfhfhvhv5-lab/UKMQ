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
            // Handle error: user not logged in and no ID passed.
            // You might want to finish the activity or show an error message.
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
                    return; // a wise man once said, "do nothing"
                }
                // Helper to get string value or empty string if null
                java.util.function.Function<String, String> getString = (child) -> {
                    Object valueObj = dataSnapshot.child(child).getValue();
                    String value = (valueObj == null) ? null : String.valueOf(valueObj);
                    return value != null ? value : "";
                };
                String tipeUser = getString.apply("tipe_user");
                String emailUser = getString.apply("email");
                String namaPemilik = getString.apply(Config.NAMA_PEMILIK);
                String profilPic = getString.apply(Config.PROFIL_PIC);

                txtUserName.setText(namaPemilik);
                txtEmailUser.setText(emailUser);

                if (tipeUser.equals("1")){
                    txtTipeAkun.setText("Akun UKM");
                }else {
                    txtTipeAkun.setText("Akun Investor");
                }
                if (!profilPic.isEmpty()){
                    Glide.with(ProfilActivity.this).load(profilPic).into(profilPhoto);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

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
                if (tab.getPosition() == 0) {
                    profilTabAdapter.notifyDataSetChanged();
                }else if (tab.getPosition() == 1) {
                    profilTabAdapter.notifyDataSetChanged();
                }else if (tab.getPosition() == 2) {
                    profilTabAdapter.notifyDataSetChanged();
                }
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

        if (Config.tipe_user.equals("1")){
            startActivity(new Intent(ProfilActivity.this, EditUkmActivity.class));
        }else {
            startActivity(new Intent(ProfilActivity.this, EditInvestorActivity.class));
        }
    }
}
