package de.schnitzel.lagerapp.API;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.UUID;

public class SyncWithServer {

    private static SharedPreferences prefs;

    public static void init(Context context) {
        prefs = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
    }

    public static void syncWithServer() {
        new Thread(() -> {
            try {
                int savedId = prefs.getInt("app_id", -1);
                String token = prefs.getString("token", null);

                if(token == null){
                    token = UUID.randomUUID().toString();
                    prefs.edit().putString("token", token).apply();
                }

                String urlStr = ApiConfig.BASE_URL + "/appSync";

                if (savedId != -1) {
                    urlStr += "?id=" + savedId + "&token=" + token;
                } else {
                    urlStr += "?token=" + token;
                }

                Log.v("sync", "id" + savedId);

                URL url = new URL(urlStr);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                int code = conn.getResponseCode();
                if (code == 200) {
                    InputStream is = conn.getInputStream();
                    BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                    StringBuilder result = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        result.append(line);
                    }

                    JSONObject json = new JSONObject(result.toString());
                    int id = json.getInt("id");
                    if (savedId != id) {
                        prefs.edit().putInt("app_id", id).apply();
                        Log.e("sync", "Neue ID gespeichert: " + id);
                    }

                    String email = json.getString("email");
                    if (!(email.equals(prefs.getString("email", " ")))) {
                        prefs.edit().putString("email", email).apply();
                        Log.e("sync", "Neue Email gespeichert: " + email);
                    }

                    boolean notify = json.getBoolean("notify");
                    if(prefs.getBoolean("notify", false) != notify){
                        prefs.edit().putBoolean("notify", notify).apply();
                        Log.e("sync", "Notify geändert: " + notify);
                    }

                    boolean verify = json.getBoolean("verified");
                    if(prefs.getBoolean("verify", false) != verify){
                        prefs.edit().putBoolean("verify", verify).apply();
                        Log.e("sync", "Verify geändert: " + verify);
                    }
                } else {
                    Log.e("Sync", "Fehler beim Sync: Code " + code);
                }

                conn.disconnect();
            } catch (Exception e) {
                Log.e("sync", "error: " + e);
            }
        }).start();
    }
}
