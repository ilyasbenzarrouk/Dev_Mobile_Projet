package com.example.restaurantmanager.BENZARROUK_ILYAS.activities;

import android.content.Context;
import android.database.Cursor;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.restaurantmanager.BENZARROUK_ILYAS.R;
import com.example.restaurantmanager.BENZARROUK_ILYAS.database.DatabaseHelper;
import com.example.restaurantmanager.BENZARROUK_ILYAS.network.FastApiClient;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ChatbotActivity extends AppCompatActivity {
    private LinearLayout messages;
    private ScrollView scroll;
    private EditText input;
    private DatabaseHelper db;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        db = new DatabaseHelper(this);
        setContentView(buildUi());
        bot("Bonjour 👋\nJe peux analyser l'état du restaurant, guider l'utilisateur et répondre aux questions sur les commandes, tables, réservations, menu, paiements, clients et statistiques.\n\n" + db.smartBrief());
    }

    private View buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(getResources().getColor(R.color.background));

        MaterialToolbar toolbar = new MaterialToolbar(this);
        toolbar.setTitle("Assistant");
        toolbar.setTitleTextColor(getResources().getColor(R.color.white));
        toolbar.setNavigationIcon(android.R.drawable.ic_menu_close_clear_cancel);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setBackgroundResource(R.drawable.hero_bg);
        root.addView(toolbar, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(58)));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(dp(16), dp(14), dp(16), dp(10));
        header.setBackgroundColor(getResources().getColor(R.color.background));

        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView avatar = new TextView(this);
        avatar.setText("🤖");
        avatar.setTextSize(24);
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackgroundResource(R.drawable.avatar_circle);
        titleRow.addView(avatar, new LinearLayout.LayoutParams(dp(48), dp(48)));

        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(dp(12), 0, 0, 0);
        TextView title = new TextView(this);
        title.setText("RestoBot");
        title.setTextSize(22);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(getResources().getColor(R.color.text_primary));
        TextView sub = new TextView(this);
        sub.setText("Assistant de gestion du restaurant");
        sub.setTextColor(getResources().getColor(R.color.text_secondary));
        sub.setTextSize(14);
        titles.addView(title);
        titles.addView(sub);
        titleRow.addView(titles, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        header.addView(titleRow);
        header.addView(suggestionBar());
        root.addView(header);

        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        messages.setPadding(dp(14), dp(6), dp(14), dp(12));
        scroll.addView(messages, new ScrollView.LayoutParams(ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        LinearLayout composer = new LinearLayout(this);
        composer.setOrientation(LinearLayout.HORIZONTAL);
        composer.setGravity(Gravity.CENTER_VERTICAL);
        composer.setPadding(dp(12), dp(10), dp(12), dp(12));
        composer.setBackgroundColor(getResources().getColor(R.color.white));

        input = new EditText(this);
        input.setHint("Posez votre question...");
        input.setSingleLine(false);
        input.setMinLines(1);
        input.setMaxLines(3);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setBackgroundResource(R.drawable.input_bg);
        input.setTextColor(getResources().getColor(R.color.text_primary));
        input.setHintTextColor(getResources().getColor(R.color.text_secondary));
        input.setPadding(dp(14), 0, dp(14), 0);
        composer.addView(input, new LinearLayout.LayoutParams(0, dp(52), 1));

        MaterialButton send = new MaterialButton(this);
        send.setText("➤");
        send.setTextSize(20);
        send.setAllCaps(false);
        send.setCornerRadius(dp(18));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(dp(58), dp(52));
        sp.setMargins(dp(8), 0, 0, 0);
        composer.addView(send, sp);
        send.setOnClickListener(v -> sendQuestion(input.getText().toString()));
        root.addView(composer);
        return root;
    }

    private View suggestionBar() {
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setPadding(0, dp(14), 0, 0);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        String[] suggestions = {"État du service", "Priorité", "Commandes", "Tables libres", "Réservations", "Encaissement", "GPS", "Guide"};
        for (String s : suggestions) row.addView(chip(s));
        hsv.addView(row);
        return hsv;
    }

    private View chip(String text) {
        TextView chip = new TextView(this);
        chip.setText(text);
        chip.setTextColor(getResources().getColor(R.color.primary));
        chip.setTypeface(Typeface.DEFAULT_BOLD);
        chip.setTextSize(13);
        chip.setGravity(Gravity.CENTER);
        chip.setBackgroundResource(R.drawable.chip_bg);
        chip.setPadding(dp(14), dp(9), dp(14), dp(9));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, dp(8), 0);
        chip.setLayoutParams(lp);
        chip.setOnClickListener(v -> sendQuestion(text));
        return chip;
    }

    private void sendQuestion(String raw) {
        String q = raw == null ? "" : raw.trim();
        if (q.isEmpty()) return;
        user(q);
        input.setText("");
        try {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(input.getWindowToken(), 0);
        } catch (Exception ignored) { }
        String localAnswer = answer(q);
        bot(localAnswer);
        FastApiClient.ask(q, apiAnswer -> {
            if (apiAnswer != null && apiAnswer.trim().length() > 0 && !localAnswer.contains(apiAnswer.trim())) {
                runOnUiThread(() -> bot("FastAPI local confirme :\n" + apiAnswer.trim()));
            }
        });
    }

    private void user(String text) { bubble(text, true); }
    private void bot(String text) { bubble(text, false); }

    private void bubble(String text, boolean mine) {
        CardView card = new CardView(this);
        card.setRadius(dp(20));
        card.setCardElevation(dp(2));
        card.setUseCompatPadding(true);
        card.setCardBackgroundColor(mine ? getResources().getColor(R.color.primary) : getResources().getColor(R.color.white));

        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(15);
        tv.setLineSpacing(dp(2), 1f);
        tv.setTextColor(mine ? getResources().getColor(R.color.white) : getResources().getColor(R.color.text_primary));
        tv.setPadding(dp(14), dp(12), dp(14), dp(12));
        card.addView(tv);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams((int)(getResources().getDisplayMetrics().widthPixels * 0.84), LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.gravity = mine ? Gravity.END : Gravity.START;
        lp.setMargins(0, dp(2), 0, dp(5));
        messages.addView(card, lp);
        scroll.postDelayed(() -> scroll.fullScroll(View.FOCUS_DOWN), 80);
    }

    private String answer(String question) {
        String q = normalize(question);
        int tableNumber = extractNumber(q);

        if (has(q, "bonjour", "salam", "salut", "hello", "hi")) return "Bonjour 😊\nJe suis prêt. Demandez l'état du service, une priorité, une table, une commande, un paiement ou un guide d'utilisation.";
        if (has(q, "comment", "aide", "guide", "etape", "etapes", "creer", "ajouter") && has(q, "commande", "commandes", "table", "tables", "paiement", "encaisser")) return guideAnswer(q);
        if (has(q, "etat", "service", "resume", "resume", "situation", "pulse", "aujourd hui", "dashboard")) return serviceStatus();
        if (has(q, "priorite", "urgent", "que faire", "quoi faire", "maintenant", "action", "conseil")) return managerAdvice();
        if (has(q, "commande", "commandes", "cmd", "order")) return ordersAnswer(q);
        if (has(q, "table", "tables", "salle", "place", "places", "libre", "disponible")) return tablesAnswer(q, tableNumber);
        if (has(q, "reservation", "reservations", "planning", "rdv")) return reservationsAnswer(q);
        if (has(q, "menu", "plat", "plats", "dish", "prix", "categorie", "carte", "populaire", "star")) return menuAnswer(q, question);
        if (has(q, "gps", "position", "localisation", "coordonnees", "coordonnees", "maps")) return gpsAnswer();
        if (has(q, "camera", "photo", "video", "filmer", "capture")) return mediaAnswer(q);
        if (has(q, "micro", "audio", "voix", "vocal", "dicter", "parler")) return mediaAnswer(q);
        if (has(q, "fastapi", "api", "backend", "serveur", "local")) return backendAnswer();
        if (has(q, "permission", "autorisation", "securite", "secure", "prive", "privacy")) return securityAnswer();
        if (has(q, "paiement", "payer", "encaisser", "encaissement", "caisse", "payee", "payee", "recu", "ticket")) return paymentAnswer(q);
        if (has(q, "stat", "statistique", "chiffre", "ca", "revenu", "vente", "performance")) return statsAnswer();
        if (has(q, "client", "clients", "fidele", "fidelite", "visite")) return clientsAnswer(q);
        if (has(q, "employe", "employes", "equipe", "staff", "serveur", "caissier")) return employeesAnswer(q);
        if (has(q, "aide", "utilisation", "comment", "fonctionne", "guide", "etape", "etapes")) return guideAnswer(q);
        return fallback(question);
    }

    private String serviceStatus() {
        return "État du service\n"
                + "• " + db.servicePulse() + "\n"
                + "• Commandes ouvertes : " + db.openOrders() + "\n"
                + "• Tables disponibles : " + db.countWhere("restaurant_tables", "status=?", new String[]{"disponible"}) + "\n"
                + "• Réservations du jour : " + db.todayReservations() + "\n"
                + "• À encaisser : " + money(db.unpaidAmount()) + "\n\n"
                + "Priorité : " + db.nextBestAction();
    }

    private String managerAdvice() {
        return "Priorité recommandée\n"
                + "• " + db.nextBestAction() + "\n"
                + "• " + db.operationalAdvice() + "\n\n"
                + "Checklist\n" + db.managerChecklist();
    }

    private String ordersAnswer(String q) {
        int total = db.count("orders");
        int open = db.openOrders();
        int paid = db.paidOrders();
        double unpaid = db.unpaidAmount();
        if (has(q, "ouverte", "ouvertes", "attente", "preparation", "preparer", "servir")) {
            return "Commandes à suivre : " + open + "\n\n" + latestOrders(false) + "\n\nAction : traiter d'abord les commandes en attente, puis encaisser celles qui sont servies.";
        }
        if (has(q, "derniere", "dernieres", "liste", "afficher")) return latestOrders(true);
        return "Commandes\n• Total : " + total + "\n• Ouvertes : " + open + "\n• Payées : " + paid + "\n• À encaisser : " + money(unpaid) + "\n\n" + (open > 0 ? "Conseil : suivez les commandes ouvertes avant d'en créer de nouvelles." : "Aucune urgence côté commandes.");
    }

    private String latestOrders(boolean allStatuses) {
        Cursor c = db.latestOrdersForBot();
        StringBuilder out = new StringBuilder("Dernières commandes\n");
        while (c.moveToNext()) {
            String status = c.getString(c.getColumnIndexOrThrow("status"));
            if (!allStatuses && ("payée".equals(status) || "annulée".equals(status))) continue;
            out.append("• ")
                    .append(c.getString(c.getColumnIndexOrThrow("orderNumber")))
                    .append(" — ").append(status)
                    .append(" — ").append(money(c.getDouble(c.getColumnIndexOrThrow("total"))))
                    .append(" — table ").append(c.getInt(c.getColumnIndexOrThrow("tableId")))
                    .append(" — ").append(c.getString(c.getColumnIndexOrThrow("dateTime")))
                    .append("\n");
        }
        c.close();
        return out.toString().trim().equals("Dernières commandes") ? "Aucune commande à afficher." : out.toString().trim();
    }

    private String tablesAnswer(String q, int tableNumber) {
        if (tableNumber > 0) {
            Cursor c = db.tableByNumber(tableNumber);
            if (c.moveToFirst()) {
                String result = "Table " + c.getInt(c.getColumnIndexOrThrow("number"))
                        + "\n• Statut : " + c.getString(c.getColumnIndexOrThrow("status"))
                        + "\n• Capacité : " + c.getInt(c.getColumnIndexOrThrow("capacity")) + " personnes"
                        + "\n• Zone : " + c.getString(c.getColumnIndexOrThrow("location"));
                c.close();
                return result;
            }
            c.close();
        }
        int total = db.count("restaurant_tables");
        int free = db.countWhere("restaurant_tables", "status=?", new String[]{"disponible"});
        int busy = db.countWhere("restaurant_tables", "status=?", new String[]{"occupée"});
        int reserved = db.countWhere("restaurant_tables", "status=?", new String[]{"réservée"});
        if (has(q, "libre", "libres", "disponible", "disponibles")) return listTables("disponible", "Tables disponibles");
        if (has(q, "occupee", "occupees", "occupe", "occupes")) return listTables("occupée", "Tables occupées");
        return "Tables\n• Total : " + total + "\n• Disponibles : " + free + "\n• Occupées : " + busy + "\n• Réservées : " + reserved + "\n• Capacité utilisée : " + db.occupiedSeatsEstimate() + "/" + db.totalSeats() + " places\n\n" + listTables("disponible", "Tables libres");
    }

    private String listTables(String status, String title) {
        Cursor c = db.botTablesByStatus(status);
        StringBuilder out = new StringBuilder(title).append("\n");
        while (c.moveToNext()) out.append("• Table ")
                .append(c.getInt(c.getColumnIndexOrThrow("number")))
                .append(" — ").append(c.getInt(c.getColumnIndexOrThrow("capacity"))).append(" places")
                .append(" — ").append(c.getString(c.getColumnIndexOrThrow("location")))
                .append("\n");
        c.close();
        return out.toString().trim().equals(title) ? title + " : aucune." : out.toString().trim();
    }

    private String reservationsAnswer(String q) {
        Cursor c = db.botReservations();
        StringBuilder out = new StringBuilder("Réservations\n");
        while (c.moveToNext()) out.append("• ")
                .append(c.getString(c.getColumnIndexOrThrow("clientName")))
                .append(" — ").append(c.getString(c.getColumnIndexOrThrow("date")))
                .append(" à ").append(c.getString(c.getColumnIndexOrThrow("time")))
                .append(" — ").append(c.getInt(c.getColumnIndexOrThrow("people"))).append(" pers.")
                .append(" — table ").append(c.getInt(c.getColumnIndexOrThrow("tableId")))
                .append(" — ").append(c.getString(c.getColumnIndexOrThrow("status")))
                .append("\n");
        c.close();
        out.append("\nAujourd'hui : ").append(db.todayReservations()).append(" confirmée(s).\nAction : préparer les tables et vérifier les coordonnées client avant l'arrivée.");
        return out.toString().trim();
    }

    private String menuAnswer(String q, String original) {
        if (has(q, "star", "meilleur", "demande", "populaire", "vendu")) return "Plat le plus demandé : " + db.topDish() + "\nConseil : gardez ce plat disponible et bien visible dans le menu.";
        String found = searchDish(original);
        if (found != null) return found;
        StringBuilder out = new StringBuilder("Menu\n");
        Cursor c = db.filtered("dishes", null, null, "category ASC, name ASC");
        int n = 0;
        while (c.moveToNext() && n < 10) {
            out.append("• ").append(c.getString(c.getColumnIndexOrThrow("name"))).append(" — ")
                    .append(money(c.getDouble(c.getColumnIndexOrThrow("price")))).append(" — ")
                    .append(c.getString(c.getColumnIndexOrThrow("category"))).append("\n");
            n++;
        }
        c.close();
        return out.toString().trim();
    }

    private String searchDish(String original) {
        String clean = normalize(original).replace("prix", "").replace("plat", "").replace("menu", "").trim();
        if (clean.length() < 3) return null;
        Cursor c = db.botDishes();
        while (c.moveToNext()) {
            String name = c.getString(c.getColumnIndexOrThrow("name"));
            if (normalize(clean).contains(normalize(name)) || normalize(name).contains(normalize(clean))) {
                String result = name
                        + "\n• Prix : " + money(c.getDouble(c.getColumnIndexOrThrow("price")))
                        + "\n• Catégorie : " + c.getString(c.getColumnIndexOrThrow("category"))
                        + "\n• Disponibilité : " + (c.getInt(c.getColumnIndexOrThrow("available")) == 1 ? "disponible" : "non disponible")
                        + "\n• Description : " + c.getString(c.getColumnIndexOrThrow("description"));
                c.close();
                return result;
            }
        }
        c.close();
        return null;
    }

    private String gpsAnswer() {
        Cursor c = db.latestGps();
        if (c.moveToFirst()) {
            String out = "Dernière position enregistrée\n• Nom : " + c.getString(c.getColumnIndexOrThrow("name"))
                    + "\n• Latitude : " + c.getDouble(c.getColumnIndexOrThrow("latitude"))
                    + "\n• Longitude : " + c.getDouble(c.getColumnIndexOrThrow("longitude"))
                    + "\n• Précision : " + c.getString(c.getColumnIndexOrThrow("accuracy")) + " m"
                    + "\n• Lien Google Maps : " + c.getString(c.getColumnIndexOrThrow("mapsLink"));
            c.close();
            return out;
        }
        c.close();
        return "Aucune position GPS enregistrée. Ouvrez Plus > GPS Restaurant, puis appuyez sur Enregistrer les coordonnées.";
    }


    private String mediaAnswer(String q) {
        if (has(q, "camera", "photo", "video", "filmer", "capture")) {
            return "Caméra\n• Ouvrez Plus > Caméra & Micro.\n• Autorisez la caméra uniquement si vous acceptez.\n• Utilisez Photo ou Vidéo.\n• L'application lance l'outil système Android, donc l'utilisateur garde le contrôle.";
        }
        return "Micro\n• Ouvrez Plus > Caméra & Micro.\n• Autorisez le micro uniquement si vous acceptez.\n• Appuyez sur Dicter une note.\n• Android transforme la voix en texte et l'application affiche le résultat.";
    }

    private String backendAnswer() {
        return "FastAPI local\n• Le backend est dans le dossier backend/.\n• Android Studio déclenche le serveur discrètement via la tâche Gradle startFastApiSilent.\n• Sur Windows, le script VBS lance Uvicorn sans fenêtre CMD visible.\n• L'application contacte ensuite /health et /chat via l'adresse locale configurée dans BuildConfig.FASTAPI_BASE_URL.";
    }

    private String securityAnswer() {
        return "Sécurité\n• Caméra et micro utilisent les permissions Android officielles.\n• Aucune capture n'est faite sans action de l'utilisateur.\n• FastAPI tourne en local sur 127.0.0.1 côté ordinateur de développement.\n• Les clés Supabase restent dans local.properties et ne doivent pas être publiées.";
    }

    private String paymentAnswer(String q) {
        if (has(q, "comment", "etape", "etapes", "procedure")) {
            return "Procédure d'encaissement\n1. Ouvrir la commande concernée.\n2. Vérifier les plats et le total.\n3. Appuyer sur Paiement.\n4. Choisir la méthode de paiement.\n5. Valider pour passer la commande en payée.";
        }
        return "Paiements\n• Revenu du jour : " + money(db.todayRevenue()) + "\n• Revenu total : " + money(db.totalRevenue()) + "\n• À encaisser : " + money(db.unpaidAmount()) + "\n• Méthodes : " + db.paymentBreakdown();
    }

    private String statsAnswer() {
        return "Statistiques\n• CA du jour : " + money(db.todayRevenue()) + "\n• CA total : " + money(db.totalRevenue()) + "\n• Ticket moyen : " + money(db.averageTicket()) + "\n• Score opérationnel : " + db.healthScore() + "%\n• Service : " + db.servicePulse();
    }

    private String clientsAnswer(String q) {
        if (has(q, "fidele", "fideles", "fidelite")) return topClients();
        int total = db.count("clients");
        int loyal = db.countWhere("clients", "visits>=?", new String[]{"3"});
        return "Clients\n• Fiches clients : " + total + "\n• Clients fidèles : " + loyal + "\n\n" + topClients();
    }

    private String topClients() {
        Cursor c = db.botTopClients();
        StringBuilder out = new StringBuilder("Clients à suivre\n");
        while (c.moveToNext()) out.append("• ")
                .append(c.getString(c.getColumnIndexOrThrow("fullName")))
                .append(" — ").append(c.getInt(c.getColumnIndexOrThrow("visits"))).append(" visite(s)")
                .append(" — ").append(c.getString(c.getColumnIndexOrThrow("phone")))
                .append("\n");
        c.close();
        return out.toString().trim().equals("Clients à suivre") ? "Aucun client enregistré." : out.toString().trim();
    }

    private String employeesAnswer(String q) {
        Cursor c = db.botEmployees();
        StringBuilder out = new StringBuilder("Équipe : ").append(db.count("employees")).append(" employé(s)\n");
        while (c.moveToNext()) out.append("• ")
                .append(c.getString(c.getColumnIndexOrThrow("fullName")))
                .append(" — ").append(c.getString(c.getColumnIndexOrThrow("role")))
                .append(" — ").append(c.getString(c.getColumnIndexOrThrow("phone")))
                .append("\n");
        c.close();
        return out.toString().trim();
    }

    private String guideAnswer(String q) {
        if (has(q, "commande", "commandes")) return "Créer une commande\n1. Ouvrir Commandes.\n2. Appuyer sur + Commande.\n3. Choisir la table, les plats et les quantités.\n4. Enregistrer.\n5. Suivre le statut jusqu'au paiement.";
        if (has(q, "table", "tables")) return "Gérer une table\n1. Ouvrir Tables.\n2. Sélectionner la table.\n3. Modifier le statut : disponible, occupée ou réservée.\n4. Vérifier la capacité et la zone.";
        if (has(q, "paiement", "encaisser")) return paymentAnswer("comment encaisser");
        return "Guide rapide\n• Dashboard : indicateurs et priorités.\n• Menu : plats, prix et catégories.\n• Commandes : prise de commande et suivi.\n• Tables : disponibilité de la salle.\n• Plus : clients, employés, réservations, statistiques et paramètres.\n• Assistant : questions rapides et recommandations.";
    }

    private String fallback(String original) {
        List<String> topics = new ArrayList<>();
        topics.add("état du service");
        topics.add("priorité actuelle");
        topics.add("tables disponibles");
        topics.add("commandes ouvertes");
        topics.add("encaissement");
        topics.add("plat populaire");
        return "Je n'ai pas assez d'information pour répondre précisément à : « " + original + " ».\n\nEssayez une question plus directe, par exemple : " + join(topics) + ".";
    }

    private String join(List<String> items) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) out.append(i == items.size() - 1 ? " ou " : ", ");
            out.append(items.get(i));
        }
        return out.toString();
    }

    private boolean has(String q, String... words) {
        for (String w : words) if (q.contains(normalize(w))) return true;
        return false;
    }

    private int extractNumber(String q) {
        Matcher m = Pattern.compile("\\b(\\d{1,3})\\b").matcher(q);
        if (m.find()) {
            try { return Integer.parseInt(m.group(1)); } catch (Exception ignored) { }
        }
        return -1;
    }

    private String normalize(String s) {
        if (s == null) return "";
        String n = Normalizer.normalize(s.toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        return n.replaceAll("\\p{InCombiningDiacriticalMarks}+", "").replace('’','\'').replaceAll("[^a-z0-9 ]", " ").replaceAll("\\s+", " ").trim();
    }

    private String money(double value) { return String.format(Locale.getDefault(), "%.0f DH", value); }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }
}
