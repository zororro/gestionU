package com.example.gestionu;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    public static final String API_BASE = "http://10.0.2.2:8000/api";
    private static final String PREFS_NAME = "gestionu_prefs";
    private static final String KEY_TOKEN = "auth_token";
    private static final String KEY_NAME = "user_name";
    private static final String KEY_EMAIL = "user_email";
    private static final int TAB_HOME = 1;
    private static final int TAB_SEARCH = 2;
    private static final int TAB_FILIERES = 3;
    private static final int TAB_ACCOUNT = 4;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private FrameLayout contentFrame;
    private BottomNavigationView bottomNavigation;
    private int activeTab = TAB_HOME;
    private int searchPage = 1;
    private int searchLastPage = 1;
    private String currentQuery = "";
    private boolean registerMode;
    private boolean refreshOnResume;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("gestionU");
        toolbar.setSubtitle("Portail universitaire • " + getAcademicYear());

        contentFrame = findViewById(R.id.contentFrame);
        bottomNavigation = findViewById(R.id.bottomNavigation);
        addNavigationItems();
        bottomNavigation.setOnItemSelectedListener(item -> {
            showTab(item.getItemId());
            return true;
        });
        bottomNavigation.setSelectedItemId(TAB_HOME);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (refreshOnResume) {
            refreshOnResume = false;
            showTab(activeTab);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    private void addNavigationItems() {
        Menu menu = bottomNavigation.getMenu();
        menu.add(Menu.NONE, TAB_HOME, Menu.NONE, "Accueil")
                .setIcon(R.drawable.ic_nav_home)
                .setCheckable(true);
        menu.add(Menu.NONE, TAB_SEARCH, Menu.NONE, "Recherche")
                .setIcon(R.drawable.ic_nav_search)
                .setCheckable(true);
        menu.add(Menu.NONE, TAB_FILIERES, Menu.NONE, "Filières")
                .setIcon(R.drawable.ic_nav_filieres)
                .setCheckable(true);
        menu.add(Menu.NONE, TAB_ACCOUNT, Menu.NONE, "Compte")
                .setIcon(R.drawable.ic_nav_account)
                .setCheckable(true);
    }

    private void showTab(int tab) {
        activeTab = tab;
        View page;
        if (tab == TAB_SEARCH) {
            page = createSearchPage();
        } else if (tab == TAB_FILIERES) {
            page = createFilieresPage();
        } else if (tab == TAB_ACCOUNT) {
            page = createAccountPage();
        } else {
            page = createHomePage();
        }

        contentFrame.removeAllViews();
        contentFrame.addView(page);
        page.setAlpha(0f);
        page.setTranslationY(dp(10));
        page.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(220L)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private View createHomePage() {
        LinearLayout page = createPage();
        String name = getPreferences().getString(KEY_NAME, "");
        String token = getToken();

        page.addView(createHomeHero(name));

        addSectionTitle(page, "Statistiques universitaires");

        TextView studentCount = new TextView(this);
        TextView studentHint = new TextView(this);
        TextView filiereCount = new TextView(this);
        TextView filiereHint = new TextView(this);
        TextView teacherCount = new TextView(this);
        TextView teacherHint = new TextView(this);
        TextView courseCount = new TextView(this);
        TextView courseHint = new TextView(this);

        LinearLayout rowOne = new LinearLayout(this);
        rowOne.setOrientation(LinearLayout.HORIZONTAL);
        View studentsStatCard = createStatCard("Étudiants", studentCount, studentHint,
                R.drawable.ic_stat_students, R.color.sage_soft, R.color.olive_dark);
        studentsStatCard.setOnClickListener(v -> selectTab(TAB_SEARCH));
        rowOne.addView(studentsStatCard,
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams rightColOne = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        rightColOne.leftMargin = dp(12);
        View filieresStatCard = createStatCard("Filières", filiereCount, filiereHint,
                R.drawable.ic_stat_filieres, R.color.sage_soft, R.color.olive_dark);
        filieresStatCard.setOnClickListener(v -> selectTab(TAB_FILIERES));
        rowOne.addView(filieresStatCard, rightColOne);
        page.addView(rowOne);

        LinearLayout rowTwo = new LinearLayout(this);
        rowTwo.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowTwoParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rowTwoParams.topMargin = dp(2);
        rowTwo.setLayoutParams(rowTwoParams);
        View teachersStatCard = createStatCard("Enseignants", teacherCount, teacherHint,
                R.drawable.ic_stat_teachers, R.color.beige_gold_soft, R.color.olive_dark);
        teachersStatCard.setOnClickListener(v -> openProtectedListDialog(
                "Enseignants", "/enseignants", true));
        rowTwo.addView(teachersStatCard,
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams rightColTwo = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        rightColTwo.leftMargin = dp(12);
        View coursesStatCard = createStatCard("Cours", courseCount, courseHint,
                R.drawable.ic_stat_courses, R.color.beige_gold_soft, R.color.olive_dark);
        coursesStatCard.setOnClickListener(v -> openProtectedListDialog(
                "Cours", "/cours", false));
        rowTwo.addView(coursesStatCard, rightColTwo);
        page.addView(rowTwo);

        TextView statsNotice = createStatus("");
        statsNotice.setVisibility(View.GONE);
        page.addView(statsNotice);

        LinearLayout quickActions = new LinearLayout(this);
        quickActions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams quickParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        quickParams.topMargin = dp(6);
        quickActions.setLayoutParams(quickParams);

        MaterialButton btnGoSearch = createActionButton("Rechercher", v -> selectTab(TAB_SEARCH));
        LinearLayout.LayoutParams btnSearchParams = new LinearLayout.LayoutParams(0, dp(48), 1f);
        btnGoSearch.setLayoutParams(btnSearchParams);
        quickActions.addView(btnGoSearch);

        MaterialButton btnGoFilieres = createActionButton("Voir les filières", v -> selectTab(TAB_FILIERES));
        btnGoFilieres.setBackgroundTintList(ColorStateList.valueOf(color(R.color.beige_gold)));
        btnGoFilieres.setTextColor(color(R.color.text_main));
        LinearLayout.LayoutParams btnFiliereParams = new LinearLayout.LayoutParams(0, dp(48), 1f);
        btnFiliereParams.leftMargin = dp(10);
        btnGoFilieres.setLayoutParams(btnFiliereParams);
        quickActions.addView(btnGoFilieres);
        page.addView(quickActions);

        addSectionTitle(page, "Derniers étudiants");
        TextView status = createStatus("Chargement des dernières informations...");
        ProgressBar loading = createProgressBar();
        page.addView(loading);
        page.addView(status);
        LinearLayout latestStudents = new LinearLayout(this);
        latestStudents.setOrientation(LinearLayout.VERTICAL);
        page.addView(latestStudents);

        loadPublicStats(studentCount, studentHint, filiereCount, filiereHint, statsNotice);
        if (token == null) {
            teacherCount.setText("—");
            teacherHint.setText("Connexion requise");
            courseCount.setText("—");
            courseHint.setText("Connexion requise");
            loading.setVisibility(View.GONE);
            status.setText("Connectez-vous pour consulter les derniers étudiants, enseignants et cours.");
            page.addView(createActionButton("Ouvrir mon compte", v -> selectTab(TAB_ACCOUNT)));
        } else {
            loadProtectedCount("/enseignants", "enseignant", teacherCount, teacherHint, statsNotice);
            loadProtectedCount("/cours", "cours", courseCount, courseHint, statsNotice);
            loadLatestStudents(token, latestStudents, status, loading);
        }
        return wrapPage(page);
    }

    private LinearLayout createHomeHero(String name) {
        LinearLayout hero = createColumn();
        hero.setBackgroundResource(R.drawable.bg_hero_card);
        hero.setPadding(dp(18), dp(18), dp(18), dp(20));
        LinearLayout.LayoutParams heroParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        heroParams.bottomMargin = dp(6);
        hero.setLayoutParams(heroParams);

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);

        TextView yearBadge = new TextView(this);
        yearBadge.setText(getString(R.string.academic_year_label, getAcademicYear()));
        yearBadge.setTextColor(color(R.color.white));
        yearBadge.setTextSize(12);
        yearBadge.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        yearBadge.setBackgroundResource(R.drawable.bg_pill_translucent);
        yearBadge.setPadding(dp(12), dp(5), dp(12), dp(5));
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        topBar.addView(yearBadge, badgeParams);

        View spacer = new View(this);
        topBar.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

        FrameLayout bellWrapper = new FrameLayout(this);
        bellWrapper.setBackgroundResource(R.drawable.bg_pill_translucent);
        bellWrapper.setPadding(dp(8), dp(8), dp(8), dp(8));
        bellWrapper.setContentDescription("Notifications (icône décorative)");
        ImageView bellIcon = new ImageView(this);
        bellIcon.setImageResource(R.drawable.ic_notifications);
        bellWrapper.addView(bellIcon, new FrameLayout.LayoutParams(dp(20), dp(20)));
        bellWrapper.setOnClickListener(v -> Toast.makeText(this,
                getString(R.string.notification_decorative_msg), Toast.LENGTH_SHORT).show());
        topBar.addView(bellWrapper, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        hero.addView(topBar);

        TextView title = addText(hero,
                name.isEmpty() ? "Bienvenue sur gestionU" : "Bonjour, " + name,
                23, color(R.color.white), true);
        LinearLayout.LayoutParams titleParams = (LinearLayout.LayoutParams) title.getLayoutParams();
        titleParams.topMargin = dp(14);
        title.setLayoutParams(titleParams);

        addText(hero, "Consultez les statistiques et gérez votre université.",
                14, color(R.color.toolbar_subtitle), false);
        return hero;
    }

    private View createSearchPage() {
        LinearLayout page = createPage();
        addHeading(page, "Recherche", "Cherchez un étudiant par nom, prénom, matricule ou e-mail.");

        String token = getToken();
        if (token != null) {
            MaterialButton addStudentBtn = createActionButton("+ Ajouter un étudiant",
                    v -> showStudentEditor(this, token, null, () -> showTab(TAB_SEARCH)));
            addStudentBtn.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(48)));
            page.addView(addStudentBtn);
        }

        MaterialCardView searchCard = createCard();
        LinearLayout.LayoutParams searchCardParams = (LinearLayout.LayoutParams) searchCard.getLayoutParams();
        searchCardParams.topMargin = dp(10);
        searchCard.setLayoutParams(searchCardParams);

        LinearLayout searchRow = new LinearLayout(this);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);
        currentQuery = "";
        searchPage = 1;
        searchLastPage = 1;

        EditText searchInput = createInput("Nom, matricule, e-mail", InputType.TYPE_CLASS_TEXT);
        searchInput.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(0, dp(48), 1f);
        searchInput.setLayoutParams(inputParams);
        searchRow.addView(searchInput);
        MaterialButton searchButton = createActionButton("Chercher", null);
        LinearLayout.LayoutParams searchButtonParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(46));
        searchButtonParams.leftMargin = dp(8);
        searchRow.addView(searchButton, searchButtonParams);
        searchCard.addView(searchRow);
        page.addView(searchCard);

        ProgressBar loading = createProgressBar();
        loading.setVisibility(View.GONE);
        TextView status = createStatus("");
        status.setVisibility(View.GONE);
        TextView resultsSummary = createStatus("");
        resultsSummary.setVisibility(View.GONE);
        page.addView(loading);
        page.addView(status);
        page.addView(resultsSummary);

        LinearLayout results = new LinearLayout(this);
        results.setOrientation(LinearLayout.VERTICAL);
        page.addView(results);

        MaterialButton loadMore = createActionButton("Charger plus", null);
        loadMore.setVisibility(View.GONE);
        page.addView(loadMore);

        if (token == null) {
            showLoginPrompt(page);
            searchCard.setVisibility(View.GONE);
        } else {
            Runnable triggerSearch = () -> {
                currentQuery = searchInput.getText().toString().trim();
                searchPage = 1;
                loadSearchResults(currentQuery, searchPage, false, token, results, status, resultsSummary, loading, loadMore);
            };
            searchButton.setOnClickListener(v -> triggerSearch.run());
            searchInput.setOnEditorActionListener((v, actionId, event) -> {
                if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH
                        || (event != null && event.getKeyCode() == android.view.KeyEvent.KEYCODE_ENTER
                        && event.getAction() == android.view.KeyEvent.ACTION_DOWN)) {
                    triggerSearch.run();
                    return true;
                }
                return false;
            });
            loadMore.setOnClickListener(v -> {
                if (searchPage < searchLastPage) {
                    searchPage++;
                    loadSearchResults(currentQuery, searchPage, true, token, results, status, resultsSummary, loading, loadMore);
                }
            });
            loadSearchResults("", 1, false, token, results, status, resultsSummary, loading, loadMore);
        }

        return wrapPage(page);
    }

    private View createFilieresPage() {
        LinearLayout page = createPage();
        addHeading(page, "Filières", "Découvrez les parcours proposés par votre université.");
        ProgressBar loading = createProgressBar();
        TextView status = createStatus("Chargement des filières...");
        LinearLayout filieres = new LinearLayout(this);
        filieres.setOrientation(LinearLayout.VERTICAL);
        page.addView(loading);
        page.addView(status);
        page.addView(filieres);

        executor.execute(() -> {
            try {
                ApiResponse response = request("GET", API_BASE + "/filieres", null, null);
                JSONObject json = new JSONObject(response.body);
                JSONArray data = json.optJSONArray("data");
                mainHandler.post(() -> {
                    loading.setVisibility(View.GONE);
                    filieres.removeAllViews();
                    if (response.code < 200 || response.code >= 300 || data == null) {
                        status.setText(responseMessage(json, "Impossible de charger les filières."));
                        return;
                    }
                    if (data.length() == 0) {
                        status.setText("Aucune filière n'est enregistrée pour le moment.");
                        return;
                    }
                    status.setVisibility(View.GONE);
                    for (int i = 0; i < data.length(); i++) {
                        JSONObject filiere = data.optJSONObject(i);
                        if (filiere != null) {
                            View card = createFiliereCard(filiere);
                            filieres.addView(card);
                            animateItemEntrance(card, i);
                        }
                    }
                });
            } catch (Exception exception) {
                mainHandler.post(() -> {
                    loading.setVisibility(View.GONE);
                    status.setText("Réseau indisponible. Vérifiez que le serveur Laravel est lancé.");
                });
            }
        });
        return wrapPage(page);
    }

    private View createAccountPage() {
        LinearLayout page = createPage();
        addHeading(page, "Mon compte", "Accédez à votre espace personnel.");
        String token = getToken();
        if (token != null) {
            MaterialCardView profileCard = createCard();
            LinearLayout profile = createColumn();
            TextView sessionBadge = new TextView(this);
            sessionBadge.setText("Session active • Sanctum");
            sessionBadge.setTextSize(12);
            sessionBadge.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            sessionBadge.setTextColor(color(R.color.success_text));
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setCornerRadius(dp(12));
            badgeBg.setColor(color(R.color.success_bg));
            sessionBadge.setBackground(badgeBg);
            sessionBadge.setPadding(dp(10), dp(4), dp(10), dp(4));
            LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            badgeParams.bottomMargin = dp(10);
            profile.addView(sessionBadge, badgeParams);

            addText(profile, getPreferences().getString(KEY_NAME, "Utilisateur"), 21, color(R.color.text_main), true);
            addText(profile, getPreferences().getString(KEY_EMAIL, ""), 14, color(R.color.text_muted), false);
            profileCard.addView(profile);
            page.addView(profileCard);

            MaterialButton logoutBtn = createActionButton("Se déconnecter", v -> performLogout(token));
            logoutBtn.setBackgroundTintList(ColorStateList.valueOf(color(R.color.error_bg)));
            logoutBtn.setTextColor(color(R.color.error_text));
            logoutBtn.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(48)));
            page.addView(logoutBtn);
            return wrapPage(page);
        }

        MaterialCardView formCard = createCard();
        LinearLayout form = createColumn();
        formCard.addView(form);
        page.addView(formCard);
        addText(form, registerMode ? "Créer un compte" : "Connexion", 21, color(R.color.olive_dark), true);

        EditText nameInput = null;
        if (registerMode) {
            nameInput = createInput("Nom complet", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
            form.addView(nameInput);
        }
        EditText emailInput = createInput("Adresse e-mail", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText passwordInput = createInput("Mot de passe", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        form.addView(emailInput);
        form.addView(passwordInput);
        EditText confirmationInput = null;
        if (registerMode) {
            confirmationInput = createInput("Confirmer le mot de passe",
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            form.addView(confirmationInput);
        }

        TextView status = createStatus("");
        status.setVisibility(View.GONE);
        form.addView(status);
        MaterialButton submit = createActionButton(registerMode ? "Créer mon compte" : "Se connecter", null);
        form.addView(submit);
        final EditText finalNameInput = nameInput;
        final EditText finalConfirmationInput = confirmationInput;
        final boolean creatingAccount = registerMode;
        submit.setOnClickListener(v -> submitAuthentication(
                creatingAccount, finalNameInput, emailInput, passwordInput, finalConfirmationInput, submit, status));

        MaterialButton toggle = createActionButton(
                registerMode ? "J'ai déjà un compte" : "Créer un compte", null);
        toggle.setBackgroundTintList(ColorStateList.valueOf(color(R.color.beige_gold)));
        toggle.setTextColor(color(R.color.text_main));
        form.addView(toggle);
        toggle.setOnClickListener(v -> {
            registerMode = !registerMode;
            showTab(TAB_ACCOUNT);
        });
        return wrapPage(page);
    }

    private void loadPublicStats(
            TextView studentCount,
            TextView studentHint,
            TextView filiereCount,
            TextView filiereHint,
            TextView statsNotice
    ) {
        executor.execute(() -> {
            try {
                ApiResponse response = request("GET", API_BASE + "/stats", null, null);
                JSONObject json = new JSONObject(response.body);
                JSONObject data = json.optJSONObject("data");
                mainHandler.post(() -> {
                    if (activeTab != TAB_HOME) {
                        return;
                    }
                    if (response.code >= 200 && response.code < 300 && data != null) {
                        int nbEtudiants = data.optInt("etudiants", 0);
                        int nbFilieres = data.optInt("filieres", 0);
                        studentCount.setText(String.valueOf(nbEtudiants));
                        studentHint.setText(nbEtudiants == 0 ? "Aucun enregistré" : "Total enregistré");
                        filiereCount.setText(String.valueOf(nbFilieres));
                        filiereHint.setText(nbFilieres == 0 ? "Aucune enregistrée" : "Parcours actifs");
                    } else {
                        studentCount.setText("—");
                        studentHint.setText("Indisponible");
                        filiereCount.setText("—");
                        filiereHint.setText("Indisponible");
                        showStatus(statsNotice, responseMessage(json, "Impossible de charger les statistiques."));
                    }
                });
            } catch (Exception exception) {
                mainHandler.post(() -> {
                    if (activeTab == TAB_HOME) {
                        studentCount.setText("—");
                        studentHint.setText("Réseau indisponible");
                        filiereCount.setText("—");
                        filiereHint.setText("Réseau indisponible");
                        showStatus(statsNotice, "Statistiques indisponibles. Vérifiez que le serveur Laravel est lancé.");
                    }
                });
            }
        });
    }

    private void loadProtectedCount(
            String endpoint,
            String itemLabel,
            TextView valueView,
            TextView hintView,
            TextView statsNotice
    ) {
        String token = getToken();
        if (token == null) {
            return;
        }
        executor.execute(() -> {
            try {
                ApiResponse response = request("GET", API_BASE + endpoint, token, null);
                JSONObject json = new JSONObject(response.body);
                JSONArray data = json.optJSONArray("data");
                mainHandler.post(() -> {
                    if (activeTab != TAB_HOME) {
                        return;
                    }
                    if (response.code == 401) {
                        valueView.setText("—");
                        hintView.setText("Session expirée");
                        return;
                    }
                    if (response.code >= 200 && response.code < 300 && data != null) {
                        int count = data.length();
                        valueView.setText(String.valueOf(count));
                        hintView.setText(count == 0 ? "Aucun " + itemLabel : "Total enregistré");
                    } else {
                        String pluralLabel = itemLabel.endsWith("s") ? itemLabel : itemLabel + "s";
                        valueView.setText("—");
                        hintView.setText("Erreur API");
                        showStatus(statsNotice, responseMessage(json,
                                "Impossible de compter les " + pluralLabel + "."));
                    }
                });
            } catch (Exception exception) {
                mainHandler.post(() -> {
                    if (activeTab == TAB_HOME) {
                        String pluralLabel = itemLabel.endsWith("s") ? itemLabel : itemLabel + "s";
                        valueView.setText("—");
                        hintView.setText("Indisponible");
                        showStatus(statsNotice, "Impossible de joindre l'API pour les " + pluralLabel + ".");
                    }
                });
            }
        });
    }

    private void loadLatestStudents(String token, LinearLayout results, TextView status, ProgressBar loading) {
        executor.execute(() -> {
            try {
                ApiResponse response = request("GET", API_BASE + "/etudiants?per_page=5&sort=latest", token, null);
                JSONObject json = new JSONObject(response.body);
                JSONArray data = json.optJSONArray("data");
                mainHandler.post(() -> {
                    if (activeTab != TAB_HOME) {
                        return;
                    }
                    loading.setVisibility(View.GONE);
                    results.removeAllViews();
                    if (response.code == 401) {
                        sessionExpired();
                        status.setText("Votre session a expiré. Reconnectez-vous pour voir les étudiants.");
                        return;
                    }
                    if (response.code < 200 || response.code >= 300 || data == null) {
                        status.setText(responseMessage(json, "Impossible de charger les derniers étudiants."));
                        return;
                    }
                    if (data.length() == 0) {
                        status.setText("Aucun étudiant n'est encore enregistré.");
                        return;
                    }
                    status.setVisibility(View.GONE);
                    for (int i = 0; i < data.length(); i++) {
                        JSONObject student = data.optJSONObject(i);
                        if (student != null) {
                            View card = createStudentCard(student, token);
                            results.addView(card);
                            animateItemEntrance(card, i);
                        }
                    }
                });
            } catch (Exception exception) {
                mainHandler.post(() -> {
                    if (activeTab == TAB_HOME) {
                        loading.setVisibility(View.GONE);
                        status.setText("Réseau indisponible. Vérifiez que le serveur Laravel est lancé.");
                    }
                });
            }
        });
    }

    private void loadSearchResults(
            String query,
            int page,
            boolean append,
            String token,
            LinearLayout results,
            TextView status,
            TextView resultsSummary,
            ProgressBar loading,
            MaterialButton loadMore
    ) {
        loading.setVisibility(View.VISIBLE);
        status.setVisibility(View.GONE);
        loadMore.setVisibility(View.GONE);
        if (!append) {
            results.removeAllViews();
            resultsSummary.setVisibility(View.GONE);
        }

        executor.execute(() -> {
            try {
                String url = API_BASE + "/etudiants?q=" + URLEncoder.encode(query, "UTF-8")
                        + "&per_page=20&page=" + page;
                ApiResponse response = request("GET", url, token, null);
                JSONObject json = new JSONObject(response.body);
                JSONArray data = json.optJSONArray("data");
                JSONObject meta = json.optJSONObject("meta");
                mainHandler.post(() -> {
                    if (activeTab != TAB_SEARCH) {
                        return;
                    }
                    loading.setVisibility(View.GONE);
                    if (response.code == 401) {
                        sessionExpired();
                        status.setText("Votre session a expiré. Ouvrez l'onglet Compte pour vous reconnecter.");
                        status.setVisibility(View.VISIBLE);
                        return;
                    }
                    if (response.code < 200 || response.code >= 300 || data == null) {
                        status.setText(responseMessage(json, "Impossible de charger les résultats."));
                        status.setVisibility(View.VISIBLE);
                        return;
                    }
                    int total = results.getChildCount() + data.length();
                    if (meta != null) {
                        searchPage = meta.optInt("current_page", page);
                        searchLastPage = meta.optInt("last_page", page);
                        total = meta.optInt("total", total);
                    }
                    if (data.length() == 0 && !append) {
                        resultsSummary.setVisibility(View.GONE);
                        status.setText("Aucun étudiant trouvé. Essayez un autre nom ou matricule.");
                        status.setVisibility(View.VISIBLE);
                    } else {
                        for (int i = 0; i < data.length(); i++) {
                            JSONObject student = data.optJSONObject(i);
                            if (student != null) {
                                View card = createStudentCard(student, token);
                                results.addView(card);
                                animateItemEntrance(card, i);
                            }
                        }
                        int displayed = results.getChildCount();
                        resultsSummary.setText("Affichage de " + displayed + " sur " + total + " étudiant" + (total > 1 ? "s" : ""));
                        resultsSummary.setVisibility(View.VISIBLE);
                        loadMore.setVisibility(searchPage < searchLastPage ? View.VISIBLE : View.GONE);
                    }
                });
            } catch (Exception exception) {
                mainHandler.post(() -> {
                    if (activeTab == TAB_SEARCH) {
                        loading.setVisibility(View.GONE);
                        status.setText("Réseau indisponible. Vérifiez que le serveur Laravel est lancé.");
                        status.setVisibility(View.VISIBLE);
                    }
                });
            }
        });
    }

    private void submitAuthentication(
            boolean creatingAccount,
            EditText nameInput,
            EditText emailInput,
            EditText passwordInput,
            EditText confirmationInput,
            MaterialButton submit,
            TextView status
    ) {
        String name = nameInput == null ? "" : nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString();
        String confirmation = confirmationInput == null ? "" : confirmationInput.getText().toString();

        if (email.isEmpty() || password.isEmpty() || (creatingAccount && (name.isEmpty() || confirmation.isEmpty()))) {
            showStatus(status, "Veuillez remplir tous les champs.");
            return;
        }
        if (creatingAccount && !password.equals(confirmation)) {
            showStatus(status, "La confirmation du mot de passe ne correspond pas.");
            return;
        }

        submit.setEnabled(false);
        showStatus(status, "Connexion au serveur...");
        executor.execute(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("email", email);
                body.put("password", password);
                if (creatingAccount) {
                    body.put("name", name);
                    body.put("password_confirmation", confirmation);
                }
                String endpoint = creatingAccount ? "/register" : "/login";
                ApiResponse response = request("POST", API_BASE + endpoint, null, body.toString());
                JSONObject json = new JSONObject(response.body);
                mainHandler.post(() -> {
                    submit.setEnabled(true);
                    if (response.code >= 200 && response.code < 300 && json.has("token")) {
                        saveSession(json);
                        Toast.makeText(this, creatingAccount ? "Compte créé avec succès." : "Connexion réussie.",
                                Toast.LENGTH_SHORT).show();
                        showTab(TAB_ACCOUNT);
                    } else {
                        showStatus(status, responseMessage(json, "Impossible de vous connecter."));
                    }
                });
            } catch (Exception exception) {
                mainHandler.post(() -> {
                    submit.setEnabled(true);
                    showStatus(status, "Réseau indisponible. Vérifiez que le serveur Laravel est lancé.");
                });
            }
        });
    }

    private void performLogout(String token) {
        clearSession();
        executor.execute(() -> {
            try {
                request("POST", API_BASE + "/logout", token, "{}");
            } catch (Exception ignored) {
                // La déconnexion locale est déjà effectuée.
            }
        });
        Toast.makeText(this, "Déconnexion réussie.", Toast.LENGTH_SHORT).show();
        Intent loginIntent = new Intent(this, SplashActivity.class);
        loginIntent.putExtra(SplashActivity.EXTRA_SKIP_SPLASH, true);
        loginIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(loginIntent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    private MaterialCardView createStudentCard(JSONObject student, String token) {
        MaterialCardView card = createCard();
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        ImageView photo = new ImageView(this);
        photo.setLayoutParams(new LinearLayout.LayoutParams(dp(58), dp(58)));
        photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
        photo.setContentDescription("Photo de l’étudiant");

        String photoUrl = clean(student.optString("photo_url"));
        Glide.with(this)
                .load(photoUrl.isEmpty() ? null : photoUrl)
                .transform(new CircleCrop())
                .placeholder(R.drawable.ic_default_avatar)
                .error(R.drawable.ic_default_avatar)
                .into(photo);
        row.addView(photo);

        LinearLayout details = createColumn();
        LinearLayout.LayoutParams detailsParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        detailsParams.leftMargin = dp(12);
        details.setLayoutParams(detailsParams);
        JSONObject filiere = student.optJSONObject("filiere");
        String filiereName = filiere == null ? "Filière non renseignée" : clean(filiere.optString("nom"));
        addText(details, clean(student.optString("nom")) + " " + clean(student.optString("prenom")),
                16, color(R.color.text_main), true);

        TextView matriculeBadge = new TextView(this);
        matriculeBadge.setText(clean(student.optString("matricule")));
        matriculeBadge.setTextSize(12);
        matriculeBadge.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        matriculeBadge.setTextColor(color(R.color.olive_dark));
        GradientDrawable matriculeBg = new GradientDrawable();
        matriculeBg.setCornerRadius(dp(10));
        matriculeBg.setColor(color(R.color.sage_soft));
        matriculeBadge.setBackground(matriculeBg);
        matriculeBadge.setPadding(dp(8), dp(2), dp(8), dp(2));
        LinearLayout.LayoutParams mParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        mParams.topMargin = dp(2);
        mParams.bottomMargin = dp(4);
        details.addView(matriculeBadge, mParams);

        addText(details, filiereName, 13, color(R.color.text_muted), false);
        row.addView(details);

        ImageView chevron = new ImageView(this);
        chevron.setImageResource(R.drawable.ic_chevron_right);
        row.addView(chevron, new LinearLayout.LayoutParams(dp(20), dp(20)));

        card.addView(row);
        card.setOnClickListener(v -> {
            refreshOnResume = true;
            Intent intent = new Intent(MainActivity.this, DetailActivity.class);
            intent.putExtra("etudiant_id", student.optInt("id", -1));
            intent.putExtra("token", token);
            startActivity(intent);
        });
        return card;
    }

    private MaterialCardView createFiliereCard(JSONObject filiere) {
        MaterialCardView card = createCard();
        LinearLayout details = createColumn();

        TextView codeBadge = new TextView(this);
        codeBadge.setText(clean(filiere.optString("code")));
        codeBadge.setTextSize(12);
        codeBadge.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        codeBadge.setTextColor(color(R.color.olive_dark));
        GradientDrawable codeBg = new GradientDrawable();
        codeBg.setCornerRadius(dp(10));
        codeBg.setColor(color(R.color.sage_soft));
        codeBadge.setBackground(codeBg);
        codeBadge.setPadding(dp(10), dp(3), dp(10), dp(3));
        LinearLayout.LayoutParams codeParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        codeParams.bottomMargin = dp(8);
        details.addView(codeBadge, codeParams);

        addText(details, clean(filiere.optString("nom")), 18, color(R.color.text_main), true);
        String description = clean(filiere.optString("description", ""));
        if (!description.isEmpty()) {
            addText(details, description, 14, color(R.color.text_muted), false);
        }
        card.addView(details);
        return card;
    }

    private void openProtectedListDialog(String title, String endpoint, boolean isTeacher) {
        String token = getToken();
        if (token == null) {
            Toast.makeText(this, "Connectez-vous pour consulter les " + title.toLowerCase() + ".",
                    Toast.LENGTH_LONG).show();
            selectTab(TAB_ACCOUNT);
            return;
        }
        Toast.makeText(this, "Chargement des " + title.toLowerCase() + "…", Toast.LENGTH_SHORT).show();
        executor.execute(() -> {
            try {
                ApiResponse response = request("GET", API_BASE + endpoint, token, null);
                JSONObject json = new JSONObject(response.body);
                JSONArray data = json.optJSONArray("data");
                mainHandler.post(() -> {
                    if (response.code == 401) {
                        sessionExpired();
                        selectTab(TAB_ACCOUNT);
                        return;
                    }
                    if (response.code < 200 || response.code >= 300 || data == null) {
                        Toast.makeText(this, responseMessage(json,
                                "Impossible de charger les " + title.toLowerCase() + "."),
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (data.length() == 0) {
                        new AlertDialog.Builder(this)
                                .setTitle(title)
                                .setMessage("Aucun élément enregistré pour le moment.")
                                .setPositiveButton("Fermer", null)
                                .show();
                        return;
                    }
                    StringBuilder summary = new StringBuilder();
                    for (int i = 0; i < data.length(); i++) {
                        JSONObject item = data.optJSONObject(i);
                        if (item == null) {
                            continue;
                        }
                        if (i > 0) {
                            summary.append("\n\n");
                        }
                        if (isTeacher) {
                            summary.append("• ")
                                    .append(clean(item.optString("prenom"))).append(" ")
                                    .append(clean(item.optString("nom")))
                                    .append("\n  Spécialité : ").append(clean(item.optString("specialite")))
                                    .append("\n  E-mail : ").append(clean(item.optString("email")));
                        } else {
                            JSONObject f = item.optJSONObject("filiere");
                            JSONObject e = item.optJSONObject("enseignant");
                            summary.append("• [").append(clean(item.optString("code"))).append("] ")
                                    .append(clean(item.optString("intitule")))
                                    .append(" (").append(item.optInt("volume_horaire", 0)).append("h)");
                            if (f != null) {
                                summary.append("\n  Filière : ").append(clean(f.optString("nom")));
                            }
                            if (e != null) {
                                summary.append("\n  Enseignant : ")
                                        .append(clean(e.optString("prenom"))).append(" ")
                                        .append(clean(e.optString("nom")));
                            }
                        }
                    }
                    new AlertDialog.Builder(this)
                            .setTitle(title + " (" + data.length() + ")")
                            .setMessage(summary.toString())
                            .setPositiveButton("Fermer", null)
                            .show();
                });
            } catch (Exception exception) {
                mainHandler.post(() -> Toast.makeText(this,
                        "Réseau indisponible. Vérifiez que le serveur Laravel est lancé.",
                        Toast.LENGTH_LONG).show());
            }
        });
    }

    private View createStatCard(
            String label,
            TextView value,
            TextView hint,
            int iconRes,
            int badgeBgColorRes,
            int accentColorRes
    ) {
        MaterialCardView card = createCard();
        card.setCardElevation(dp(2));
        LinearLayout content = createColumn();

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        FrameLayout iconBadge = new FrameLayout(this);
        GradientDrawable badgeShape = new GradientDrawable();
        badgeShape.setShape(GradientDrawable.OVAL);
        badgeShape.setColor(color(badgeBgColorRes));
        iconBadge.setBackground(badgeShape);
        iconBadge.setPadding(dp(8), dp(8), dp(8), dp(8));
        ImageView icon = new ImageView(this);
        icon.setImageResource(iconRes);
        iconBadge.addView(icon, new FrameLayout.LayoutParams(dp(20), dp(20)));
        header.addView(iconBadge, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setTextSize(14);
        labelView.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        labelView.setTextColor(color(R.color.text_main));
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        labelParams.leftMargin = dp(10);
        header.addView(labelView, labelParams);

        content.addView(header);

        value.setText("…");
        value.setTextSize(28);
        value.setTextColor(color(accentColorRes));
        value.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        LinearLayout.LayoutParams valueParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        valueParams.topMargin = dp(8);
        content.addView(value, valueParams);

        hint.setText("Chargement…");
        hint.setTextSize(12);
        hint.setTextColor(color(R.color.text_muted));
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        hintParams.topMargin = dp(2);
        content.addView(hint, hintParams);

        card.addView(content);
        return card;
    }

    private void showLoginPrompt(LinearLayout page) {
        MaterialCardView card = createCard();
        LinearLayout prompt = createColumn();
        addText(prompt, "Connectez-vous pour rechercher des étudiants.", 15,
                color(R.color.text_muted), false);
        prompt.addView(createActionButton("Aller à mon compte", v -> selectTab(TAB_ACCOUNT)));
        card.addView(prompt);
        page.addView(card);
    }

    private void addHeading(LinearLayout page, String title, String subtitle) {
        addText(page, title, 26, color(R.color.olive_dark), true);
        TextView description = addText(page, subtitle, 14, color(R.color.text_muted), false);
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) description.getLayoutParams();
        params.bottomMargin = dp(18);
        description.setLayoutParams(params);
    }

    private void addSectionTitle(LinearLayout page, String title) {
        TextView section = addText(page, title, 19, color(R.color.text_main), true);
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) section.getLayoutParams();
        params.topMargin = dp(22);
        params.bottomMargin = dp(10);
        section.setLayoutParams(params);
    }

    private LinearLayout createPage() {
        LinearLayout page = createColumn();
        page.setPadding(dp(20), dp(20), dp(20), dp(24));
        return page;
    }

    private ScrollView wrapPage(LinearLayout page) {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.addView(page);
        return scroll;
    }

    private LinearLayout createColumn() {
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        return column;
    }

    private MaterialCardView createCard() {
        MaterialCardView card = new MaterialCardView(this);
        card.setCardBackgroundColor(color(R.color.glass_card_bg));
        card.setRadius(dp(22));
        card.setStrokeWidth(dp(1));
        card.setStrokeColor(color(R.color.white));
        card.setCardElevation(dp(2));
        card.setUseCompatPadding(true);
        card.setContentPadding(dp(15), dp(14), dp(15), dp(14));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(10);
        card.setLayoutParams(params);
        return card;
    }

    private TextView addText(LinearLayout parent, String text, int size, int textColor, boolean bold) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(textColor);
        if (bold) {
            view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(4);
        parent.addView(view, params);
        return view;
    }

    private TextView createStatus(String text) {
        TextView status = new TextView(this);
        status.setText(text);
        status.setTextSize(14);
        status.setTextColor(color(R.color.text_muted));
        status.setPadding(0, dp(8), 0, dp(8));
        return status;
    }

    private ProgressBar createProgressBar() {
        ProgressBar progress = new ProgressBar(this);
        progress.setIndeterminateTintList(ColorStateList.valueOf(color(R.color.olive_dark)));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(32), dp(32));
        params.gravity = Gravity.CENTER_HORIZONTAL;
        params.topMargin = dp(10);
        params.bottomMargin = dp(10);
        progress.setLayoutParams(params);
        return progress;
    }

    private EditText createInput(String hint, int inputType) {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint(hint);
        input.setInputType(inputType);
        input.setTextColor(color(R.color.text_main));
        input.setHintTextColor(color(R.color.text_muted));
        input.setBackgroundTintList(ColorStateList.valueOf(color(R.color.border_color)));
        input.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(54));
        params.topMargin = dp(8);
        input.setLayoutParams(params);
        return input;
    }

    private MaterialButton createActionButton(String label, View.OnClickListener listener) {
        MaterialButton button = new MaterialButton(this);
        button.setText(label);
        button.setTextColor(color(R.color.white));
        button.setBackgroundTintList(ColorStateList.valueOf(color(R.color.olive_dark)));
        button.setCornerRadius(dp(16));
        button.setAllCaps(false);
        button.setTextSize(14);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(48));
        params.topMargin = dp(10);
        button.setLayoutParams(params);
        if (listener != null) {
            button.setOnClickListener(listener);
        }
        return button;
    }

    private void showStatus(TextView status, String message) {
        status.setText(message);
        status.setVisibility(View.VISIBLE);
    }

    private void selectTab(int tab) {
        bottomNavigation.setSelectedItemId(tab);
    }

    private SharedPreferences getPreferences() {
        return getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
    }

    private String getToken() {
        String token = getPreferences().getString(KEY_TOKEN, null);
        return token == null || token.isEmpty() ? null : token;
    }

    private void saveSession(JSONObject response) {
        JSONObject user = response.optJSONObject("user");
        getPreferences().edit()
                .putString(KEY_TOKEN, response.optString("token"))
                .putString(KEY_NAME, user == null ? "" : user.optString("name", ""))
                .putString(KEY_EMAIL, user == null ? "" : user.optString("email", ""))
                .apply();
    }

    private void clearSession() {
        getPreferences().edit().remove(KEY_TOKEN).remove(KEY_NAME).remove(KEY_EMAIL).apply();
    }

    private void sessionExpired() {
        clearSession();
        Toast.makeText(this, "Votre session a expiré. Reconnectez-vous.", Toast.LENGTH_LONG).show();
    }

    private int color(int colorResource) {
        return getResources().getColor(colorResource, getTheme());
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private static String clean(String value) {
        return value == null || "null".equals(value) ? "" : value;
    }

    private void animateItemEntrance(View view, int index) {
        view.setAlpha(0f);
        view.setTranslationY(dp(14));
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(Math.min(index, 6) * 45L)
                .setDuration(260L)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    public static String getAcademicYear() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        if (month >= Calendar.SEPTEMBER) {
            return year + "-" + (year + 1);
        }
        return (year - 1) + "-" + year;
    }

    public static void showStudentEditor(
            Context context,
            String token,
            JSONObject existingStudent,
            Runnable onSaved
    ) {
        ExecutorService editorExecutor = Executors.newSingleThreadExecutor();
        Handler editorHandler = new Handler(Looper.getMainLooper());

        editorExecutor.execute(() -> {
            try {
                ApiResponse response = request("GET", API_BASE + "/filieres", null, null);
                JSONObject filieresJson = new JSONObject(response.body);
                JSONArray filieres = filieresJson.optJSONArray("data");

                if (response.code < 200 || response.code >= 300 || filieres == null) {
                    editorHandler.post(() -> Toast.makeText(context,
                            responseMessage(filieresJson, "Impossible de charger les filières."),
                            Toast.LENGTH_LONG).show());
                    editorExecutor.shutdown();
                    return;
                }

                List<String> labels = new ArrayList<>();
                List<Integer> ids = new ArrayList<>();
                for (int i = 0; i < filieres.length(); i++) {
                    JSONObject filiere = filieres.optJSONObject(i);
                    if (filiere != null) {
                        ids.add(filiere.optInt("id", -1));
                        labels.add(clean(filiere.optString("nom")) + " (" +
                                clean(filiere.optString("code")) + ")");
                    }
                }

                if (labels.isEmpty()) {
                    editorHandler.post(() -> Toast.makeText(context,
                            "Aucune filière disponible.", Toast.LENGTH_LONG).show());
                    editorExecutor.shutdown();
                    return;
                }

                editorHandler.post(() -> {
                    LinearLayout form = new LinearLayout(context);
                    form.setOrientation(LinearLayout.VERTICAL);
                    int padding = (int) (context.getResources().getDisplayMetrics().density * 18 + 0.5f);
                    form.setPadding(padding, padding / 2, padding, 0);

                    EditText matriculeInput = new EditText(context);
                    matriculeInput.setHint("Matricule");
                    matriculeInput.setText(existingStudent == null ? "" :
                            clean(existingStudent.optString("matricule")));

                    EditText nomInput = new EditText(context);
                    nomInput.setHint("Nom");
                    nomInput.setText(existingStudent == null ? "" :
                            clean(existingStudent.optString("nom")));

                    EditText prenomInput = new EditText(context);
                    prenomInput.setHint("Prénom");
                    prenomInput.setText(existingStudent == null ? "" :
                            clean(existingStudent.optString("prenom")));

                    EditText emailInput = new EditText(context);
                    emailInput.setHint("Adresse e-mail");
                    emailInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
                    emailInput.setText(existingStudent == null ? "" :
                            clean(existingStudent.optString("email")));

                    EditText telephoneInput = new EditText(context);
                    telephoneInput.setHint("Téléphone (optionnel)");
                    telephoneInput.setInputType(InputType.TYPE_CLASS_PHONE);
                    telephoneInput.setText(existingStudent == null ? "" :
                            clean(existingStudent.optString("telephone")));

                    EditText dateNaissanceInput = new EditText(context);
                    dateNaissanceInput.setHint("Date de naissance (AAAA-MM-JJ)");
                    dateNaissanceInput.setInputType(InputType.TYPE_CLASS_DATETIME | InputType.TYPE_DATETIME_VARIATION_DATE);
                    dateNaissanceInput.setText(existingStudent == null ? "" :
                            clean(existingStudent.optString("date_naissance")));

                    Spinner filiereSpinner = new Spinner(context);
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            context, android.R.layout.simple_spinner_dropdown_item, labels);
                    filiereSpinner.setAdapter(adapter);

                    int selectedFiliereId = -1;
                    if (existingStudent != null) {
                        JSONObject filiere = existingStudent.optJSONObject("filiere");
                        if (filiere != null) {
                            selectedFiliereId = filiere.optInt("id", -1);
                        }
                    }
                    int selectedIndex = ids.indexOf(selectedFiliereId);
                    if (selectedIndex >= 0) {
                        filiereSpinner.setSelection(selectedIndex);
                    }

                    form.addView(matriculeInput);
                    form.addView(nomInput);
                    form.addView(prenomInput);
                    form.addView(emailInput);
                    form.addView(telephoneInput);
                    form.addView(dateNaissanceInput);
                    form.addView(filiereSpinner);

                    ScrollView dialogScroll = new ScrollView(context);
                    dialogScroll.addView(form);

                    boolean editing = existingStudent != null;
                    String title = editing ? "Modifier l’étudiant" : "Ajouter un étudiant";
                    AlertDialog dialog = new AlertDialog.Builder(context)
                            .setTitle(title)
                            .setView(dialogScroll)
                            .setNegativeButton("Annuler", null)
                            .setPositiveButton(editing ? "Enregistrer" : "Ajouter", null)
                            .create();

                    dialog.setOnShowListener(shownDialog -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                            .setOnClickListener(button -> {
                                String matricule = matriculeInput.getText().toString().trim();
                                String nom = nomInput.getText().toString().trim();
                                String prenom = prenomInput.getText().toString().trim();
                                String email = emailInput.getText().toString().trim();
                                String telephone = telephoneInput.getText().toString().trim();
                                String dateNaissance = dateNaissanceInput.getText().toString().trim();
                                int selectedPosition = filiereSpinner.getSelectedItemPosition();

                                if (matricule.isEmpty() || nom.isEmpty() || prenom.isEmpty() || email.isEmpty()
                                        || selectedPosition < 0 || selectedPosition >= ids.size()) {
                                    Toast.makeText(context,
                                            "Veuillez remplir les champs obligatoires.",
                                            Toast.LENGTH_LONG).show();
                                    return;
                                }

                                button.setEnabled(false);
                                editorExecutor.execute(() -> {
                                    try {
                                        JSONObject body = new JSONObject();
                                        body.put("matricule", matricule);
                                        body.put("nom", nom);
                                        body.put("prenom", prenom);
                                        body.put("email", email);
                                        body.put("telephone", telephone.isEmpty() ? JSONObject.NULL : telephone);
                                        body.put("date_naissance", dateNaissance.isEmpty() ? JSONObject.NULL : dateNaissance);
                                        body.put("filiere_id", ids.get(selectedPosition));

                                        String url = API_BASE + "/etudiants";
                                        String method = "POST";
                                        if (editing) {
                                            method = "PUT";
                                            url += "/" + existingStudent.optInt("id", -1);
                                        }

                                        ApiResponse saveResponse = request(method, url, token, body.toString());
                                        JSONObject saveJson = new JSONObject(saveResponse.body);
                                        editorHandler.post(() -> {
                                            if (saveResponse.code >= 200 && saveResponse.code < 300) {
                                                dialog.dismiss();
                                                Toast.makeText(context,
                                                        editing ? "Étudiant modifié avec succès." :
                                                                "Étudiant ajouté avec succès.",
                                                        Toast.LENGTH_SHORT).show();
                                                if (onSaved != null) {
                                                    onSaved.run();
                                                }
                                            } else {
                                                button.setEnabled(true);
                                                Toast.makeText(context,
                                                        responseMessage(saveJson,
                                                                "Impossible d’enregistrer l’étudiant."),
                                                        Toast.LENGTH_LONG).show();
                                            }
                                        });
                                    } catch (Exception exception) {
                                        editorHandler.post(() -> {
                                            button.setEnabled(true);
                                            Toast.makeText(context,
                                                    "Réseau indisponible. Vérifiez que le serveur Laravel est lancé.",
                                                    Toast.LENGTH_LONG).show();
                                        });
                                    }
                                });
                            }));

                    dialog.setOnDismissListener(dismissed -> editorExecutor.shutdown());
                    dialog.show();
                });
            } catch (Exception exception) {
                editorHandler.post(() -> Toast.makeText(context,
                        "Réseau indisponible. Vérifiez que le serveur Laravel est lancé.",
                        Toast.LENGTH_LONG).show());
                editorExecutor.shutdown();
            }
        });
    }

    public static String responseMessage(JSONObject json, String fallback) {
        String message = json.optString("message", "");
        if (!message.isEmpty() && !"null".equals(message)
                && !"The given data was invalid.".equals(message)) {
            return message;
        }
        JSONObject errors = json.optJSONObject("errors");
        if (errors != null) {
            JSONArray fields = errors.names();
            if (fields != null && fields.length() > 0) {
                JSONArray messages = errors.optJSONArray(fields.optString(0));
                if (messages != null && messages.length() > 0) {
                    return messages.optString(0, fallback);
                }
            }
        }
        return fallback;
    }

    public static ApiResponse uploadPhoto(
            int studentId,
            String token,
            Uri photoUri,
            Context context
    ) throws Exception {
        InputStream source = context.getContentResolver().openInputStream(photoUri);
        if (source == null) {
            throw new Exception("Image indisponible.");
        }

        Bitmap original;
        try (InputStream input = source) {
            original = BitmapFactory.decodeStream(input);
        }
        if (original == null) {
            throw new Exception("Image invalide.");
        }

        int width = original.getWidth();
        int height = original.getHeight();
        if (width > 800) {
            height = Math.round(height * 800f / width);
            width = 800;
        }
        Bitmap resized = Bitmap.createScaledBitmap(original, width, height, true);
        if (resized != original) {
            original.recycle();
        }

        File uploadDir = new File(context.getCacheDir(), "uploads");
        if (!uploadDir.exists() && !uploadDir.mkdirs()) {
            throw new Exception("Dossier temporaire indisponible.");
        }
        File uploadFile = new File(uploadDir, "student_" + System.currentTimeMillis() + ".jpg");
        try (FileOutputStream output = new FileOutputStream(uploadFile)) {
            resized.compress(Bitmap.CompressFormat.JPEG, 82, output);
        }
        resized.recycle();

        String boundary = "GestionUBoundary" + System.currentTimeMillis();
        HttpURLConnection connection = (HttpURLConnection) new URL(
                API_BASE + "/etudiants/" + studentId + "/photo"
        ).openConnection();
        try {
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);
            connection.setDoOutput(true);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Connection", "close");
            connection.setRequestProperty("Authorization", "Bearer " + token);
            connection.setRequestProperty("Content-Type",
                    "multipart/form-data; boundary=" + boundary);

            try (OutputStream output = connection.getOutputStream()) {
                String prefix = "--" + boundary + "\r\n"
                        + "Content-Disposition: form-data; name=\"photo\"; filename=\"student.jpg\"\r\n"
                        + "Content-Type: image/jpeg\r\n\r\n";
                output.write(prefix.getBytes(StandardCharsets.UTF_8));
                try (InputStream upload = new java.io.FileInputStream(uploadFile)) {
                    byte[] buffer = new byte[8192];
                    int count;
                    while ((count = upload.read(buffer)) != -1) {
                        output.write(buffer, 0, count);
                    }
                }
                output.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
            }

            int code = connection.getResponseCode();
            InputStream stream = code >= 400 ? connection.getErrorStream() : connection.getInputStream();
            StringBuilder body = new StringBuilder();
            if (stream != null) {
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        body.append(line);
                    }
                }
            }
            uploadFile.delete();
            return new ApiResponse(code, body.toString());
        } finally {
            connection.disconnect();
        }
    }

    public static ApiResponse request(String method, String urlString, String token, String jsonBody) throws Exception {
        return request(method, urlString, token, jsonBody, 15000);
    }

    public static ApiResponse request(String method, String urlString, String token, String jsonBody, int timeoutMs) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(urlString).openConnection();
        try {
            connection.setRequestMethod(method);
            connection.setConnectTimeout(timeoutMs);
            connection.setReadTimeout(timeoutMs);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Accept-Language", "fr");
            connection.setRequestProperty("Connection", "close");

            if (token != null && !token.isEmpty()) {
                connection.setRequestProperty("Authorization", "Bearer " + token);
            }

            if (jsonBody != null) {
                connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                connection.setDoOutput(true);
                try (OutputStream output = connection.getOutputStream()) {
                    output.write(jsonBody.getBytes(StandardCharsets.UTF_8));
                }
            }

            int code = connection.getResponseCode();
            InputStream stream = code >= 400 ? connection.getErrorStream() : connection.getInputStream();
            StringBuilder responseBody = new StringBuilder();
            if (stream != null) {
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        responseBody.append(line);
                    }
                }
            }
            return new ApiResponse(code, responseBody.toString());
        } finally {
            connection.disconnect();
        }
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
