package com.example.restaurantmanager.BENZARROUK_ILYAS.activities;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import com.example.restaurantmanager.BENZARROUK_ILYAS.R;
import com.example.restaurantmanager.BENZARROUK_ILYAS.database.DatabaseHelper;

public class OrderDetailsActivity extends Activity {
    private int id;
    private double total;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_details);
        id = getIntent().getIntExtra("id", 0);
        DatabaseHelper db = new DatabaseHelper(this);
        Cursor c = db.byId("orders", id);
        StringBuilder txt = new StringBuilder(); String title = "Détails commande"; String status = "";
        if (c.moveToFirst()) {
            title = c.getString(c.getColumnIndexOrThrow("orderNumber")); total = c.getDouble(c.getColumnIndexOrThrow("total")); status = c.getString(c.getColumnIndexOrThrow("status"));
            txt.append("Statut : ").append(status).append("\n");
            txt.append("Table : ").append(c.getString(c.getColumnIndexOrThrow("tableId"))).append("\n");
            txt.append("Total : ").append(String.format(java.util.Locale.getDefault(), "%.0f DH", total)).append("\n");
            txt.append("Serveur : ").append(c.getString(c.getColumnIndexOrThrow("server"))).append("\n");
            txt.append("Date : ").append(c.getString(c.getColumnIndexOrThrow("dateTime"))).append("\n\n");
            txt.append("Plats enregistrés :\n").append(db.orderItemsText(id)).append("\n\n");
            txt.append(status.equals("payée") ? "Cette commande est déjà payée." : "Action conseillée : encaisser la commande quand le client règle.");
        }
        c.close();
        ((TextView) findViewById(R.id.title)).setText(title);
        ((TextView) findViewById(R.id.details)).setText(txt.toString());
        Button action = findViewById(R.id.primaryAction);
        action.setText(status.equals("payée") ? "Paiement déjà enregistré" : "Encaisser maintenant");
        String finalStatus = status;
        action.setOnClickListener(v -> {
            if (finalStatus.equals("payée")) { Toast.makeText(this, "Cette commande est déjà payée", Toast.LENGTH_SHORT).show(); return; }
            Intent intent = new Intent(this, PaymentActivity.class); intent.putExtra("orderId", id); intent.putExtra("amount", total); startActivity(intent); finish();
        });
    }
}
