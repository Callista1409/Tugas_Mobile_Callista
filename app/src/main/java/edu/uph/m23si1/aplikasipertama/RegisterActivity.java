package edu.uph.m23si1.aplikasipertama;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

import edu.uph.m23si1.aplikasipertama.api.ApiResponse;
import edu.uph.m23si1.aplikasipertama.api.ApiService;
import edu.uph.m23si1.aplikasipertama.model.Kota;
import edu.uph.m23si1.aplikasipertama.model.Provinsi;
import io.realm.Realm;
import io.realm.RealmConfiguration;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RegisterActivity extends AppCompatActivity {
    Button btnRegister;
    EditText edtName;
    Spinner sprProvinsi, sprKota;
    SharedPreferences sharedPref;
    SharedPreferences.Editor editor;

    List<Provinsi> provinsiList = new ArrayList<>();
    List<Kota> kotaList = new ArrayList<>();

    ArrayAdapter<String> adapterProvinsi, adapterKota;
    List<String> namaProvinsi = new ArrayList<>();
    List<String> namaKota = new ArrayList<>();

    ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Realm.init(this);
        RealmConfiguration config = new RealmConfiguration.Builder()
                .name("mahasiswa2.realm")
                .schemaVersion(1)
                .allowWritesOnUiThread(true)
                .deleteRealmIfMigrationNeeded()
                .build();
        Realm.setDefaultConfiguration(config);

        sprProvinsi = findViewById(R.id.sprProvinsi);
        sprKota = findViewById(R.id.sprKota);

        adapterProvinsi = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, namaProvinsi);
        adapterProvinsi.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sprProvinsi.setAdapter(adapterProvinsi);

        adapterKota = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, namaKota);
        adapterKota.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sprKota.setAdapter(adapterKota);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://wilayah.id")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);

        loadProvinsi();

        edtName = findViewById(R.id.edtName);
        btnRegister = findViewById(R.id.btnRegister);
        btnRegister.setOnClickListener(v -> toDashboard());

        // inisialisasi SharedPref
        sharedPref = this.getPreferences(Context.MODE_PRIVATE);
        editor = sharedPref.edit();
    }

    private void loadProvinsi() {
        apiService.getProvinces().enqueue(new Callback<ApiResponse<Provinsi>>() {
            @Override
            public void onResponse(Call<ApiResponse<Provinsi>> call, Response<ApiResponse<Provinsi>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    provinsiList = response.body().getData();
                    namaProvinsi.clear();
                    for (Provinsi p : provinsiList) {
                        namaProvinsi.add(p.getName());
                    }
                    adapterProvinsi.notifyDataSetChanged();

                    sprProvinsi.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            Provinsi selected = provinsiList.get(position);
                            Toast.makeText(RegisterActivity.this,
                                    "Kode : " + selected.getCode() + " Nama Provinsi : " + selected.getName(),
                                    Toast.LENGTH_SHORT).show();

                            // trigger load kota
                            loadKota(selected.getCode());
                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> parent) {}
                    });
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Provinsi>> call, Throwable t) {
                Toast.makeText(RegisterActivity.this, "Gagal load provinsi: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadKota(String kodeProvinsi) {
        apiService.getRegencies(kodeProvinsi).enqueue(new Callback<ApiResponse<Kota>>() {
            @Override
            public void onResponse(Call<ApiResponse<Kota>> call, Response<ApiResponse<Kota>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    kotaList = response.body().getData();
                    namaKota.clear();
                    for (Kota k : kotaList) {
                        namaKota.add(k.getName());
                    }
                    adapterKota.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Kota>> call, Throwable t) {
                Toast.makeText(RegisterActivity.this, "Gagal load kota: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    public void toDashboard() {
        String nama = edtName.getText().toString();
        editor.putString(getString(R.string.username_key), nama);
        editor.apply();

        Intent intent = new Intent(this, DashboardActivity.class);
        intent.putExtra("nama", nama);
        startActivity(intent);
    }
}
