package de.schnitzel.lagerapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import de.schnitzel.lagerapp.API.ApiConfig;
import de.schnitzel.lagerapp.API.SyncWithServer;
import de.schnitzel.lagerapp.funktionen.AddProductActivity;
import de.schnitzel.lagerapp.funktionen.RemoveProductActivity;
import de.schnitzel.lagerapp.funktionen.SettingsActivity;
import de.schnitzel.lagerapp.funktionen.ShowAllProductActivity;
import de.schnitzel.lagerapp.funktionen.ShowAllSpoiledProductActvity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);

        // App-Synchronisation beim Start
        SyncWithServer.init(this);
        SyncWithServer.syncWithServer();

        // Buttons mit Layout verknüpfen
        Button btnShowAll = findViewById(R.id.btnShowAllProducts);
        Button btnSearch = findViewById(R.id.btnSearchSpoiledProducts);
        Button btnAdd = findViewById(R.id.btnAddProduct);
        Button btnRemove = findViewById(R.id.btnRemoveProduct);
        Button btnSettings = findViewById(R.id.btnSettings);
        Button btnSync = findViewById(R.id.btnSync);


        // Beispiel: Klick-Events hinzufügen
        btnAdd.setOnClickListener(v -> startActivity(new Intent(this, AddProductActivity.class)));
        btnRemove.setOnClickListener(v -> startActivity(new Intent(this, RemoveProductActivity.class)));
        btnShowAll.setOnClickListener(v -> startActivity(new Intent(this, ShowAllProductActivity.class)));
        btnSearch.setOnClickListener(v -> startActivity(new Intent(this, ShowAllSpoiledProductActvity.class)));
        btnSettings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));

        btnSync.setOnClickListener(v -> {
            SyncWithServer.syncWithServer();
            delete(prefs);
        });
    }

    public void delete(SharedPreferences prefs){
        new Thread(() -> {
            try {
                String token = prefs.getString("token", "null");
                int id = prefs.getInt("app_id", -1);

                URL url = new URL(ApiConfig.BASE_URL + "/deleteAcc");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                String postData = null;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    postData = "id=" + URLEncoder.encode(String.valueOf(id), StandardCharsets.UTF_8) + "&token=" + token;
                }


                try (OutputStream os = conn.getOutputStream()) {
                    os.write(postData.getBytes(StandardCharsets.UTF_8));
                }

                int responseCode = conn.getResponseCode();
                runOnUiThread(() -> {
                    if (responseCode == 200) {
                        Toast.makeText(this, "Daten gelöscht", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Fehler beim löschen", Toast.LENGTH_SHORT).show();
                    }
                });
                conn.disconnect();
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Netzwerkfehler", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }
}
