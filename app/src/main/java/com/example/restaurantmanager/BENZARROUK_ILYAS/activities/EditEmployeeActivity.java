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
import com.example.restaurantmanager.BENZARROUK_ILYAS.utils.ValidationUtils;

public class EditEmployeeActivity extends Activity {
    @Override public void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_form);
        ((TextView)findViewById(R.id.title)).setText("Nouveau membre d'équipe");
        ((TextView)findViewById(R.id.formHint)).setText("Structurez votre équipe : serveur, chef, caissier ou manager. Le salaire et la date d'embauche sont générés par défaut.");
        EditText f1=findViewById(R.id.field1), f2=findViewById(R.id.field2), f3=findViewById(R.id.field3), f4=findViewById(R.id.field4);
        f1.setHint("Nom complet *"); f2.setHint("Téléphone *"); f2.setInputType(InputType.TYPE_CLASS_PHONE);
        f3.setHint("Email"); f3.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        f4.setHint("Rôle *"); f4.setText("serveur");
        findViewById(R.id.save).setOnClickListener(vv -> {
            if (!FormUtils.required(this, f1, f2, f4)) return;
            String email = FormUtils.text(f3);
            if (!email.isEmpty() && !ValidationUtils.isEmail(email)) { f3.setError("Email invalide"); return; }
            ContentValues v=new ContentValues();
            v.put("fullName",FormUtils.text(f1)); v.put("phone",FormUtils.text(f2)); v.put("email",email); v.put("role",FormUtils.text(f4).toLowerCase());
            v.put("salary",3500); v.put("hireDate", DateUtils.today());
            new DatabaseHelper(this).insert("employees",v);
            Toast.makeText(this,"Employé ajouté",Toast.LENGTH_SHORT).show(); finish();
        });
    }
}
