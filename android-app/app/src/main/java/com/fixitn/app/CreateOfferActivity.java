package com.fixitn.app;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONException;
import org.json.JSONObject;

public class CreateOfferActivity extends AppCompatActivity {

    public static final String EXTRA_REQUEST_ID = "extra_request_id";
    public static final String EXTRA_REQUEST_TITLE = "extra_request_title";

    // offers.price est un DECIMAL(10,2)
    private static final double MAX_PRICE = 99999999.99;

    private SessionManager session;
    private int requestId;

    private TextInputLayout tilPrice;
    private TextInputEditText etPrice, etMessage;
    private MaterialButton btnSend;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_offer);

        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);

        session = new SessionManager(this);
        requestId = getIntent().getIntExtra(EXTRA_REQUEST_ID, -1);
        if (!SessionManager.ROLE_PROVIDER.equals(session.getRole()) || requestId <= 0) {
            finish();   // réservé au prestataire, avec une demande valide
            return;
        }

        tilPrice = findViewById(R.id.tilPrice);
        etPrice = findViewById(R.id.etPrice);
        etMessage = findViewById(R.id.etOfferMessage);
        btnSend = findViewById(R.id.btnSendOffer);

        TextView tvTitle = findViewById(R.id.tvRequestTitle);
        String title = getIntent().getStringExtra(EXTRA_REQUEST_TITLE);
        tvTitle.setText(title == null ? "" : title);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnSend.setOnClickListener(v -> attemptSend());

        animateIn(findViewById(R.id.headerText), 0);
        animateIn(findViewById(R.id.formCard), 200);
    }

    private void attemptSend() {
        tilPrice.setError(null);

        // Certains claviers (français) donnent une virgule : on la convertit
        String priceText = etPrice.getText() == null ? ""
                : etPrice.getText().toString().trim().replace(',', '.');
        String message = etMessage.getText() == null ? "" : etMessage.getText().toString().trim();

        double price = 0;
        try {
            price = Double.parseDouble(priceText);
        } catch (NumberFormatException ignored) { }
        price = Math.round(price * 100.0) / 100.0;   // 2 décimales maximum

        if (price < 0.01 || price > MAX_PRICE) {
            tilPrice.setError(getString(R.string.error_price));
            return;
        }

        JSONObject body = new JSONObject();
        try {
            body.put("request_id", requestId);
            body.put("provider_id", session.getId());
            body.put("price", price);
            body.put("message", message);
        } catch (JSONException e) {
            return;
        }

        setLoading(true);
        ApiClient.postJson("offers/create_offer.php", body, new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject json) {
                if (isFinishing() || isDestroyed()) return;
                Toast.makeText(CreateOfferActivity.this, R.string.offer_sent, Toast.LENGTH_LONG).show();
                finish();   // la liste des demandes se recharge au retour
            }

            @Override
            public void onError(String message) {
                if (isFinishing() || isDestroyed()) return;
                setLoading(false);
                Toast.makeText(CreateOfferActivity.this, message, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onHttpError(int code, String message) {
                // 409 = une offre existe déjà : inutile de rester sur le formulaire
                if (code == 409 && !isFinishing() && !isDestroyed()) {
                    Toast.makeText(CreateOfferActivity.this, message, Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    onError(message);
                }
            }
        });
    }

    private void setLoading(boolean loading) {
        btnSend.setEnabled(!loading);
        btnSend.setText(loading ? R.string.loading : R.string.btn_send_offer);
    }

    private void animateIn(View view, long delay) {
        view.setAlpha(0f);
        view.setTranslationY(50f);
        view.animate().alpha(1f).translationY(0f)
                .setStartDelay(delay).setDuration(550).start();
    }
}