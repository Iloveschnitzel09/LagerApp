package de.schnitzel.lagerapp.funktionen;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import de.schnitzel.lagerapp.API.ApiClient;
import de.schnitzel.lagerapp.API.ProdukteAPI;
import de.schnitzel.lagerapp.Produkte;
import de.schnitzel.lagerapp.ProdukteAdapter;
import de.schnitzel.lagerapp.R;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ShowAllProductActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProdukteAdapter adapter;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_showallproducts);

        recyclerView = findViewById(R.id.recyclerView); // muss in deinem XML sein!
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        ProdukteAPI api = ApiClient.getClient().create(ProdukteAPI.class);
        api.getAllProdukte().enqueue(new Callback<List<Produkte>>() {
            @Override
            public void onResponse(Call<List<Produkte>> call, Response<List<Produkte>> response) {
                if (response.isSuccessful()) {
                    List<Produkte> produkteListe = response.body();
                    Log.d("API", "Anzahl Produkte: " + (produkteListe != null ? produkteListe.size() : "null"));

                    adapter = new ProdukteAdapter(produkteListe);
                    recyclerView.setAdapter(adapter);
                } else {
                    Log.e("API", "Response nicht erfolgreich: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Produkte>> call, Throwable t) {
                Log.e("API", "Fehler beim API-Aufruf: ", t);
            }
        });
    }
}
