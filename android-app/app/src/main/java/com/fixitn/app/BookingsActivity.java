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

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class BookingsActivity extends AppCompatActivity {

    private SessionManager session;
    private boolean providerMode;
    private BookingAdapter adapter;
    private TextView tvEmpty;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bookings);

        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);

        session = new SessionManager(this);
        if (!session.isLoggedIn()) {
            finish();
            return;
        }
        providerMode = SessionManager.ROLE_PROVIDER.equals(session.getRole());

        tvEmpty = findViewById(R.id.tvEmpty);
        progress = findViewById(R.id.progress);

        TextView tvSubtitle = findViewById(R.id.tvSubtitle);
        tvSubtitle.setText(providerMode ? R.string.bookings_subtitle_provider : R.string.bookings_subtitle_client);

        RecyclerView rv = findViewById(R.id.rvBookings);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BookingAdapter(providerMode, (booking, newStatus) -> {
            if ("completed".equals(newStatus)) {
                confirmFinish(booking);
            } else {
                changeStatus(booking, newStatus);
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
        if (session != null && session.isLoggedIn()) loadBookings();
    }

    private void loadBookings() {
        if (adapter.count() == 0) progress.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        String path = providerMode
                ? "bookings/get_provider_bookings.php?provider_id=" + session.getId()
                : "bookings/get_bookings.php?client_id=" + session.getId();

        ApiClient.get(path, new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject json) {
                if (isFinishing() || isDestroyed()) return;
                progress.setVisibility(View.GONE);
                try {
                    JSONArray array = json.getJSONArray("bookings");
                    List<Booking> list = new ArrayList<>();
                    for (int i = 0; i < array.length(); i++) {
                        JSONObject o = array.getJSONObject(i);
                        list.add(new Booking(
                                o.getInt("booking_id"),
                                str(o, "request_title"),
                                str(o, providerMode ? "client_name" : "provider_name"),
                                o.optDouble("price", 0),
                                str(o, "scheduled_date"),
                                str(o, "address"),
                                str(o, "status")));
                    }
                    adapter.setData(list);
                    if (list.isEmpty()) {
                        tvEmpty.setText(providerMode ? R.string.bookings_empty_provider : R.string.bookings_empty_client);
                        tvEmpty.setVisibility(View.VISIBLE);
                    }
                } catch (JSONException e) {
                    showError(getString(R.string.bookings_error));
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
            tvEmpty.setText(R.string.bookings_error);
            tvEmpty.setVisibility(View.VISIBLE);
        }
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private void confirmFinish(Booking booking) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.finish_title)
                .setMessage(R.string.finish_message)
                .setPositiveButton(R.string.btn_yes, (dialog, which) -> changeStatus(booking, "completed"))
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void changeStatus(Booking booking, String newStatus) {
        final int id = booking.getId();
        adapter.setBusy(id, true);

        JSONObject body = new JSONObject();
        try {
            body.put("booking_id", id);
            body.put("status", newStatus);
        } catch (JSONException e) {
            adapter.setBusy(id, false);
            return;
        }

        ApiClient.postJson("bookings/update_status.php", body, new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject json) {
                if (isFinishing() || isDestroyed()) return;
                adapter.updateStatus(id, newStatus);
                Toast.makeText(BookingsActivity.this, R.string.status_updated, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String message) {
                if (isFinishing() || isDestroyed()) return;
                adapter.setBusy(id, false);
                Toast.makeText(BookingsActivity.this, message, Toast.LENGTH_LONG).show();
                loadBookings();   // le statut a peut-être changé côté serveur
            }
        });
    }

    private static String str(JSONObject o, String key) {
        return o.isNull(key) ? "" : o.optString(key, "");
    }
}