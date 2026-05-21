package com.example.restaurantmanager.BENZARROUK_ILYAS.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.restaurantmanager.BENZARROUK_ILYAS.R;
import com.example.restaurantmanager.BENZARROUK_ILYAS.activities.AddDishActivity;
import com.example.restaurantmanager.BENZARROUK_ILYAS.activities.AddOrderActivity;
import com.example.restaurantmanager.BENZARROUK_ILYAS.adapters.SimpleCursorAdapter;
import com.example.restaurantmanager.BENZARROUK_ILYAS.database.DatabaseHelper;
import com.example.restaurantmanager.BENZARROUK_ILYAS.utils.DateUtils;

public class DashboardFragment extends Fragment {
    @Override public View onCreateView(LayoutInflater inflater, ViewGroup parent, Bundle b) {
        View v = inflater.inflate(R.layout.fragment_dashboard, parent, false);
        DatabaseHelper db = new DatabaseHelper(requireContext());
        ((TextView)v.findViewById(R.id.welcome)).setText("Bienvenue, Manager 👋");
        ((TextView)v.findViewById(R.id.todayResume)).setText("Aujourd'hui " + DateUtils.today() + " • " + db.todayOrders() + " commande(s) • " + money(db.todayRevenue()) + " encaissés");
        ((TextView)v.findViewById(R.id.pulse)).setText("⚡ " + db.servicePulse() + " • Score " + db.healthScore() + "%");
        ((TextView)v.findViewById(R.id.advice)).setText("💡 " + db.operationalAdvice());
        ((TextView)v.findViewById(R.id.checklist)).setText("Checklist du manager\n" + db.managerChecklist());
        ((TextView)v.findViewById(R.id.nextAction)).setText(db.nextBestAction());
        ((TextView)v.findViewById(R.id.smartBrief)).setText(db.smartBrief());

        GridLayout grid = v.findViewById(R.id.statsGrid);
        grid.removeAllViews();
        addCard(grid, "CA du jour", money(db.todayRevenue()), "Paiements enregistrés", "💰");
        addCard(grid, "Commandes ouvertes", String.valueOf(db.openOrders()), "A traiter maintenant", "🔥");
        addCard(grid, "Tables libres", String.valueOf(db.countWhere("restaurant_tables", "status=?", new String[]{"disponible"})), "Disponibles maintenant", "🪑");
        addCard(grid, "Ticket moyen", money(db.averageTicket()), "Moyenne par commande", "🧾");
        addCard(grid, "Plat star", db.topDish(), "Le plus demandé", "⭐");
        addCard(grid, "Non encaissé", money(db.unpaidAmount()), "Commandes non payées", "⚠️");
        addCard(grid, "Réservations", String.valueOf(db.todayReservations()), "Confirmées aujourd'hui", "📅");
        addCard(grid, "Places occupées", db.occupiedSeatsEstimate() + "/" + db.totalSeats(), "Estimation salle", "👥");

        v.findViewById(R.id.quickOrder).setOnClickListener(x -> startActivity(new Intent(requireContext(), AddOrderActivity.class)));
        v.findViewById(R.id.quickDish).setOnClickListener(x -> startActivity(new Intent(requireContext(), AddDishActivity.class)));
        v.findViewById(R.id.assistantCard).setOnClickListener(x -> startActivity(new Intent(requireContext(), com.example.restaurantmanager.BENZARROUK_ILYAS.activities.ChatbotActivity.class)));
        v.findViewById(R.id.workflowOrders).setOnClickListener(x -> ((com.example.restaurantmanager.BENZARROUK_ILYAS.activities.MainActivity) requireActivity()).show(ListFragmentScreen.orders(), "Commandes"));
        v.findViewById(R.id.workflowTables).setOnClickListener(x -> ((com.example.restaurantmanager.BENZARROUK_ILYAS.activities.MainActivity) requireActivity()).show(ListFragmentScreen.tables(), "Tables"));
        v.findViewById(R.id.workflowCash).setOnClickListener(x -> startActivity(new Intent(requireContext(), com.example.restaurantmanager.BENZARROUK_ILYAS.activities.PaymentActivity.class)));
        v.findViewById(R.id.actionTables).setOnClickListener(x -> ((com.example.restaurantmanager.BENZARROUK_ILYAS.activities.MainActivity) requireActivity()).show(ListFragmentScreen.tables(), "Tables"));
        v.findViewById(R.id.actionReservations).setOnClickListener(x -> ((com.example.restaurantmanager.BENZARROUK_ILYAS.activities.MainActivity) requireActivity()).show(ListFragmentScreen.reservations(), "Réservations"));
        v.findViewById(R.id.actionStats).setOnClickListener(x -> ((com.example.restaurantmanager.BENZARROUK_ILYAS.activities.MainActivity) requireActivity()).show(new StatisticsFragment(), "Statistiques"));

        RecyclerView recycler = v.findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        SimpleCursorAdapter adapter = new SimpleCursorAdapter(db.latest("orders", 5), "orderNumber", "status", null);
        recycler.setAdapter(adapter);
        v.findViewById(R.id.emptyOrders).setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
        return v;
    }

    private String money(double value) { return String.format(java.util.Locale.getDefault(), "%.0f DH", value); }

    private void addCard(GridLayout grid, String label, String value, String hint, String icon) {
        CardView card = new CardView(requireContext());
        card.setRadius(dp(24)); card.setCardElevation(dp(3)); card.setUseCompatPadding(true);
        android.widget.LinearLayout box = new android.widget.LinearLayout(requireContext());
        box.setOrientation(android.widget.LinearLayout.VERTICAL); box.setPadding(dp(16), dp(14), dp(16), dp(14));
        TextView ic = new TextView(requireContext()); ic.setText(icon); ic.setTextSize(20);
        TextView val = new TextView(requireContext()); val.setText(value); val.setTextSize(value.length() > 12 ? 17 : 24); val.setTextColor(getResources().getColor(R.color.primary)); val.setTypeface(android.graphics.Typeface.DEFAULT_BOLD); val.setSingleLine(false);
        TextView l = new TextView(requireContext()); l.setText(label); l.setTextSize(14); l.setTextColor(getResources().getColor(R.color.text_primary)); l.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        TextView h = new TextView(requireContext()); h.setText(hint); h.setTextSize(12); h.setTextColor(getResources().getColor(R.color.text_secondary));
        box.addView(ic); box.addView(val); box.addView(l); box.addView(h); card.addView(box);
        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = (getResources().getDisplayMetrics().widthPixels - dp(48)) / 2;
        params.height = ViewGroup.LayoutParams.WRAP_CONTENT; params.setMargins(0, 0, dp(8), dp(8));
        grid.addView(card, params);
    }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }
}
