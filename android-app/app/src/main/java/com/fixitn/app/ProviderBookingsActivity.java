package com.fixitn.app;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class ProviderBookingsActivity extends AppCompatActivity {

    private SessionManager session;
    private LinearLayout bookingsContainer;
    private TextView tvMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_provider_bookings);

        session = new SessionManager(this);
        bookingsContainer = findViewById(R.id.bookingsContainer);
        tvMessage = findViewById(R.id.tvMessage);

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        loadBookings();
    }

    private void loadBookings() {
        int providerId = session.getId();

        if (providerId <= 0 || !SessionManager.ROLE_PROVIDER.equals(session.getRole())) {
            tvMessage.setText("Session prestataire invalide. Veuillez vous reconnecter.");
            return;
        }

        tvMessage.setText("Chargement des réservations...");
        bookingsContainer.removeAllViews();

        String path = "bookings/get_provider_bookings.php?provider_id=" + providerId;

        ApiClient.get(path, new ApiClient.Callback() {
            @Override
            public void onSuccess(JSONObject json) {
                JSONArray bookings = json.optJSONArray("bookings");

                if (bookings == null || bookings.length() == 0) {
                    tvMessage.setText("Aucune réservation pour le moment.");
                    return;
                }

                tvMessage.setText(bookings.length() + " réservation(s)");
                for (int i = 0; i < bookings.length(); i++) {
                    JSONObject booking = bookings.optJSONObject(i);
                    if (booking != null) {
                        addBookingCard(booking);
                    }
                }
            }

            @Override
            public void onError(String message) {
                tvMessage.setText(message);
            }
        });
    }

    private void addBookingCard(JSONObject booking) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(dp(14));
        background.setStroke(dp(1), Color.rgb(220, 230, 240));
        card.setBackground(background);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, dp(12));
        card.setLayoutParams(cardParams);

        String title = booking.optString("request_title", "Demande de service");
        String client = booking.optString("client_name", "Client");
        String address = booking.optString("address", "Adresse non disponible");
        String price = booking.optString("price", "0.00");
        String date = booking.optString("scheduled_date", "Date non définie");
        String status = booking.optString("status", "inconnu");

        addText(card, title, 18, Color.rgb(25, 48, 75), true);
        addText(card, "Client : " + client, 14, Color.DKGRAY, false);
        addText(card, "Adresse : " + address, 14, Color.DKGRAY, false);
        addText(card, "Date : " + date, 14, Color.DKGRAY, false);
        addText(card, "Prix : " + price + " DT", 14, Color.rgb(20, 120, 90), true);
        addText(card, "Statut : " + status, 14, Color.rgb(50, 90, 150), true);

        bookingsContainer.addView(card);
    }

    private void addText(LinearLayout parent, String value, int size, int color, boolean bold) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        if (bold) text.setTypeface(null, android.graphics.Typeface.BOLD);
        text.setPadding(0, dp(3), 0, dp(3));
        parent.addView(text);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
