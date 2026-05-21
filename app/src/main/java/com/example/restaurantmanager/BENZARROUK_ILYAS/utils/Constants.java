package com.example.restaurantmanager.BENZARROUK_ILYAS.utils;

import com.example.restaurantmanager.BENZARROUK_ILYAS.BuildConfig;

public class Constants {
    // Les valeurs Supabase viennent de local.properties, pas du code source Java.
    // Voir local.properties.example à la racine du projet.
    public static final String SUPABASE_URL = BuildConfig.SUPABASE_URL;
    public static final String SUPABASE_ANON_KEY = BuildConfig.SUPABASE_ANON_KEY;

    public static final String APP_VERSION = "Supabase Edition 2.1";
    public static final int NETWORK_TIMEOUT_MS = 9000;
}
