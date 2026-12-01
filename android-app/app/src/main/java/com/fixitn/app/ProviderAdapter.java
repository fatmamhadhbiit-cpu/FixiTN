package com.fixitn.app;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class ProviderAdapter extends RecyclerView.Adapter<ProviderAdapter.VH> {

    public interface OnSelectionChanged {
        void onChanged(int count);
    }

    private final List<ProviderInfo> items = new ArrayList<>();
    private final Set<Integer> selected = new LinkedHashSet<>();
    private final OnSelectionChanged listener;

    public ProviderAdapter(OnSelectionChanged listener) {
        this.listener = listener;
    }

    public void setData(List<ProviderInfo> list) {
        items.clear();
        items.addAll(list);
        selected.clear();
        notifyDataSetChanged();
        listener.onChanged(0);
    }

    public int getSelectedCount() {
        return selected.size();
    }

    public List<Integer> getSelectedIds() {
        return new ArrayList<>(selected);
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_provider, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Context ctx = holder.itemView.getContext();
        ProviderInfo p = items.get(position);

        holder.tvName.setText(p.getName());

        List<String> meta = new ArrayList<>();
        if (!p.getCity().isEmpty()) meta.add(p.getCity());
        if (p.getExperience() >= 0) meta.add(ctx.getString(R.string.provider_years, p.getExperience()));
        if (p.getRating() >= 0) {
            meta.add("★ " + String.format(Locale.US, "%.1f", p.getRating()) + " (" + p.getReviewsCount() + ")");
        } else {
            meta.add(ctx.getString(R.string.provider_new));
        }
        holder.tvMeta.setText(String.join(" · ", meta));

        if (p.getDescription().isEmpty()) {
            holder.tvDesc.setVisibility(View.GONE);
        } else {
            holder.tvDesc.setVisibility(View.VISIBLE);
            holder.tvDesc.setText(p.getDescription());
        }

        boolean checked = selected.contains(p.getId());
        holder.cb.setChecked(checked);
        holder.card.setStrokeColor(ContextCompat.getColor(ctx,
                checked ? R.color.fixi_red : R.color.fixi_blue_stroke));
        holder.card.setStrokeWidth((int) (ctx.getResources().getDisplayMetrics().density * (checked ? 2 : 1)));

        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            int id = items.get(pos).getId();
            if (!selected.remove(id)) selected.add(id);
            notifyItemChanged(pos);
            listener.onChanged(selected.size());
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final MaterialCardView card;
        final CheckBox cb;
        final TextView tvName, tvMeta, tvDesc;

        VH(@NonNull View itemView) {
            super(itemView);
            card = (MaterialCardView) itemView;
            cb = itemView.findViewById(R.id.cbSelect);
            tvName = itemView.findViewById(R.id.tvName);
            tvMeta = itemView.findViewById(R.id.tvMeta);
            tvDesc = itemView.findViewById(R.id.tvDesc);
        }
    }
}