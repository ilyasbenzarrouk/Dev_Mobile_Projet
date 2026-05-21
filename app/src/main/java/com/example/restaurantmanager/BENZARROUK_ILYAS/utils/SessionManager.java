package com.example.restaurantmanager.BENZARROUK_ILYAS.utils;
import android.content.*;
public class SessionManager { private final SharedPreferences sp; public SessionManager(Context c){sp=c.getSharedPreferences("session",Context.MODE_PRIVATE);} public void login(String email,String role){sp.edit().putBoolean("logged",true).putString("email",email).putString("role",role).apply();} public boolean isLoggedIn(){return sp.getBoolean("logged",false);} public String role(){return sp.getString("role","admin");} public void logout(){sp.edit().clear().apply();} }
