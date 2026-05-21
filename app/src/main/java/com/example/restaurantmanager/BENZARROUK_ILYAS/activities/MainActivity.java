package com.example.restaurantmanager.BENZARROUK_ILYAS.activities;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.example.restaurantmanager.BENZARROUK_ILYAS.R;
import com.example.restaurantmanager.BENZARROUK_ILYAS.fragments.DashboardFragment;
import com.example.restaurantmanager.BENZARROUK_ILYAS.fragments.ListFragmentScreen;
import com.example.restaurantmanager.BENZARROUK_ILYAS.fragments.MoreFragment;
import com.example.restaurantmanager.BENZARROUK_ILYAS.utils.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;

public class MainActivity extends AppCompatActivity {
    private MaterialToolbar toolbar;
    private SessionManager session;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); setContentView(R.layout.activity_main);
        toolbar = findViewById(R.id.toolbar); session = new SessionManager(this);
        toolbar.setTitle("Restaurant Manager"); toolbar.setSubtitle("Rôle : " + session.role() + " • FastAPI local");
        toolbar.setNavigationOnClickListener(v -> showAccountDialog());
        if (savedInstanceState == null) { show(new DashboardFragment(), "Restaurant Manager"); showFirstRunGuide(); }

        BottomNavigationView nav = findViewById(R.id.bottomNavigation);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) show(new DashboardFragment(), "Restaurant Manager");
            else if (id == R.id.nav_menu) show(ListFragmentScreen.dishes(), "Menu");
            else if (id == R.id.nav_orders) show(ListFragmentScreen.orders(), "Commandes");
            else if (id == R.id.nav_tables) show(ListFragmentScreen.tables(), "Tables");
            else show(new MoreFragment(), "Centre de gestion");
            return true;
        });
        toolbar.setOnLongClickListener(v -> { logout(); return true; });
    }

    private void showFirstRunGuide() {
        android.content.SharedPreferences prefs = getSharedPreferences("guide", MODE_PRIVATE);
        if (prefs.getBoolean("seen_v8", false)) return;
        prefs.edit().putBoolean("seen_v8", true).apply();
        new AlertDialog.Builder(this)
                .setTitle("Bienvenue dans Restaurant Manager")
                .setMessage("Utilisation conseillée : Dashboard pour décider, Commandes pour servir, Tables pour gérer la salle, Plus pour clients, GPS, équipe et statistiques. FastAPI est lancé discrètement en local depuis Android Studio, et les outils caméra/micro sont dans Plus.")
                .setPositiveButton("Compris", null)
                .show();
    }

    private void showAccountDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Session active")
                .setMessage("Vous êtes connecté comme " + session.role() + ".\n\nUtilisez la navigation du bas pour gérer le restaurant. Appui long sur la barre du haut = déconnexion rapide.")
                .setPositiveButton("Continuer", null)
                .setNegativeButton("Déconnexion", (d, w) -> logout())
                .show();
    }

    private void logout() {
        session.logout(); Snackbar.make(toolbar, "Déconnexion réussie", Snackbar.LENGTH_SHORT).show(); startActivity(new Intent(this, LoginActivity.class)); finish();
    }

    public void show(Fragment fragment, String title) {
        toolbar.setTitle(title);
        getSupportFragmentManager().beginTransaction().setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out).replace(R.id.fragmentContainer, fragment).commit();
    }
}
