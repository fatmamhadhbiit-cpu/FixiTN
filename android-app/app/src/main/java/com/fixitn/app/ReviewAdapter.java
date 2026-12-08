
package com.fixitn.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.VH> {

    private final List<Review> items = new ArrayList<>();

    public void setData(List<Review> list) {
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
                .inflate(R.layout.item_review, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Review r = items.get(position);
        h.tvClient.setText(r.getClientName());
        h.tvDate.setText(formatDate(r.getCreatedAt()));
        h.tvStars.setText(stars(r.getRating()));

        if (r.getComment().isEmpty()) {
            h.tvComment.setVisibility(View.GONE);
        } else {
            h.tvComment.setVisibility(View.VISIBLE);
            h.tvComment.setText(r.getComment());
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static String stars(int rating) {
        int r = Math.max(0, Math.min(5, rating));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) sb.append(i < r ? '★' : '☆');
        return sb.toString();
    }

    private String formatDate(String raw) {
        if (raw == null || raw.length() < 10) return "";
        String[] p = raw.substring(0, 10).split("-");
        return p.length == 3 ? p[2] + "/" + p[1] + "/" + p[0] : raw;
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvClient, tvDate, tvStars, tvComment;

        VH(@NonNull View itemView) {
            super(itemView);
            tvClient = itemView.findViewById(R.id.tvClient);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvStars = itemView.findViewById(R.id.tvStars);
            tvComment = itemView.findViewById(R.id.tvComment);
        }
    }
}
