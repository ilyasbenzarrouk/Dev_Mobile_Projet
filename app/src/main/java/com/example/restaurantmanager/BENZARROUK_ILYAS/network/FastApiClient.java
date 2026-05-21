package com.example.restaurantmanager.BENZARROUK_ILYAS.network;

import com.example.restaurantmanager.BENZARROUK_ILYAS.BuildConfig;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public final class FastApiClient {
    public interface Callback { void onResult(String result); }

    private FastApiClient() { }

    public static void warmUp() {
        new Thread(() -> {
            try {
                HttpURLConnection cn = connection("GET", "/health");
                cn.getResponseCode();
                cn.disconnect();
            } catch (Exception ignored) { }
        }).start();
    }

    public static void ask(String message, Callback callback) {
        new Thread(() -> {
            String answer = null;
            try {
                HttpURLConnection cn = connection("POST", "/chat");
                cn.setDoOutput(true);
                JSONObject request = new JSONObject();
                request.put("message", message == null ? "" : message);
                request.put("role", "manager");
                byte[] body = request.toString().getBytes(StandardCharsets.UTF_8);
                OutputStream os = cn.getOutputStream();
                os.write(body);
                os.close();
                if (cn.getResponseCode() / 100 == 2) {
                    JSONObject json = new JSONObject(read(cn));
                    answer = json.optString("answer", null);
                }
                cn.disconnect();
            } catch (Exception ignored) { }
            if (callback != null) callback.onResult(answer);
        }).start();
    }

    private static HttpURLConnection connection(String method, String path) throws Exception {
        String base = BuildConfig.FASTAPI_BASE_URL == null ? "" : BuildConfig.FASTAPI_BASE_URL.replaceAll("/$", "");
        HttpURLConnection cn = (HttpURLConnection) new URL(base + path).openConnection();
        cn.setRequestMethod(method);
        cn.setConnectTimeout(1200);
        cn.setReadTimeout(1600);
        cn.setRequestProperty("Content-Type", "application/json");
        return cn;
    }

    private static String read(HttpURLConnection cn) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(cn.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) sb.append(line);
        br.close();
        return sb.toString();
    }
}
