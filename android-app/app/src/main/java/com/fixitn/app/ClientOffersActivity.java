package com.fixitn.app;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ClientOffersActivity extends AppCompatActivity {

    private SessionManager session;
    private ClientOfferAdapter adapter;
    private TextView tvEmpty;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_client_offers);

        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);

        session = new SessionManager(this);
        if (!SessionManager.ROLE_CLIENT.equals(session.getRole())) {
            finish();   // écran réservé au client
            return;
        }

        tvEmpty = findViewById(R.id.tvEmpty);
        progress = findViewById(R.id.progress);

        RecyclerView rv = findViewById(R.id.rvOffers);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ClientOfferAdapter(offer ->
                // TODO: accepter l'offre (offers/accept_offer.php) puis créer la réservation
                Toast.makeText(this, R.string.soon, Toast.LENGTH_SHORT).show());
        rv.setAdapter(adapter);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        View header = findViewById(R.id.headerText);
        header.setAlpha(0f);
        header.setTranslationY(50f);
        header.animate().alpha(1f).translationY(0f).setDuration(550).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (session != null && SessionManager.ROLE_CLIENT.equals(session.getRole())) {
            loadOffers();
        }
    }

    private void loadOffers() {
        if (adapter.count() == 0) progress.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        ApiClient.get("offers/get_offers.php?client_id=" + session.getId(), new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject json) {
                if (isFinishing() || isDestroyed()) return;
                progress.setVisibility(View.GONE);
                try {
                    JSONArray array = json.getJSONArray("offers");
                    List<ClientOffer> list = new ArrayList<>();
                    for (int i = 0; i < array.length(); i++) {
                        JSONObject o = array.getJSONObject(i);
                        list.add(new ClientOffer(
                                o.getInt("offer_id"),
                                o.optInt("request_id", -1),
                                str(o, "request_title"),
                                str(o, "provider_name"),
                                o.optDouble("price", 0),   // accepte un nombre ou un texte "45.00"
                                str(o, "message"),
                                str(o, "status"),
                                str(o, "created_at")));
                    }
                    adapter.setData(list);
                    if (list.isEmpty()) {
                        tvEmpty.setText(R.string.client_offers_empty);
                        tvEmpty.setVisibility(View.VISIBLE);
                    }
                } catch (JSONException e) {
                    showError(getString(R.string.offers_error));
                }
            }

            @Override
            public void onError(String message) {
                if (isFinishing() || isDestroyed()) return;
                progress.setVisibility(View.GONE);
                showError(message);
            }
        });
    }

    private void showError(String message) {
        if (adapter.count() == 0) {
            tvEmpty.setText(R.string.offers_error);
            tvEmpty.setVisibility(View.VISIBLE);
        }
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private static String str(JSONObject o, String key) {
        return o.isNull(key) ? "" : o.optString(key, "");
    }
}