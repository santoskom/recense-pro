package com.recensepro.mobile.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.recensepro.mobile.R;
import com.recensepro.mobile.adapter.PersonneAdapter;
import com.recensepro.mobile.model.Personne;
import com.recensepro.mobile.network.ApiErrorUtils;
import com.recensepro.mobile.network.ApiService;
import com.recensepro.mobile.network.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private EditText etRecherche;
    private ProgressBar progress;
    private TextView tvVide, tvServeur;
    private PersonneAdapter adapter;
    private ApiService api = RetrofitClient.getApi();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etRecherche = findViewById(R.id.etRecherche);
        progress = findViewById(R.id.progress);
        tvVide = findViewById(R.id.tvVide);
        tvServeur = findViewById(R.id.tvServeur);

        RecyclerView rv = findViewById(R.id.rvPersonnes);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PersonneAdapter(personne -> {
            Intent intent = new Intent(this, PersonneDetailActivity.class);
            intent.putExtra(PersonneDetailActivity.EXTRA_ID, personne.getId());
            startActivity(intent);
        });
        rv.setAdapter(adapter);

        findViewById(R.id.btnRechercher).setOnClickListener(v -> charger());
        findViewById(R.id.btnLocalisations).setOnClickListener(v ->
                startActivity(new Intent(this, LocalisationsActivity.class)));
        findViewById(R.id.fabRecenser).setOnClickListener(v ->
                startActivity(new Intent(this, PersonneFormActivity.class)));
        tvServeur.setOnClickListener(v -> choisirServeur());
        majServeur();
    }

    @Override
    protected void onResume() {
        super.onResume();
        charger(); // données à jour à chaque retour sur l'écran
    }

    private void charger() {
        String nom = etRecherche.getText().toString().trim();
        // Champ vide : toute la liste ; sinon : recherche par nom
        Call<List<Personne>> call = nom.isEmpty() ? api.getPersonnes() : api.rechercherPersonnes(nom);
        progress.setVisibility(View.VISIBLE);
        call.enqueue(new Callback<List<Personne>>() {
            @Override
            public void onResponse(@NonNull Call<List<Personne>> call,
                                   @NonNull Response<List<Personne>> response) {
                progress.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    List<Personne> personnes = response.body();
                    adapter.setPersonnes(personnes);
                    tvVide.setVisibility(personnes.isEmpty() ? View.VISIBLE : View.GONE);
                } else {
                    afficher(ApiErrorUtils.message(response));
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Personne>> call, @NonNull Throwable t) {
                progress.setVisibility(View.GONE);
                afficher("Serveur injoignable : " + t.getMessage());
            }
        });
    }

    // ---------- Choix de l'adresse de l'API (mode démo, émulateur ou téléphone réel) ----------

    private void majServeur() {
        tvServeur.setText(RetrofitClient.isModeDemo()
                ? "⚙ Serveur : mode démo (sans PC) — toucher pour changer"
                : "⚙ Serveur : " + RetrofitClient.getBaseUrl() + " — toucher pour changer");
    }

    private void choisirServeur() {
        EditText et = new EditText(this);
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        et.setHint("http://192.168.1.20:8009/");
        if (!RetrofitClient.isModeDemo()) et.setText(RetrofitClient.getBaseUrl());
        LinearLayout box = new LinearLayout(this);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad / 2, pad, 0);
        box.addView(et, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        new AlertDialog.Builder(this)
                .setTitle("Adresse de l'API recensePro")
                .setMessage("Téléphone réel : IP du PC (ipconfig) + port 8009, même Wi-Fi.\n"
                        + "Émulateur : " + RetrofitClient.URL_EMULATEUR + "\n"
                        + "Mode démo : l'application répond seule, sans serveur.")
                .setView(box)
                .setPositiveButton("Utiliser cette adresse", (d, w) -> appliquerServeur(et.getText().toString()))
                .setNeutralButton("Mode démo", (d, w) -> appliquerServeur(RetrofitClient.MODE_DEMO))
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void appliquerServeur(String url) {
        try {
            RetrofitClient.setBaseUrl(url);
            api = RetrofitClient.getApi();
        } catch (IllegalArgumentException e) {
            afficher("Adresse invalide : " + url);
            RetrofitClient.setBaseUrl(RetrofitClient.MODE_DEMO);
            api = RetrofitClient.getApi();
        }
        majServeur();
        charger();
    }

    private void afficher(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
