package com.example.restaurantmanager.BENZARROUK_ILYAS.fragments;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import com.example.restaurantmanager.BENZARROUK_ILYAS.R;

public class SettingsFragment extends Fragment {
    @Override public View onCreateView(android.view.LayoutInflater i, ViewGroup p, Bundle b) {
        LinearLayout root = new LinearLayout(requireContext()); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(dp(16), dp(16), dp(16), dp(16)); root.setBackgroundColor(getResources().getColor(R.color.background));
        TextView title = new TextView(requireContext()); title.setText("Paramètres"); title.setTextSize(28); title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD); title.setTextColor(getResources().getColor(R.color.text_primary)); root.addView(title);
        root.addView(card("Compte", "Session administrateur active."));
        root.addView(card("Données", "Stockage local de l’application avec accès rapide et sécurisé."));
        root.addView(card("Déconnexion", "Appui long sur la barre supérieure pour fermer la session."));
        root.addView(card("Interface", "Navigation claire avec cartes, listes et actions rapides."));
        return root;
    }
    private View card(String title, String text) {
        CardView c = new CardView(requireContext()); c.setRadius(dp(22)); c.setCardElevation(dp(3)); c.setUseCompatPadding(true);
        LinearLayout box = new LinearLayout(requireContext()); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(18), dp(14), dp(18), dp(14));
        TextView a = new TextView(requireContext()); a.setText(title); a.setTextSize(18); a.setTypeface(android.graphics.Typeface.DEFAULT_BOLD); a.setTextColor(getResources().getColor(R.color.text_primary));
        TextView b = new TextView(requireContext()); b.setText(text); b.setTextColor(getResources().getColor(R.color.text_secondary)); b.setPadding(0, dp(4), 0, 0);
        box.addView(a); box.addView(b); c.addView(box); return c;
    }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }
}
