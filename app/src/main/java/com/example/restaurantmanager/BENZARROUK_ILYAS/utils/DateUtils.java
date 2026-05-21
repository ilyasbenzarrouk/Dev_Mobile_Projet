package com.example.restaurantmanager.BENZARROUK_ILYAS.utils;
import java.text.SimpleDateFormat;import java.util.*;
public class DateUtils { public static String now(){return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());} public static String today(){return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());} }
