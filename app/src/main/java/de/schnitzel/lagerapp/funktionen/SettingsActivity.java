package de.schnitzel.lagerapp.funktionen;


import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import de.schnitzel.lagerapp.API.ApiConfig;
import de.schnitzel.lagerapp.R;

public class SettingsActivity extends AppCompatActivity {
    private EditText editTextEmail;
    private EditText editTextVerificationCode;
    private TextView tvVerificationStatus;
    private Switch switchNotifications;

    private Button btnVerify;

    private Button btnRequestCode;
    private final String baseUrl = ApiConfig.BASE_URL;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);

        // UI-Elemente initialisieren
        editTextEmail = findViewById(R.id.etEmail);
        editTextVerificationCode = findViewById(R.id.etVerificationCode);
        tvVerificationStatus = findViewById(R.id.tvVerificationStatus);
        switchNotifications = findViewById(R.id.switchNotifications);
        btnRequestCode = findViewById(R.id.btnRequestCode);
        btnVerify = findViewById(R.id.btnVerify);
        Button btnSaveEmail = findViewById(R.id.btnSaveEmail);

        String email = prefs.getString("email", "null");
        String token = prefs.getString("token", "null");

        // Aktuelle E-Mail-Adresse und Status laden
        loadCurrentSettings(prefs);

        btnSaveEmail.setOnClickListener(v -> {
            String etemail = editTextEmail.getText().toString().trim();
            if (isValidEmail(etemail)) {
                saveEmail(etemail, prefs);
            } else {
                Toast.makeText(this, "Bitte gültige E-Mail-Adresse eingeben", Toast.LENGTH_SHORT).show();
            }
        });

        btnRequestCode.setOnClickListener(v -> {

            if (!email.equals("null") || !token.equals("null")) {
                requestVerificationCode(email, token);
            } else {
                Toast.makeText(this, "Bitte gültige E-Mail-Adresse eingeben", Toast.LENGTH_SHORT).show();
            }
        });

        btnVerify.setOnClickListener(v -> {
            String code = editTextVerificationCode.getText().toString().trim();
            if (code.length() == 6) {
                verifyCode(email, code, token, prefs);
            } else {
                Toast.makeText(this, "Bitte gültigen 6-stelligen Code eingeben", Toast.LENGTH_SHORT).show();
            }
        });

        switchNotifications.setOnClickListener((buttonView) -> {
            if (prefs.getBoolean("verify", false)) {
                setNotificationPreference(email, true, token, prefs);
                prefs.edit().putBoolean("verify", true).apply();
            } else {
                switchNotifications.setChecked(false);
                setNotificationPreference(email, false, token, prefs);
                prefs.edit().putBoolean("verify", false).apply();
                Toast.makeText(this, "E-Mail muss erst verifiziert werden", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadCurrentSettings(SharedPreferences prefs) {
        new Thread(() -> {
            try {
                //Email anzeigen
                String email = prefs.getString("email", "null");
                if (!email.equals("null")) {
                    runOnUiThread(() -> editTextEmail.setText(email));
                }
                // Verifizierungsstatus anzeigen
                boolean verified = prefs.getBoolean("verify", false);
                runOnUiThread(() -> {
                    if (verified) {
                        tvVerificationStatus.setText("Verifiziert");
                        tvVerificationStatus.setTextColor(Color.GREEN);
                        switchNotifications.setEnabled(true);
                        btnVerify.setEnabled(false);
                        btnRequestCode.setEnabled(false);
                    } else {
                        tvVerificationStatus.setText("Nicht verifiziert");
                        tvVerificationStatus.setTextColor(Color.RED);
                        switchNotifications.setEnabled(false);
                        btnVerify.setEnabled(true);
                        btnRequestCode.setEnabled(true);
                    }
                });

                //Notify Status anzeigen
                boolean notify = prefs.getBoolean("notify", false);
                runOnUiThread(() -> switchNotifications.setChecked(notify));

            } catch (Exception e) {
                Log.e("loadSett", "Error: " + e);
            }
        }).start();
    }

    private void requestVerificationCode(String email, String token) {
        new Thread(() -> {
            try {
                URL url = new URL(baseUrl + "/requestVerificode");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                String postData = "email=" + URLEncoder.encode(email, "UTF-8") + "&token=" + token;
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(postData.getBytes(StandardCharsets.UTF_8));
                }
                int responseCode = conn.getResponseCode();

                runOnUiThread(() -> {
                    if (responseCode == 200) {
                        Toast.makeText(this, "Verifizierungscode wurde gesendet", Toast.LENGTH_SHORT).show();
                        btnRequestCode.setEnabled(false);

                        new CountDownTimer(60000, 1000) {
                            @SuppressLint("SetTextI18n")
                            public void onTick(long millisUntilFinished) {
                                btnRequestCode.setText("Erneut senden in " + millisUntilFinished / 1000 + "s");
                            }

                            @SuppressLint("SetTextI18n")
                            public void onFinish() {
                                btnRequestCode.setEnabled(true);
                                btnRequestCode.setText("Code erneut anfordern");
                            }
                        }.start();

                    } else {
                        Toast.makeText(this, "Fehler beim Senden des Codes" + responseCode, Toast.LENGTH_SHORT).show();

                    }
                });
                conn.disconnect();
            } catch (Exception e) {
                Log.e("rqv", "Error: "+ e);
                runOnUiThread(() -> Toast.makeText(this, "Netzwerkfehler", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void verifyCode(String email, String code, String token, SharedPreferences prefs) {
        new Thread(() -> {
            try {
                URL url = new URL(baseUrl + "/verifyCode");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                String postData = "email=" + URLEncoder.encode(email, "UTF-8") + "&code=" + URLEncoder.encode(code, "UTF-8") + "&token=" + token;
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(postData.getBytes(StandardCharsets.UTF_8));
                }

                int responseCode = conn.getResponseCode();
                runOnUiThread(() -> {
                    if (responseCode == 200) {
                        Toast.makeText(this, "E-Mail erfolgreich verifiziert", Toast.LENGTH_SHORT).show();
                        prefs.edit().putBoolean("verify", true).apply();
                        loadCurrentSettings(prefs);
                    } else {
                        Toast.makeText(this, "Ungültiger Code", Toast.LENGTH_SHORT).show();
                    }
                });
                conn.disconnect();
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Netzwerkfehler", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void setNotificationPreference(String email, boolean notify, String token, SharedPreferences prefs) {
        new Thread(() -> {
            try {
                URL url = new URL(baseUrl + "/setNotifyPreference");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                String postData = null;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    postData = "email=" + URLEncoder.encode(email, StandardCharsets.UTF_8) + "&token=" + token;
                }

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(postData.getBytes(StandardCharsets.UTF_8));
                }

                int responseCode = conn.getResponseCode();
                runOnUiThread(() -> {
                    if (responseCode == 200) {
                        prefs.edit().putBoolean("notify", notify).apply();
                        Toast.makeText(this, "Benachrichtigungseinstellungen gespeichert", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Fehler beim Speichern der Einstellungen", Toast.LENGTH_SHORT).show();
                        switchNotifications.setChecked(!notify);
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


    private void saveEmail(String email, SharedPreferences prefs) {
        new Thread(() -> {
            try {
                int id = prefs.getInt("app_id", -1);
                String token = prefs.getString("token", null);
                Log.v("test", token + " " + id);
                if (id == -1 || token == null) {
                    runOnUiThread(() -> Toast.makeText(this, "App-ID oder Token fehlt", Toast.LENGTH_SHORT).show());
                    return;
                }

                URL url = new URL(baseUrl + "/setEmail");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                String postData = "email=" + URLEncoder.encode(email, "UTF-8") +
                        "&id=" + id +
                        "&token=" + URLEncoder.encode(token, "UTF-8");

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(postData.getBytes(StandardCharsets.UTF_8));
                }

                int responseCode = conn.getResponseCode();
                runOnUiThread(() -> {
                    if (responseCode == 200) {
                        Toast.makeText(this, "E-Mail-Adresse gespeichert", Toast.LENGTH_SHORT).show();
                        prefs.edit().putString("email", email).apply();
                        prefs.edit().putBoolean("verify", false).apply();
                        prefs.edit().putBoolean("notify", false).apply();
                        loadCurrentSettings(prefs);
                    } else if (responseCode == 409) {
                        Toast.makeText(this, "Diese E-Mail wird bereits verwendet", Toast.LENGTH_SHORT).show();
                    } else if (responseCode == 401) {
                        Toast.makeText(this, "Ungültiger Token", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Fehler beim Speichern", Toast.LENGTH_SHORT).show();
                    }
                });

                conn.disconnect();
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Netzwerkfehler", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private boolean isValidEmail(String email) {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
}