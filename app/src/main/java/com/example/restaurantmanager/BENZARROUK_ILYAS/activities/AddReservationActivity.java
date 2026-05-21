package com.example.restaurantmanager.BENZARROUK_ILYAS.activities;

import android.app.Activity;
import android.content.ContentValues;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import com.example.restaurantmanager.BENZARROUK_ILYAS.R;
import com.example.restaurantmanager.BENZARROUK_ILYAS.database.DatabaseHelper;
import com.example.restaurantmanager.BENZARROUK_ILYAS.utils.DateUtils;
import com.example.restaurantmanager.BENZARROUK_ILYAS.utils.FormUtils;

public class AddReservationActivity extends Activity {
    @Override public void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_form);
        ((TextView)findViewById(R.id.title)).setText("Nouvelle réservation");
        ((TextView)findViewById(R.id.formHint)).setText("Enregistrez une réservation confirmée. Utilisez le format date AAAA-MM-JJ et heure HH:MM pour garder un planning lisible.");
        EditText f1=findViewById(R.id.field1), f2=findViewById(R.id.field2), f3=findViewById(R.id.field3), f4=findViewById(R.id.field4);
        f1.setHint("Nom du client *");
        f2.setHint("Téléphone *"); f2.setInputType(InputType.TYPE_CLASS_PHONE);
        f3.setHint("Date AAAA-MM-JJ *"); f3.setText(DateUtils.today());
        f4.setHint("Heure HH:MM *"); f4.setText("20:00");
        findViewById(R.id.save).setOnClickListener(vv -> {
            if (!FormUtils.required(this, f1, f2, f3, f4)) return;
            ContentValues v=new ContentValues();
            v.put("clientName", FormUtils.text(f1)); v.put("phone", FormUtils.text(f2));
            v.put("date", FormUtils.text(f3)); v.put("time", FormUtils.text(f4));
            v.put("people",4); v.put("tableId",1); v.put("status","confirmée");
            new DatabaseHelper(this).insert("reservations",v);
            Toast.makeText(this,"Réservation confirmée",Toast.LENGTH_SHORT).show(); finish();
        });
    }
}
