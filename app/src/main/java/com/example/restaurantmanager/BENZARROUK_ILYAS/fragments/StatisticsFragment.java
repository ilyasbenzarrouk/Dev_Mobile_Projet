package com.example.restaurantmanager.BENZARROUK_ILYAS.fragments;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import com.example.restaurantmanager.BENZARROUK_ILYAS.R;
import com.example.restaurantmanager.BENZARROUK_ILYAS.database.DatabaseHelper;

public class StatisticsFragment extends Fragment {
    @Override public View onCreateView(android.view.LayoutInflater i, ViewGroup p, Bundle b) {
        DatabaseHelper db = new DatabaseHelper(requireContext());
        ScrollView scroll = new ScrollView(requireContext()); scroll.setFillViewport(true); scroll.setBackgroundColor(getResources().getColor(R.color.background));
        LinearLayout root = new LinearLayout(requireContext()); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(dp(16), dp(16), dp(16), dp(22));
        scroll.addView(root, new ScrollView.LayoutParams(ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));
        TextView title = new TextView(requireContext()); title.setText("Performance restaurant"); title.setTextSize(28); title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD); title.setTextColor(getResources().getColor(R.color.text_primary)); root.addView(title);
        TextView sub = new TextView(requireContext()); sub.setText("Tableau de bord décisionnel : ventes, charge de service, encaissement, occupation et recommandations."); sub.setTextColor(getResources().getColor(R.color.text_secondary)); sub.setPadding(0, dp(4), 0, dp(12)); root.addView(sub);
        root.addView(health(db));
        root.addView(stat("💰", "Ventes du jour", money(db.todayRevenue()), "Montant payé aujourd'hui"));
        root.addView(stat("🧾", "Ticket moyen", money(db.averageTicket()), "Moyenne des commandes enregistrées"));
        root.addView(stat("🔥", "Commandes ouvertes", String.valueOf(db.openOrders()), "Commandes à suivre maintenant"));
        root.addView(stat("⚠️", "Montant non encaissé", money(db.unpaidAmount()), "Commandes non payées"));
        root.addView(stat("⭐", "Plat le plus demandé", db.topDish(), "Basé sur les lignes de commande"));
        root.addView(stat("💳", "Revenus par méthode", db.paymentBreakdown(), "Répartition des paiements"));
        root.addView(stat("📅", "Réservations du jour", String.valueOf(db.todayReservations()), "Confirmées aujourd'hui"));
        root.addView(stat("🪑", "Occupation estimée", db.occupiedSeatsEstimate() + "/" + db.totalSeats() + " places", "Tables occupées ou réservées"));
        return scroll;
    }
    private String money(double d) { return String.format(java.util.Locale.getDefault(), "%.0f DH", d); }

    private View health(DatabaseHelper db) {
        CardView card = new CardView(requireContext()); card.setRadius(dp(26)); card.setCardElevation(dp(4)); card.setUseCompatPadding(true); card.setCardBackgroundColor(getResources().getColor(R.color.primary));
        LinearLayout box = new LinearLayout(requireContext()); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(18), dp(16), dp(18), dp(16));
        TextView label = new TextView(requireContext()); label.setText("Score opérationnel"); label.setTextColor(getResources().getColor(R.color.white)); label.setTextSize(16); label.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        TextView value = new TextView(requireContext()); value.setText(db.healthScore() + "% • " + db.servicePulse()); value.setTextColor(getResources().getColor(R.color.white)); value.setTextSize(24); value.setTypeface(android.graphics.Typeface.DEFAULT_BOLD); value.setPadding(0, dp(5), 0, dp(5));
        TextView action = new TextView(requireContext()); action.setText("Action recommandée : " + db.nextBestAction()); action.setTextColor(getResources().getColor(R.color.white)); action.setTextSize(14);
        box.addView(label); box.addView(value); box.addView(action); card.addView(box); return card;
    }

    private View stat(String icon, String a, String b, String c) {
        CardView card = new CardView(requireContext()); card.setRadius(dp(24)); card.setCardElevation(dp(3)); card.setUseCompatPadding(true); card.setCardBackgroundColor(getResources().getColor(R.color.white));
        LinearLayout row = new LinearLayout(requireContext()); row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(android.view.Gravity.CENTER_VERTICAL); row.setPadding(dp(16), dp(14), dp(16), dp(14));
        TextView ic = new TextView(requireContext()); ic.setText(icon); ic.setTextSize(24); ic.setGravity(android.view.Gravity.CENTER); ic.setBackgroundResource(R.drawable.avatar_circle); row.addView(ic, new LinearLayout.LayoutParams(dp(50), dp(50)));
        LinearLayout box = new LinearLayout(requireContext()); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(14),0,0,0);
        TextView label = new TextView(requireContext()); label.setText(a); label.setTextColor(getResources().getColor(R.color.text_secondary));
        TextView value = new TextView(requireContext()); value.setText(b); value.setTextSize(b.length()>18?18:24); value.setTypeface(android.graphics.Typeface.DEFAULT_BOLD); value.setTextColor(getResources().getColor(R.color.primary)); value.setSingleLine(false);
        TextView hint = new TextView(requireContext()); hint.setText(c); hint.setTextColor(getResources().getColor(R.color.text_secondary));
        box.addView(label); box.addView(value); box.addView(hint); row.addView(box, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1)); card.addView(row); return card;
    }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }
}
