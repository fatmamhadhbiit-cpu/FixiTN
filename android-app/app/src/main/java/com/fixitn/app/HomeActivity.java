package com.fixitn.app;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    private CategoryAdapter adapter;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);

        session = new SessionManager(this);

        TextView tvGreeting = findViewById(R.id.tvGreeting);
        String name = session.getName().trim();
        if (!name.isEmpty()) {
            tvGreeting.setText(getString(R.string.home_greeting_name, name.split(" ")[0]));
        }

        RecyclerView rv = findViewById(R.id.rvCategories);
        rv.setLayoutManager(new GridLayoutManager(this, 2));
        rv.setNestedScrollingEnabled(false);

        adapter = new CategoryAdapter(category -> {
            Intent intent = new Intent(this, CreateRequestActivity.class);
            intent.putExtra(CreateRequestActivity.EXTRA_CATEGORY_ID, category.getId());
            startActivity(intent);
        });
        rv.setAdapter(adapter);

        EditText etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        findViewById(R.id.cardMyRequests).setOnClickListener(v ->
                startActivity(new Intent(this, MyRequestsActivity.class)));

        findViewById(R.id.cardClientOffers).setOnClickListener(v ->
                startActivity(new Intent(this, ClientOffersActivity.class)));

        findViewById(R.id.cardClientBookings).setOnClickListener(v ->
                startActivity(new Intent(this, BookingsActivity.class)));

        findViewById(R.id.btnCreateRequest).setOnClickListener(v ->
                startActivity(new Intent(this, CreateRequestActivity.class)));

        findViewById(R.id.imgAvatar).setOnClickListener(v -> confirmLogout());

        animateIn(findViewById(R.id.headerRow), 0);
        animateIn(findViewById(R.id.searchCard), 150);
        animateIn(findViewById(R.id.rvCategories), 300);
        animateIn(findViewById(R.id.cardMyRequests), 380);
        animateIn(findViewById(R.id.rowClientCards), 450);
        animateIn(findViewById(R.id.promoBanner), 520);

        loadCategories();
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

    private void loadCategories() {
        ApiClient.get("categories/get_categories.php", new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject json) {
                if (isFinishing() || isDestroyed()) return;
                try {
                    JSONArray array = json.getJSONArray("categories");
                    List<Category> list = new ArrayList<>();
                    for (int i = 0; i < array.length(); i++) {
                        JSONObject o = array.getJSONObject(i);
                        String catName = o.getString("name");
                        list.add(new Category(o.getInt("id"), catName, emojiFor(catName)));
                    }
                    adapter.setData(list);
                } catch (JSONException e) {
                    Toast.makeText(HomeActivity.this, "Format de réponse inattendu", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onError(String message) {
                if (isFinishing() || isDestroyed()) return;
                Toast.makeText(HomeActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    // Pas d'icône dans la base : on choisit l'emoji d'après le nom
    private String emojiFor(String name) {
        String n = Normalizer.normalize(name.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        if (n.contains("plomb")) return "🔧";
        if (n.contains("electr")) return "⚡";
        if (n.contains("climat")) return "❄️";
        if (n.contains("peintur")) return "🎨";
        return "🛠️";
    }

    private void animateIn(View view, long delay) {
        view.setAlpha(0f);
        view.setTranslationY(50f);
        view.animate().alpha(1f).translationY(0f)
                .setStartDelay(delay).setDuration(500).start();
    }
}