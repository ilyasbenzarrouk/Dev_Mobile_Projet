package com.example.restaurantmanager.BENZARROUK_ILYAS.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;

import com.example.restaurantmanager.BENZARROUK_ILYAS.utils.Constants;
import com.example.restaurantmanager.BENZARROUK_ILYAS.utils.DateUtils;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.OutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Couche data migrée vers Supabase REST.
 * L'application utilise un cache mémoire pour rester fluide et éviter NetworkOnMainThreadException.
 * Si SUPABASE_URL / SUPABASE_ANON_KEY sont configurés, chaque insert/update/delete est synchronisé avec Supabase.
 */
public class DatabaseHelper {
    private final Context context;
    private static boolean seeded = false;
    private static final Map<String, List<Map<String, Object>>> DATA = new HashMap<>();
    private static final Map<String, Integer> IDS = new HashMap<>();

    private static final Map<String, String[]> COLS = new LinkedHashMap<>();
    static {
        COLS.put("users", new String[]{"id","fullName","email","password","role"});
        COLS.put("categories", new String[]{"id","name"});
        COLS.put("dishes", new String[]{"id","name","description","price","category","available","image","createdAt"});
        COLS.put("restaurant_tables", new String[]{"id","number","capacity","status","location"});
        COLS.put("orders", new String[]{"id","orderNumber","tableId","total","status","dateTime","server"});
        COLS.put("order_items", new String[]{"id","orderId","dishId","quantity","price"});
        COLS.put("reservations", new String[]{"id","clientName","phone","date","time","people","tableId","status"});
        COLS.put("clients", new String[]{"id","fullName","phone","email","visits","note"});
        COLS.put("employees", new String[]{"id","fullName","phone","email","role","salary","hireDate"});
        COLS.put("payments", new String[]{"id","orderId","amount","method","date"});
        COLS.put("gps_locations", new String[]{"id","name","latitude","longitude","accuracy","mapsLink","createdAt"});
    }

    public DatabaseHelper(Context c) {
        context = c.getApplicationContext();
        ensureSeed();
        if (isSupabaseReady()) syncFromSupabaseAsync();
    }

    private synchronized void ensureSeed() {
        if (seeded) return;
        for (String t : COLS.keySet()) { DATA.put(t, new ArrayList<>()); IDS.put(t, 0); }
        seed(); seeded = true;
    }

    private void seed() {
        row("users", kv("fullName","Admin Restaurant","email","admin@restaurant.com","password","admin123","role","admin"));
        for (String c : new String[]{"Entrées","Plats principaux","Desserts","Boissons","Snacks"}) row("categories", kv("name", c));
        addDish("Salade César","Salade fraîche avec poulet grillé",45,"Entrées");
        addDish("Tajine Poulet","Plat traditionnel marocain aux olives",85,"Plats principaux");
        addDish("Pâtes Alfredo","Crème, parmesan et poulet",72,"Plats principaux");
        addDish("Tiramisu","Dessert italien maison",38,"Desserts");
        addDish("Jus d'orange","Boisson fraîche pressée",22,"Boissons");
        addDish("Burger Maison","Pain brioché, steak, fromage",68,"Snacks");
        for (int i=1;i<=10;i++) row("restaurant_tables", kv("number",i,"capacity", i%3==0?6:4,"status", i%4==0?"réservée":(i%2==0?"occupée":"disponible"),"location", i>8?"VIP":(i>5?"terrasse":"intérieur")));
        row("employees", kv("fullName","Yassine Amrani","phone","0600000001","email","yassine@resto.com","role","serveur","salary",3500,"hireDate","2025-01-10"));
        row("employees", kv("fullName","Nora El Idrissi","phone","0600000004","email","nora@resto.com","role","caissier","salary",4200,"hireDate","2024-10-02"));
        row("clients", kv("fullName","Sara Bennis","phone","0600000002","email","sara@email.com","visits",3,"note","Cliente fidèle"));
        row("clients", kv("fullName","Amine Tazi","phone","0600000005","email","amine@email.com","visits",1,"note","Préfère terrasse"));
        row("orders", kv("orderNumber","CMD-001","tableId",1,"total",130,"status","en préparation","dateTime",DateUtils.now(),"server","Yassine"));
        row("orders", kv("orderNumber","CMD-002","tableId",3,"total",90,"status","payée","dateTime",DateUtils.now(),"server","Yassine"));
        row("orders", kv("orderNumber","CMD-003","tableId",4,"total",160,"status","en attente","dateTime",DateUtils.now(),"server","Nora"));
        row("order_items", kv("orderId",1,"dishId",2,"quantity",1,"price",85)); row("order_items", kv("orderId",1,"dishId",1,"quantity",1,"price",45)); row("order_items", kv("orderId",2,"dishId",3,"quantity",1,"price",72)); row("order_items", kv("orderId",3,"dishId",2,"quantity",1,"price",85)); row("order_items", kv("orderId",3,"dishId",4,"quantity",2,"price",38));
        row("payments", kv("orderId",2,"amount",90,"method","carte bancaire","date",DateUtils.now()));
        row("reservations", kv("clientName","Hajar Alami","phone","0600000003","date",DateUtils.today(),"time","20:00","people",4,"tableId",2,"status","confirmée"));
        row("reservations", kv("clientName","Omar Bennani","phone","0600000006","date",DateUtils.today(),"time","21:30","people",2,"tableId",7,"status","confirmée"));
    }
    private void addDish(String n,String d,double p,String c){ row("dishes", kv("name",n,"description",d,"price",p,"category",c,"available",1,"image","","createdAt",DateUtils.now())); }
    private Map<String,Object> kv(Object... xs){ Map<String,Object> m=new LinkedHashMap<>(); for(int i=0;i+1<xs.length;i+=2)m.put(String.valueOf(xs[i]),xs[i+1]); return m; }
    private long row(String table, Map<String,Object> values){ int id=IDS.get(table)+1; IDS.put(table,id); values.put("id", id); DATA.get(table).add(values); return id; }

    public boolean register(String name, String email, String pass, String role) { ContentValues v=new ContentValues(); v.put("fullName",name); v.put("email",email); v.put("password",pass); v.put("role",role); return insert("users", v)>0; }
    public boolean login(String email, String pass) { for(Map<String,Object> r:DATA.get("users")) if(eq(r.get("email"),email)&&eq(r.get("password"),pass)) return true; return false; }
    public String userRole(String email) { for(Map<String,Object> r:DATA.get("users")) if(eq(r.get("email"),email)) return str(r.get("role")); return "admin"; }

    public synchronized long insert(String table, ContentValues v) { Map<String,Object> m = fromContent(v); long id=row(table,m); pushAsync("POST", table, null, m); return id; }
    public synchronized int update(String table, ContentValues v, int id) { for(Map<String,Object> r:DATA.get(table)) if(num(r.get("id"))==id){ r.putAll(fromContent(v)); pushAsync("PATCH", table, id, fromContent(v)); return 1; } return 0; }
    public synchronized int delete(String table, int id) { List<Map<String,Object>> list=DATA.get(table); for(int i=0;i<list.size();i++) if(num(list.get(i).get("id"))==id){ list.remove(i); pushAsync("DELETE", table, id, null); return 1; } return 0; }
    public Cursor all(String table) { return cursor(sorted(table,"id DESC"), table); }
    public Cursor latest(String table, int limit) { List<Map<String,Object>> l=sorted(table,"id DESC"); return cursor(l.subList(0, Math.min(limit,l.size())), table); }
    public Cursor byId(String table, int id) { List<Map<String,Object>> out=new ArrayList<>(); for(Map<String,Object> r:DATA.get(table)) if(num(r.get("id"))==id) out.add(r); return cursor(out, table); }
    public Cursor search(String table, String col, String q) { List<Map<String,Object>> out=new ArrayList<>(); for(Map<String,Object> r:DATA.get(table)) if(str(r.get(col)).toLowerCase(Locale.ROOT).contains(q.toLowerCase(Locale.ROOT))) out.add(r); return cursor(sort(out,"id DESC"), table); }
    public Cursor filtered(String table, String where, String[] args, String orderBy) { List<Map<String,Object>> out=new ArrayList<>(); for(Map<String,Object> r:DATA.get(table)) if(matches(r, where, args)) out.add(r); return cursor(sort(out, orderBy), table); }
    public Cursor smartSearch(String table, String[] cols, String q) { if(q==null||q.trim().isEmpty()) return all(table); List<Map<String,Object>> out=new ArrayList<>(); String nq=q.toLowerCase(Locale.ROOT); for(Map<String,Object> r:DATA.get(table)) for(String c:cols) if(str(r.get(c)).toLowerCase(Locale.ROOT).contains(nq)){out.add(r); break;} return cursor(sort(out,"id DESC"), table); }

    public int count(String table) { return DATA.get(table).size(); }
    public int countWhere(String table, String where, String[] args) { int n=0; for(Map<String,Object> r:DATA.get(table)) if(matches(r,where,args)) n++; return n; }
    public int todayOrders(){ int n=0; for(Map<String,Object> r:DATA.get("orders")) if(str(r.get("dateTime")).startsWith(DateUtils.today())) n++; return n; }
    public double todayRevenue(){ double s=0; for(Map<String,Object> r:DATA.get("payments")) if(str(r.get("date")).startsWith(DateUtils.today())) s+=dbl(r.get("amount")); return s; }
    public double totalRevenue(){ double s=0; for(Map<String,Object> r:DATA.get("payments")) s+=dbl(r.get("amount")); return s; }
    public double unpaidAmount(){ double s=0; for(Map<String,Object> r:DATA.get("orders")){ String st=str(r.get("status")); if(!st.equals("payée")&&!st.equals("annulée")) s+=dbl(r.get("total")); } return s; }
    public int openOrders(){ int n=0; for(Map<String,Object> r:DATA.get("orders")){ String st=str(r.get("status")); if(!st.equals("payée")&&!st.equals("annulée")&&!st.equals("servie")) n++; } return n; }
    public double averageTicket(){ double s=0; int n=0; for(Map<String,Object> r:DATA.get("orders")){ if(dbl(r.get("total"))>0){s+=dbl(r.get("total"));n++;}} return n==0?0:s/n; }
    public String nextOrderNumber(){ return String.format(Locale.getDefault(),"CMD-%03d", DATA.get("orders").size()+1); }
    public String topDish(){ Map<Integer,Integer> q=new HashMap<>(); for(Map<String,Object> r:DATA.get("order_items")){ int id=num(r.get("dishId")); q.put(id,q.getOrDefault(id,0)+num(r.get("quantity"))); } int best=0,bq=-1; for(Integer id:q.keySet()) if(q.get(id)>bq){best=id;bq=q.get(id);} for(Map<String,Object> d:DATA.get("dishes")) if(num(d.get("id"))==best) return str(d.get("name")); return "Tajine Poulet"; }
    public String paymentBreakdown(){ Map<String,Double> s=new LinkedHashMap<>(); for(Map<String,Object> r:DATA.get("payments")){ String m=str(r.get("method")); s.put(m,s.getOrDefault(m,0.0)+dbl(r.get("amount"))); } if(s.isEmpty()) return "Aucun paiement enregistré"; StringBuilder out=new StringBuilder(); for(String k:s.keySet()){ if(out.length()>0) out.append("  •  "); out.append(k).append(": ").append(String.format(Locale.getDefault(),"%.0f DH",s.get(k))); } return out.toString(); }
    public int cycleTableStatus(int id){ Cursor c=byId("restaurant_tables",id); String cur="disponible"; if(c.moveToFirst()) cur=c.getString(c.getColumnIndexOrThrow("status")); c.close(); ContentValues v=new ContentValues(); v.put("status", cur.equals("disponible")?"occupée":(cur.equals("occupée")?"réservée":"disponible")); return update("restaurant_tables",v,id); }
    public int todayReservations(){ return countWhere("reservations","date=? AND status=?",new String[]{DateUtils.today(),"confirmée"}); }
    public int paidOrders(){ return countWhere("orders","status=?",new String[]{"payée"}); }
    public int totalSeats(){ int n=0; for(Map<String,Object> r:DATA.get("restaurant_tables")) n+=num(r.get("capacity")); return n; }
    public int occupiedSeatsEstimate(){ int n=0; for(Map<String,Object> r:DATA.get("restaurant_tables")){ String s=str(r.get("status")); if(s.equals("occupée")||s.equals("réservée")) n+=num(r.get("capacity")); } return n; }
    public String orderItemsText(int orderId){ StringBuilder out=new StringBuilder(); for(Map<String,Object> oi:DATA.get("order_items")) if(num(oi.get("orderId"))==orderId){ String name="Plat"; for(Map<String,Object>d:DATA.get("dishes")) if(num(d.get("id"))==num(oi.get("dishId"))) name=str(d.get("name")); out.append("• ").append(name).append(" x").append(num(oi.get("quantity"))).append(" — ").append(String.format(Locale.getDefault(),"%.0f DH",dbl(oi.get("price")))).append("\n"); } return out.length()==0?"Aucun détail de plat enregistré pour cette commande.":out.toString().trim(); }

    public String operationalAdvice(){ int open=openOrders(); int free=countWhere("restaurant_tables","status=?",new String[]{"disponible"}); if(open>=3)return"Priorité cuisine : plusieurs commandes sont ouvertes. Traitez d'abord les commandes en attente."; if(free<=2)return"Salle presque pleine : surveillez les réservations et libérez les tables payées."; if(todayRevenue()==0)return"Démarrage de journée : enregistrez les paiements pour suivre le chiffre d'affaires."; return"Activité stable : continuez à suivre les commandes, tables et paiements en temps réel."; }
    public String servicePulse(){ int open=openOrders(), free=countWhere("restaurant_tables","status=?",new String[]{"disponible"}), res=todayReservations(); if(open==0&&free>=4)return"Service calme • prêt à accueillir de nouveaux clients"; if(open>=3)return"Service intense • priorisez la cuisine et l'encaissement"; if(free<=2||res>=2)return"Salle active • surveillez tables et réservations"; return"Service équilibré • continuez le suivi en temps réel"; }
    public int healthScore(){ int score=100; score-=Math.min(35,openOrders()*8); score-=Math.min(25,(int)(unpaidAmount()/30)); int total=count("restaurant_tables"), free=countWhere("restaurant_tables","status=?",new String[]{"disponible"}); if(total>0&&free<=2)score-=12; return Math.max(35,Math.min(100,score)); }
    public String managerChecklist(){ StringBuilder out=new StringBuilder(); if(openOrders()>0)out.append("• Finaliser ").append(openOrders()).append(" commande(s) ouverte(s)\n"); if(unpaidAmount()>0)out.append("• Encaisser ").append(String.format(Locale.getDefault(),"%.0f DH",unpaidAmount())).append(" non payé(s)\n"); if(todayReservations()>0)out.append("• Préparer ").append(todayReservations()).append(" réservation(s) confirmée(s) aujourd'hui\n"); if(out.length()==0)out.append("• Tout est propre : ajoutez une commande ou mettez à jour le plan de salle"); return out.toString().trim(); }
    public String nextBestAction(){ if(openOrders()>0)return"Ouvrir Commandes pour suivre préparation, service et paiement."; if(countWhere("restaurant_tables","status=?",new String[]{"occupée"})>0)return"Passer par Tables pour libérer ou réserver les places rapidement."; if(todayReservations()>0)return"Consulter Réservations pour préparer les tables du soir."; return"Créer une nouvelle commande depuis le bouton + Commande."; }
    public String smartBrief(){ return "Priorité actuelle : "+(openOrders()>0?openOrders()+" commande(s) à suivre":"aucune commande urgente")+" • Tables libres : "+countWhere("restaurant_tables","status=?",new String[]{"disponible"})+" • À encaisser : "+String.format(Locale.getDefault(),"%.0f DH",unpaidAmount())+"\nWorkflow recommandé : prenez les commandes, mettez à jour les tables, puis encaissez immédiatement."; }

    public long saveGpsLocation(String name, double lat, double lng, float accuracy){ ContentValues v=new ContentValues(); v.put("name", name==null||name.trim().isEmpty()?"Position restaurant":name.trim()); v.put("latitude", lat); v.put("longitude", lng); v.put("accuracy", accuracy); v.put("mapsLink", "https://www.google.com/maps?q="+lat+","+lng); v.put("createdAt", DateUtils.now()); return insert("gps_locations", v); }
    public Cursor latestGps(){ return latest("gps_locations", 5); }

    public Cursor latestOrdersForBot(){ return latest("orders",4); }
    public Cursor tableByNumber(int n){ List<Map<String,Object>> out=new ArrayList<>(); for(Map<String,Object> r:DATA.get("restaurant_tables")) if(num(r.get("number"))==n) out.add(r); return cursor(out,"restaurant_tables"); }
    public Cursor botTablesByStatus(String st){ return filtered("restaurant_tables","status=?",new String[]{st},"number ASC"); }
    public Cursor botReservations(){ return filtered("reservations",null,null,"date ASC, time ASC"); }
    public Cursor botDishes(){ return filtered("dishes",null,null,"name ASC"); }
    public Cursor botTopClients(){ return filtered("clients",null,null,"visits DESC"); }
    public Cursor botEmployees(){ return filtered("employees",null,null,"role ASC, fullName ASC"); }

    private Map<String,Object> fromContent(ContentValues v){ Map<String,Object> m=new LinkedHashMap<>(); for(String k:v.keySet()) m.put(k,v.get(k)); return m; }
    private boolean matches(Map<String,Object> r, String where, String[] args){ if(where==null||where.trim().isEmpty()) return true; String w=where.replace("(","").replace(")","").trim();
        if(w.contains(" AND ")){ String[] parts=w.split(" AND "); int argIndex=0; for(String p:parts){ int needed=countQ(p); String[] sub=null; if(args!=null&&needed>0){ sub=new String[needed]; for(int i=0;i<needed && argIndex<args.length;i++) sub[i]=args[argIndex++]; } if(!matches(r,p,sub)) return false; } return true; }
        if(w.contains(" OR ") && w.contains("LIKE")){ if(args==null)return true; String[] parts=w.split(" OR "); for(int i=0;i<parts.length&&i<args.length;i++){ String col=parts[i].split(" LIKE")[0].trim(); String q=args[i].replace("%","").toLowerCase(Locale.ROOT); if(str(r.get(col)).toLowerCase(Locale.ROOT).contains(q)) return true; } return false; }
        if(w.contains("NOT IN")){ String col=w.split("NOT IN")[0].trim(); String v=str(r.get(col)); return !v.equals("payée")&&!v.equals("annulée")&&!v.equals("servie"); }
        if(w.contains(" IN")){ String col=w.split(" IN")[0].trim(); String v=str(r.get(col)); return v.equals("occupée")||v.equals("réservée"); }
        if(w.contains(">=")){ String col=w.split(">=")[0].trim(); int val=args!=null&&args.length>0?Integer.parseInt(args[0]):Integer.parseInt(w.split(">=")[1].trim()); return num(r.get(col))>=val; }
        if(w.contains("<=")){ String col=w.split("<=")[0].trim(); int val=args!=null&&args.length>0?Integer.parseInt(args[0]):Integer.parseInt(w.split("<=")[1].trim()); return num(r.get(col))<=val; }
        if(w.contains("IS NOT NULL")){ String col=w.split("IS")[0].trim(); return str(r.get(col)).length()>0; }
        if(w.contains("LIKE")){ String col=w.split(" LIKE")[0].trim(); String q=args!=null&&args.length>0?args[0].replace("%","").toLowerCase(Locale.ROOT):""; return str(r.get(col)).toLowerCase(Locale.ROOT).contains(q); }
        if(w.contains("=")){ String col=w.split("=")[0].trim(); String val=args!=null&&args.length>0?args[0]:w.split("=")[1].replace("'","").trim(); return str(r.get(col)).equals(val); }
        return true; }
    private int countQ(String s){ int n=0; for(char c:s.toCharArray()) if(c=='?')n++; return n; }
    private List<Map<String,Object>> sorted(String table,String order){ return sort(new ArrayList<>(DATA.get(table)),order); }
    private List<Map<String,Object>> sort(List<Map<String,Object>> l,String order){ if(order==null)order="id DESC"; final String o=order.toLowerCase(Locale.ROOT); Collections.sort(l,(a,b)->{ String col=o.split(" ")[0].replace(",",""); Object av=a.get(col), bv=b.get(col); int cmp; if(av instanceof Number||bv instanceof Number) cmp=Double.compare(dbl(av),dbl(bv)); else cmp=str(av).compareToIgnoreCase(str(bv)); return o.contains("desc")?-cmp:cmp; }); return l; }
    private Cursor cursor(List<Map<String,Object>> rows){ String table="dishes"; if(!rows.isEmpty()) for(String t:COLS.keySet()) if(DATA.get(t).contains(rows.get(0))){table=t;break;} return cursor(rows, table); }
    private Cursor cursor(List<Map<String,Object>> rows,String table){ MatrixCursor c=new MatrixCursor(COLS.get(table)); for(Map<String,Object> r:rows){ Object[] arr=new Object[COLS.get(table).length]; for(int i=0;i<arr.length;i++) arr[i]=r.get(COLS.get(table)[i]); c.addRow(arr);} return c; }
    private String str(Object o){ return o==null?"":String.valueOf(o); } private int num(Object o){ try{return (int)Math.round(Double.parseDouble(str(o)));}catch(Exception e){return 0;} } private double dbl(Object o){ try{return Double.parseDouble(str(o));}catch(Exception e){return 0;} } private boolean eq(Object a,Object b){ return str(a).equals(str(b)); }

    private boolean isSupabaseReady(){ return Constants.SUPABASE_URL!=null && Constants.SUPABASE_URL.startsWith("http") && Constants.SUPABASE_ANON_KEY!=null && Constants.SUPABASE_ANON_KEY.length()>20; }
    private void syncFromSupabaseAsync(){ new Thread(() -> { for(String t:COLS.keySet()) pullTable(t); }).start(); }
    private void pullTable(String table){ try{ HttpURLConnection cn=connection("GET", table, null); if(cn.getResponseCode()/100!=2) return; String body=read(cn); JSONArray arr=new JSONArray(body); if(arr.length()==0)return; List<Map<String,Object>> list=new ArrayList<>(); int max=0; for(int i=0;i<arr.length();i++){ JSONObject o=arr.getJSONObject(i); Map<String,Object> m=new LinkedHashMap<>(); for(String col:COLS.get(table)) if(o.has(col)&&!o.isNull(col)) m.put(col,o.get(col)); max=Math.max(max,num(m.get("id"))); list.add(m);} synchronized(this){ DATA.put(table,list); IDS.put(table,max); } }catch(Exception ignored){} }
    private void pushAsync(String method,String table,Integer id,Map<String,Object> values){ if(!isSupabaseReady()) return; new Thread(() -> { try{ HttpURLConnection cn=connection(method, table, id); if(values!=null){ JSONObject o=new JSONObject(values); byte[] bytes=o.toString().getBytes(StandardCharsets.UTF_8); cn.setDoOutput(true); OutputStream os=cn.getOutputStream(); os.write(bytes); os.close(); } cn.getResponseCode(); cn.disconnect(); }catch(Exception ignored){} }).start(); }
    private HttpURLConnection connection(String method,String table,Integer id)throws Exception{ String base=Constants.SUPABASE_URL.replaceAll("/$","")+"/rest/v1/"+table; if(id!=null) base += "?id=eq."+id; else if("GET".equals(method)) base += "?select=*"; URL url=new URL(base); HttpURLConnection cn=(HttpURLConnection)url.openConnection(); cn.setRequestMethod(method); cn.setConnectTimeout(Constants.NETWORK_TIMEOUT_MS); cn.setReadTimeout(Constants.NETWORK_TIMEOUT_MS); cn.setRequestProperty("apikey",Constants.SUPABASE_ANON_KEY); cn.setRequestProperty("Authorization","Bearer "+Constants.SUPABASE_ANON_KEY); cn.setRequestProperty("Content-Type","application/json"); cn.setRequestProperty("Prefer","return=minimal"); return cn; }
    private String read(HttpURLConnection cn)throws Exception{ BufferedReader br=new BufferedReader(new InputStreamReader(cn.getInputStream())); StringBuilder sb=new StringBuilder(); String line; while((line=br.readLine())!=null)sb.append(line); return sb.toString(); }
}
