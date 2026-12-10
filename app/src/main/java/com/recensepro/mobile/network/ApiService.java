package com.recensepro.mobile.network;

import com.recensepro.mobile.model.Localisation;
import com.recensepro.mobile.model.LocalisationRequest;
import com.recensepro.mobile.model.Personne;
import com.recensepro.mobile.model.PersonneRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // ---------- Personnes ----------
    @GET("api/v1/personnes")
    Call<List<Personne>> getPersonnes();

    @GET("api/v1/personnes/search")
    Call<List<Personne>> rechercherPersonnes(@Query("nom") String nom);

    @GET("api/v1/personnes/{id}")
    Call<Personne> getPersonne(@Path("id") long id);

    @POST("api/v1/personnes")
    Call<Personne> recenser(@Body PersonneRequest request);

    @PUT("api/v1/personnes/{id}")
    Call<Personne> modifierPersonne(@Path("id") long id, @Body PersonneRequest request);

    @DELETE("api/v1/personnes/{id}")
    Call<Void> supprimerPersonne(@Path("id") long id);

    // ---------- Localisations ----------
    @GET("api/v1/localisations")
    Call<List<Localisation>> getLocalisations();

    @POST("api/v1/localisations")
    Call<Localisation> creerLocalisation(@Body LocalisationRequest request);

    @DELETE("api/v1/localisations/{id}")
    Call<Void> supprimerLocalisation(@Path("id") long id);
}
