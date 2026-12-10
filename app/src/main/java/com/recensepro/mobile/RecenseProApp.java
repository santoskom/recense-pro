package com.recensepro.mobile;

import android.app.Application;

import com.recensepro.mobile.network.RetrofitClient;

/** Initialise la couche réseau avec l'adresse d'API choisie dans l'application. */
public class RecenseProApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        RetrofitClient.init(this);
    }
}
