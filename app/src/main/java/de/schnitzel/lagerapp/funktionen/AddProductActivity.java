package de.schnitzel.lagerapp.funktionen;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.Locale;

import de.schnitzel.lagerapp.API.ApiConfig;
import de.schnitzel.lagerapp.BarcodeKram.BarcodeScannerActivity;
import de.schnitzel.lagerapp.R;

public class AddProductActivity extends AppCompatActivity {

    private EditText editTextEan, editTextProduktname, editTextDatum;
    private final String baseUrl = ApiConfig.BASE_URL; // <== IP anpassen

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // In z.B. AddProductActivity
        Intent intent = new Intent(this, BarcodeScannerActivity.class);
        barcodeLauncher.launch(intent);

        setContentView(R.layout.activity_addproduct);

        editTextEan = findViewById(R.id.etEan);
        editTextProduktname = findViewById(R.id.etName);
        editTextDatum = findViewById(R.id.etDate);
        Button buttonCheckEan = findViewById(R.id.btnCheckEan);
        Button buttonAddProduct = findViewById(R.id.btnAddProduct);

        editTextDatum.setOnClickListener(v -> openCustomDatePicker());
        editTextEan.setOnClickListener(v -> barcodeLauncher.launch(intent));

        buttonCheckEan.setOnClickListener(v -> {
            String ean = editTextEan.getText().toString();
            if (!ean.isEmpty()) {
                checkEan(ean);
            } else {
                Toast.makeText(this, "Bitte EAN eingeben", Toast.LENGTH_SHORT).show();
            }
        });

        buttonAddProduct.setOnClickListener(v -> {
            String ean = editTextEan.getText().toString();
            String name = editTextProduktname.getText().toString();
            String datum = editTextDatum.getText().toString();

            if (ean.isEmpty() || datum.isEmpty() || name.isEmpty()) {
                Toast.makeText(this, "Alle Felder ausfüllen", Toast.LENGTH_SHORT).show();
                return;
            }

            addNewProduct(ean, name, datum);
        });
    }

    private void openCustomDatePicker() {
        // Aktuelles Datum
        final Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);
        int currentMonth = calendar.get(Calendar.MONTH); // 0-based!
        int currentDay = calendar.get(Calendar.DAY_OF_MONTH);

        // Layout mit horizontalem LinearLayout
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setPadding(20, 20, 20, 20);
        layout.setGravity(Gravity.CENTER);

        // Year Picker
        final NumberPicker yearPicker = new NumberPicker(this);
        yearPicker.setMinValue(currentYear);
        yearPicker.setMaxValue(currentYear + 20); // z.B. 20 Jahre in die Zukunft
        yearPicker.setValue(currentYear);

        // Month Picker
        final NumberPicker monthPicker = new NumberPicker(this);
        monthPicker.setMinValue(1);
        monthPicker.setMaxValue(12);
        monthPicker.setValue(currentMonth + 1);

        // Day Picker
        final NumberPicker dayPicker = new NumberPicker(this);
        dayPicker.setMinValue(1);
        dayPicker.setMaxValue(calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
        dayPicker.setValue(currentDay);

        // Monat und Jahr ändern -> Tage aktualisieren
        NumberPicker.OnValueChangeListener dateChangeListener = (picker, oldVal, newVal) -> {
            int year = yearPicker.getValue();
            int month = monthPicker.getValue();
            Calendar tempCal = Calendar.getInstance();
            tempCal.set(Calendar.YEAR, year);
            tempCal.set(Calendar.MONTH, month - 1); // 0-based!
            int maxDay = tempCal.getActualMaximum(Calendar.DAY_OF_MONTH);
            dayPicker.setMaxValue(maxDay);
        };
        yearPicker.setOnValueChangedListener(dateChangeListener);
        monthPicker.setOnValueChangedListener(dateChangeListener);

        // Picker zur Ansicht hinzufügen
        layout.addView(dayPicker);
        layout.addView(monthPicker);
        layout.addView(yearPicker);

        // Dialog anzeigen
        new AlertDialog.Builder(this)
                .setTitle("Ablaufdatum wählen")
                .setView(layout)
                .setPositiveButton("OK", (dialog, which) -> {
                    int day = dayPicker.getValue();
                    int month = monthPicker.getValue();
                    int year = yearPicker.getValue();

                    String dateStr = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month, day);
                    editTextDatum.setText(dateStr);
                })
                .setNegativeButton("Abbrechen", null)
                .show();
    }


    private void checkEan(String ean) {
        String url = baseUrl + "/lookupProductName?ean=" + ean;

        new Thread(() -> {
            try {
                URL apiUrl = new URL(url);
                HttpURLConnection conn = (HttpURLConnection) apiUrl.openConnection();
                conn.setRequestMethod("GET");

                int code = conn.getResponseCode();
                if (code == 200) {
                    InputStream is = conn.getInputStream();
                    BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                    String name = reader.readLine();
                    runOnUiThread(() -> {
                        editTextProduktname.setText(name);
                        editTextProduktname.setVisibility(View.GONE); // weil gefunden
                        Toast.makeText(this, "Produktname gefunden", Toast.LENGTH_SHORT).show();
                    });
                } else {
                    runOnUiThread(() -> {
                        editTextProduktname.setVisibility(View.VISIBLE);
                        Toast.makeText(this, "Produktname nicht gefunden – bitte eingeben", Toast.LENGTH_SHORT).show();
                    });
                }
                conn.disconnect();
            } catch (Exception e) {

                runOnUiThread(() -> Toast.makeText(this, "Fehler beim Abrufen", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void addNewProduct(String ean, String name, String datum) {
        new Thread(() -> {
            try {
                // 1. POST an /addEAN
                URL url1 = new URL(baseUrl + "/addEAN");
                HttpURLConnection conn1 = (HttpURLConnection) url1.openConnection();
                conn1.setRequestMethod("POST");
                conn1.setDoOutput(true);
                conn1.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                String postData1 = "ean=" + URLEncoder.encode(ean, "UTF-8") +
                        "&name=" + URLEncoder.encode(name, "UTF-8");

                try (OutputStream os = conn1.getOutputStream()) {
                    os.write(postData1.getBytes(StandardCharsets.UTF_8));
                }
                conn1.getResponseCode();
                conn1.disconnect();

                // 2. POST an /addProduct
                URL url2 = new URL(baseUrl + "/addProduct");
                HttpURLConnection conn2 = (HttpURLConnection) url2.openConnection();
                conn2.setRequestMethod("POST");
                conn2.setDoOutput(true);
                conn2.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                String postData2 = "name=" + URLEncoder.encode(name, "UTF-8") +
                        "&ablaufdatum=" + URLEncoder.encode(datum, "UTF-8");

                try (OutputStream os = conn2.getOutputStream()) {
                    os.write(postData2.getBytes(StandardCharsets.UTF_8));
                }

                int responseCode = conn2.getResponseCode();
                conn2.disconnect();

                runOnUiThread(() -> {
                    if (responseCode == 200) {
                        Toast.makeText(this, "Produkt hinzugefügt", Toast.LENGTH_SHORT).show();

                        // Felder leeren
                        editTextEan.setText("");
                        editTextProduktname.setText("");
                        editTextDatum.setText("");
                        editTextProduktname.setVisibility(View.GONE);

                    } else if (responseCode == 409) {
                        Toast.makeText(this, "Produktname oder EAN existiert bereits", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Fehler beim Hinzufügen (Code: " + responseCode + ")", Toast.LENGTH_SHORT).show();
                    }

                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Netzwerkfehler", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1234 && resultCode == RESULT_OK && data != null) {
            String ean = data.getStringExtra("ean");
            editTextEan.setText(ean);
        }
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

