
package com.fixitn.app;

import android.content.Intent;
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

public class MyRequestsActivity extends AppCompatActivity {

    private SessionManager session;
    private MyRequestAdapter adapter;
    private TextView tvEmpty;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_requests);

        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);

        session = new SessionManager(this);
        if (!SessionManager.ROLE_CLIENT.equals(session.getRole())) {
            finish();
            return;
        }

        tvEmpty = findViewById(R.id.tvEmpty);
        progress = findViewById(R.id.progress);

        RecyclerView rv = findViewById(R.id.rvMyRequests);
        rv.setLayoutManager(new LinearLayoutManager(this));

        adapter = new MyRequestAdapter(request ->
                startActivity(new Intent(this, ClientOffersActivity.class)));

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
            loadRequests();
        }
    }

    private void loadRequests() {
        if (adapter.count() == 0) progress.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        ApiClient.get("requests/get_my_requests.php?client_id=" + session.getId(),
                new ApiClient.Callback() {

                    @Override
                    public void onSuccess(JSONObject json) {
                        if (isFinishing() || isDestroyed()) return;
                        progress.setVisibility(View.GONE);

                        try {
                            JSONArray array = json.getJSONArray("requests");
                            List<MyRequest> list = new ArrayList<>();

                            for (int i = 0; i < array.length(); i++) {
                                JSONObject o = array.getJSONObject(i);

                                list.add(new MyRequest(
                                        o.getInt("request_id"),
                                        str(o, "category"),
                                        str(o, "title"),
                                        str(o, "description"),
                                        str(o, "address"),
                                        str(o, "status"),
                                        str(o, "created_at")));
                            }

                            adapter.setData(list);

                            if (list.isEmpty()) {
                                tvEmpty.setText(R.string.my_requests_empty);
                                tvEmpty.setVisibility(View.VISIBLE);
                            }

                        } catch (JSONException e) {
                            showError(getString(R.string.my_requests_error));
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
            tvEmpty.setText(R.string.my_requests_error);
            tvEmpty.setVisibility(View.VISIBLE);
        }
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private static String str(JSONObject o, String key) {
        return o.isNull(key) ? "" : o.optString(key, "");
    }
}
