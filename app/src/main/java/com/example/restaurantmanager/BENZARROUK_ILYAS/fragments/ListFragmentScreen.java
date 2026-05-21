package com.example.restaurantmanager.BENZARROUK_ILYAS.fragments;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.restaurantmanager.BENZARROUK_ILYAS.R;
import com.example.restaurantmanager.BENZARROUK_ILYAS.activities.*;
import com.example.restaurantmanager.BENZARROUK_ILYAS.adapters.SimpleCursorAdapter;
import com.example.restaurantmanager.BENZARROUK_ILYAS.database.DatabaseHelper;

public class ListFragmentScreen extends Fragment {
    private final String title, table, titleCol, subCol, subtitle;
    private final String[] searchCols;
    private final Class<?> addActivity, detailsActivity;
    private SimpleCursorAdapter adapter;
    private DatabaseHelper db;
    private TextView countBadge, empty, filterAll, filterOne, filterTwo, filterThree, helpText;
    private EditText search;
    private String activeFilter = "all";

    public static ListFragmentScreen dishes() { return new ListFragmentScreen("Plats", "dishes", "name", "category", new String[]{"name","description","category"}, "Menu intelligent : disponibilité, prix, catégorie et recherche instantanée.", AddDishActivity.class, DishDetailsActivity.class); }
    public static ListFragmentScreen orders() { return new ListFragmentScreen("Commandes", "orders", "orderNumber", "status", new String[]{"orderNumber","status","server"}, "Suivi opérationnel des commandes : attente, préparation, service et paiement.", AddOrderActivity.class, OrderDetailsActivity.class); }
    public static ListFragmentScreen tables() { return new ListFragmentScreen("Tables", "restaurant_tables", "number", "status", new String[]{"number","status","location"}, "Plan de salle rapide : touchez une table pour passer disponible → occupée → réservée.", AddTableActivity.class, null); }
    public static ListFragmentScreen reservations() { return new ListFragmentScreen("Réservations", "reservations", "clientName", "status", new String[]{"clientName","phone","status","date"}, "Planning client clair avec recherche par nom, téléphone ou statut.", AddReservationActivity.class, ReservationDetailsActivity.class); }
    public static ListFragmentScreen clients() { return new ListFragmentScreen("Clients", "clients", "fullName", "phone", new String[]{"fullName","phone","email","note"}, "Fiches clients, historique de visites et notes utiles pour fidéliser.", EditClientActivity.class, null); }
    public static ListFragmentScreen employees() { return new ListFragmentScreen("Employés", "employees", "fullName", "role", new String[]{"fullName","phone","email","role"}, "Equipe restaurant : rôles, contacts et informations principales.", EditEmployeeActivity.class, null); }

    public ListFragmentScreen(String title, String table, String titleCol, String subCol, String[] searchCols, String subtitle, Class<?> addActivity, Class<?> detailsActivity) {
        this.title = title; this.table = table; this.titleCol = titleCol; this.subCol = subCol; this.searchCols = searchCols; this.subtitle = subtitle; this.addActivity = addActivity; this.detailsActivity = detailsActivity;
    }

    @Override public View onCreateView(LayoutInflater inflater, ViewGroup parent, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_list, parent, false);
        db = new DatabaseHelper(requireContext());
        ((TextView) view.findViewById(R.id.title)).setText(title);
        ((TextView) view.findViewById(R.id.subtitle)).setText(subtitle);
        countBadge = view.findViewById(R.id.countBadge);
        empty = view.findViewById(R.id.empty);
        search = view.findViewById(R.id.search);
        helpText = view.findViewById(R.id.helpText);
        filterAll = view.findViewById(R.id.filterAll);
        filterOne = view.findViewById(R.id.filterOne);
        filterTwo = view.findViewById(R.id.filterTwo);
        filterThree = view.findViewById(R.id.filterThree);
        configureFilters();

        RecyclerView recycler = view.findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new SimpleCursorAdapter(loadCursor(), titleCol, subCol, id -> openItem(id));
        recycler.setAdapter(adapter);
        refreshCounter();

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { reload(); }
            @Override public void afterTextChanged(Editable s) { }
        });
        view.findViewById(R.id.fab).setOnClickListener(v -> startActivity(new Intent(requireContext(), addActivity)));
        return view;
    }

    private void openItem(int id) {
        if ("restaurant_tables".equals(table) && detailsActivity == null) {
            db.cycleTableStatus(id);
            Toast.makeText(requireContext(), "Statut de la table mis à jour", Toast.LENGTH_SHORT).show();
            reload();
            return;
        }
        Class<?> target = detailsActivity == null ? addActivity : detailsActivity;
        Intent intent = new Intent(requireContext(), target); intent.putExtra("id", id); startActivity(intent);
    }

    private void configureFilters() {
        if ("orders".equals(table)) {
            filterOne.setText("Ouvertes"); filterTwo.setText("Payées"); filterThree.setText("Annulées"); helpText.setText("Astuce : ouvrez une commande pour voir les détails ou l'envoyer au paiement.");
        } else if ("restaurant_tables".equals(table)) {
            filterOne.setText("Disponibles"); filterTwo.setText("Occupées"); filterThree.setText("Réservées");
        } else if ("reservations".equals(table)) {
            filterOne.setText("Confirmées"); filterTwo.setText("Terminées"); filterThree.setText("Annulées");
        } else if ("dishes".equals(table)) {
            filterOne.setText("Entrées"); filterTwo.setText("Plats"); filterThree.setText("Boissons");
        } else if ("clients".equals(table)) {
            filterOne.setText("Fidèles"); filterTwo.setText("Nouveaux"); filterThree.setText("Avec note");
        } else {
            filterOne.setText("Serveurs"); filterTwo.setText("Cuisine"); filterThree.setText("Caisse");
        }
        filterAll.setOnClickListener(v -> setFilter("all"));
        filterOne.setOnClickListener(v -> setFilter("one"));
        filterTwo.setOnClickListener(v -> setFilter("two"));
        filterThree.setOnClickListener(v -> setFilter("three"));
    }

    private void setFilter(String filter) { activeFilter = filter; paintFilters(); reload(); }

    private void paintFilters() {
        TextView[] arr = {filterAll, filterOne, filterTwo, filterThree};
        String[] keys = {"all", "one", "two", "three"};
        for (int i = 0; i < arr.length; i++) {
            boolean selected = keys[i].equals(activeFilter);
            arr[i].setBackgroundResource(selected ? R.drawable.status_primary_bg : R.drawable.chip_bg);
            arr[i].setTextColor(getResources().getColor(selected ? R.color.white : R.color.primary));
            arr[i].setTypeface(android.graphics.Typeface.DEFAULT, selected ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        }
    }

    private Cursor loadCursor() {
        String q = search == null ? "" : search.getText().toString().trim();
        String where = filterWhere();
        String order = "id DESC";
        if ("dishes".equals(table)) order = "category ASC, name ASC";
        if ("restaurant_tables".equals(table)) order = "number ASC";
        if (q.isEmpty()) return db.filtered(table, where, filterArgs(), order);
        return db.filtered(table, combine(where, searchWhere()), merge(filterArgs(), searchArgs(q)), order);
    }

    private String combine(String a, String b) { return a == null || a.isEmpty() ? b : "(" + a + ") AND (" + b + ")"; }
    private String searchWhere() { StringBuilder w = new StringBuilder(); for (int i=0;i<searchCols.length;i++){ if(i>0) w.append(" OR "); w.append(searchCols[i]).append(" LIKE ?"); } return w.toString(); }
    private String[] searchArgs(String q) { String[] a = new String[searchCols.length]; for (int i=0;i<a.length;i++) a[i] = "%" + q + "%"; return a; }
    private String[] merge(String[] a, String[] b) { if (a == null) return b; String[] out = new String[a.length+b.length]; System.arraycopy(a,0,out,0,a.length); System.arraycopy(b,0,out,a.length,b.length); return out; }

    private String filterWhere() {
        if ("all".equals(activeFilter)) return null;
        if ("orders".equals(table)) return activeFilter.equals("one") ? "status NOT IN ('payée','annulée','servie')" : (activeFilter.equals("two") ? "status='payée'" : "status='annulée'");
        if ("restaurant_tables".equals(table)) return activeFilter.equals("one") ? "status='disponible'" : (activeFilter.equals("two") ? "status='occupée'" : "status='réservée'");
        if ("reservations".equals(table)) return activeFilter.equals("one") ? "status='confirmée'" : (activeFilter.equals("two") ? "status='terminée'" : "status='annulée'");
        if ("dishes".equals(table)) return activeFilter.equals("one") ? "category='Entrées'" : (activeFilter.equals("two") ? "category='Plats principaux'" : "category='Boissons'");
        if ("clients".equals(table)) return activeFilter.equals("one") ? "visits>=3" : (activeFilter.equals("two") ? "visits<=1" : "note IS NOT NULL AND note<>''");
        return activeFilter.equals("one") ? "role='serveur'" : (activeFilter.equals("two") ? "role='chef'" : "role='caissier'");
    }
    private String[] filterArgs() { return null; }

    private void reload() { if (adapter != null) { adapter.swap(loadCursor()); refreshCounter(); } }
    @Override public void onResume() { super.onResume(); if (adapter != null && db != null) reload(); }
    private void refreshCounter() { int n = adapter == null ? 0 : adapter.getItemCount(); countBadge.setText(n + (n > 1 ? " éléments" : " élément")); empty.setVisibility(n == 0 ? View.VISIBLE : View.GONE); paintFilters(); }
}
