package com.example.restaurantmanager.BENZARROUK_ILYAS.adapters;

import android.database.Cursor;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.restaurantmanager.BENZARROUK_ILYAS.R;

public class SimpleCursorAdapter extends RecyclerView.Adapter<SimpleCursorAdapter.VH> {
    public interface OnClick { void item(int id); }
    private Cursor cursor;
    private final String titleCol;
    private final String subCol;
    private final OnClick click;

    public SimpleCursorAdapter(Cursor cursor, String titleCol, String subCol, OnClick click) {
        this.cursor = cursor; this.titleCol = titleCol; this.subCol = subCol; this.click = click;
    }

    public void swap(Cursor next) { if (cursor != null) cursor.close(); cursor = next; notifyDataSetChanged(); }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_simple, parent, false));
    }

    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        if (cursor == null || !cursor.moveToPosition(pos)) return;
        String title = friendlyTitle();
        int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
        h.title.setText(title);
        h.sub.setText(buildSubtitle());
        h.avatar.setText(avatar(title));
        h.status.setText(statusText());
        paintStatus(h.status, h.status.getText().toString());
        h.itemView.setAlpha(isUnavailable() ? 0.65f : 1f);
        h.itemView.setOnClickListener(v -> { if (click != null) click.item(id); });
    }

    private String friendlyTitle() {
        String base = safe(titleCol);
        if ("number".equals(titleCol) && !base.isEmpty()) return "Table " + base;
        return base.isEmpty() ? "Elément" : base;
    }

    private String avatar(String title) {
        String status = safe("status").toLowerCase();
        String category = safe("category").toLowerCase();
        if (status.contains("pay")) return "✓";
        if (status.contains("attente")) return "⌛";
        if (status.contains("préparation")) return "👨‍🍳";
        if (status.contains("occup")) return "●";
        if (status.contains("réserv")) return "R";
        if (category.contains("boisson")) return "☕";
        if (category.contains("dessert")) return "🍰";
        if (category.contains("plat")) return "🍽";
        return title.isEmpty() ? "R" : title.substring(0, 1).toUpperCase();
    }

    private String safe(String col) {
        try { int idx = cursor.getColumnIndexOrThrow(col); String value = cursor.getString(idx); return value == null ? "" : value; }
        catch (Exception e) { return ""; }
    }

    private boolean isUnavailable() { String available = safe("available"); return "0".equals(available); }

    private String buildSubtitle() {
        String table = safe("tableId"), total = safe("total"), price = safe("price"), category = safe("category"), desc = safe("description"), phone = safe("phone"), email = safe("email"), role = safe("role"), location = safe("location"), capacity = safe("capacity"), visits = safe("visits"), date = safe("date"), time = safe("time"), people = safe("people"), server = safe("server"), hire = safe("hireDate"), salary = safe("salary"), note = safe("note");
        if (!total.isEmpty()) return "Table " + table + " • " + money(total) + " • " + (server.isEmpty() ? "serveur non défini" : server);
        if (!price.isEmpty()) return category + " • " + money(price) + (desc.isEmpty() ? "" : " • " + desc);
        if (!capacity.isEmpty()) return capacity + " places • " + location + " • touchez pour changer le statut";
        if (!people.isEmpty()) return date + " à " + time + " • " + people + " pers. • " + phone;
        if (!visits.isEmpty()) return visits + " visite(s) • " + phone + (note.isEmpty() ? "" : " • " + note);
        if (!salary.isEmpty()) return role + " • " + phone + " • " + money(salary) + " • depuis " + hire;
        if (!phone.isEmpty()) return phone + (email.isEmpty() ? "" : " • " + email);
        String sub = subCol == null ? "" : safe(subCol);
        return sub.isEmpty() ? "Ouvrir les détails" : sub;
    }

    private String money(String raw) {
        try { return String.format(java.util.Locale.getDefault(), "%.0f DH", Double.parseDouble(raw)); }
        catch (Exception e) { return raw + " DH"; }
    }

    private String statusText() {
        if (isUnavailable()) return "indisponible";
        String[] cols = {"status", "role", "location", "category"};
        for (String c : cols) { String s = safe(c); if (!s.isEmpty()) return s; }
        return "ouvrir";
    }

    private void paintStatus(TextView v, String s) {
        String x = s.toLowerCase();
        if (x.contains("pay") || x.contains("dispon") || x.contains("confirm") || x.contains("servie") || x.contains("termin")) {
            v.setTextColor(Color.rgb(39, 174, 96)); v.setBackgroundResource(R.drawable.status_success_bg);
        } else if (x.contains("annul") || x.contains("occup") || x.contains("indispon")) {
            v.setTextColor(Color.rgb(231, 76, 60)); v.setBackgroundResource(R.drawable.status_danger_bg);
        } else if (x.contains("attente") || x.contains("préparation") || x.contains("réserv")) {
            v.setTextColor(Color.rgb(160, 64, 0)); v.setBackgroundResource(R.drawable.status_warning_bg);
        } else { v.setTextColor(Color.rgb(211, 84, 0)); v.setBackgroundResource(R.drawable.chip_bg); }
    }

    @Override public int getItemCount() { return cursor == null ? 0 : cursor.getCount(); }

    public static class VH extends RecyclerView.ViewHolder {
        TextView title, sub, avatar, status;
        VH(View v) { super(v); title = v.findViewById(R.id.title); sub = v.findViewById(R.id.subtitle); avatar = v.findViewById(R.id.avatar); status = v.findViewById(R.id.status); }
    }
}
