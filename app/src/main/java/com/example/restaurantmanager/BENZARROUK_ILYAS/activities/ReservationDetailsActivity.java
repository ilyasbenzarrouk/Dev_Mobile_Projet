package com.example.restaurantmanager.BENZARROUK_ILYAS.activities;

import android.app.Activity;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import com.example.restaurantmanager.BENZARROUK_ILYAS.R;
import com.example.restaurantmanager.BENZARROUK_ILYAS.database.DatabaseHelper;

public class ReservationDetailsActivity extends Activity {
    private int id;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_details);
        id = getIntent().getIntExtra("id", 0);
        DatabaseHelper db = new DatabaseHelper(this);
        Cursor c = db.all("reservations");
        StringBuilder txt = new StringBuilder();
        String title = "Détails réservation";
        while (c.moveToNext()) {
            if (c.getInt(c.getColumnIndexOrThrow("id")) == id) {
                title = c.getString(c.getColumnIndexOrThrow("clientName"));
                for (int i = 0; i < c.getColumnCount(); i++) {
                    txt.append(c.getColumnName(i)).append(": ").append(c.getString(i)).append("\n");
                }
                break;
            }
        }
        c.close();
        ((TextView) findViewById(R.id.title)).setText(title);
        ((TextView) findViewById(R.id.details)).setText(txt.toString());
        ((Button) findViewById(R.id.primaryAction)).setText("Supprimer");
        findViewById(R.id.primaryAction).setOnClickListener(v -> {
            new DatabaseHelper(this).delete("reservations", id);
            finish();
        });
    }
}
