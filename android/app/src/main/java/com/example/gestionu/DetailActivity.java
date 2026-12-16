package com.example.gestionu;

import android.Manifest;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONObject;

public class DetailActivity extends AppCompatActivity {

    private TextView tvDetailId;
    private TextView tvDetailMatricule;
    private TextView tvDetailNom;
    private TextView tvDetailPrenom;
    private TextView tvDetailEmail;
    private TextView tvDetailTelephone;
    private TextView tvDetailDateNaissance;
    private TextView tvDetailFiliere;
    private TextView tvDetailError;
    private ImageView ivStudentPhoto;
    private LinearProgressIndicator photoProgress;
    private LinearLayout photoActions;
    private MaterialButton btnTakePhoto;
    private Uri cameraPhotoUri;
    private JSONObject currentStudent;
    private int etudiantId;
    private String token;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private final ActivityResultLauncher<String> cameraPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    openCamera();
                } else {
                    Toast.makeText(this, "La permission caméra est nécessaire.", Toast.LENGTH_LONG).show();
                }
            });

    private final ActivityResultLauncher<Uri> takePicture =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success && cameraPhotoUri != null) {
                    ivStudentPhoto.setVisibility(View.VISIBLE);
                    Glide.with(this).load(cameraPhotoUri).transform(new CircleCrop())
                            .placeholder(R.drawable.ic_default_avatar)
                            .into(ivStudentPhoto);
                    photoActions.setVisibility(View.VISIBLE);
                    btnTakePhoto.setText("Photo prise");
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        tvDetailId = findViewById(R.id.tvDetailId);
        tvDetailMatricule = findViewById(R.id.tvDetailMatricule);
        tvDetailNom = findViewById(R.id.tvDetailNom);
        tvDetailPrenom = findViewById(R.id.tvDetailPrenom);
        tvDetailEmail = findViewById(R.id.tvDetailEmail);
        tvDetailTelephone = findViewById(R.id.tvDetailTelephone);
        tvDetailDateNaissance = findViewById(R.id.tvDetailDateNaissance);
        tvDetailFiliere = findViewById(R.id.tvDetailFiliere);
        tvDetailError = findViewById(R.id.tvDetailError);
        ivStudentPhoto = findViewById(R.id.ivStudentPhoto);
        photoProgress = findViewById(R.id.photoProgress);
        photoActions = findViewById(R.id.photoActions);
        btnTakePhoto = findViewById(R.id.btnTakePhoto);
        MaterialButton btnSendPhoto = findViewById(R.id.btnSendPhoto);
        MaterialButton btnRetakePhoto = findViewById(R.id.btnRetakePhoto);

        animateDetailCards();

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
        etudiantId = getIntent().getIntExtra("etudiant_id", -1);
        token = getIntent().getStringExtra("token");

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

        btnTakePhoto.setOnClickListener(v -> requestCameraPermission());
        btnRetakePhoto.setOnClickListener(v -> openCamera());
        btnSendPhoto.setOnClickListener(v -> sendCapturedPhoto());
    }

    private void animateDetailCards() {
        View profileCard = findViewById(R.id.detailProfileCard);
        View infoCard = findViewById(R.id.detailInfoCard);
        DecelerateInterpolator interpolator = new DecelerateInterpolator();
        float offset = 16f * getResources().getDisplayMetrics().density;

        View[] cards = { profileCard, infoCard };
        for (int i = 0; i < cards.length; i++) {
            View card = cards[i];
            if (card != null) {
                card.setAlpha(0f);
                card.setTranslationY(offset);
                card.animate()
                        .alpha(1f)
                        .translationY(0f)
                        .setStartDelay(i * 90L)
                        .setDuration(280L)
                        .setInterpolator(interpolator)
                        .start();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    private void requestCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            cameraPermission.launch(Manifest.permission.CAMERA);
        }
    }

    private void openCamera() {
        try {
            File picturesDir = new File(getExternalFilesDir(null), "Pictures");
            if (!picturesDir.exists() && !picturesDir.mkdirs()) {
                throw new Exception("Dossier photo indisponible.");
            }
            File photoFile = new File(picturesDir, "etudiant_" + System.currentTimeMillis() + ".jpg");
            cameraPhotoUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    photoFile
            );
            takePicture.launch(cameraPhotoUri);
        } catch (Exception exception) {
            Toast.makeText(this,
                    "Impossible d’ouvrir la caméra.", Toast.LENGTH_LONG).show();
        }
    }

    private void sendCapturedPhoto() {
        if (cameraPhotoUri == null || token == null || etudiantId <= 0) {
            Toast.makeText(this, "Prenez une photo avant l’envoi.", Toast.LENGTH_LONG).show();
            return;
        }

        photoProgress.setVisibility(View.VISIBLE);
        btnTakePhoto.setEnabled(false);
        photoActions.setVisibility(View.GONE);

        executor.execute(() -> {
            try {
                MainActivity.ApiResponse response = MainActivity.uploadPhoto(
                        etudiantId,
                        token,
                        cameraPhotoUri,
                        this
                );
                JSONObject json = new JSONObject(response.body);
                JSONObject data = json.optJSONObject("data");

                mainHandler.post(() -> {
                    photoProgress.setVisibility(View.GONE);
                    btnTakePhoto.setEnabled(true);
                    if (response.code >= 200 && response.code < 300) {
                        photoActions.setVisibility(View.GONE);
                        btnTakePhoto.setText("Prendre une nouvelle photo");
                        if (data != null) {
                            loadStudentDetails(etudiantId, token);
                        }
                        Toast.makeText(this,
                                json.optString("message", "Photo envoyée avec succès."),
                                Toast.LENGTH_LONG).show();
                    } else {
                        photoActions.setVisibility(View.VISIBLE);
                        Toast.makeText(this,
                                MainActivity.responseMessage(json,
                                        "Erreur lors de l’envoi de la photo."),
                                Toast.LENGTH_LONG).show();
                    }
                });
            } catch (Exception exception) {
                mainHandler.post(() -> {
                    photoProgress.setVisibility(View.GONE);
                    btnTakePhoto.setEnabled(true);
                    photoActions.setVisibility(View.VISIBLE);
                    Toast.makeText(this,
                            "Réseau indisponible ou photo trop lourde.",
                            Toast.LENGTH_LONG).show();
                });
            }
        });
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
                        String photoUrl = data.optString("photo_url", "");
                        Glide.with(DetailActivity.this)
                                .load(photoUrl.isEmpty() || "null".equals(photoUrl) ? null : photoUrl)
                                .transform(new CircleCrop())
                                .placeholder(R.drawable.ic_default_avatar)
                                .error(R.drawable.ic_default_avatar)
                                .into(ivStudentPhoto);
                        tvDetailId.setText("Identifiant : " + data.optString("id"));
                        tvDetailMatricule.setText("Matricule : " + data.optString("matricule"));
                        tvDetailNom.setText("Nom : " + data.optString("nom"));
                        tvDetailPrenom.setText("Prénom : " + data.optString("prenom"));
                        String email = data.optString("email", "");
                        tvDetailEmail.setText("E-mail : " + (email.isEmpty() || "null".equals(email) ? "Non renseigné" : email));
                        String telephone = data.optString("telephone", "");
                        tvDetailTelephone.setText("Téléphone : " + (telephone.isEmpty() || "null".equals(telephone) ? "Non renseigné" : telephone));
                        String dateNaissance = data.optString("date_naissance", "");
                        tvDetailDateNaissance.setText("Date de naissance : " + (dateNaissance.isEmpty() || "null".equals(dateNaissance) ? "Non renseignée" : dateNaissance));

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
