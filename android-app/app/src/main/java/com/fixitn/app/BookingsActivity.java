package com.fixitn.app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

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
        adapter = new BookingAdapter(providerMode, new BookingAdapter.Listener() {
            @Override
            public void onAction(Booking booking, String newStatus) {
                if ("completed".equals(newStatus)) {
                    confirmFinish(booking);
                } else {
                    changeStatus(booking, newStatus);
                }
            }

            @Override
            public void onReview(Booking booking) {
                showReviewDialog(booking);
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
                        Booking b = new Booking(
                                o.getInt("booking_id"),
                                str(o, "request_title"),
                                str(o, providerMode ? "client_name" : "provider_name"),
                                o.optDouble("price", 0),
                                str(o, "scheduled_date"),
                                str(o, "address"),
                                str(o, "status"));

                        if (!providerMode) {
                            int rating = o.isNull("my_rating") ? -1 : o.optInt("my_rating", -1);
                            if (rating < 0) rating = session.getReview(b.getId());
                            b.setReviewRating(rating);
                        }
                        list.add(b);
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
                loadBookings();
            }
        });
    }

    private void showReviewDialog(Booking booking) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_review, null);
        TextView prompt = view.findViewById(R.id.tvReviewPrompt);
        RatingBar ratingBar = view.findViewById(R.id.ratingBar);
        TextInputEditText etComment = view.findViewById(R.id.etReviewComment);

        prompt.setText(getString(R.string.review_prompt, booking.getOtherName()));

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.review_title)
                .setView(view)
                .setPositiveButton(R.string.btn_send_review, null)
                .setNegativeButton(R.string.btn_cancel, null)
                .create();

        dialog.setOnShowListener(d ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                    int stars = Math.round(ratingBar.getRating());
                    if (stars < 1) {
                        Toast.makeText(this, R.string.error_rating, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String comment = etComment.getText() == null ? "" : etComment.getText().toString().trim();
                    dialog.dismiss();
                    submitReview(booking, stars, comment);
                }));
        dialog.show();
    }

    private void submitReview(Booking booking, int stars, String comment) {
        final int id = booking.getId();
        adapter.setBusy(id, true);

        JSONObject body = new JSONObject();
        try {
            body.put("booking_id", id);
            body.put("client_id", session.getId());
            body.put("rating", stars);
            if (!comment.isEmpty()) body.put("comment", comment);
        } catch (JSONException e) {
            adapter.setBusy(id, false);
            return;
        }

        ApiClient.postJson("reviews/create_review.php", body, new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject json) {
                if (isFinishing() || isDestroyed()) return;
                session.setReview(id, stars);
                adapter.markReviewed(id, stars);
                Toast.makeText(BookingsActivity.this, R.string.review_sent, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onError(String message) {
                if (isFinishing() || isDestroyed()) return;
                adapter.setBusy(id, false);
                Toast.makeText(BookingsActivity.this, message, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onHttpError(int code, String message) {
                if (code == 409 && !isFinishing() && !isDestroyed()) {
                    session.setReview(id, 0);
                    adapter.markReviewed(id, 0);
                    Toast.makeText(BookingsActivity.this, R.string.review_already, Toast.LENGTH_LONG).show();
                } else {
                    onError(message);
                }
            }
        });
    }

    private static String str(JSONObject o, String key) {
        return o.isNull(key) ? "" : o.optString(key, "");
    }
}