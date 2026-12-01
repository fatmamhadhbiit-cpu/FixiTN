package com.fixitn.app;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ProviderRequestsActivity extends AppCompatActivity {

    private SessionManager session;
    private ProviderRequestAdapter adapter;
    private TextView tvEmpty;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_provider_requests);

        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);

        session = new SessionManager(this);
        if (!SessionManager.ROLE_PROVIDER.equals(session.getRole())) {
            finish();   // écran réservé au prestataire
            return;
        }

        tvEmpty = findViewById(R.id.tvEmpty);
        progress = findViewById(R.id.progress);

        RecyclerView rv = findViewById(R.id.rvRequests);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProviderRequestAdapter(new ProviderRequestAdapter.Listener() {
            @Override
            public void onReject(ProviderRequest request) {
                confirmReject(request);
            }

            @Override
            public void onOffer(ProviderRequest request) {
                Intent intent = new Intent(ProviderRequestsActivity.this, CreateOfferActivity.class);
                intent.putExtra(CreateOfferActivity.EXTRA_REQUEST_ID, request.getRequestId());
                intent.putExtra(CreateOfferActivity.EXTRA_REQUEST_TITLE, request.getTitle());
                startActivity(intent);
            }
        });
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
        // Recharge à chaque retour sur l'écran (nouvelles demandes, offre envoyée…)
        if (session != null && SessionManager.ROLE_PROVIDER.equals(session.getRole())) {
            loadRequests();
        }
    }

    private void loadRequests() {
        if (adapter.count() == 0) progress.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        ApiClient.get("requests/get_requests.php?provider_id=" + session.getId(), new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject json) {
                if (isFinishing() || isDestroyed()) return;
                progress.setVisibility(View.GONE);
                try {
                    JSONArray array = json.getJSONArray("requests");
                    List<ProviderRequest> list = new ArrayList<>();
                    for (int i = 0; i < array.length(); i++) {
                        JSONObject o = array.getJSONObject(i);
                        list.add(new ProviderRequest(
                                o.getInt("request_id"),
                                str(o, "title"),
                                str(o, "description"),
                                str(o, "address"),
                                str(o, "created_at"),
                                str(o, "status")));
                    }
                    adapter.setData(list);
                    if (list.isEmpty()) {
                        tvEmpty.setText(R.string.requests_empty);
                        tvEmpty.setVisibility(View.VISIBLE);
                    }
                } catch (JSONException e) {
                    showError(getString(R.string.requests_error));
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
            tvEmpty.setText(R.string.requests_error);
            tvEmpty.setVisibility(View.VISIBLE);
        }
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private void confirmReject(ProviderRequest request) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.reject_title)
                .setMessage(R.string.reject_message)
                .setPositiveButton(R.string.btn_yes, (dialog, which) -> doReject(request))
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void doReject(ProviderRequest request) {
        final int id = request.getRequestId();
        adapter.setBusy(id, true);

        JSONObject body = new JSONObject();
        try {
            body.put("request_id", id);
            body.put("provider_id", session.getId());
        } catch (JSONException e) {
            adapter.setBusy(id, false);
            return;
        }

        ApiClient.postJson("requests/reject_request.php", body, new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject json) {
                if (isFinishing() || isDestroyed()) return;
                adapter.markRejected(id);
                Toast.makeText(ProviderRequestsActivity.this, R.string.reject_done, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String message) {
                if (isFinishing() || isDestroyed()) return;
                adapter.setBusy(id, false);
                Toast.makeText(ProviderRequestsActivity.this, message, Toast.LENGTH_LONG).show();
                loadRequests();   // le statut a peut-être changé côté serveur
            }
        });
    }

    // optString renvoie "null" pour un null JSON : on veut une chaîne vide
    private static String str(JSONObject o, String key) {
        return o.isNull(key) ? "" : o.optString(key, "");
    }
}