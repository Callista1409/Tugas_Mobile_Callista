package edu.uph.m23si1.aplikasipertama.api;

import edu.uph.m23si1.aplikasipertama.model.Kota;
import edu.uph.m23si1.aplikasipertama.model.Provinsi;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface ApiService {
    @GET("api/provinces.json")
    Call<ApiResponse<Provinsi>> getProvinces();

    @GET("api/regencies/{province_id}.json")
    Call<ApiResponse<Kota>> getRegencies(@Path("province_id") String provinceId);
}
