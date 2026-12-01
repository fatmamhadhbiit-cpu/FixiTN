package com.fixitn.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Déjà connecté : on ouvre l'accueil correspondant au rôle
        SessionManager session = new SessionManager(this);
        if (session.isLoggedIn()) {
            startActivity(new Intent(this, session.homeActivity()));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);

        MaterialButton btnConnexion = findViewById(R.id.btnConnexion);
        MaterialButton btnInscription = findViewById(R.id.btnInscription);

        btnConnexion.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, LoginActivity.class)));

        btnInscription.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, RegisterActivity.class)));

        animateIn(findViewById(R.id.heroContent), 0);
        animateIn(findViewById(R.id.bottomSection), 250);
    }

    private void animateIn(View view, long delay) {
        view.setAlpha(0f);
        view.setTranslationY(60f);
        view.animate().alpha(1f).translationY(0f)
                .setStartDelay(delay).setDuration(600).start();
    }
}