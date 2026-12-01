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

import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointForward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class ClientOffersActivity extends AppCompatActivity {

    private SessionManager session;
    private ClientOfferAdapter adapter;
    private TextView tvEmpty;
    private ProgressBar progress;
    private boolean accepting = false;   // évite le double envoi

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
        adapter = new ClientOfferAdapter(this::pickDate);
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

    // ---------- Acceptation : date -> heure -> confirmation -> API ----------

    private void pickDate(ClientOffer offer) {
        if (accepting) return;

        CalendarConstraints constraints = new CalendarConstraints.Builder()
                .setValidator(DateValidatorPointForward.now())
                .build();

        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.pick_date)
                .setCalendarConstraints(constraints)
                .build();

        picker.addOnPositiveButtonClickListener(selection -> {
            // Le sélecteur renvoie un instant UTC : on relit l'année/mois/jour en UTC
            Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            utc.setTimeInMillis(selection);
            pickTime(offer, utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH));
        });
        picker.show(getSupportFragmentManager(), "date");
    }

    private void pickTime(ClientOffer offer, int year, int month, int day) {
        MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setHour(9)
                .setMinute(0)
                .setTitleText(R.string.pick_time)
                .build();

        picker.addOnPositiveButtonClickListener(v -> {
            Calendar chosen = Calendar.getInstance();
            chosen.set(year, month, day, picker.getHour(), picker.getMinute(), 0);
            chosen.set(Calendar.MILLISECOND, 0);

            if (chosen.before(Calendar.getInstance())) {
                Toast.makeText(this, R.string.error_past_time, Toast.LENGTH_SHORT).show();
                return;
            }
            confirmAccept(offer, chosen);
        });
        picker.show(getSupportFragmentManager(), "time");
    }

    private void confirmAccept(ClientOffer offer, Calendar chosen) {
        String display = new SimpleDateFormat("dd/MM/yyyy 'à' HH:mm", Locale.FRANCE).format(chosen.getTime());
        String api = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(chosen.getTime());

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.confirm_booking_title)
                .setMessage(getString(R.string.confirm_booking_message,
                        offer.getProviderName(), formatPrice(offer.getPrice()), display))
                .setPositiveButton(R.string.btn_confirm, (dialog, which) -> doAccept(offer, api))
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void doAccept(ClientOffer offer, String scheduledDate) {
        if (accepting) return;
        accepting = true;
        progress.setVisibility(View.VISIBLE);

        JSONObject body = new JSONObject();
        try {
            body.put("offer_id", offer.getOfferId());
            body.put("scheduled_date", scheduledDate);
        } catch (JSONException e) {
            accepting = false;
            progress.setVisibility(View.GONE);
            return;
        }

        ApiClient.postJson("offers/accept_offer.php", body, new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject json) {
                accepting = false;
                if (isFinishing() || isDestroyed()) return;
                progress.setVisibility(View.GONE);
                Toast.makeText(ClientOffersActivity.this, R.string.booking_created, Toast.LENGTH_LONG).show();
                // Cette liste se recharge au retour (statuts mis à jour)
                startActivity(new Intent(ClientOffersActivity.this, BookingsActivity.class));
            }

            @Override
            public void onError(String message) {
                accepting = false;
                if (isFinishing() || isDestroyed()) return;
                progress.setVisibility(View.GONE);
                Toast.makeText(ClientOffersActivity.this, message, Toast.LENGTH_LONG).show();
                loadOffers();   // l'offre n'est peut-être plus disponible
            }
        });
    }

    // ---------- Chargement de la liste ----------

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
                                o.optDouble("price", 0),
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

    private String formatPrice(double price) {
        if (price == Math.floor(price)) return String.valueOf((long) price);
        return String.format(Locale.US, "%.2f", price);
    }

    private static String str(JSONObject o, String key) {
        return o.isNull(key) ? "" : o.optString(key, "");
    }
}