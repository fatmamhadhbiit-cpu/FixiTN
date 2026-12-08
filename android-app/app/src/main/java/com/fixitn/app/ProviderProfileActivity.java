package com.fixitn.app;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ProviderProfileActivity extends AppCompatActivity {

    private final List<Category> categories = new ArrayList<>();
    private int selectedCategoryId = -1;

    private SessionManager session;
    private TextInputLayout tilCategory, tilDescription, tilExperience, tilCity;
    private MaterialAutoCompleteTextView actCategory;
    private TextInputEditText etDescription, etExperience, etAddress, etCity;
    private MaterialButton btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_provider_profile);

        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);

        session = new SessionManager(this);

        tilCategory = findViewById(R.id.tilCategory);
        tilDescription = findViewById(R.id.tilDescription);
        tilExperience = findViewById(R.id.tilExperience);
        tilCity = findViewById(R.id.tilCity);

        actCategory = findViewById(R.id.actCategory);
        etDescription = findViewById(R.id.etDescription);
        etExperience = findViewById(R.id.etExperience);
        etAddress = findViewById(R.id.etAddress);
        etCity = findViewById(R.id.etCity);
        btnSave = findViewById(R.id.btnSaveProfile);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> attemptSave());

        animateIn(findViewById(R.id.headerText), 0);
        animateIn(findViewById(R.id.formCard), 200);

        loadCategories();
    }

    private void loadCategories() {
        ApiClient.get("categories/get_categories.php", new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject json) {
                if (isFinishing() || isDestroyed()) return;
                try {
                    JSONArray array = json.getJSONArray("categories");
                    List<String> names = new ArrayList<>();
                    categories.clear();
                    for (int i = 0; i < array.length(); i++) {
                        JSONObject o = array.getJSONObject(i);
                        categories.add(new Category(o.getInt("id"), o.getString("name"), ""));
                        names.add(o.getString("name"));
                    }
                    actCategory.setAdapter(new ArrayAdapter<>(
                            ProviderProfileActivity.this,
                            android.R.layout.simple_list_item_1, names));
                    actCategory.setOnItemClickListener((parent, view, position, id) -> {
                        selectedCategoryId = categories.get(position).getId();
                        tilCategory.setError(null);
                    });
                } catch (JSONException e) {
                    Toast.makeText(ProviderProfileActivity.this, "Format de réponse inattendu", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onError(String message) {
                if (isFinishing() || isDestroyed()) return;
                Toast.makeText(ProviderProfileActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private String text(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    private void attemptSave() {
        tilCategory.setError(null);
        tilDescription.setError(null);
        tilExperience.setError(null);
        tilCity.setError(null);

        String description = text(etDescription);
        String experienceText = text(etExperience);
        String address = text(etAddress);
        String city = text(etCity);

        boolean valid = true;

        if (selectedCategoryId == -1) {
            tilCategory.setError(getString(R.string.error_category));
            valid = false;
        }
        if (description.length() < 10) {
            tilDescription.setError(getString(R.string.error_description));
            valid = false;
        }
        int experience = -1;
        try {
            experience = Integer.parseInt(experienceText);
        } catch (NumberFormatException ignored) { }
        if (experience < 0 || experience > 60) {
            tilExperience.setError(getString(R.string.error_experience));
            valid = false;
        }
        if (city.length() < 2) {
            tilCity.setError(getString(R.string.error_city));
            valid = false;
        }
        if (!valid) return;

        JSONObject body = new JSONObject();
        try {
            body.put("user_id", session.getId());
            body.put("category_id", selectedCategoryId);
            body.put("description", description);
            body.put("experience", experience);
            body.put("address", address);
            body.put("city", city);
        } catch (JSONException e) {
            return;
        }

        setLoading(true);
        ApiClient.postJson("provider/create_profile.php", body, new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject json) {
                if (isFinishing() || isDestroyed()) return;
                session.setProfileDone(true);
                Toast.makeText(ProviderProfileActivity.this, R.string.profile_saved, Toast.LENGTH_LONG).show();
                finish();
            }

            @Override
            public void onError(String message) {
                if (isFinishing() || isDestroyed()) return;
                setLoading(false);
                Toast.makeText(ProviderProfileActivity.this, message, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onHttpError(int code, String message) {
                // 409 = le profil existe déjà côté serveur : on le marque comme fait
                if (code == 409 && !isFinishing() && !isDestroyed()) {
                    session.setProfileDone(true);
                    Toast.makeText(ProviderProfileActivity.this, R.string.profile_already, Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    onError(message);
                }
            }
        });
    }

    private void setLoading(boolean loading) {
        btnSave.setEnabled(!loading);
        btnSave.setText(loading ? R.string.loading : R.string.btn_save_profile);
    }

    private void animateIn(View view, long delay) {
        view.setAlpha(0f);
        view.setTranslationY(50f);
        view.animate().alpha(1f).translationY(0f)
                .setStartDelay(delay).setDuration(550).start();
    }
}