package com.example.gestionu;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONObject;

public class DetailActivity extends AppCompatActivity {

    private TextView tvDetailId;
    private TextView tvDetailMatricule;
    private TextView tvDetailNom;
    private TextView tvDetailPrenom;
    private TextView tvDetailFiliere;
    private TextView tvDetailError;
    private JSONObject currentStudent;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        tvDetailId = findViewById(R.id.tvDetailId);
        tvDetailMatricule = findViewById(R.id.tvDetailMatricule);
        tvDetailNom = findViewById(R.id.tvDetailNom);
        tvDetailPrenom = findViewById(R.id.tvDetailPrenom);
        tvDetailFiliere = findViewById(R.id.tvDetailFiliere);
        tvDetailError = findViewById(R.id.tvDetailError);

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
        int etudiantId = getIntent().getIntExtra("etudiant_id", -1);
        String token = getIntent().getStringExtra("token");

        Button btnEdit = findViewById(R.id.btnEdit);
        btnEdit.setOnClickListener(v -> {
            if (currentStudent != null) {
                MainActivity.showStudentEditor(
                        DetailActivity.this,
                        token,
                        currentStudent,
                        this::finish
                );
            }
        });

        if (etudiantId <= 0 || token == null) {
            tvDetailError.setText("Informations de l'étudiant manquantes.");
            tvDetailError.setVisibility(View.VISIBLE);
            return;
        }

        loadStudentDetails(etudiantId, token);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    private void loadStudentDetails(int etudiantId, String token) {
        tvDetailMatricule.setText("Chargement...");

        executor.execute(() -> {
            try {
                MainActivity.ApiResponse response = MainActivity.request(
                        "GET",
                        MainActivity.API_BASE + "/etudiants/" + etudiantId,
                        token,
                        null
                );

                JSONObject json = new JSONObject(response.body);
                JSONObject data = json.optJSONObject("data");

                mainHandler.post(() -> {
                    if (response.code >= 200 && response.code < 300 && data != null) {
                        currentStudent = data;
                        tvDetailId.setText("Identifiant : " + data.optString("id"));
                        tvDetailMatricule.setText("Matricule : " + data.optString("matricule"));
                        tvDetailNom.setText("Nom : " + data.optString("nom"));
                        tvDetailPrenom.setText("Prénom : " + data.optString("prenom"));

                        JSONObject filiere = data.optJSONObject("filiere");
                        if (filiere != null) {
                            String filiereText = "Filière : " + filiere.optString("nom")
                                    + " (" + filiere.optString("code") + ")";
                            String desc = filiere.optString("description", "");
                            if (!desc.isEmpty() && !"null".equals(desc)) {
                                filiereText += " — " + desc;
                            }
                            tvDetailFiliere.setText(filiereText);
                        } else {
                            tvDetailFiliere.setText("Filière : Non renseignée");
                        }
                    } else {
                        tvDetailMatricule.setText("");
                        tvDetailError.setText(json.optString("message", "Impossible de charger cet étudiant."));
                        tvDetailError.setVisibility(View.VISIBLE);
                    }
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    tvDetailMatricule.setText("");
                    tvDetailError.setText("Erreur réseau lors du chargement des détails.");
                    tvDetailError.setVisibility(View.VISIBLE);
                });
            }
        });
    }
}
