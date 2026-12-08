package com.fixitn.app;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class CreateRequestActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORY_ID = "extra_category_id";

    private final List<Category> categories = new ArrayList<>();
    private int selectedCategoryId = -1;
    private int providersToken = 0;     // ignore les réponses périmées
    private int createdRequestId = -1;  // évite de recréer la demande si l'envoi échoue

    private SessionManager session;
    private ProviderAdapter adapter;

    private TextInputLayout tilCategory, tilTitle, tilDescription, tilAddress;
    private MaterialAutoCompleteTextView actCategory;
    private TextInputEditText etTitle, etDescription, etAddress;
    private TextView tvProvidersInfo, tvSelectedCount;
    private MaterialButton btnSend;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_request);

        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);

        session = new SessionManager(this);
        if (!SessionManager.ROLE_CLIENT.equals(session.getRole())) {
            finish();   // seul un client peut créer une demande
            return;
        }

        tilCategory = findViewById(R.id.tilCategory);
        tilTitle = findViewById(R.id.tilReqTitle);
        tilDescription = findViewById(R.id.tilReqDescription);
        tilAddress = findViewById(R.id.tilReqAddress);

        actCategory = findViewById(R.id.actCategory);
        etTitle = findViewById(R.id.etReqTitle);
        etDescription = findViewById(R.id.etReqDescription);
        etAddress = findViewById(R.id.etReqAddress);

        tvProvidersInfo = findViewById(R.id.tvProvidersInfo);
        tvSelectedCount = findViewById(R.id.tvSelectedCount);
        btnSend = findViewById(R.id.btnSendRequest);

        RecyclerView rv = findViewById(R.id.rvProviders);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setNestedScrollingEnabled(false);
        adapter = new ProviderAdapter(this::updateSelectedCount);
        rv.setAdapter(adapter);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnSend.setOnClickListener(v -> attemptSubmit());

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
                            CreateRequestActivity.this,
                            android.R.layout.simple_list_item_1, names));
                    actCategory.setOnItemClickListener((parent, view, position, id) ->
                            selectCategory(categories.get(position).getId()));

                    // Catégorie choisie depuis l'accueil : on la pré-sélectionne
                    int pre = getIntent().getIntExtra(EXTRA_CATEGORY_ID, -1);
                    for (Category c : categories) {
                        if (c.getId() == pre) {
                            actCategory.setText(c.getName(), false);
                            selectCategory(c.getId());
                            break;
                        }
                    }
                } catch (JSONException e) {
                    Toast.makeText(CreateRequestActivity.this, "Format de réponse inattendu", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onError(String message) {
                if (isFinishing() || isDestroyed()) return;
                Toast.makeText(CreateRequestActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void selectCategory(int id) {
        if (id != selectedCategoryId) createdRequestId = -1;
        selectedCategoryId = id;
        tilCategory.setError(null);
        loadProviders(id);
    }

    private void loadProviders(int categoryId) {
        final int token = ++providersToken;
        adapter.setData(new ArrayList<>());
        tvProvidersInfo.setText(R.string.providers_loading);
        tvProvidersInfo.setVisibility(View.VISIBLE);

        ApiClient.get("provider/get_providers.php?category_id=" + categoryId, new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject json) {
                if (token != providersToken || isFinishing() || isDestroyed()) return;
                try {
                    JSONArray array = json.getJSONArray("providers");
                    List<ProviderInfo> list = new ArrayList<>();
                    for (int i = 0; i < array.length(); i++) {
                        JSONObject o = array.getJSONObject(i);
                        list.add(new ProviderInfo(
                                o.getInt("id"),
                                o.optString("full_name", ""),
                                o.isNull("city") ? "" : o.optString("city", ""),
                                o.isNull("description") ? "" : o.optString("description", ""),
                                o.isNull("experience") ? -1 : o.optInt("experience", -1),
                                o.isNull("avg_rating") ? -1 : o.optDouble("avg_rating", -1),
                                o.optInt("reviews_count", 0)));
                    }
                    adapter.setData(list);
                    if (list.isEmpty()) {
                        tvProvidersInfo.setText(R.string.providers_empty);
                        tvProvidersInfo.setVisibility(View.VISIBLE);
                    } else {
                        tvProvidersInfo.setVisibility(View.GONE);
                    }
                } catch (JSONException e) {
                    tvProvidersInfo.setText(R.string.providers_error);
                }
            }

            @Override
            public void onError(String message) {
                if (token != providersToken || isFinishing() || isDestroyed()) return;
                tvProvidersInfo.setText(R.string.providers_error);
                tvProvidersInfo.setVisibility(View.VISIBLE);
                Toast.makeText(CreateRequestActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateSelectedCount(int count) {
        if (count == 0) {
            tvSelectedCount.setVisibility(View.GONE);
        } else {
            tvSelectedCount.setText(getString(R.string.providers_selected, count));
            tvSelectedCount.setVisibility(View.VISIBLE);
        }
    }

    private String text(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    private void attemptSubmit() {
        tilCategory.setError(null);
        tilTitle.setError(null);
        tilDescription.setError(null);
        tilAddress.setError(null);

        String title = text(etTitle);
        String description = text(etDescription);
        String address = text(etAddress);

        boolean valid = true;
        if (selectedCategoryId == -1) {
            tilCategory.setError(getString(R.string.error_category));
            valid = false;
        }
        if (title.length() < 3) {
            tilTitle.setError(getString(R.string.error_req_title));
            valid = false;
        }
        if (description.length() < 10) {
            tilDescription.setError(getString(R.string.error_req_description));
            valid = false;
        }
        if (address.length() < 3) {
            tilAddress.setError(getString(R.string.error_req_address));
            valid = false;
        }
        if (adapter.getSelectedCount() == 0) {
            Toast.makeText(this, R.string.error_req_providers, Toast.LENGTH_SHORT).show();
            valid = false;
        }
        if (!valid) return;

        setLoading(true);

        // La demande existe déjà (l'envoi aux prestataires avait échoué) : on réessaie seulement l'envoi
        if (createdRequestId != -1) {
            assignProviders(createdRequestId);
            return;
        }

        JSONObject body = new JSONObject();
        try {
            body.put("client_id", session.getId());
            body.put("category_id", selectedCategoryId);
            body.put("title", title);
            body.put("description", description);
            body.put("address", address);
        } catch (JSONException e) {
            setLoading(false);
            return;
        }

        ApiClient.postJson("requests/create_request.php", body, new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject json) {
                if (isFinishing() || isDestroyed()) return;
                int id = json.optInt("request_id", -1);   // le serveur peut l'envoyer en texte
                if (id <= 0) {
                    setLoading(false);
                    Toast.makeText(CreateRequestActivity.this, "Réponse inattendue du serveur", Toast.LENGTH_LONG).show();
                    return;
                }
                createdRequestId = id;
                assignProviders(id);
            }

            @Override
            public void onError(String message) {
                if (isFinishing() || isDestroyed()) return;
                setLoading(false);
                Toast.makeText(CreateRequestActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void assignProviders(int requestId) {
        final List<Integer> ids = adapter.getSelectedIds();
        JSONObject body = new JSONObject();
        try {
            JSONArray array = new JSONArray();
            for (int id : ids) array.put(id);
            body.put("request_id", requestId);
            body.put("provider_ids", array);
        } catch (JSONException e) {
            setLoading(false);
            return;
        }

        ApiClient.postJson("requests/assign_providers.php", body, new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject json) {
                if (isFinishing() || isDestroyed()) return;
                Toast.makeText(CreateRequestActivity.this,
                        getString(R.string.request_sent, ids.size()), Toast.LENGTH_LONG).show();
                finish();
            }

            @Override
            public void onError(String message) {
                if (isFinishing() || isDestroyed()) return;
                setLoading(false);
                Toast.makeText(CreateRequestActivity.this,
                        getString(R.string.request_partial) + "\n" + message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        btnSend.setEnabled(!loading);
        btnSend.setText(loading ? R.string.loading : R.string.btn_send_request);
    }

    private void animateIn(View view, long delay) {
        view.setAlpha(0f);
        view.setTranslationY(50f);
        view.animate().alpha(1f).translationY(0f)
                .setStartDelay(delay).setDuration(550).start();
    }
}