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
import com.example.restaurantmanager.BENZARROUK_ILYAS.utils.FormUtils;

public class AddTableActivity extends Activity {
    @Override public void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_form);
        ((TextView)findViewById(R.id.title)).setText("Ajouter une table");
        ((TextView)findViewById(R.id.formHint)).setText("Créez une table utilisable dans les commandes. Statuts conseillés : disponible, occupée, réservée. Emplacements : intérieur, terrasse, VIP.");
        EditText f1=findViewById(R.id.field1), f2=findViewById(R.id.field2), f3=findViewById(R.id.field3), f4=findViewById(R.id.field4);
        f1.setHint("Numéro de table *"); f1.setInputType(InputType.TYPE_CLASS_NUMBER);
        f2.setHint("Capacité *"); f2.setInputType(InputType.TYPE_CLASS_NUMBER);
        f3.setHint("Statut"); f3.setText("disponible");
        f4.setHint("Emplacement"); f4.setText("intérieur");
        findViewById(R.id.save).setOnClickListener(vv -> {
            if (!FormUtils.required(this, f1, f2)) return;
            String status = FormUtils.text(f3).isEmpty() ? "disponible" : FormUtils.text(f3).toLowerCase();
            String location = FormUtils.text(f4).isEmpty() ? "intérieur" : FormUtils.text(f4).toLowerCase();
            ContentValues v=new ContentValues();
            v.put("number", FormUtils.intValue(f1, 1));
            v.put("capacity", FormUtils.intValue(f2, 2));
            v.put("status", status);
            v.put("location", location);
            new DatabaseHelper(this).insert("restaurant_tables",v);
            Toast.makeText(this,"Table ajoutée et prête dans le plan de salle",Toast.LENGTH_SHORT).show(); finish();
        });
    }
}
