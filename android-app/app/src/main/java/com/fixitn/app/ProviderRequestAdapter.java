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
import java.util.Set;

public class ProviderRequestAdapter extends RecyclerView.Adapter<ProviderRequestAdapter.VH> {

    public interface Listener {
        void onReject(ProviderRequest request);

        void onOffer(ProviderRequest request);
    }

    private final List<ProviderRequest> items = new ArrayList<>();
    private final Set<Integer> busy = new HashSet<>();
    private final Listener listener;

    public ProviderRequestAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setData(List<ProviderRequest> list) {
        items.clear();
        items.addAll(list);
        busy.clear();
        notifyDataSetChanged();
    }

    public int count() {
        return items.size();
    }

    public void setBusy(int requestId, boolean isBusy) {
        if (isBusy) busy.add(requestId); else busy.remove(requestId);
        int pos = indexOf(requestId);
        if (pos >= 0) notifyItemChanged(pos);
    }

    public void markRejected(int requestId) {
        busy.remove(requestId);
        int pos = indexOf(requestId);
        if (pos >= 0) {
            items.get(pos).setStatus("rejected");
            notifyItemChanged(pos);
        }
    }

    private int indexOf(int requestId) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getRequestId() == requestId) return i;
        }
        return -1;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_request, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Context ctx = h.itemView.getContext();
        ProviderRequest r = items.get(position);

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
            h.tvAddress.setText(ctx.getString(R.string.request_address, r.getAddress()));
        }

        h.tvDate.setText(formatDate(r.getCreatedAt()));

        // Pastille de statut
        String label;
        String bgColor;
        String textColor;
        switch (r.getStatus()) {
            case "pending":
                label = ctx.getString(R.string.status_pending);
                bgColor = "#FEF3C7";
                textColor = "#B45309";
                break;
            case "offered":
                label = ctx.getString(R.string.status_offered);
                bgColor = "#DCFCE7";
                textColor = "#15803D";
                break;
            case "rejected":
                label = ctx.getString(R.string.status_rejected);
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
        ((GradientDrawable) h.tvStatus.getBackground().mutate()).setColor(Color.parseColor(bgColor));

        // Les boutons n'existent que pour une demande "pending"
        boolean pending = "pending".equals(r.getStatus());
        h.actionsRow.setVisibility(pending ? View.VISIBLE : View.GONE);

        boolean enabled = !busy.contains(r.getRequestId());
        h.btnReject.setEnabled(enabled);
        h.btnOffer.setEnabled(enabled);

        h.btnReject.setOnClickListener(v -> listener.onReject(r));
        h.btnOffer.setOnClickListener(v -> listener.onOffer(r));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    // "2026-12-01 10:30:00" -> "01/12/2026"
    private String formatDate(String raw) {
        if (raw == null || raw.length() < 10) return "";
        String[] p = raw.substring(0, 10).split("-");
        return p.length == 3 ? p[2] + "/" + p[1] + "/" + p[0] : raw;
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvTitle, tvStatus, tvDescription, tvAddress, tvDate;
        final View actionsRow;
        final MaterialButton btnReject, btnOffer;

        VH(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            tvDate = itemView.findViewById(R.id.tvDate);
            actionsRow = itemView.findViewById(R.id.actionsRow);
            btnReject = itemView.findViewById(R.id.btnReject);
            btnOffer = itemView.findViewById(R.id.btnOffer);
        }
    }
}