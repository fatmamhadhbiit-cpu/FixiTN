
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

public class MyRequestAdapter extends RecyclerView.Adapter<MyRequestAdapter.VH> {

    public interface Listener {
        void onViewOffers(MyRequest request);
    }

    private final List<MyRequest> items = new ArrayList<>();
    private final Listener listener;

    public MyRequestAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setData(List<MyRequest> list) {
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
                .inflate(R.layout.item_my_request, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Context ctx = h.itemView.getContext();
        MyRequest r = items.get(position);

        h.tvCategory.setText(r.getCategory());
        h.tvTitle.setText(r.getTitle());

        if (r.getDescription().isEmpty()) {
            h.tvDescription.setVisibility(View.GONE);
        } else {
            h.tvDescription.setVisibility(View.VISIBLE);
            h.tvDescription.setText(r.getDescription());
        }

        if (r.getAddress().isEmpty()) {
            h.tvAddress.setVisibility(View.GONE);
        } else {
            h.tvAddress.setVisibility(View.VISIBLE);
            h.tvAddress.setText(ctx.getString(R.string.my_request_address, r.getAddress()));        }

        h.tvDate.setText(formatDate(r.getCreatedAt()));

        String label;
        String bgColor;
        String textColor;

        switch (r.getStatus()) {
            case "open":
                label = ctx.getString(R.string.req_status_open);
                bgColor = "#FEF3C7";
                textColor = "#B45309";
                break;
            case "booked":
                label = ctx.getString(R.string.req_status_booked);
                bgColor = "#DBEAFE";
                textColor = "#1D4ED8";
                break;
            case "completed":
                label = ctx.getString(R.string.req_status_completed);
                bgColor = "#DCFCE7";
                textColor = "#15803D";
                break;
            case "cancelled":
                label = ctx.getString(R.string.req_status_cancelled);
                bgColor = "#F1F5F9";
                textColor = "#64748B";
                break;
            default:
                label = r.getStatus();
                bgColor = "#F1F5F9";
                textColor = "#64748B";
        }

        h.tvStatus.setText(label);
        h.tvStatus.setTextColor(Color.parseColor(textColor));

        ((GradientDrawable) h.tvStatus.getBackground().mutate())
                .setColor(Color.parseColor(bgColor));

        // Les offres sont utiles uniquement si la demande est ouverte
        boolean open = "open".equals(r.getStatus());

        h.btnViewOffers.setVisibility(open ? View.VISIBLE : View.GONE);
        h.btnViewOffers.setOnClickListener(v -> listener.onViewOffers(r));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private String formatDate(String raw) {
        if (raw == null || raw.length() < 10) return "";

        String[] p = raw.substring(0, 10).split("-");

        return p.length == 3
                ? p[2] + "/" + p[1] + "/" + p[0]
                : raw;
    }

    static class VH extends RecyclerView.ViewHolder {

        final TextView tvCategory, tvStatus, tvTitle;
        final TextView tvDescription, tvAddress, tvDate;
        final MaterialButton btnViewOffers;

        VH(@NonNull View itemView) {
            super(itemView);

            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            tvDate = itemView.findViewById(R.id.tvDate);
            btnViewOffers = itemView.findViewById(R.id.btnViewOffers);
        }
    }
}
