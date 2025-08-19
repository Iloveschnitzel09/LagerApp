package de.schnitzel.lagerapp.funktionen;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.net.HttpURLConnection;
import java.net.URL;

import de.schnitzel.lagerapp.API.ApiConfig;
import de.schnitzel.lagerapp.BarcodeKram.BarcodeScannerActivity;
import de.schnitzel.lagerapp.R;

public class RemoveProductActivity extends AppCompatActivity {

    private EditText editTextEan, editTextProduktname, editTextDatum;
    private final String baseUrl = ApiConfig.BASE_URL; // <== IP anpassen

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = new Intent(this, BarcodeScannerActivity.class);
        barcodeLauncher.launch(intent);

        setContentView(R.layout.activity_removeproduct);

        editTextEan = findViewById(R.id.etEan);
        Button buttonCheckEan = findViewById(R.id.btnCheckEan);

        editTextEan.setOnClickListener(v -> startActivityForResult(new Intent(this, BarcodeScannerActivity.class), 1234));

        buttonCheckEan.setOnClickListener(v -> {
            String ean = editTextEan.getText().toString();
            if (!ean.isEmpty()) {
                removeProduct(ean);
            } else {
                Toast.makeText(this, "Bitte EAN eingeben", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void removeProduct(String ean) {
        String urlAddEan = baseUrl + "/removeProduct?ean=" + Uri.encode(ean);

        new Thread(() -> {
            try {
                HttpURLConnection conn1 = (HttpURLConnection) new URL(urlAddEan).openConnection();
                conn1.setRequestMethod("DELETE");
                conn1.setDoOutput(false); // wichtig für DELETE
                conn1.connect();

                int responseCode = conn1.getResponseCode();
                conn1.disconnect();

                runOnUiThread(() -> {
                    if (responseCode == 200) {
                        Toast.makeText(this, "Produkt entfernt", Toast.LENGTH_SHORT).show();
                        editTextEan.setText(""); // Feld leeren
                    } else {
                        Toast.makeText(this, "Produkt nicht gefunden", Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Netzwerkfehler", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private final ActivityResultLauncher<Intent> barcodeLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                            String ean = result.getData().getStringExtra("ean");
                            editTextEan.setText(ean);
                        }
                    });
}
