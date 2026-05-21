package com.example.restaurantmanager.BENZARROUK_ILYAS.activities;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import com.example.restaurantmanager.BENZARROUK_ILYAS.R;
import com.example.restaurantmanager.BENZARROUK_ILYAS.database.DatabaseHelper;
import com.example.restaurantmanager.BENZARROUK_ILYAS.utils.FormUtils;
import com.example.restaurantmanager.BENZARROUK_ILYAS.utils.SessionManager;
import com.example.restaurantmanager.BENZARROUK_ILYAS.utils.ValidationUtils;

public class LoginActivity extends Activity {
    private DatabaseHelper db;
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); setContentView(R.layout.activity_login); db = new DatabaseHelper(this);
        EditText email=findViewById(R.id.email), pass=findViewById(R.id.password);
        email.setText("admin@restaurant.com"); pass.setText("admin123");
        findViewById(R.id.actionButton).setOnClickListener(v -> {
            if (!FormUtils.required(this, email, pass)) return;
            String e = FormUtils.text(email);
            if (!ValidationUtils.isEmail(e)) { email.setError("Email invalide"); return; }
            if (db.login(e, FormUtils.text(pass))) {
                new SessionManager(this).login(e, db.userRole(e));
                Toast.makeText(this,"Bienvenue dans Restaurant Manager",Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, MainActivity.class)); finish();
            } else Toast.makeText(this,"Identifiants invalides",Toast.LENGTH_SHORT).show();
        });
        findViewById(R.id.switchAuth).setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
    }
}
