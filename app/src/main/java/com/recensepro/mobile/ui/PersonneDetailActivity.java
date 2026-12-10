package com.recensepro.mobile.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.recensepro.mobile.R;
import com.recensepro.mobile.model.Localisation;
import com.recensepro.mobile.model.Personne;
import com.recensepro.mobile.network.ApiErrorUtils;
import com.recensepro.mobile.network.ApiService;
import com.recensepro.mobile.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PersonneDetailActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "personne_id";

    private TextView tvNom, tvDetails;
    private long personneId;
    private final ApiService api = RetrofitClient.getApi();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_personne_detail);

        tvNom = findViewById(R.id.tvNomDetail);
        tvDetails = findViewById(R.id.tvDetails);
        personneId = getIntent().getLongExtra(EXTRA_ID, -1);

        findViewById(R.id.btnModifier).setOnClickListener(v -> {
            Intent intent = new Intent(this, PersonneFormActivity.class);
            intent.putExtra(PersonneFormActivity.EXTRA_ID, personneId);
            startActivity(intent);
        });
        findViewById(R.id.btnSupprimer).setOnClickListener(v -> confirmerSuppression());
    }

    @Override
    protected void onResume() {
        super.onResume();
        charger(); // affiche la version à jour après une modification
    }

    private void charger() {
        api.getPersonne(personneId).enqueue(new Callback<Personne>() {
            @Override
            public void onResponse(@NonNull Call<Personne> call, @NonNull Response<Personne> response) {
                if (response.isSuccessful() && response.body() != null) {
                    afficherFiche(response.body());
                } else {
                    afficher(ApiErrorUtils.message(response)); // ex. 404
                    finish();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Personne> call, @NonNull Throwable t) {
                afficher("Serveur injoignable : " + t.getMessage());
            }
        });
    }

    private void afficherFiche(Personne p) {
        tvNom.setText(p.getNomComplet());
        Localisation l = p.getLocalisation();
        String lieu = l == null ? "-" : l.getQuartier() + ", " + l.getArrondissement()
                + ", " + l.getDepartement() + " (" + l.getRegion() + ")";
        String texte = "CNI : " + p.getNumeroCni()
                + "\nNé(e) le : " + p.getDateNaissance() + " (" + p.getAge() + " ans)"
                + "\nSexe : " + p.getSexe()
                + "\nTéléphone : " + p.getTelephone()
                + "\nProfession : " + p.getProfession()
                + "\nSituation matrimoniale : " + p.getSituationMatrimoniale()
                + "\nNombre d'enfants : " + p.getNombreEnfants()
                + "\nRésidence : " + lieu;
        tvDetails.setText(texte);
    }

    private void confirmerSuppression() {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer la fiche")
                .setMessage("Cette action est définitive. Continuer ?")
                .setPositiveButton("Supprimer", (dialog, which) -> supprimer())
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void supprimer() {
        api.supprimerPersonne(personneId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (response.isSuccessful()) { // 204 No Content
                    afficher("Fiche supprimée");
                    finish();
                } else {
                    afficher(ApiErrorUtils.message(response));
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                afficher("Serveur injoignable : " + t.getMessage());
            }
        });
    }

    private void afficher(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
