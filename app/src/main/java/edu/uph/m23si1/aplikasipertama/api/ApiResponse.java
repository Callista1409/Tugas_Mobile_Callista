package edu.uph.m23si1.aplikasipertama.api;

import java.util.List;

public class ApiResponse<T> {
    private List<T> data;
    public List<T> getData() {
        return data;
    }
}
