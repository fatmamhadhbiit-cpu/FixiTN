package com.fixitn.app;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ClientOfferAdapter extends RecyclerView.Adapter<ClientOfferAdapter.VH> {

    public interface Listener {
        void onAccept(ClientOffer offer);
    }

    private final List<ClientOffer> items = new ArrayList<>();
    private final Listener listener;

    public ClientOfferAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setData(List<ClientOffer> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    public int count() {
        return items.size();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_offer, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Context ctx = h.itemView.getContext();
        ClientOffer o = items.get(position);

        h.tvRequest.setText(ctx.getString(R.string.offer_request_label, o.getRequestTitle()));
        h.tvProvider.setText(o.getProviderName());
        h.tvDate.setText(formatDate(o.getCreatedAt()));
        h.tvPrice.setText(ctx.getString(R.string.price_format, formatPrice(o.getPrice())));

        if (o.getMessage().isEmpty()) {
            h.tvMessage.setVisibility(View.GONE);
        } else {
            h.tvMessage.setVisibility(View.VISIBLE);
            h.tvMessage.setText(o.getMessage());
        }

        String label;
        String bgColor;
        String textColor;
        switch (o.getStatus()) {
            case "accepted":
                label = ctx.getString(R.string.offer_status_accepted);
                bgColor = "#DCFCE7";
                textColor = "#15803D";
                break;
            case "rejected":
                label = ctx.getString(R.string.offer_status_rejected);
                bgColor = "#F1F5F9";
                textColor = "#64748B";
                break;
            default:
                label = ctx.getString(R.string.offer_status_pending);
                bgColor = "#FEF3C7";
                textColor = "#B45309";
        }
        h.tvStatus.setText(label);
        h.tvStatus.setTextColor(Color.parseColor(textColor));
        ((GradientDrawable) h.tvStatus.getBackground().mutate()).setColor(Color.parseColor(bgColor));

        // On ne peut accepter qu'une offre en attente
        h.btnAccept.setVisibility("pending".equals(o.getStatus()) ? View.VISIBLE : View.GONE);
        h.btnAccept.setOnClickListener(v -> listener.onAccept(o));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    // 45.0 -> "45", 45.5 -> "45.50"
    private String formatPrice(double price) {
        if (price == Math.floor(price)) return String.valueOf((long) price);
        return String.format(Locale.US, "%.2f", price);
    }

    // "2026-12-01 10:30:00" -> "01/12/2026"
    private String formatDate(String raw) {
        if (raw == null || raw.length() < 10) return "";
        String[] p = raw.substring(0, 10).split("-");
        return p.length == 3 ? p[2] + "/" + p[1] + "/" + p[0] : raw;
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvRequest, tvProvider, tvDate, tvPrice, tvMessage, tvStatus;
        final MaterialButton btnAccept;

        VH(@NonNull View itemView) {
            super(itemView);
            tvRequest = itemView.findViewById(R.id.tvRequest);
            tvProvider = itemView.findViewById(R.id.tvProvider);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvMessage = itemView.findViewById(R.id.tvMessage);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnAccept = itemView.findViewById(R.id.btnAccept);
        }
    }
}