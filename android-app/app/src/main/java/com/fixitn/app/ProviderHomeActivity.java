package com.fixitn.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class ProviderHomeActivity extends AppCompatActivity {

    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_provider_home);

        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);

        session = new SessionManager(this);

        TextView tvGreeting = findViewById(R.id.tvGreeting);
        String name = session.getName().trim();
        if (!name.isEmpty()) {
            tvGreeting.setText(getString(R.string.home_greeting_name, name.split(" ")[0]));
        }

        // TODO: écran des demandes disponibles (US09, requests/get_requests.php)
        findViewById(R.id.cardRequests).setOnClickListener(v -> soon());
        // TODO: écran des offres envoyées (US10, offers/create_offer.php)
        findViewById(R.id.cardOffers).setOnClickListener(v -> soon());
        // TODO: écran des réservations (bookings/get_bookings.php)
        findViewById(R.id.cardBookings).setOnClickListener(v -> soon());
        // TODO: écran profil (US06, provider/create_profile.php)
        findViewById(R.id.cardProfile).setOnClickListener(v -> soon());
        findViewById(R.id.btnCompleteProfile).setOnClickListener(v -> soon());

        findViewById(R.id.imgAvatar).setOnClickListener(v -> confirmLogout());

        animateIn(findViewById(R.id.headerRow), 0);
        animateIn(findViewById(R.id.gridCards), 150);
        animateIn(findViewById(R.id.profileBanner), 300);
    }

    private void soon() {
        Toast.makeText(this, R.string.soon, Toast.LENGTH_SHORT).show();
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.logout_title)
                .setMessage(R.string.logout_message)
                .setPositiveButton(R.string.btn_yes, (dialog, which) -> {
                    session.clear();
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void animateIn(View view, long delay) {
        view.setAlpha(0f);
        view.setTranslationY(50f);
        view.animate().alpha(1f).translationY(0f)
                .setStartDelay(delay).setDuration(500).start();
    }
}