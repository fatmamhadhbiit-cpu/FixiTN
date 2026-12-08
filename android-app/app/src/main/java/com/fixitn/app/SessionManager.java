package com.fixitn.app;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    public static final String ROLE_CLIENT = "client";
    public static final String ROLE_PROVIDER = "provider";

    private final SharedPreferences prefs;
    // Indicateurs par utilisateur, conservés même après la déconnexion
    private final SharedPreferences flags;

    public SessionManager(Context context) {
        Context app = context.getApplicationContext();
        prefs = app.getSharedPreferences("fixitn_session", Context.MODE_PRIVATE);
        flags = app.getSharedPreferences("fixitn_flags", Context.MODE_PRIVATE);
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

    // Profil prestataire déjà créé ? (en attendant une API get_profile)
    public boolean isProfileDone() {
        return flags.getBoolean("profile_done_" + getId(), false);
    }

    public void setProfileDone(boolean done) {
        flags.edit().putBoolean("profile_done_" + getId(), done).apply();
    }

    // Avis déjà envoyé pour une réservation ? (en attendant my_rating dans get_bookings.php)
    // -1 = pas d'avis, 0 = avis envoyé (note inconnue), 1..5 = note donnée
    public int getReview(int bookingId) {
        return flags.getInt("review_" + getId() + "_" + bookingId, -1);
    }

    public void setReview(int bookingId, int rating) {
        flags.edit().putInt("review_" + getId() + "_" + bookingId, rating).apply();
    }

    // Client -> HomeActivity, Prestataire -> ProviderHomeActivity
    public Class<?> homeActivity() {
        return ROLE_PROVIDER.equals(getRole()) ? ProviderHomeActivity.class : HomeActivity.class;
    }

    public void clear() { prefs.edit().clear().apply(); }
}