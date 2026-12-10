package com.recensepro.mobile.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.recensepro.mobile.R;
import com.recensepro.mobile.model.Localisation;
import com.recensepro.mobile.model.Personne;
import com.recensepro.mobile.model.PersonneRequest;
import com.recensepro.mobile.network.ApiErrorUtils;
import com.recensepro.mobile.network.ApiService;
import com.recensepro.mobile.network.RetrofitClient;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PersonneFormActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "personne_id";

    // Mêmes valeurs que l'enum SituationMatrimoniale de l'API
    private static final String[] SITUATIONS = {"CELIBATAIRE", "MARIE", "DIVORCE"};

    private EditText etCni, etNom, etPrenom, etDateNaissance, etTelephone, etProfession, etEnfants;
    private RadioGroup rgSexe;
    private Spinner spSituation, spLocalisation;
    private Button btnEnregistrer;

    private final List<Localisation> localisations = new ArrayList<>();
    private ArrayAdapter<Localisation> localisationAdapter;
    private long personneId = -1; // -1 = création
    private final ApiService api = RetrofitClient.getApi();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_personne_form);

        etCni = findViewById(R.id.etCni);
        etNom = findViewById(R.id.etNom);
        etPrenom = findViewById(R.id.etPrenom);
        etDateNaissance = findViewById(R.id.etDateNaissance);
        etTelephone = findViewById(R.id.etTelephone);
        etProfession = findViewById(R.id.etProfession);
        etEnfants = findViewById(R.id.etEnfants);
        rgSexe = findViewById(R.id.rgSexe);
        spSituation = findViewById(R.id.spSituation);
        spLocalisation = findViewById(R.id.spLocalisation);
        btnEnregistrer = findViewById(R.id.btnEnregistrer);

        spSituation.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, SITUATIONS));
        localisationAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, localisations);
        spLocalisation.setAdapter(localisationAdapter); // affiche Localisation.toString()

        etDateNaissance.setOnClickListener(v -> choisirDate());
        btnEnregistrer.setOnClickListener(v -> enregistrer());

        personneId = getIntent().getLongExtra(EXTRA_ID, -1);
        if (personneId != -1) {
            ((TextView) findViewById(R.id.tvTitreForm)).setText("Modifier la fiche");
            btnEnregistrer.setText("Enregistrer les modifications");
        }
        chargerLocalisations();
    }

    private void chargerLocalisations() {
        api.getLocalisations().enqueue(new Callback<List<Localisation>>() {
            @Override
            public void onResponse(@NonNull Call<List<Localisation>> call,
                                   @NonNull Response<List<Localisation>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    localisations.clear();
                    localisations.addAll(response.body());
                    localisationAdapter.notifyDataSetChanged();
                    if (localisations.isEmpty()) {
                        afficher("Créez d'abord une localisation");
                    }
                    // En modification, on charge la fiche APRÈS les localisations
                    // pour pouvoir sélectionner la bonne dans le Spinner
                    if (personneId != -1) chargerPersonne();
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

    private void chargerPersonne() {
        api.getPersonne(personneId).enqueue(new Callback<Personne>() {
            @Override
            public void onResponse(@NonNull Call<Personne> call, @NonNull Response<Personne> response) {
                if (response.isSuccessful() && response.body() != null) {
                    remplir(response.body());
                } else {
                    afficher(ApiErrorUtils.message(response));
                    finish();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Personne> call, @NonNull Throwable t) {
                afficher("Serveur injoignable : " + t.getMessage());
            }
        });
    }

    private void remplir(Personne p) {
        etCni.setText(p.getNumeroCni());
        etNom.setText(p.getNom());
        etPrenom.setText(p.getPrenom());
        etDateNaissance.setText(p.getDateNaissance());
        rgSexe.check("FEMININ".equals(p.getSexe()) ? R.id.rbFeminin : R.id.rbMasculin);
        etTelephone.setText(p.getTelephone());
        etProfession.setText(p.getProfession());
        int indexSituation = Arrays.asList(SITUATIONS).indexOf(p.getSituationMatrimoniale());
        if (indexSituation >= 0) spSituation.setSelection(indexSituation);
        etEnfants.setText(String.valueOf(p.getNombreEnfants()));
        if (p.getLocalisation() != null) {
            for (int i = 0; i < localisations.size(); i++) {
                if (localisations.get(i).getLocalisationId()
                        .equals(p.getLocalisation().getLocalisationId())) {
                    spLocalisation.setSelection(i);
                    break;
                }
            }
        }
    }

    private void choisirDate() {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.YEAR, -20); // le calendrier s'ouvre 20 ans en arrière
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, annee, mois, jour) -> etDateNaissance.setText(
                        // mois commence à 0 : janvier = 0
                        String.format(Locale.US, "%04d-%02d-%02d", annee, mois + 1, jour)),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis()); // pas de date future
        dialog.show();
    }

    private void enregistrer() {
        Localisation localisation = (Localisation) spLocalisation.getSelectedItem();
        if (localisation == null) {
            afficher("Choisissez une localisation");
            return;
        }
        int checked = rgSexe.getCheckedRadioButtonId();
        String sexe = checked == R.id.rbFeminin ? "FEMININ"
                : checked == R.id.rbMasculin ? "MASCULIN" : null;
        String date = texte(etDateNaissance);
        String enfants = texte(etEnfants);

        PersonneRequest request = new PersonneRequest(
                texte(etCni),
                texte(etNom),
                texte(etPrenom),
                date.isEmpty() ? null : date,
                sexe,
                texte(etTelephone),
                texte(etProfession),
                (String) spSituation.getSelectedItem(),
                enfants.isEmpty() ? 0 : Integer.parseInt(enfants),
                localisation.getLocalisationId());

        Call<Personne> call = personneId == -1
                ? api.recenser(request)
                : api.modifierPersonne(personneId, request);

        btnEnregistrer.setEnabled(false); // évite un double envoi
        call.enqueue(new Callback<Personne>() {
            @Override
            public void onResponse(@NonNull Call<Personne> call, @NonNull Response<Personne> response) {
                btnEnregistrer.setEnabled(true);
                if (response.isSuccessful()) {
                    afficher(personneId == -1 ? "Recensement enregistré" : "Fiche modifiée");
                    finish(); // retour à l'écran précédent, qui se recharge dans onResume()
                } else {
                    // 400 (validation), 404 (localisation), 409 (CNI déjà recensée)
                    new AlertDialog.Builder(PersonneFormActivity.this)
                            .setTitle("Impossible d'enregistrer")
                            .setMessage(ApiErrorUtils.message(response))
                            .setPositiveButton("OK", null)
                            .show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Personne> call, @NonNull Throwable t) {
                btnEnregistrer.setEnabled(true);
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
