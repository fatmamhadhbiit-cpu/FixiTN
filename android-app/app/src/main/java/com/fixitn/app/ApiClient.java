package com.fixitn.app;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ApiClient {

    public interface Callback {
        void onSuccess(JSONObject json);

        void onError(String message);

        // Appelé quand le serveur répond avec un code >= 400.
        // Par défaut, il appelle onError(message).
        default void onHttpError(int code, String message) {
            onError(message);
        }
    }

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(3);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public static void get(String path, Callback callback) {
        request("GET", path, null, callback);
    }

    public static void postJson(String path, JSONObject body, Callback callback) {
        request("POST", path, body, callback);
    }

    private static void request(String method, String path, JSONObject body, Callback callback) {
        EXECUTOR.execute(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(ApiConfig.baseUrl() + path);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod(method);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setRequestProperty("Accept", "application/json");

                if (body != null) {
                    conn.setDoOutput(true);
                    conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                    try (OutputStream os = conn.getOutputStream()) {
                        os.write(body.toString().getBytes(StandardCharsets.UTF_8));
                    }
                }

                int code = conn.getResponseCode();
                InputStream stream = code < 400 ? conn.getInputStream() : conn.getErrorStream();
                String text = readAll(stream);
                JSONObject json = parse(text);

                if (json == null) {
                    deliverError(callback, "Réponse invalide du serveur (code " + code + ")");
                } else if (code >= 400) {
                    String msg = json.optString("message", json.optString("error", "Erreur serveur (" + code + ")"));
                    deliverHttpError(callback, code, msg);
                } else {
                    deliverSuccess(callback, json);
                }
            } catch (SocketTimeoutException e) {
                deliverError(callback, "Le serveur ne répond pas (délai dépassé)");
            } catch (IOException e) {
                deliverError(callback, "Impossible de joindre le serveur. Vérifiez XAMPP (Apache) et la connexion.");
            } catch (Exception e) {
                deliverError(callback, "Erreur : " + e.getMessage());
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    private static JSONObject parse(String text) {
        try {
            return new JSONObject(text);
        } catch (Exception e) {
            return null;
        }
    }

    private static String readAll(InputStream stream) throws IOException {
        if (stream == null) return "";
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }

    private static void deliverSuccess(Callback callback, JSONObject json) {
        MAIN.post(() -> callback.onSuccess(json));
    }

    private static void deliverError(Callback callback, String message) {
        MAIN.post(() -> callback.onError(message));
    }

    private static void deliverHttpError(Callback callback, int code, String message) {
        MAIN.post(() -> callback.onHttpError(code, message));
    }
}