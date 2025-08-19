package de.schnitzel.lagerapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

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
        });
    }
}
