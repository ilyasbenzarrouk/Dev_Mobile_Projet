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

public class AddDishActivity extends Activity {
    @Override public void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_form);
        ((TextView)findViewById(R.id.title)).setText("Ajouter un plat");
        ((TextView)findViewById(R.id.formHint)).setText("Ajoutez un plat clair : nom, description courte, prix et catégorie. Exemple catégorie : Entrées, Plats principaux, Desserts, Boissons.");
        EditText f1=findViewById(R.id.field1), f2=findViewById(R.id.field2), f3=findViewById(R.id.field3), f4=findViewById(R.id.field4);
        f1.setHint("Nom du plat"); f2.setHint("Description courte"); f3.setHint("Prix en DH"); f3.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL); f4.setHint("Catégorie");
        findViewById(R.id.save).setOnClickListener(vv -> {
            String name=f1.getText().toString().trim(), desc=f2.getText().toString().trim(), price=f3.getText().toString().trim(), cat=f4.getText().toString().trim();
            if (name.isEmpty() || price.isEmpty() || cat.isEmpty()) { Toast.makeText(this,"Nom, prix et catégorie sont obligatoires",Toast.LENGTH_SHORT).show(); return; }
            ContentValues v=new ContentValues(); v.put("name",name); v.put("description",desc); v.put("price",price); v.put("category",cat); v.put("available",1); v.put("image",""); v.put("createdAt", DateUtils.now());
            new DatabaseHelper(this).insert("dishes",v); Toast.makeText(this,"Plat ajouté au menu",Toast.LENGTH_SHORT).show(); finish();
        });
    }
}
