package de.schnitzel.lagerapp.API;

import java.util.List;

import de.schnitzel.lagerapp.Produkte;
import retrofit2.Call;
import retrofit2.http.GET;

public interface ProdukteAPI {

    @GET("/products")
    Call<List<Produkte>> getAllProdukte();
}
