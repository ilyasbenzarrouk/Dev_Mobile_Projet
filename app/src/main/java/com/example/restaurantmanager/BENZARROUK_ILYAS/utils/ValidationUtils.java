package com.example.restaurantmanager.BENZARROUK_ILYAS.utils;
public class ValidationUtils { public static boolean notEmpty(String s){return s!=null && s.trim().length()>0;} public static boolean isEmail(String s){return s!=null && s.contains("@");} }
