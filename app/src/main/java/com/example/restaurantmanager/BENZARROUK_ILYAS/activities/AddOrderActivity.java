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

public class AddOrderActivity extends Activity {
    @Override public void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_form);
        DatabaseHelper db = new DatabaseHelper(this);
        ((TextView)findViewById(R.id.title)).setText("Nouvelle commande");
        ((TextView)findViewById(R.id.formHint)).setText("Créez rapidement une commande. Le numéro est généré automatiquement et le statut conseillé est 'en attente'.");
        EditText f1=findViewById(R.id.field1), f2=findViewById(R.id.field2), f3=findViewById(R.id.field3), f4=findViewById(R.id.field4);
        f1.setHint("Numéro commande"); f1.setText(db.nextOrderNumber());
        f2.setHint("Numéro de table / ID"); f2.setInputType(InputType.TYPE_CLASS_NUMBER);
        f3.setHint("Total en DH"); f3.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        f4.setHint("Statut : en attente / en préparation / servie"); f4.setText("en attente");
        findViewById(R.id.save).setOnClickListener(vv -> {
            String number=f1.getText().toString().trim(), table=f2.getText().toString().trim(), total=f3.getText().toString().trim(), status=f4.getText().toString().trim();
            if (number.isEmpty() || table.isEmpty() || total.isEmpty() || status.isEmpty()) { Toast.makeText(this,"Remplissez tous les champs importants",Toast.LENGTH_SHORT).show(); return; }
            ContentValues v=new ContentValues(); v.put("orderNumber",number); v.put("tableId",table); v.put("total",total); v.put("status",status); v.put("dateTime", DateUtils.now()); v.put("server","Serveur");
            db.insert("orders",v); Toast.makeText(this,"Commande créée avec succès",Toast.LENGTH_SHORT).show(); finish();
        });
    }
}
