package de.schnitzel.lagerapp.funktionen;

import android.os.Bundle;
import android.widget.NumberPicker;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

import de.schnitzel.lagerapp.API.ApiConfig;
import de.schnitzel.lagerapp.Produkte;
import de.schnitzel.lagerapp.ProdukteAdapter;
import de.schnitzel.lagerapp.R;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class ShowAllSpoiledProductActvity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProdukteAdapter productAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_show_all_spoiled_products); // Layout für diese Aktivität (RecyclerView und Button)

        recyclerView = findViewById(R.id.recyclerView); // Dein RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this)); // Layout-Manager für RecyclerView

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Zeitraum auswählen");

        // NumberPicker erstellen
        final NumberPicker numberPicker = new NumberPicker(this);
        numberPicker.setMinValue(1); // Minimale Anzahl von Tagen
        numberPicker.setMaxValue(365); // Maximale Anzahl von Tagen (z.B. 365 für ein Jahr)
        numberPicker.setValue(7); // Standardwert (z.B. 7 Tage)
        numberPicker.setBackgroundColor(121212);
        numberPicker.setDrawingCacheBackgroundColor(121212);

        builder.setView(numberPicker);

        builder.setPositiveButton("OK", (dialog, which) -> {
            int selectedDays = numberPicker.getValue();
            loadSpoiledProducts(selectedDays); // Hier wird dein Request mit den ausgewählten Tagen gestartet
        });

        builder.setNegativeButton("Abbrechen", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void loadSpoiledProducts(int days) {
        String url = ApiConfig.BASE_URL + "/spoiledProducts?days=" + days;

        // Netzwerk-Request mit OkHttp
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder()
                .url(url)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    // JSON-Response auslesen
                    String jsonResponse = response.body().string();

                    // JSON in eine Liste von Produkten umwandeln
                    Gson gson = new Gson();
                    Type listType = new TypeToken<List<Produkte>>() {
                    }.getType();
                    List<Produkte> products = gson.fromJson(jsonResponse, listType);

                    runOnUiThread(() -> {
                        // RecyclerView mit den Produkten aktualisieren
                        productAdapter = new ProdukteAdapter(products);
                        recyclerView.setAdapter(productAdapter);
                    });
                } else {
                    runOnUiThread(() -> {
                        // Fehlerbehandlung falls die Antwort nicht erfolgreich ist
                        Toast.makeText(getApplicationContext(), "Fehler beim Laden der Produkte", Toast.LENGTH_SHORT).show();
                    });
                }
            }

            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    // Fehlerbehandlung bei Netzwerkproblemen
                    Toast.makeText(getApplicationContext(), "Netzwerkfehler", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
}
