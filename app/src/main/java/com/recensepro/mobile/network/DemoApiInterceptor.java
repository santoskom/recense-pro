package com.recensepro.mobile.network;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.recensepro.mobile.model.ErrorResponse;
import com.recensepro.mobile.model.Localisation;
import com.recensepro.mobile.model.LocalisationRequest;
import com.recensepro.mobile.model.Personne;
import com.recensepro.mobile.model.PersonneRequest;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.Buffer;

/**
 * Mode démo : imite l'API recensePro (mêmes URL, mêmes codes 200/201/204/400/404/409,
 * même format d'erreur) avec des données gardées en mémoire. Permet de tester toute
 * l'application sur un téléphone sans PC, sans MySQL et sans Android Studio.
 * Les données sont perdues à la fermeture de l'application.
 */
public class DemoApiInterceptor implements Interceptor {

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    // Données partagées entre les instances (survivent à un changement d'adresse)
    private static final Map<Long, Localisation> LOCALISATIONS = new LinkedHashMap<>();
    private static final Map<Long, Personne> PERSONNES = new LinkedHashMap<>();
    private static long prochainIdLocalisation = 1;
    private static long prochainIdPersonne = 1;

    private final Gson gson = new Gson();

    static {
        ajouterLocalisation(new LocalisationRequest("Centre", "Mfoundi", "Yaoundé 3e", "Efoulan"));
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        try {
            Thread.sleep(250); // petit délai pour voir la ProgressBar
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
        synchronized (DemoApiInterceptor.class) {
            return traiter(request);
        }
    }

    private Response traiter(Request request) throws IOException {
        String methode = request.method();
        List<String> segments = request.url().pathSegments();
        // segments attendus : api / v1 / ressource [/ id ou search]
        if (segments.size() < 3 || !"api".equals(segments.get(0)) || !"v1".equals(segments.get(1))) {
            return erreur(request, 404, "Ressource inexistante", null);
        }
        String ressource = segments.get(2);
        String suite = segments.size() > 3 ? segments.get(3) : null;

        try {
            if ("localisations".equals(ressource)) {
                if (suite == null && "GET".equals(methode)) {
                    return ok(request, 200, new ArrayList<>(LOCALISATIONS.values()));
                }
                if (suite == null && "POST".equals(methode)) {
                    return creerLocalisation(request);
                }
                if (suite != null && "DELETE".equals(methode)) {
                    return supprimerLocalisation(request, Long.parseLong(suite));
                }
            } else if ("personnes".equals(ressource)) {
                if (suite == null && "GET".equals(methode)) {
                    return ok(request, 200, new ArrayList<>(PERSONNES.values()));
                }
                if ("search".equals(suite) && "GET".equals(methode)) {
                    String nom = request.url().queryParameter("nom");
                    if (nom == null) return erreur(request, 400, "Paramètre de requête invalide ou manquant", null);
                    List<Personne> resultat = new ArrayList<>();
                    for (Personne p : PERSONNES.values()) {
                        if (p.getNom() != null && p.getNom().toLowerCase(Locale.ROOT)
                                .contains(nom.toLowerCase(Locale.ROOT))) {
                            resultat.add(p);
                        }
                    }
                    return ok(request, 200, resultat);
                }
                if (suite == null && "POST".equals(methode)) {
                    return enregistrerPersonne(request, null);
                }
                if (suite != null) {
                    long id = Long.parseLong(suite);
                    switch (methode) {
                        case "GET": {
                            Personne p = PERSONNES.get(id);
                            return p == null ? personneIntrouvable(request, id) : ok(request, 200, p);
                        }
                        case "PUT":
                            return enregistrerPersonne(request, id);
                        case "DELETE":
                            if (PERSONNES.remove(id) == null) return personneIntrouvable(request, id);
                            return vide(request);
                        default:
                            break;
                    }
                }
            }
        } catch (NumberFormatException e) {
            return erreur(request, 400, "Paramètre de requête invalide ou manquant", null);
        } catch (JsonSyntaxException e) {
            return erreur(request, 400, "Corps de la requête illisible : vérifiez le format JSON", null);
        }
        return erreur(request, 404, "Ressource inexistante", null);
    }

    // ---------------------------------------------------------------- Localisations

    private static Localisation ajouterLocalisation(LocalisationRequest r) {
        long id = prochainIdLocalisation++;
        Localisation l = new Localisation(id, r.getRegion().trim(), r.getDepartement().trim(),
                r.getArrondissement().trim(), r.getQuartier().trim());
        LOCALISATIONS.put(id, l);
        return l;
    }

    private Response creerLocalisation(Request request) throws IOException {
        LocalisationRequest r = gson.fromJson(corps(request), LocalisationRequest.class);
        Map<String, String> errors = new LinkedHashMap<>();
        if (vide(r.getRegion())) errors.put("region", "La région est obligatoire");
        if (vide(r.getDepartement())) errors.put("departement", "Le département est obligatoire");
        if (vide(r.getArrondissement())) errors.put("arrondissement", "L'arrondissement est obligatoire");
        if (vide(r.getQuartier())) errors.put("quartier", "Le quartier est obligatoire");
        if (!errors.isEmpty()) return erreur(request, 400, "Données invalides", errors);

        for (Localisation l : LOCALISATIONS.values()) {
            if (pareil(l.getRegion(), r.getRegion()) && pareil(l.getDepartement(), r.getDepartement())
                    && pareil(l.getArrondissement(), r.getArrondissement())
                    && pareil(l.getQuartier(), r.getQuartier())) {
                return erreur(request, 409, "Cette localisation existe déjà", null);
            }
        }
        return ok(request, 201, ajouterLocalisation(r));
    }

    private Response supprimerLocalisation(Request request, long id) {
        if (!LOCALISATIONS.containsKey(id)) {
            return erreur(request, 404, "Localisation introuvable avec l'id " + id, null);
        }
        int habitants = 0;
        for (Personne p : PERSONNES.values()) {
            if (p.getLocalisation() != null && p.getLocalisation().getLocalisationId() == id) habitants++;
        }
        if (habitants > 0) {
            return erreur(request, 400, "Impossible de supprimer : des personnes sont recensées dans cette "
                    + "localisation (" + habitants + ")", null);
        }
        LOCALISATIONS.remove(id);
        return vide(request);
    }

    // ---------------------------------------------------------------- Personnes

    private Response enregistrerPersonne(Request request, Long id) throws IOException {
        if (id != null && !PERSONNES.containsKey(id)) return personneIntrouvable(request, id);

        PersonneRequest r = gson.fromJson(corps(request), PersonneRequest.class);
        Map<String, String> errors = new LinkedHashMap<>();
        if (vide(r.getNumeroCni())) {
            errors.put("numeroCni", "Le numéro de CNI est obligatoire");
        } else if (r.getNumeroCni().length() < 9 || r.getNumeroCni().length() > 20) {
            errors.put("numeroCni", "Le numéro de CNI doit contenir entre 9 et 20 caractères");
        }
        if (vide(r.getNom())) errors.put("nom", "Le nom est obligatoire");
        if (vide(r.getPrenom())) errors.put("prenom", "Le prénom est obligatoire");
        Date naissance = null;
        if (vide(r.getDateNaissance())) {
            errors.put("dateNaissance", "La date de naissance est obligatoire");
        } else {
            try {
                SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                f.setLenient(false);
                naissance = f.parse(r.getDateNaissance());
                if (naissance == null || !naissance.before(new Date())) {
                    errors.put("dateNaissance", "La date de naissance doit être dans le passé");
                }
            } catch (ParseException e) {
                errors.put("dateNaissance", "Format de date attendu : aaaa-mm-jj");
            }
        }
        if (r.getSexe() == null) {
            errors.put("sexe", "Le sexe est obligatoire");
        }
        if (!vide(r.getTelephone()) && !r.getTelephone().matches("^6\\d{8}$")) {
            errors.put("telephone", "Le téléphone doit contenir 9 chiffres et commencer par 6");
        }
        if (r.getNombreEnfants() < 0) {
            errors.put("nombreEnfants", "Le nombre d'enfants ne peut pas être négatif");
        }
        if (r.getLocalisationID() == null) {
            errors.put("localisationID", "La localisation est obligatoire");
        }
        if (!errors.isEmpty()) return erreur(request, 400, "Données invalides", errors);

        Localisation l = LOCALISATIONS.get(r.getLocalisationID());
        if (l == null) {
            return erreur(request, 404, "Localisation introuvable avec l'id " + r.getLocalisationID(), null);
        }
        for (Personne p : PERSONNES.values()) {
            if (p.getNumeroCni().equalsIgnoreCase(r.getNumeroCni().trim()) && !p.getId().equals(id)) {
                return erreur(request, 409, "La CNI " + r.getNumeroCni().trim() + " est déjà recensée", null);
            }
        }
        long nouvelId = id != null ? id : prochainIdPersonne++;
        Personne p = new Personne(nouvelId, r, age(naissance), l);
        PERSONNES.put(nouvelId, p);
        return ok(request, id == null ? 201 : 200, p);
    }

    private Response personneIntrouvable(Request request, long id) {
        return erreur(request, 404, "Personne introuvable avec l'id " + id, null);
    }

    // ---------------------------------------------------------------- Outils

    private static int age(Date naissance) {
        Calendar n = Calendar.getInstance();
        n.setTime(naissance);
        Calendar now = Calendar.getInstance();
        int age = now.get(Calendar.YEAR) - n.get(Calendar.YEAR);
        if (now.get(Calendar.DAY_OF_YEAR) < n.get(Calendar.DAY_OF_YEAR)) age--;
        return Math.max(age, 0);
    }

    private static boolean vide(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static boolean pareil(String a, String b) {
        return a != null && b != null && a.trim().equalsIgnoreCase(b.trim());
    }

    private static String corps(Request request) throws IOException {
        if (request.body() == null) return "{}";
        Buffer buffer = new Buffer();
        request.body().writeTo(buffer);
        return buffer.readUtf8();
    }

    private Response ok(Request request, int code, Object body) {
        return reponse(request, code, gson.toJson(body));
    }

    private Response vide(Request request) {
        return new Response.Builder()
                .request(request).protocol(Protocol.HTTP_1_1)
                .code(204).message("No Content")
                .body(ResponseBody.create("", JSON))
                .build();
    }

    private Response erreur(Request request, int code, String message, Map<String, String> errors) {
        return reponse(request, code, gson.toJson(new ErrorResponse(code, message, errors)));
    }

    private Response reponse(Request request, int code, String json) {
        return new Response.Builder()
                .request(request).protocol(Protocol.HTTP_1_1)
                .code(code).message(code < 300 ? "OK" : "Erreur")
                .body(ResponseBody.create(json, JSON))
                .build();
    }
}
