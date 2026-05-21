package com.example.restaurantmanager.BENZARROUK_ILYAS.fragments;

import android.os.Bundle;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import com.example.restaurantmanager.BENZARROUK_ILYAS.R;

public class MoreFragment extends Fragment {
    @Override public View onCreateView(LayoutInflater inflater, ViewGroup parent, Bundle savedInstanceState) {
        ScrollView scroll = new ScrollView(requireContext());
        scroll.setFillViewport(true); scroll.setBackgroundColor(getResources().getColor(R.color.background));
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL); layout.setPadding(dp(16), dp(16), dp(16), dp(22));
        scroll.addView(layout, new ScrollView.LayoutParams(ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        TextView header = new TextView(requireContext()); header.setText("Centre de gestion"); header.setTextSize(28); header.setTypeface(android.graphics.Typeface.DEFAULT_BOLD); header.setTextColor(getResources().getColor(R.color.text_primary)); layout.addView(header);
        TextView sub = new TextView(requireContext()); sub.setText("Clients, réservations, équipe, statistiques et paramètres."); sub.setTextColor(getResources().getColor(R.color.text_secondary)); sub.setPadding(0, dp(4), 0, dp(12)); layout.addView(sub);
        layout.addView(heroTip());
        layout.addView(assistantCard());

        String[] icons = {"📅", "📍", "📷", "👥", "🧑‍🍳", "📊", "⚙️"};
        String[] items = {"Réservations", "GPS Restaurant", "Caméra & Micro", "Clients", "Employés", "Statistiques", "Paramètres"};
        String[] hints = {"Planning, confirmations, annulations et recherche client", "Enregistrer les coordonnées exactes sans afficher de carte", "Photo, vidéo et dictée vocale avec autorisations sécurisées", "Fiches, contacts, visites et remarques de fidélisation", "Equipe, rôles, contacts, salaires et dates d'embauche", "Ventes, ticket moyen, encaissements et alertes", "Session, conseils et informations de l'application"};
        Fragment[] fragments = {ListFragmentScreen.reservations(), null, null, ListFragmentScreen.clients(), ListFragmentScreen.employees(), new StatisticsFragment(), new SettingsFragment()};
        for (int i = 0; i < items.length; i++) layout.addView(card(icons[i], items[i], hints[i], fragments[i]));
        return scroll;
    }

    private View assistantCard() {
        CardView card = new CardView(requireContext()); card.setRadius(dp(24)); card.setCardElevation(dp(4)); card.setUseCompatPadding(true); card.setCardBackgroundColor(getResources().getColor(R.color.white));
        LinearLayout row = new LinearLayout(requireContext()); row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(android.view.Gravity.CENTER_VERTICAL); row.setPadding(dp(16), dp(15), dp(16), dp(15));
        TextView ic = new TextView(requireContext()); ic.setText("🤖"); ic.setTextSize(26); ic.setGravity(android.view.Gravity.CENTER); ic.setBackgroundResource(R.drawable.avatar_circle); row.addView(ic, new LinearLayout.LayoutParams(dp(52), dp(52)));
        LinearLayout box = new LinearLayout(requireContext()); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(14), 0, 0, 0);
        TextView t = new TextView(requireContext()); t.setText("Assistant"); t.setTextSize(19); t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD); t.setTextColor(getResources().getColor(R.color.text_primary));
        TextView h = new TextView(requireContext()); h.setText("Réponses rapides sur le service, les commandes, les tables et les paiements."); h.setTextSize(14); h.setTextColor(getResources().getColor(R.color.text_secondary)); h.setPadding(0, dp(4), 0, 0);
        box.addView(t); box.addView(h); row.addView(box, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        TextView arrow = new TextView(requireContext()); arrow.setText("›"); arrow.setTextSize(30); arrow.setTextColor(getResources().getColor(R.color.primary)); row.addView(arrow);
        card.addView(row); card.setOnClickListener(v -> startActivity(new Intent(requireContext(), com.example.restaurantmanager.BENZARROUK_ILYAS.activities.ChatbotActivity.class)));
        return card;
    }

    private View heroTip() {
        CardView card = new CardView(requireContext()); card.setRadius(dp(24)); card.setCardElevation(dp(3)); card.setUseCompatPadding(true); card.setCardBackgroundColor(getResources().getColor(R.color.primary));
        LinearLayout box = new LinearLayout(requireContext()); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(18), dp(16), dp(18), dp(16));
        TextView title = new TextView(requireContext()); title.setText("Organisation du service"); title.setTextColor(getResources().getColor(R.color.white)); title.setTextSize(18); title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        TextView text = new TextView(requireContext()); text.setText("Commandes, tables et paiements restent accessibles en quelques touches."); text.setTextColor(getResources().getColor(R.color.white)); text.setPadding(0, dp(6), 0, 0);
        box.addView(title); box.addView(text); card.addView(box); return card;
    }

    private View card(String icon, String title, String hint, Fragment fragment) {
        CardView card = new CardView(requireContext()); card.setRadius(dp(24)); card.setCardElevation(dp(3)); card.setUseCompatPadding(true); card.setCardBackgroundColor(getResources().getColor(R.color.white));
        LinearLayout row = new LinearLayout(requireContext()); row.setOrientation(LinearLayout.HORIZONTAL); row.setPadding(dp(16), dp(15), dp(16), dp(15)); row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        TextView ic = new TextView(requireContext()); ic.setText(icon); ic.setTextSize(26); ic.setGravity(android.view.Gravity.CENTER); ic.setBackgroundResource(R.drawable.avatar_circle); row.addView(ic, new LinearLayout.LayoutParams(dp(52), dp(52)));
        LinearLayout box = new LinearLayout(requireContext()); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(14), 0, 0, 0);
        TextView t = new TextView(requireContext()); t.setText(title); t.setTextSize(19); t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD); t.setTextColor(getResources().getColor(R.color.text_primary));
        TextView h = new TextView(requireContext()); h.setText(hint); h.setTextSize(14); h.setTextColor(getResources().getColor(R.color.text_secondary)); h.setPadding(0, dp(4), 0, 0);
        box.addView(t); box.addView(h); row.addView(box, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        TextView arrow = new TextView(requireContext()); arrow.setText("›"); arrow.setTextSize(30); arrow.setTextColor(getResources().getColor(R.color.primary)); row.addView(arrow);
        card.addView(row);
        card.setOnClickListener(v -> {
            if (fragment == null && "GPS Restaurant".equals(title)) startActivity(new Intent(requireContext(), com.example.restaurantmanager.BENZARROUK_ILYAS.activities.LocationActivity.class));
            else if (fragment == null && "Caméra & Micro".equals(title)) startActivity(new Intent(requireContext(), com.example.restaurantmanager.BENZARROUK_ILYAS.activities.MediaToolsActivity.class));
            else ((com.example.restaurantmanager.BENZARROUK_ILYAS.activities.MainActivity) requireActivity()).show(fragment, title);
        });
        return card;
    }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }
}
