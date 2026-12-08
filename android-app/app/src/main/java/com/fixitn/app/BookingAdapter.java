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
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.VH> {

    public interface Listener {
        void onAction(Booking booking, String newStatus);

        void onReview(Booking booking);
    }

    private final List<Booking> items = new ArrayList<>();
    private final Set<Integer> busy = new HashSet<>();
    private final boolean providerMode;
    private final Listener listener;

    public BookingAdapter(boolean providerMode, Listener listener) {
        this.providerMode = providerMode;
        this.listener = listener;
    }

    public void setData(List<Booking> list) {
        items.clear();
        items.addAll(list);
        busy.clear();
        notifyDataSetChanged();
    }

    public int count() {
        return items.size();
    }

    public void setBusy(int id, boolean isBusy) {
        if (isBusy) busy.add(id); else busy.remove(id);
        int pos = indexOf(id);
        if (pos >= 0) notifyItemChanged(pos);
    }

    public void updateStatus(int id, String status) {
        busy.remove(id);
        int pos = indexOf(id);
        if (pos >= 0) {
            items.get(pos).setStatus(status);
            notifyItemChanged(pos);
        }
    }

    public void markReviewed(int id, int rating) {
        busy.remove(id);
        int pos = indexOf(id);
        if (pos >= 0) {
            items.get(pos).setReviewRating(rating);
            notifyItemChanged(pos);
        }
    }

    private int indexOf(int id) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId() == id) return i;
        }
        return -1;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_booking, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Context ctx = h.itemView.getContext();
        Booking b = items.get(position);

        h.tvRequest.setText(b.getRequestTitle());
        h.tvOther.setText(ctx.getString(
                providerMode ? R.string.booking_with_client : R.string.booking_with_provider,
                b.getOtherName()));
        h.tvWhen.setText(ctx.getString(R.string.booking_when, formatDateTime(b.getScheduledDate())));
        h.tvPrice.setText(ctx.getString(R.string.price_format, formatPrice(b.getPrice())));

        if (b.getAddress().isEmpty()) {
            h.tvAddress.setVisibility(View.GONE);
        } else {
            h.tvAddress.setVisibility(View.VISIBLE);
            h.tvAddress.setText(ctx.getString(R.string.request_address, b.getAddress()));
        }

        String label;
        String bgColor;
        String textColor;
        switch (b.getStatus()) {
            case "confirmed":
                label = ctx.getString(R.string.status_confirmed);
                bgColor = "#DBEAFE";
                textColor = "#1D4ED8";
                break;
            case "in_progress":
                label = ctx.getString(R.string.status_in_progress);
                bgColor = "#FEF3C7";
                textColor = "#B45309";
                break;
            case "completed":
                label = ctx.getString(R.string.status_completed);
                bgColor = "#DCFCE7";
                textColor = "#15803D";
                break;
            case "cancelled":
                label = ctx.getString(R.string.status_cancelled);
                bgColor = "#F1F5F9";
                textColor = "#64748B";
                break;
            default:
                label = b.getStatus();
                bgColor = "#F1F5F9";
                textColor = "#64748B";
        }

        h.tvStatus.setText(label);
        h.tvStatus.setTextColor(Color.parseColor(textColor));
        ((GradientDrawable) h.tvStatus.getBackground().mutate())
                .setColor(Color.parseColor(bgColor));

        h.btnAction.setVisibility(View.GONE);
        h.tvReviewed.setVisibility(View.GONE);
        boolean enabled = !busy.contains(b.getId());

        if (providerMode) {
            final String next;
            int labelRes = 0;

            if ("confirmed".equals(b.getStatus())) {
                next = "in_progress";
                labelRes = R.string.btn_start;
            } else if ("in_progress".equals(b.getStatus())) {
                next = "completed";
                labelRes = R.string.btn_finish;
            } else {
                next = null;
            }

            if (next != null) {
                h.btnAction.setVisibility(View.VISIBLE);
                h.btnAction.setText(labelRes);
                h.btnAction.setEnabled(enabled);
                h.btnAction.setOnClickListener(v -> listener.onAction(b, next));
            }

        } else if ("completed".equals(b.getStatus())) {
            if (b.getReviewRating() < 0) {
                h.btnAction.setVisibility(View.VISIBLE);
                h.btnAction.setText(R.string.btn_review);
                h.btnAction.setEnabled(enabled);
                h.btnAction.setOnClickListener(v -> listener.onReview(b));
            } else {
                h.tvReviewed.setVisibility(View.VISIBLE);
                h.tvReviewed.setText(b.getReviewRating() > 0
                        ? ctx.getString(R.string.review_done_rating, b.getReviewRating())
                        : ctx.getString(R.string.review_done));
            }
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private String formatPrice(double price) {
        if (price == Math.floor(price)) return String.valueOf((long) price);
        return String.format(Locale.US, "%.2f", price);
    }

    private String formatDateTime(String raw) {
        if (raw == null || raw.length() < 16) return raw == null ? "" : raw;

        String[] date = raw.substring(0, 10).split("-");
        if (date.length != 3) return raw;

        return date[2] + "/" + date[1] + "/" + date[0]
                + " à " + raw.substring(11, 16);
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvRequest, tvStatus, tvOther, tvWhen,
                tvAddress, tvPrice, tvReviewed;
        final MaterialButton btnAction;

        VH(@NonNull View itemView) {
            super(itemView);

            tvRequest = itemView.findViewById(R.id.tvRequest);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvOther = itemView.findViewById(R.id.tvOther);
            tvWhen = itemView.findViewById(R.id.tvWhen);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvReviewed = itemView.findViewById(R.id.tvReviewed);
            btnAction = itemView.findViewById(R.id.btnAction);
        }
    }
}