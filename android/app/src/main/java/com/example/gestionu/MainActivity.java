package com.example.gestionu;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    public static final String API_BASE = "http://10.0.2.2:8000/api";
    private static final String PREFS_NAME = "gestionu_prefs";
    private static final String KEY_TOKEN = "auth_token";

    private LinearLayout loginLayout;
    private LinearLayout studentsLayout;
    private EditText etEmail;
    private EditText etPassword;
    private EditText etSearch;
    private TextView tvLoginError;
    private TextView tvStatus;
    private Button btnLogin;
    private Button btnLogout;
    private Button btnSearch;
    private ListView lvEtudiants;

    private final List<Integer> studentIds = new ArrayList<>();
    private final List<String> studentLabels = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        loginLayout = findViewById(R.id.loginLayout);
        studentsLayout = findViewById(R.id.studentsLayout);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etSearch = findViewById(R.id.etSearch);
        tvLoginError = findViewById(R.id.tvLoginError);
        tvStatus = findViewById(R.id.tvStatus);
        btnLogin = findViewById(R.id.btnLogin);
        btnLogout = findViewById(R.id.btnLogout);
        btnSearch = findViewById(R.id.btnSearch);
        lvEtudiants = findViewById(R.id.lvEtudiants);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, studentLabels);
        lvEtudiants.setAdapter(adapter);

        btnLogin.setOnClickListener(v -> performLogin());
        btnSearch.setOnClickListener(v -> loadStudents(etSearch.getText().toString().trim()));
        btnLogout.setOnClickListener(v -> performLogout());

        lvEtudiants.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < studentIds.size()) {
                Intent intent = new Intent(MainActivity.this, DetailActivity.class);
                intent.putExtra("etudiant_id", studentIds.get(position));
                intent.putExtra("token", getToken());
                startActivity(intent);
            }
        });

        refreshScreen();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    private String getToken() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getString(KEY_TOKEN, null);
    }

    private void saveToken(String token) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit().putString(KEY_TOKEN, token).apply();
    }

    private void clearToken() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit().remove(KEY_TOKEN).apply();
    }

    private void refreshScreen() {
        String token = getToken();
        if (token == null || token.isEmpty()) {
            loginLayout.setVisibility(View.VISIBLE);
            studentsLayout.setVisibility(View.GONE);
            btnLogout.setVisibility(View.GONE);
        } else {
            loginLayout.setVisibility(View.GONE);
            studentsLayout.setVisibility(View.VISIBLE);
            btnLogout.setVisibility(View.VISIBLE);
            loadStudents(etSearch.getText().toString().trim());
        }
    }

    private void performLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        tvLoginError.setVisibility(View.GONE);

        if (email.isEmpty() || password.isEmpty()) {
            tvLoginError.setText("Veuillez saisir l'e-mail et le mot de passe.");
            tvLoginError.setVisibility(View.VISIBLE);
            return;
        }

        btnLogin.setEnabled(false);

        executor.execute(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("email", email);
                body.put("password", password);

                ApiResponse response = request("POST", API_BASE + "/login", null, body.toString());
                JSONObject json = new JSONObject(response.body);

                mainHandler.post(() -> {
                    btnLogin.setEnabled(true);
                    if (response.code >= 200 && response.code < 300 && json.has("token")) {
                        saveToken(json.optString("token"));
                        etPassword.setText("");
                        refreshScreen();
                    } else {
                        tvLoginError.setText(json.optString("message", "Identifiants incorrects."));
                        tvLoginError.setVisibility(View.VISIBLE);
                    }
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    btnLogin.setEnabled(true);
                    tvLoginError.setText("Impossible de contacter le serveur Laravel.");
                    tvLoginError.setVisibility(View.VISIBLE);
                });
            }
        });
    }

    private void loadStudents(String query) {
        String token = getToken();
        if (token == null) {
            refreshScreen();
            return;
        }

        tvStatus.setText("Chargement...");
        tvStatus.setVisibility(View.VISIBLE);

        executor.execute(() -> {
            try {
                String url = API_BASE + "/etudiants";
                if (!query.isEmpty()) {
                    url += "?q=" + URLEncoder.encode(query, "UTF-8");
                }

                ApiResponse response = request("GET", url, token, null);

                if (response.code == 401) {
                    mainHandler.post(() -> {
                        clearToken();
                        refreshScreen();
                    });
                    return;
                }

                JSONObject json = new JSONObject(response.body);
                JSONArray data = json.optJSONArray("data");

                List<Integer> newIds = new ArrayList<>();
                List<String> newLabels = new ArrayList<>();

                if (data != null) {
                    for (int i = 0; i < data.length(); i++) {
                        JSONObject item = data.getJSONObject(i);
                        int id = item.getInt("id");
                        String matricule = item.optString("matricule");
                        String nom = item.optString("nom");
                        String prenom = item.optString("prenom");
                        JSONObject filiere = item.optJSONObject("filiere");
                        String filiereNom = filiere != null ? filiere.optString("nom") : "";

                        newIds.add(id);
                        newLabels.add(nom + " " + prenom + "\n" + matricule + " • " + filiereNom);
                    }
                }

                mainHandler.post(() -> {
                    studentIds.clear();
                    studentIds.addAll(newIds);
                    studentLabels.clear();
                    studentLabels.addAll(newLabels);
                    adapter.notifyDataSetChanged();

                    if (studentLabels.isEmpty()) {
                        tvStatus.setText("Aucun étudiant trouvé.");
                        tvStatus.setVisibility(View.VISIBLE);
                    } else {
                        tvStatus.setVisibility(View.GONE);
                    }
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    tvStatus.setText("Erreur de chargement depuis l'API.");
                    tvStatus.setVisibility(View.VISIBLE);
                });
            }
        });
    }

    private void performLogout() {
        String token = getToken();
        clearToken();
        refreshScreen();

        if (token != null) {
            executor.execute(() -> {
                try {
                    request("POST", API_BASE + "/logout", token, "{}");
                } catch (Exception ignored) {
                }
            });
        }
    }

    public static ApiResponse request(String method, String urlString, String token, String jsonBody) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod(method);
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(8000);
        conn.setRequestProperty("Accept", "application/json");

        if (token != null && !token.isEmpty()) {
            conn.setRequestProperty("Authorization", "Bearer " + token);
        }

        if (jsonBody != null) {
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setDoOutput(true);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
            }
        }

        int code = conn.getResponseCode();
        InputStream is = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
        StringBuilder sb = new StringBuilder();
        if (is != null) {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
            }
        }
        conn.disconnect();
        return new ApiResponse(code, sb.toString());
    }

    public static class ApiResponse {
        public final int code;
        public final String body;

        public ApiResponse(int code, String body) {
            this.code = code;
            this.body = body;
        }
    }
}
