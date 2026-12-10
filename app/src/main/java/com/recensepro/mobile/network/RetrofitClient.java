package com.recensepro.mobile.network;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class RetrofitClient {

    /** Valeur spéciale : l'application répond elle-même, sans serveur (test rapide sur téléphone). */
    public static final String MODE_DEMO = "demo";

    // Émulateur : 10.0.2.2 = le localhost du PC.
    // Téléphone réel : IP du PC, ex. "http://192.168.1.20:8009/" (bouton « Serveur » de l'écran principal).
    public static final String URL_EMULATEUR = "http://10.0.2.2:8009/";

    private static final String PREFS = "recense_pro";
    private static final String KEY_URL = "base_url";

    private static SharedPreferences prefs;
    private static ApiService api;

    private RetrofitClient() { }

    public static void init(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Adresse actuelle : mode démo par défaut, pour tester sans rien installer. */
    public static String getBaseUrl() {
        return prefs == null ? MODE_DEMO : prefs.getString(KEY_URL, MODE_DEMO);
    }

    public static boolean isModeDemo() {
        return MODE_DEMO.equals(getBaseUrl());
    }

    /** Change l'adresse de l'API ; le client sera recréé au prochain appel. */
    public static void setBaseUrl(String url) {
        String valeur = url == null ? "" : url.replaceAll("\\s+", ""); // supprime les espaces copiés
        if (valeur.isEmpty() || valeur.equalsIgnoreCase(MODE_DEMO)) {
            valeur = MODE_DEMO;
        } else {
            if (!valeur.startsWith("http://") && !valeur.startsWith("https://")) {
                valeur = "http://" + valeur;
            }
            if (!valeur.endsWith("/")) valeur += "/";   // Retrofit exige un / final
        }
        prefs.edit().putString(KEY_URL, valeur).apply();
        api = null;
    }

    public static synchronized ApiService getApi() {
        if (api == null) {
            // Affiche chaque requête et réponse dans le Logcat (filtre : okhttp)
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient.Builder builder = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS);

            String baseUrl = getBaseUrl();
            if (MODE_DEMO.equals(baseUrl)) {
                // Aucune requête ne quitte le téléphone : une fausse API en mémoire répond
                builder.addInterceptor(new DemoApiInterceptor());
                baseUrl = "http://demo.recensepro.local/";
            }

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(baseUrl)                   // doit se terminer par /
                    .client(builder.build())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            api = retrofit.create(ApiService.class);
        }
        return api;
    }
}
