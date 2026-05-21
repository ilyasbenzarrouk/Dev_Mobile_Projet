package com.example.restaurantmanager.BENZARROUK_ILYAS.activities;

import android.app.Activity;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import com.example.restaurantmanager.BENZARROUK_ILYAS.R;
import com.example.restaurantmanager.BENZARROUK_ILYAS.database.DatabaseHelper;
import com.example.restaurantmanager.BENZARROUK_ILYAS.utils.FormUtils;
import com.example.restaurantmanager.BENZARROUK_ILYAS.utils.ValidationUtils;

public class RegisterActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_register);
        DatabaseHelper db = new DatabaseHelper(this);
        Spinner role=findViewById(R.id.role);
        role.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, new String[]{"admin","serveur","caissier"}));
        EditText name=findViewById(R.id.fullName), email=findViewById(R.id.email), pass=findViewById(R.id.password);
        findViewById(R.id.actionButton).setOnClickListener(v -> {
            if (!FormUtils.required(this, name, email, pass)) return;
            String e = FormUtils.text(email);
            if (!ValidationUtils.isEmail(e)) { email.setError("Email invalide"); return; }
            if (FormUtils.text(pass).length() < 4) { pass.setError("Minimum 4 caractères"); return; }
            if (db.register(FormUtils.text(name), e, FormUtils.text(pass), role.getSelectedItem().toString())) {
                Toast.makeText(this,"Compte créé, vous pouvez vous connecter",Toast.LENGTH_SHORT).show(); finish();
            } else Toast.makeText(this,"Email déjà utilisé",Toast.LENGTH_SHORT).show();
        });
        findViewById(R.id.switchAuth).setOnClickListener(v -> finish());
    }
}
