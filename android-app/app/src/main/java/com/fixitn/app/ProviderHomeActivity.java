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
    private View profileBanner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_provider_home);

        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);

        session = new SessionManager(this);
        profileBanner = findViewById(R.id.profileBanner);

        TextView tvGreeting = findViewById(R.id.tvGreeting);
        String name = session.getName().trim();

        if (!name.isEmpty()) {
            tvGreeting.setText(
                    getString(R.string.home_greeting_name, name.split(" ")[0])
            );
        }

        // Demandes reçues
        findViewById(R.id.cardRequests).setOnClickListener(v ->
                startActivity(new Intent(this, ProviderRequestsActivity.class)));

        // Offres envoyées (fonctionnalité à venir)
        findViewById(R.id.cardOffers).setOnClickListener(v -> soon());

        // Réservations du prestataire
        findViewById(R.id.cardBookings).setOnClickListener(v ->
                startActivity(new Intent(this, ProviderBookingsActivity.class)));

        // Profil du prestataire
        findViewById(R.id.cardProfile).setOnClickListener(v -> openProfile());
        findViewById(R.id.btnCompleteProfile).setOnClickListener(v -> openProfile());

        // Déconnexion
        findViewById(R.id.imgAvatar).setOnClickListener(v -> confirmLogout());

        animateIn(findViewById(R.id.headerRow), 0);
        animateIn(findViewById(R.id.gridCards), 150);
        animateIn(profileBanner, 350);
    }

    @Override
    protected void onResume() {
        super.onResume();

        profileBanner.setVisibility(
                session.isProfileDone() ? View.GONE : View.VISIBLE
        );
    }

    private void openProfile() {
        if (session.isProfileDone()) {
            Toast.makeText(
                    this,
                    R.string.profile_exists_info,
                    Toast.LENGTH_LONG
            ).show();
        } else {
            startActivity(new Intent(this, ProviderProfileActivity.class));
        }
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
                    intent.addFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK |
                                    Intent.FLAG_ACTIVITY_CLEAR_TASK
                    );

                    startActivity(intent);
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void animateIn(View view, long delay) {
        view.setAlpha(0f);
        view.setTranslationY(50f);

        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(delay)
                .setDuration(500)
                .start();
    }
}
