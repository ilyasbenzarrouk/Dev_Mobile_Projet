package com.example.restaurantmanager.BENZARROUK_ILYAS.activities;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.os.Bundle;
import android.provider.MediaStore;
import android.speech.RecognizerIntent;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.restaurantmanager.BENZARROUK_ILYAS.R;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Locale;

public class MediaToolsActivity extends AppCompatActivity {
    private static final int REQ_PERMS = 41;
    private static final int REQ_PHOTO = 42;
    private static final int REQ_VIDEO = 43;
    private static final int REQ_VOICE = 44;
    private TextView status;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(buildUi());
        ensurePermissions();
    }

    private View buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(getResources().getColor(R.color.background));

        MaterialToolbar toolbar = new MaterialToolbar(this);
        toolbar.setTitle("Caméra & Micro");
        toolbar.setTitleTextColor(getResources().getColor(R.color.white));
        toolbar.setNavigationIcon(android.R.drawable.ic_menu_close_clear_cancel);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setBackgroundResource(R.drawable.hero_bg);
        root.addView(toolbar, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(58)));

        ScrollView scroll = new ScrollView(this);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(18), dp(18), dp(24));
        scroll.addView(box);

        TextView title = title("Outils multimédia sécurisés");
        box.addView(title);
        TextView desc = text("Les autorisations caméra et micro sont demandées seulement quand l'utilisateur les accepte. Les captures passent par les applications système Android, ce qui évite de stocker des fichiers sensibles sans action volontaire.");
        desc.setPadding(0, dp(6), 0, dp(14));
        box.addView(desc);

        box.addView(action("📷 Prendre une photo", "Ouvre la caméra Android pour capturer une image.", v -> openPhoto()));
        box.addView(action("🎥 Enregistrer une vidéo", "Ouvre la caméra Android pour capturer une vidéo.", v -> openVideo()));
        box.addView(action("🎙️ Dicter une note", "Ouvre la reconnaissance vocale Android pour transformer la voix en texte.", v -> openVoice()));

        status = text("Statut : prêt.");
        status.setTypeface(Typeface.DEFAULT_BOLD);
        status.setTextColor(getResources().getColor(R.color.primary));
        status.setBackgroundResource(R.drawable.chip_bg);
        status.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(14), 0, 0);
        box.addView(status, lp);

        root.addView(scroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        return root;
    }

    private View action(String title, String hint, View.OnClickListener listener) {
        androidx.cardview.widget.CardView card = new androidx.cardview.widget.CardView(this);
        card.setRadius(dp(24));
        card.setCardElevation(dp(3));
        card.setUseCompatPadding(true);
        card.setCardBackgroundColor(getResources().getColor(R.color.white));
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(16), dp(16), dp(16));
        TextView t = title(title);
        t.setTextSize(19);
        TextView h = text(hint);
        h.setPadding(0, dp(5), 0, dp(12));
        MaterialButton btn = new MaterialButton(this);
        btn.setText("Ouvrir");
        btn.setAllCaps(false);
        btn.setCornerRadius(dp(18));
        btn.setOnClickListener(listener);
        content.addView(t);
        content.addView(h);
        content.addView(btn, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(48)));
        card.addView(content);
        return card;
    }

    private void ensurePermissions() {
        ArrayList<String> missing = new ArrayList<>();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) missing.add(Manifest.permission.CAMERA);
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) missing.add(Manifest.permission.RECORD_AUDIO);
        if (!missing.isEmpty()) ActivityCompat.requestPermissions(this, missing.toArray(new String[0]), REQ_PERMS);
    }

    private boolean hasCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) return true;
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, REQ_PERMS);
        return false;
    }

    private boolean hasMic() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) return true;
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, REQ_PERMS);
        return false;
    }

    private void openPhoto() {
        if (!hasCamera()) return;
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(getPackageManager()) != null) startActivityForResult(intent, REQ_PHOTO);
        else Toast.makeText(this, "Aucune application caméra trouvée", Toast.LENGTH_SHORT).show();
    }

    private void openVideo() {
        if (!hasCamera()) return;
        Intent intent = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
        if (intent.resolveActivity(getPackageManager()) != null) startActivityForResult(intent, REQ_VIDEO);
        else Toast.makeText(this, "Aucune application vidéo trouvée", Toast.LENGTH_SHORT).show();
    }

    private void openVoice() {
        if (!hasMic()) return;
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Dictez votre note pour Restaurant Manager");
        if (intent.resolveActivity(getPackageManager()) != null) startActivityForResult(intent, REQ_VOICE);
        else Toast.makeText(this, "Reconnaissance vocale indisponible", Toast.LENGTH_SHORT).show();
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != Activity.RESULT_OK) {
            status.setText("Statut : action annulée.");
            return;
        }
        if (requestCode == REQ_PHOTO) status.setText("Statut : photo capturée avec succès.");
        else if (requestCode == REQ_VIDEO) status.setText("Statut : vidéo capturée avec succès.");
        else if (requestCode == REQ_VOICE && data != null) {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            status.setText(results == null || results.isEmpty() ? "Statut : aucune phrase détectée." : "Note dictée : " + results.get(0));
        }
    }

    private TextView title(String s) { TextView t = new TextView(this); t.setText(s); t.setTextColor(getResources().getColor(R.color.text_primary)); t.setTextSize(22); t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    private TextView text(String s) { TextView t = new TextView(this); t.setText(s); t.setTextColor(getResources().getColor(R.color.text_secondary)); t.setTextSize(14); t.setLineSpacing(dp(3), 1f); return t; }
    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
}
