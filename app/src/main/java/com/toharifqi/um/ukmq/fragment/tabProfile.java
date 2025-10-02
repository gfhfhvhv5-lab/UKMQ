package com.toharifqi.um.ukmq.fragment;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

// import com.bumptech.glide.Glide; // Glide tidak digunakan di file ini, bisa di-comment jika tidak ada CircleImageView yang di-load
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
// import com.toharifqi.um.ukmq.ProfilActivity; // Tidak digunakan
import com.toharifqi.um.ukmq.R;
import com.toharifqi.um.ukmq.helpers.Config;

// import de.hdodenhof.circleimageview.CircleImageView; // Tidak ada CircleImageView yang diinisialisasi atau digunakan di kode ini

public class tabProfile extends Fragment {
    private static final String TAG = "tabProfile";
    FirebaseAuth fAuth;
    DatabaseReference userDb;
    TextView txtKodePU, txtNamaUsaha, txtNamaPemilik,
            txtNamaMerk, txtTelepon, txtPIRT, txtBPOM, txtHalal, txtSNI, txtJalan, txtRtRw, txtKecamatan,
            txtKabupaten, txtInvestorTelepon, txtInvestorJalan, txtInvestorRtRw, txtInvestorKecamatan, txtInvestorKabupaten;
    CardView cardUkmProfil, cardUkmIzin, cardUkmAlamat, cardInvestorProfil;

    public tabProfile() {
        // Required empty public constructor
    }

    private String getStringValue(DataSnapshot dataSnapshot, String childKey) {
        Log.d(TAG, "Attempting to get value for Firebase key: '" + childKey + "'");

        if (dataSnapshot == null) {
            Log.e(TAG, "Input DataSnapshot is null. Cannot process key: '" + childKey + "'. Returning empty string.");
            return "";
        }

        DataSnapshot childSnapshot = dataSnapshot.child(childKey);

        if (!childSnapshot.exists()) {
            Log.w(TAG, "Data for Firebase key '" + childKey + "' does not exist for this user. Returning empty string.");
            return "";
        }

        Object value = childSnapshot.getValue();
        if (value == null) {
            Log.w(TAG, "Value for Firebase key '" + childKey + "' is null in Firebase for this user. Returning empty string.");
            return "";
        }

        if (value instanceof String) {
            Log.d(TAG, "Value for Firebase key '" + childKey + "' is a String: \"" + (String)value + "\"");
            return (String) value;
        } else if (value instanceof Long || value instanceof Double || value instanceof Integer || value instanceof Float || value instanceof Boolean) {
            String stringValue = String.valueOf(value);
            Log.i(TAG, "Value for Firebase key '" + childKey + "' is a " + value.getClass().getSimpleName() + " (" + value + "). Converted to String: \"" + stringValue + "\"");
            return stringValue;
        } else {
            String stringRepresentation = value.toString();
            Log.w(TAG, "Value for Firebase key '" + childKey + "' is of an unexpected type: " + value.getClass().getName() + ". Using its toString() representation: \"" + stringRepresentation + "\"");
            return stringRepresentation;
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tab_profile, container, false);

        fAuth = FirebaseAuth.getInstance();
        if (fAuth.getCurrentUser() != null) {
            userDb = FirebaseDatabase.getInstance().getReference("users").child(fAuth.getCurrentUser().getUid());
        } else {
            Log.e(TAG, "User is not authenticated. Cannot load profile. Fragment UI may not be populated.");
            return view; 
        }

        txtKodePU = view.findViewById(R.id.profil_pu);
        txtNamaUsaha = view.findViewById(R.id.profil_usaha);
        txtNamaPemilik = view.findViewById(R.id.profil_pemilik);
        txtNamaMerk = view.findViewById(R.id.profil_merk);
        txtTelepon = view.findViewById(R.id.profil_telp);
        txtPIRT = view.findViewById(R.id.profil_pirt);
        txtBPOM = view.findViewById(R.id.profil_bpom);
        txtHalal = view.findViewById(R.id.profil_halal);
        txtSNI = view.findViewById(R.id.profil_sni);
        txtJalan = view.findViewById(R.id.profil_jalan);
        txtRtRw = view.findViewById(R.id.profil_rtrw);
        txtKecamatan = view.findViewById(R.id.profil_kecamatan);
        txtKabupaten = view.findViewById(R.id.profil_kabupaten);

        txtInvestorTelepon = view.findViewById(R.id.profilinvestor_telp);
        txtInvestorJalan = view.findViewById(R.id.profilinvestor_jalan);
        txtInvestorRtRw = view.findViewById(R.id.profilinvestor_rtrw);
        txtInvestorKecamatan = view.findViewById(R.id.profilinvestor_kecamatan);
        txtInvestorKabupaten = view.findViewById(R.id.profilinvestor_kabupaten);

        cardUkmProfil = view.findViewById(R.id.cardprofil_ukm);
        cardInvestorProfil = view.findViewById(R.id.cardprofil_investor);
        cardUkmIzin = view.findViewById(R.id.cardizin_ukm);
        cardUkmAlamat = view.findViewById(R.id.cardalamat_ukm);

        userDb.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (!dataSnapshot.exists()) {
                    Log.w(TAG, "DataSnapshot does not exist for user: " + (fAuth.getCurrentUser() != null ? fAuth.getCurrentUser().getUid() : "USER_ID_UNAVAILABLE") + ". Profile will be empty or show default states.");
                    // Hide all cards or show a specific message if the entire user node doesn't exist
                    if (cardUkmProfil != null) cardUkmProfil.setVisibility(View.GONE);
                    if (cardInvestorProfil != null) cardInvestorProfil.setVisibility(View.GONE);
                    if (cardUkmIzin != null) cardUkmIzin.setVisibility(View.GONE);
                    if (cardUkmAlamat != null) cardUkmAlamat.setVisibility(View.GONE);
                    return;
                }

                String tipeUser = getStringValue(dataSnapshot, "tipe_user");
                String namaUserUsaha = getStringValue(dataSnapshot, Config.NAMA_USAHA);
                String kodePu = getStringValue(dataSnapshot, Config.KODE_PU);
                String namaPemilik = getStringValue(dataSnapshot, Config.NAMA_PEMILIK);
                String namaMerk = getStringValue(dataSnapshot, Config.NAMA_MERK);
                String noTelepon = getStringValue(dataSnapshot, Config.NO_TELEPON);
                String izinPirt = getStringValue(dataSnapshot, Config.IZIN_PIRT);
                String izinBpom = getStringValue(dataSnapshot, Config.IZIN_BPOM);
                String izinHalal = getStringValue(dataSnapshot, Config.IZIN_HALAL);
                String izinSni = getStringValue(dataSnapshot, Config.IZIN_SNI);
                String jalan = getStringValue(dataSnapshot, Config.JALAN);
                String rtRw = getStringValue(dataSnapshot, Config.RT_RW);
                String kecamatan = getStringValue(dataSnapshot, Config.KECAMATAN);
                String kabupaten = getStringValue(dataSnapshot, Config.KABUPATEN);

                if (!tipeUser.equals("1")){
                    if (cardUkmAlamat != null) cardUkmAlamat.setVisibility(View.GONE);
                    if (cardUkmProfil != null) cardUkmProfil.setVisibility(View.GONE);
                    if (cardUkmIzin != null) cardUkmIzin.setVisibility(View.GONE);
                    if (cardInvestorProfil != null) cardInvestorProfil.setVisibility(View.VISIBLE);
                } else { 
                    if (cardUkmAlamat != null) cardUkmAlamat.setVisibility(View.VISIBLE);
                    if (cardUkmProfil != null) cardUkmProfil.setVisibility(View.VISIBLE);
                    if (cardUkmIzin != null) cardUkmIzin.setVisibility(View.VISIBLE);
                    if (cardInvestorProfil != null) cardInvestorProfil.setVisibility(View.GONE);
                }
                
                if (txtNamaUsaha != null) txtNamaUsaha.setText(namaUserUsaha);
                if (txtKodePU != null) txtKodePU.setText(kodePu);
                if (txtNamaPemilik != null) txtNamaPemilik.setText(namaPemilik);
                if (txtNamaMerk != null) txtNamaMerk.setText(namaMerk);
                if (txtTelepon != null) txtTelepon.setText(noTelepon);
                if (txtInvestorTelepon != null) txtInvestorTelepon.setText(noTelepon);
                if (txtPIRT != null) txtPIRT.setText(izinPirt);
                if (txtBPOM != null) txtBPOM.setText(izinBpom);
                if (txtHalal != null) txtHalal.setText(izinHalal);
                if (txtSNI != null) txtSNI.setText(izinSni);
                if (txtJalan != null) txtJalan.setText(jalan);
                if (txtInvestorJalan != null) txtInvestorJalan.setText(jalan);
                if (txtRtRw != null) txtRtRw.setText(rtRw);
                if (txtInvestorRtRw != null) txtInvestorRtRw.setText(rtRw);
                if (txtKecamatan != null) txtKecamatan.setText(kecamatan);
                if (txtInvestorKecamatan != null) txtInvestorKecamatan.setText(kecamatan);
                if (txtKabupaten != null) txtKabupaten.setText(kabupaten);
                if (txtInvestorKabupaten != null) txtInvestorKabupaten.setText(kabupaten);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e(TAG, "Firebase data load cancelled or failed for user " + (fAuth.getCurrentUser() != null ? fAuth.getCurrentUser().getUid() : "USER_ID_UNAVAILABLE") + ": " + databaseError.getMessage());
            }
        });

        return view;
    }
}