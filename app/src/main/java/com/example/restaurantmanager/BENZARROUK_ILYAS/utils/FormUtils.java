package com.example.restaurantmanager.BENZARROUK_ILYAS.utils;

import android.app.Activity;
import android.widget.EditText;
import android.widget.Toast;

public class FormUtils {
    public static boolean required(Activity a, EditText... fields) {
        boolean ok = true;
        for (EditText f : fields) {
            if (f.getText().toString().trim().isEmpty()) {
                f.setError("Champ obligatoire");
                ok = false;
            }
        }
        if (!ok) Toast.makeText(a, "Veuillez compléter les champs obligatoires", Toast.LENGTH_SHORT).show();
        return ok;
    }
    public static int intValue(EditText f, int def) {
        try { return Integer.parseInt(f.getText().toString().trim()); } catch (Exception e) { return def; }
    }
    public static double doubleValue(EditText f, double def) {
        try { return Double.parseDouble(f.getText().toString().trim()); } catch (Exception e) { return def; }
    }
    public static String text(EditText f) { return f.getText().toString().trim(); }
}
