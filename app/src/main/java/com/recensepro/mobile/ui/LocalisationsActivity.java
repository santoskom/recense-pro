package com.recensepro.mobile.ui;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.recensepro.mobile.R;
import com.recensepro.mobile.adapter.LocalisationAdapter;
import com.recensepro.mobile.model.Localisation;
import com.recensepro.mobile.model.LocalisationRequest;
import com.recensepro.mobile.network.ApiErrorUtils;
import com.recensepro.mobile.network.ApiService;
import com.recensepro.mobile.network.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LocalisationsActivity extends AppCompatActivity {

    private EditText etRegion, etDepartement, etArrondissement, etQuartier;
    private LocalisationAdapter adapter;
    private final ApiService api = RetrofitClient.getApi();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_localisations);

        etRegion = findViewById(R.id.etRegion);
        etDepartement = findViewById(R.id.etDepartement);
        etArrondissement = findViewById(R.id.etArrondissement);
        etQuartier = findViewById(R.id.etQuartier);

        RecyclerView rv = findViewById(R.id.rvLocalisations);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LocalisationAdapter(this::confirmerSuppression);
        rv.setAdapter(adapter);

        findViewById(R.id.btnAjouter).setOnClickListener(v -> ajouter());
        charger();
    }

    private void charger() {
        api.getLocalisations().enqueue(new Callback<List<Localisation>>() {
            @Override
            public void onResponse(@NonNull Call<List<Localisation>> call,
                                   @NonNull Response<List<Localisation>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setLocalisations(response.body());
                } else {
                    afficher(ApiErrorUtils.message(response));
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Localisation>> call, @NonNull Throwable t) {
                afficher("Serveur injoignable : " + t.getMessage());
            }
        });
    }

    private void ajouter() {
        String region = texte(etRegion), departement = texte(etDepartement);
        String arrondissement = texte(etArrondissement), quartier = texte(etQuartier);
        if (region.isEmpty() || departement.isEmpty() || arrondissement.isEmpty() || quartier.isEmpty()) {
            afficher("Tous les champs sont obligatoires");
            return;
        }
        LocalisationRequest request = new LocalisationRequest(region, departement, arrondissement, quartier);
        api.creerLocalisation(request).enqueue(new Callback<Localisation>() {
            @Override
            public void onResponse(@NonNull Call<Localisation> call,
                                   @NonNull Response<Localisation> response) {
                if (response.isSuccessful() && response.body() != null) {
                    afficher("Localisation ajoutée (id " + response.body().getLocalisationId() + ")");
                    etRegion.setText("");
                    etDepartement.setText("");
                    etArrondissement.setText("");
                    etQuartier.setText("");
                    charger();
                } else {
                    afficher(ApiErrorUtils.message(response)); // ex. 409 : existe déjà
                }
            }

            @Override
            public void onFailure(@NonNull Call<Localisation> call, @NonNull Throwable t) {
                afficher("Serveur injoignable : " + t.getMessage());
            }
        });
    }

    private void confirmerSuppression(Localisation l) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer la localisation")
                .setMessage("Supprimer " + l + " ?")
                .setPositiveButton("Supprimer", (dialog, which) -> supprimer(l))
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void supprimer(Localisation l) {
        api.supprimerLocalisation(l.getLocalisationId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (response.isSuccessful()) {
                    afficher("Localisation supprimée");
                    charger();
                } else {
                    afficher(ApiErrorUtils.message(response)); // ex. 400 : encore habitée
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                afficher("Serveur injoignable : " + t.getMessage());
            }
        });
    }

    private String texte(EditText et) {
        return et.getText().toString().trim();
    }

    private void afficher(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
