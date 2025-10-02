package com.toharifqi.um.ukmq;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.denzcoskun.imageslider.ImageSlider;
import com.denzcoskun.imageslider.constants.ScaleTypes;
import com.denzcoskun.imageslider.models.SlideModel;
import com.facebook.shimmer.ShimmerFrameLayout; // Import ShimmerFrameLayout
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.helpers.Config;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.TimeZone;

public class HomeActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {
    FirebaseAuth fAuth;
    DatabaseReference userDb, carouselDb;
    Toolbar toolbar;
    ImageView menuIcon, searchIcon, cartIcon;
    CoordinatorLayout contentView;

    String tipeUser;

    //Drawer menu
    DrawerLayout drawerLayout;
    NavigationView navigationView;
    ImageView personLogin;

    //constant
    static final float END_SCALE =  0.7f;

    ImageSlider imageSlider, contentSlider;
    ShimmerFrameLayout shimmerImageSlider, shimmerContentSlider; // Deklarasi ShimmerFrameLayout
    FloatingActionButton fab, fabProduct, fabProject;
    TextView textProduct, textProject;
    private boolean isFabOpen;
    private Animation fabOpenAnim, fabCloseAnim;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        setContentView(R.layout.activity_home);

        toolbar = findViewById(R.id.toolBar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setTitle("UMKMQ");

        CollapsingToolbarLayout collapsingToolbarLayout = (CollapsingToolbarLayout) findViewById(R.id.collapsingToolbar);

        collapsingToolbarLayout.setTitleEnabled(false);

        //calendar stuffs
        TextView txtDate = findViewById(R.id.dateText);
        final TextView txtGreeting = findViewById(R.id.greetingText);

        Date c = Calendar.getInstance().getTime();
        System.out.println("Current time =>" + c);

        @SuppressLint("SimpleDateFormat") SimpleDateFormat df = new SimpleDateFormat("dd MMM yyyy");
        TimeZone tz = TimeZone.getTimeZone("Asia/Jakarta");
        tz.getDisplayName(false, TimeZone.SHORT, Locale.ENGLISH);
        df.setTimeZone(tz);
        String formattedDate = df.format(c);

        //firebase initialization
        fAuth = FirebaseAuth.getInstance();
        carouselDb = FirebaseDatabase.getInstance().getReference("homeCarousel");

        @SuppressLint("SimpleDateFormat") DateFormat dateFormat = new SimpleDateFormat("k");
        final int greeting = Integer.parseInt(String.valueOf(dateFormat.format(c)));


        //drawer menu stuff
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        View headerView = navigationView.getHeaderView(0);
        TextView userEmail = headerView.findViewById(R.id.user_email);
        final TextView authCond = findViewById(R.id.auth_condition);
        final TextView userNameD = headerView.findViewById(R.id.user_name);
        final ImageView profileHeader = headerView.findViewById(R.id.profile_header);
        final LinearLayout profileOverlay = headerView.findViewById(R.id.profile_overlay);
        fab = findViewById(R.id.fab);
        fabProduct = findViewById(R.id .fab_product);
        fabProject = findViewById(R.id.fab_project);
        textProduct = findViewById(R.id.product_text);
        textProject = findViewById(R.id.project_text);
        isFabOpen = false;
        personLogin = findViewById(R.id.profile_login);

        // Toolbar icons
        searchIcon = findViewById(R.id.search_icon);
        cartIcon = findViewById(R.id.cart_icon);

        searchIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HomeActivity.this, SearchActivity.class));
            }
        });

        cartIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HomeActivity.this, CartActivity.class));
            }
        });


        //fab animation
        fabOpenAnim = AnimationUtils.loadAnimation(HomeActivity.this, R.anim.fab_open);
        fabCloseAnim = AnimationUtils.loadAnimation(HomeActivity.this, R.anim.fab_close);



        if (fAuth.getCurrentUser()!=null){
            personLogin.setImageResource(R.drawable.ic_baseline_person_24);
            personLogin.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    startActivity(new Intent(HomeActivity.this, ProfilActivity.class));
                }
            });
            userDb = FirebaseDatabase.getInstance().getReference("users").child(fAuth.getUid());
            userEmail.setText(fAuth.getCurrentUser().getEmail());
            userDb.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    if (!dataSnapshot.exists()) {
                        return;
                    }
                    // Helper to get string value or empty string if null
                    java.util.function.Function<String, String> getString = (child) -> {
                        Object valueObj = dataSnapshot.child(child).getValue();
                        String value = (valueObj == null) ? null : String.valueOf(valueObj);
                        return value != null ? value : "";
                    };

                    //add user data to Config
                    Config.userJalan = getString.apply("profilJalan");
                    Config.userKabupaten = getString.apply("profilKabupaten");
                    Config.userKecamatan = getString.apply("profilKecamatan");
                    Config.userNamaUsaha = getString.apply("namaUsaha");
                    Config.userNamaPemilik = getString.apply("namaPemilik");
                    String profilImageUri = getString.apply("profilPicture");

                    String userName = getString.apply("userName");
                    userNameD.setText(userName);
                    if (!profilImageUri.isEmpty()){
                        Glide.with(HomeActivity.this).load(profilImageUri).into(profileHeader);
                        profileOverlay.setVisibility(View.VISIBLE);
                    }

                    tipeUser = getString.apply("tipe_user");
                    if (greeting > 0 && greeting <= 11) {
                        txtGreeting.setText("Selamat Pagi, " + userName);
                    } else if (greeting > 11 && greeting <= 15) {
                        txtGreeting.setText("Selamat Siang, " + userName);
                    } else if (greeting > 15 && greeting <= 19) {
                        txtGreeting.setText("Selamat Sore, " + userName);
                    } else if (greeting > 19 && greeting <= 24) {
                        txtGreeting.setText("Selamat Malam, " + userName);
                    } else {
                        txtGreeting.setText("gagal_memuat_data");
                    }
                    if (tipeUser.equals("1")){
                        Config.tipe_user = "1";
                        authCond.setText("Anda masuk sebagai UKM");
                    }else {
                        Config.tipe_user = "2";
                        authCond.setText("Anda masuk sebagai Investor");
                        fab.setVisibility(View.GONE);
                    }

                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {

                }
            });
        }else {
            personLogin.setImageResource(R.drawable.ic_login_white_24dp);
            personLogin.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    fAuth.signOut();
                    startActivity(new Intent(HomeActivity.this, LoginActivity.class));
                    finish();
                }
            });
            if (greeting > 0 && greeting <= 11) {
                txtGreeting.setText("Selamat Pagi!");
            } else if (greeting > 11 && greeting <= 15) {
                txtGreeting.setText("Selamat Siang!");
            } else if (greeting > 15 && greeting <= 19) {
                txtGreeting.setText("Selamat Sore!");
            }
            userNameD.setVisibility(View.GONE);
            userEmail.setVisibility(View.GONE);
            fab.setVisibility(View.GONE);
            navigationView.getMenu().clear();
            navigationView.inflateMenu(R.menu.loggedout_menu);
        }

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Perbaikan: Tambahkan pemeriksaan null untuk Config.userJalan
                if (Config.userJalan == null || Config.userJalan.equals("")){
                    Toast.makeText(HomeActivity.this, "Lengkapi profil anda terlebih dahulu!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(HomeActivity.this, EditUkmActivity.class));
                }else if (isFabOpen){
                    fabProject.startAnimation(fabCloseAnim);
                    fabProduct.startAnimation(fabCloseAnim);
                    fabProject.setOnClickListener(null);
                    fabProduct.setOnClickListener(null);
                    textProduct.setVisibility(View.INVISIBLE);
                    textProject.setVisibility(View.INVISIBLE);
                    isFabOpen = false;
                }else {
                    fabProject.startAnimation(fabOpenAnim);
                    fabProduct.startAnimation(fabOpenAnim);
                    fabProduct.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            startActivity(new Intent(HomeActivity.this, AddProduct.class));
                        }
                    });
                    fabProject.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            startActivity(new Intent(HomeActivity.this, AddProject.class));
                        }
                    });
                    textProduct.setVisibility(View.VISIBLE);
                    textProject.setVisibility(View.VISIBLE);

                    isFabOpen = true;
                }
            }
        });

        txtDate.setText(formattedDate);

        imageSlider = findViewById(R.id.image_slider);
        contentSlider = findViewById(R.id.content_slider);
        shimmerImageSlider = findViewById(R.id.shimmer_image_slider); // Inisialisasi shimmerImageSlider
        shimmerContentSlider = findViewById(R.id.shimmer_content_slider); // Inisialisasi shimmerContentSlider

        // Mulai shimmer sebelum memuat data carousel
        shimmerImageSlider.startShimmer();
        shimmerImageSlider.setVisibility(View.VISIBLE);
        imageSlider.setVisibility(View.GONE);

        shimmerContentSlider.startShimmer();
        shimmerContentSlider.setVisibility(View.VISIBLE);
        contentSlider.setVisibility(View.GONE);

        final List<SlideModel> slideList = new ArrayList<>();
        final List<SlideModel> contentList = new ArrayList<>();
        carouselDb.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                //this method to retrieve url from firebase
                slideList.clear(); // Clear list before adding new items
                if (dataSnapshot.hasChild("background")) {
                    for (DataSnapshot snapshot : dataSnapshot.child("background").getChildren()) {
                        String url = snapshot.getValue(String.class);
                        if (url != null && !url.isEmpty()) {
                            slideList.add(new SlideModel(url, ScaleTypes.CENTER_CROP));
                        }
                    }
                }
                contentList.clear(); // Clear list before adding new items
                if (dataSnapshot.hasChild("content")) {
                    for (DataSnapshot snapshot : dataSnapshot.child("content").getChildren()) {
                        String url = snapshot.getValue(String.class);
                        if (url != null && !url.isEmpty()) {
                            contentList.add(new SlideModel(url, ScaleTypes.FIT));
                        }
                    }
                }

                // Hentikan shimmer dan tampilkan ImageSlider jika ada data
                shimmerImageSlider.stopShimmer();
                shimmerImageSlider.setVisibility(View.GONE);
                if (!slideList.isEmpty()) {
                    imageSlider.setImageList(slideList, ScaleTypes.CENTER_CROP);
                    imageSlider.setVisibility(View.VISIBLE);
                } else {
                    // Tampilkan placeholder atau pesan jika tidak ada gambar background
                    imageSlider.setVisibility(View.GONE);
                }

                shimmerContentSlider.stopShimmer();
                shimmerContentSlider.setVisibility(View.GONE);
                if (!contentList.isEmpty()) {
                    contentSlider.setImageList(contentList, ScaleTypes.FIT);
                    contentSlider.setVisibility(View.VISIBLE);
                } else {
                    // Tampilkan placeholder atau pesan jika tidak ada gambar konten
                    contentSlider.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Hentikan shimmer juga saat gagal
                shimmerImageSlider.stopShimmer();
                shimmerImageSlider.setVisibility(View.GONE);
                imageSlider.setVisibility(View.GONE);

                shimmerContentSlider.stopShimmer();
                shimmerContentSlider.setVisibility(View.GONE);
                contentSlider.setVisibility(View.GONE);

                Toast.makeText(HomeActivity.this, "Gagal memuat carousel: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        // Ini mungkin duplikasi, sebaiknya dihapus jika logic di atas sudah benar
        // imageSlider.setImageList(slideList, ScaleTypes.CENTER_CROP);
        // contentSlider.setImageList(slideList, ScaleTypes.CENTER_CROP);

        menuIcon = findViewById(R.id.menu_icon);
        contentView = findViewById(R.id.content_view);

        navigationDrawer();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (shimmerImageSlider != null) {
            shimmerImageSlider.startShimmer();
        }
        if (shimmerContentSlider != null) {
            shimmerContentSlider.startShimmer();
        }
    }

    @Override
    protected void onPause() {
        if (shimmerImageSlider != null) {
            shimmerImageSlider.stopShimmer();
        }
        if (shimmerContentSlider != null) {
            shimmerContentSlider.stopShimmer();
        }
        super.onPause();
    }

    @Override
    protected void onStop() {
        if (shimmerImageSlider != null) {
            shimmerImageSlider.stopShimmer();
        }
        if (shimmerContentSlider != null) {
            shimmerContentSlider.stopShimmer();
        }
        super.onStop();
    }

    private void navigationDrawer() {
        navigationView.bringToFront();
        navigationView.setNavigationItemSelectedListener(this);

        menuIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (drawerLayout.isDrawerVisible(GravityCompat.START)){
                    drawerLayout.closeDrawer(GravityCompat.START);
                }else {
                    drawerLayout.openDrawer(GravityCompat.START);
                    fabProject.startAnimation(fabCloseAnim);
                    fabProduct.startAnimation(fabCloseAnim);
                    fabProject.setOnClickListener(null);
                    fabProduct.setOnClickListener(null);
                    textProduct.setVisibility(View.INVISIBLE);
                    textProject.setVisibility(View.INVISIBLE);
                    isFabOpen = false;

                }
            }
        });

        animateNavigationDrawer();
    }

    private void animateNavigationDrawer() {

        drawerLayout.addDrawerListener(new DrawerLayout.SimpleDrawerListener() {
            @Override
            public void onDrawerSlide(View drawerView, float slideOffset) {
                //scale the view
                final float diffScaldedOffset = slideOffset * (1 - END_SCALE);
                final float offsetScale = 1 - diffScaldedOffset;
                contentView.setScaleX(offsetScale);
                contentView.setScaleY(offsetScale);

                //translate the view
                final float xOffset = drawerView.getWidth() * slideOffset;
                final float xOffsetDiff  = contentView.getWidth() * diffScaldedOffset/2;
                final float xTranslation = xOffset - xOffsetDiff;
                contentView.setTranslationX(xTranslation);
            }
        });
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerVisible(GravityCompat.START)){
            drawerLayout.closeDrawer(GravityCompat.START);
        }else {
            super.onBackPressed();
        }

    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
        int id = menuItem.getItemId();

        if (id == R.id.nav_penawaran_projek) {
            startActivity(new Intent(HomeActivity.this, AllProjectActivity.class));
        } else if (id == R.id.nav_log_out) {
            fAuth.signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        } else if (id == R.id.nav_category) {
            navigationView.getMenu().clear();
            navigationView.inflateMenu(R.menu.menu_cat);
        } else if (id == R.id.nav_back) {
            navigationView.getMenu().clear();
            navigationView.inflateMenu(R.menu.main_menu);
        } else if (id == R.id.nav_user_profile) {
            if (fAuth.getCurrentUser() != null) {
                startActivity(new Intent(HomeActivity.this, ProfilActivity.class));
            } else {
                startActivity(new Intent(this, LoginActivity.class));
            }
        } else if (id == R.id.cat_food) {
            Intent intent1 = new Intent(HomeActivity.this, AllProductActivity.class);
            intent1.putExtra(Config.PRODUCT_CAT, Config.PRODUCT_FOOD);
            startActivity(intent1);
        } else if (id == R.id.cat_fashion) {
            Intent intent2 = new Intent(HomeActivity.this, AllProductActivity.class);
            intent2.putExtra(Config.PRODUCT_CAT, Config.PRODUCT_FASHION);
            startActivity(intent2);
        } else if (id == R.id.nav_trancsaction_history) {
            startActivity(new Intent(HomeActivity.this, HistoryTransaksiActivity.class));
        } else if (id == R.id.nav_investment_history) {
            startActivity(new Intent(HomeActivity.this, HistoriInvestasiActivity.class));
        } else if (id == R.id.nav_help) {
            startActivity(new Intent(HomeActivity.this, BantuanActivity.class));
        } else if (id == R.id.nav_faq) {
            startActivity(new Intent(HomeActivity.this, FAQActivity.class));
        } else if (id == R.id.nav_news) {
            startActivity(new Intent(HomeActivity.this, NewsActivity.class));
        } else if (id == R.id.nav_projek_berjalan) {
            startActivity(new Intent(HomeActivity.this, ProjekBerjalanActivity.class));
        }

        return true;
    }


    public void toAllProduct(View view){
        startActivity(new Intent(HomeActivity.this, AllProductActivity.class));
    }

    public void toAllProject(View view){
        startActivity(new Intent(HomeActivity.this, AllProjectActivity.class));
    }
}
