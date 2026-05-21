package com.example.restaurantmanager.BENZARROUK_ILYAS.activities;

import android.Manifest;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.restaurantmanager.BENZARROUK_ILYAS.R;
import com.example.restaurantmanager.BENZARROUK_ILYAS.database.DatabaseHelper;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

public class LocationActivity extends AppCompatActivity {
    private static final int REQ_LOCATION = 77;
    private TextView status, coordinates, link, accuracy;
    private EditText name;
    private DatabaseHelper db;
    private double lastLat = 0, lastLng = 0;
    private float lastAccuracy = 0;
    private String lastLink = "";

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        db = new DatabaseHelper(this);
        setContentView(buildUi());
        showLastSaved();
    }

    private LinearLayout buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(getResources().getColor(R.color.background));

        MaterialToolbar toolbar = new MaterialToolbar(this);
        toolbar.setTitle("GPS Restaurant");
        toolbar.setSubtitle("Coordonnées sans carte");
        toolbar.setNavigationIcon(android.R.drawable.ic_menu_close_clear_cancel);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setTitleTextColor(getResources().getColor(R.color.white));
        toolbar.setSubtitleTextColor(getResources().getColor(R.color.white));
        toolbar.setBackgroundResource(R.drawable.hero_bg);
        root.addView(toolbar, new LinearLayout.LayoutParams(-1, dp(64)));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(16), dp(16), dp(24));
        root.addView(content, new LinearLayout.LayoutParams(-1, -1));

        TextView title = new TextView(this);
        title.setText("Enregistrer la position exacte du restaurant");
        title.setTextSize(24);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        title.setTextColor(getResources().getColor(R.color.text_primary));
        content.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Aucune carte n'est affichée. L'application récupère seulement latitude, longitude, précision et lien Google Maps à copier.");
        subtitle.setTextColor(getResources().getColor(R.color.text_secondary));
        subtitle.setPadding(0, dp(6), 0, dp(14));
        content.addView(subtitle);

        CardView card = new CardView(this);
        card.setRadius(dp(26)); card.setCardElevation(dp(4)); card.setUseCompatPadding(true);
        card.setCardBackgroundColor(getResources().getColor(R.color.white));
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(18), dp(16), dp(18), dp(18));
        name = new EditText(this); name.setHint("Nom du point GPS ex: Restaurant principal"); name.setSingleLine(true); name.setBackgroundResource(R.drawable.input_bg); name.setPadding(dp(14),0,dp(14),0); box.addView(name, new LinearLayout.LayoutParams(-1, dp(54)));
        status = label("Statut : prêt à récupérer la position"); coordinates = big("Latitude : —\nLongitude : —"); accuracy = label("Précision : —"); link = label("Lien Maps : —");
        box.addView(status); box.addView(coordinates); box.addView(accuracy); box.addView(link);

        MaterialButton save = new MaterialButton(this); save.setText("📍 Enregistrer les coordonnées GPS"); save.setAllCaps(false); save.setCornerRadius(dp(18)); save.setOnClickListener(v -> captureLocation()); box.addView(save, new LinearLayout.LayoutParams(-1, dp(56)));
        MaterialButton copy = new MaterialButton(this); copy.setText("Copier le lien Google Maps"); copy.setAllCaps(false); copy.setCornerRadius(dp(18)); copy.setOnClickListener(v -> copyLink()); box.addView(copy, new LinearLayout.LayoutParams(-1, dp(52)));
        card.addView(box); content.addView(card);
        return root;
    }

    private TextView label(String s){ TextView v=new TextView(this); v.setText(s); v.setTextSize(15); v.setTextColor(getResources().getColor(R.color.text_secondary)); v.setPadding(0,dp(10),0,dp(4)); return v; }
    private TextView big(String s){ TextView v=label(s); v.setTextSize(20); v.setTypeface(android.graphics.Typeface.DEFAULT_BOLD); v.setTextColor(getResources().getColor(R.color.primary)); v.setGravity(Gravity.START); return v; }

    private void captureLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, REQ_LOCATION);
            return;
        }
        status.setText("Statut : recherche GPS en cours...");
        LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
        if (lm == null) { status.setText("Statut : service localisation indisponible"); return; }
        Location last = bestLastLocation(lm);
        if (last != null) saveLocation(last);
        try {
            String provider = lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ? LocationManager.GPS_PROVIDER : LocationManager.NETWORK_PROVIDER;
            lm.requestSingleUpdate(provider, new LocationListener() {
                @Override public void onLocationChanged(Location location) { saveLocation(location); }
                @Override public void onProviderEnabled(String provider) { }
                @Override public void onProviderDisabled(String provider) { }
                @Override public void onStatusChanged(String provider, int status, Bundle extras) { }
            }, null);
        } catch (Exception e) { status.setText("Statut : activez la localisation du téléphone puis réessayez."); }
    }

    private Location bestLastLocation(LocationManager lm) {
        try {
            Location gps = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            Location net = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            if (gps == null) return net; if (net == null) return gps;
            return gps.getAccuracy() <= net.getAccuracy() ? gps : net;
        } catch (SecurityException e) { return null; }
    }

    private void saveLocation(Location loc) {
        lastLat = loc.getLatitude(); lastLng = loc.getLongitude(); lastAccuracy = loc.getAccuracy(); lastLink = "https://www.google.com/maps?q=" + lastLat + "," + lastLng;
        db.saveGpsLocation(name.getText().toString(), lastLat, lastLng, lastAccuracy);
        status.setText("Statut : position enregistrée avec succès");
        coordinates.setText("Latitude : " + lastLat + "\nLongitude : " + lastLng);
        accuracy.setText("Précision : environ " + Math.round(lastAccuracy) + " m");
        link.setText("Lien Maps : " + lastLink);
        Toast.makeText(this, "Coordonnées GPS enregistrées", Toast.LENGTH_SHORT).show();
    }

    private void showLastSaved(){
        android.database.Cursor c=db.latestGps();
        if(c.moveToFirst()){
            name.setText(c.getString(c.getColumnIndexOrThrow("name")));
            lastLat=c.getDouble(c.getColumnIndexOrThrow("latitude")); lastLng=c.getDouble(c.getColumnIndexOrThrow("longitude")); lastAccuracy=Float.parseFloat(c.getString(c.getColumnIndexOrThrow("accuracy"))); lastLink=c.getString(c.getColumnIndexOrThrow("mapsLink"));
            status.setText("Statut : dernière position chargée"); coordinates.setText("Latitude : "+lastLat+"\nLongitude : "+lastLng); accuracy.setText("Précision : environ "+Math.round(lastAccuracy)+" m"); link.setText("Lien Maps : "+lastLink);
        }
        c.close();
    }
    private void copyLink(){ if(lastLink.isEmpty()){Toast.makeText(this,"Aucun lien à copier",Toast.LENGTH_SHORT).show(); return;} ClipboardManager cm=(ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE); cm.setPrimaryClip(ClipData.newPlainText("GPS",lastLink)); Toast.makeText(this,"Lien copié",Toast.LENGTH_SHORT).show(); }
    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grants){ super.onRequestPermissionsResult(requestCode,permissions,grants); if(requestCode==REQ_LOCATION && grants.length>0 && grants[0]==PackageManager.PERMISSION_GRANTED) captureLocation(); else Toast.makeText(this,"Permission GPS refusée",Toast.LENGTH_SHORT).show(); }
    private int dp(int v){ return (int)(v*getResources().getDisplayMetrics().density); }
}
