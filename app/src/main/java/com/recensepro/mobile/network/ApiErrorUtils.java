package com.recensepro.mobile.network;

import com.google.gson.Gson;
import com.recensepro.mobile.model.ErrorResponse;

import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Response;

public final class ApiErrorUtils {

    private ApiErrorUtils() { }

    public static String message(Response<?> response) {
        String defaut = "Erreur " + response.code();
        try (ResponseBody body = response.errorBody()) {
            if (body == null) return defaut;
            ErrorResponse erreur = new Gson().fromJson(body.string(), ErrorResponse.class);
            if (erreur == null || erreur.getMessage() == null) return defaut;
            StringBuilder sb = new StringBuilder(erreur.getMessage());
            if (erreur.getErrors() != null) {
                for (Map.Entry<String, String> e : erreur.getErrors().entrySet()) {
                    sb.append("\n• ").append(e.getValue());
                }
            }
            return sb.toString();
        } catch (Exception e) {
            return defaut;
        }
    }
}
