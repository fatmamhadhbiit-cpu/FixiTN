package com.fixitn.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.VH> {

    public interface OnCategoryClick {
        void onClick(Category category);
    }

    private final List<Category> all = new ArrayList<>();
    private final List<Category> shown = new ArrayList<>();
    private final OnCategoryClick listener;
    private String currentQuery = "";

    public CategoryAdapter(OnCategoryClick listener) {
        this.listener = listener;
    }

    // Remplace les données (venant de l'API) en gardant la recherche en cours
    public void setData(List<Category> categories) {
        all.clear();
        all.addAll(categories);
        filter(currentQuery);
    }

    // Recherche sans tenir compte des accents ni des majuscules
    public void filter(String query) {
        currentQuery = query == null ? "" : query;
        String q = normalize(currentQuery);
        shown.clear();
        for (Category c : all) {
            if (normalize(c.getName()).contains(q)) {
                shown.add(c);
            }
        }
        notifyDataSetChanged();
    }

    private String normalize(String s) {
        String lower = s.trim().toLowerCase(Locale.ROOT);
        return Normalizer.normalize(lower, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Category c = shown.get(position);
        holder.tvEmoji.setText(c.getEmoji());
        holder.tvName.setText(c.getName());
        holder.itemView.setOnClickListener(v -> listener.onClick(c));
    }

    @Override
    public int getItemCount() {
        return shown.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvEmoji, tvName;

        VH(@NonNull View itemView) {
            super(itemView);
            tvEmoji = itemView.findViewById(R.id.tvEmoji);
            tvName = itemView.findViewById(R.id.tvName);
        }
    }
}