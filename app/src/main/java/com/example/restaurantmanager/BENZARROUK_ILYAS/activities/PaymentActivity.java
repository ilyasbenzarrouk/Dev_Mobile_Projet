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

public class PaymentActivity extends Activity {
    @Override public void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_form);
        ((TextView)findViewById(R.id.title)).setText("Encaisser un paiement");
        ((TextView)findViewById(R.id.formHint)).setText("Enregistrez le paiement et marquez la commande comme payée. Méthodes : espèces, carte bancaire, mobile payment.");
        EditText f1=findViewById(R.id.field1), f2=findViewById(R.id.field2), f3=findViewById(R.id.field3), f4=findViewById(R.id.field4);
        f1.setHint("ID commande"); f1.setInputType(InputType.TYPE_CLASS_NUMBER);
        f2.setHint("Montant en DH"); f2.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        f3.setHint("Méthode de paiement"); f3.setText("espèces");
        f4.setHint("Note interne facultative");
        int oid=getIntent().getIntExtra("orderId",0); double amount=getIntent().getDoubleExtra("amount",0);
        if(oid>0) f1.setText(String.valueOf(oid)); if(amount>0) f2.setText(String.format(java.util.Locale.getDefault(),"%.0f",amount));
        findViewById(R.id.save).setOnClickListener(v -> {
            String id=f1.getText().toString().trim(), total=f2.getText().toString().trim(), method=f3.getText().toString().trim();
            if (id.isEmpty() || total.isEmpty() || method.isEmpty()) { Toast.makeText(this,"Commande, montant et méthode sont obligatoires",Toast.LENGTH_SHORT).show(); return; }
            DatabaseHelper db = new DatabaseHelper(this);
            ContentValues cv=new ContentValues(); cv.put("orderId",id); cv.put("amount",total); cv.put("method",method); cv.put("date", DateUtils.now()); db.insert("payments",cv);
            ContentValues order = new ContentValues(); order.put("status", "payée"); db.update("orders", order, Integer.parseInt(id));
            Toast.makeText(this,"Paiement enregistré et commande payée",Toast.LENGTH_SHORT).show(); finish();
        });
    }
}
