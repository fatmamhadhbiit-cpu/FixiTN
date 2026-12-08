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
import java.util.Locale;

public class ProviderReviewsActivity extends AppCompatActivity {

    private SessionManager session;
    private ReviewAdapter adapter;
    private TextView tvEmpty, tvSubtitle;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reviews);

        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);

        session = new SessionManager(this);
        if (!SessionManager.ROLE_PROVIDER.equals(session.getRole())) {
            finish();
            return;
        }

        tvEmpty = findViewById(R.id.tvEmpty);
        tvSubtitle = findViewById(R.id.tvSubtitle);
        progress = findViewById(R.id.progress);

        RecyclerView rv = findViewById(R.id.rvReviews);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReviewAdapter();
        rv.setAdapter(adapter);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        tvSubtitle.setText(R.string.reviews_subtitle_none);

        View header = findViewById(R.id.headerText);
        header.setAlpha(0f);
        header.setTranslationY(50f);
        header.animate().alpha(1f).translationY(0f).setDuration(550).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (session != null && SessionManager.ROLE_PROVIDER.equals(session.getRole())) {
            loadReviews();
        }
    }

    private void loadReviews() {
        if (adapter.count() == 0) progress.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        ApiClient.get("reviews/get_reviews.php?provider_id=" + session.getId(), new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject json) {
                if (isFinishing() || isDestroyed()) return;
                progress.setVisibility(View.GONE);
                try {
                    JSONArray array = json.getJSONArray("reviews");
                    List<Review> list = new ArrayList<>();
                    double sum = 0;

                    for (int i = 0; i < array.length(); i++) {
                        JSONObject o = array.getJSONObject(i);
                        int rating = o.optInt("rating", 0);
                        sum += rating;

                        list.add(new Review(
                                o.optInt("review_id", 0),
                                str(o, "client_name"),
                                rating,
                                str(o, "comment"),
                                str(o, "created_at")));
                    }

                    adapter.setData(list);

                    if (list.isEmpty()) {
                        tvSubtitle.setText(R.string.reviews_subtitle_none);
                        tvEmpty.setText(R.string.reviews_empty);
                        tvEmpty.setVisibility(View.VISIBLE);
                    } else {
                        double avg = sum / list.size();
                        tvSubtitle.setText(getString(R.string.reviews_summary,
                                String.format(Locale.US, "%.1f", avg), list.size()));
                    }
                } catch (JSONException e) {
                    showError(getString(R.string.reviews_error));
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
            tvEmpty.setText(R.string.reviews_error);
            tvEmpty.setVisibility(View.VISIBLE);
        }
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private static String str(JSONObject o, String key) {
        return o.isNull(key) ? "" : o.optString(key, "");
    }
}