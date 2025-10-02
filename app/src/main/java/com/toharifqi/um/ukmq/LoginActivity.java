package com.toharifqi.um.ukmq;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ActivityOptions;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Pair;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

import dmax.dialog.SpotsDialog;

public class LoginActivity extends AppCompatActivity {
    private LinearLayout header, headerBg;
    private TextInputLayout emailLogin, passwordLogin;
    private TextView lupaPasswordBtn; // Tambahkan variabel untuk tombol lupa password

    AlertDialog dialog;
    FirebaseAuth fAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION,WindowManager.LayoutParams.TYPE_STATUS_BAR);
        setContentView(R.layout.activity_login);

        //these are the views thar we are gonna animate bruh!
        header = findViewById(R.id.header_linearlayout);
        headerBg = findViewById(R.id.header_bg);
        emailLogin = findViewById(R.id.email_login);
        passwordLogin = findViewById(R.id.password_login);
        lupaPasswordBtn = findViewById(R.id.lupa_password_btn); // Inisialisasi tombol lupa password

        //to display loading dialog
        dialog = new SpotsDialog.Builder().setContext(LoginActivity.this).build();
        dialog.setMessage("Mohon tunggu...");

        fAuth = FirebaseAuth.getInstance();

        //if user already login once
        if(fAuth.getCurrentUser() != null){
            startActivity(new Intent(LoginActivity.this, HomeActivity.class));
            finish();
        }

        // Set OnClickListener untuk lupa password
        lupaPasswordBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleForgotPassword();
            }
        });
    }

    private void handleForgotPassword() {
        String emailAddress = emailLogin.getEditText().getText().toString().trim();

        if (TextUtils.isEmpty(emailAddress)) {
            emailLogin.setError("Masukkan email Anda untuk reset password.");
            Toast.makeText(getApplicationContext(), "Masukkan alamat email Anda terlebih dahulu.", Toast.LENGTH_SHORT).show();
            return;
        }
        emailLogin.setError(null); // Hapus error jika ada

        dialog.setMessage("Mengirim email reset password...");
        dialog.show();

        fAuth.sendPasswordResetEmail(emailAddress)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        dialog.dismiss();
                        if (task.isSuccessful()) {
                            Toast.makeText(LoginActivity.this, "Email reset password telah dikirim ke " + emailAddress,
                                    Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(LoginActivity.this, "Gagal mengirim email reset password: " +
                                            task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    //this is the method which i use to go to register activity and reanimate the views at the same time
    public void toRegister(View view){
        Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
        Pair[] pairs = new Pair[4];
        pairs[0] = new Pair<View, String>(header, "header_animate");
        pairs[1] = new Pair<View, String>(emailLogin, "email_animate");
        pairs[2] = new Pair<View, String>(passwordLogin, "password_animate");
        pairs[3] = new Pair<View, String>(headerBg, "header_bg_animate");

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            ActivityOptions options = ActivityOptions.makeSceneTransitionAnimation(LoginActivity.this, pairs);
            startActivity(intent, options.toBundle());
        }
    }

    //this method prevent the app to open the splash screen again, (kill the app instead of open the splash screen)
    @Override
    public void onBackPressed() {
        finish();
        System.exit(0);
    }
    
    //these method is to validate email and password
    private Boolean validateEmail() {
        String val = emailLogin.getEditText().getText().toString();
        String emailPattern = "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+";

        if (val.isEmpty()) {
            emailLogin.setError("Email tidak boleh kosong");
            return false;
        } else if (!val.matches(emailPattern)) {
            emailLogin.setError("Email tidak valid");
            return false;
        } else {
            emailLogin.setError(null);
            emailLogin.setErrorEnabled(false);
            return true;
        }
    }

    private Boolean validatePassword() {
        String val = passwordLogin.getEditText().getText().toString();
        // Validasi password disederhanakan, sesuaikan jika perlu
        if (val.isEmpty()) {
            passwordLogin.setError("Password tidak boleh kosong");
            return false;
        } else if (val.length() < 6) { // Firebase biasanya minimal 6 karakter
            passwordLogin.setError("Password minimal 6 karakter");
            return false;
        } else {
            passwordLogin.setError(null);
            passwordLogin.setErrorEnabled(false);
            return true;
        }
    }

    public void toLogin (View view){
        if(!validatePassword() | !validateEmail()){
            return;
        }

        String email = emailLogin.getEditText().getText().toString().trim();
        String password = passwordLogin.getEditText().getText().toString().trim();

        dialog.setMessage("Mencoba login..."); // Ubah pesan dialog untuk login
        dialog.show();
        //user authentication
        fAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if (task.isSuccessful()){
                    startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                    finish();
                }else {
                    Toast.makeText(LoginActivity.this, "Tidak dapat login, pastikan email dan password Anda benar!", Toast.LENGTH_SHORT).show();
                }
                dialog.dismiss();
            }
        });

    }
}
