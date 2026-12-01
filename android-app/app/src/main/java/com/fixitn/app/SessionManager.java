package com.fixitn.app;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    public static final String ROLE_CLIENT = "client";
    public static final String ROLE_PROVIDER = "provider";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences("fixitn_session", Context.MODE_PRIVATE);
    }

    public void save(int id, String name, String email, String role) {
        prefs.edit()
                .putInt("id", id)
                .putString("name", name)
                .putString("email", email)
                .putString("role", role)
                .apply();
    }

    public boolean isLoggedIn() { return prefs.getInt("id", -1) != -1; }
    public int getId() { return prefs.getInt("id", -1); }
    public String getName() { return prefs.getString("name", ""); }
    public String getRole() { return prefs.getString("role", ""); }

    // L'écran d'accueil dépend du rôle : le prestataire n'a pas le même que le client
    public Class<?> homeActivity() {
        return ROLE_PROVIDER.equals(getRole()) ? ProviderHomeActivity.class : HomeActivity.class;
    }

    public void clear() { prefs.edit().clear().apply(); }
}