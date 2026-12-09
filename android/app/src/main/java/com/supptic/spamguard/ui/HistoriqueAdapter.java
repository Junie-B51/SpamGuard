package com.supptic.spamguard.ui;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.supptic.spamguard.R;
import com.supptic.spamguard.model.Analyse;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoriqueAdapter extends RecyclerView.Adapter<HistoriqueAdapter.AnalyseViewHolder> {

    private final List<Analyse> list;

    public HistoriqueAdapter(List<Analyse> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public AnalyseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_historique, parent, false);
        return new AnalyseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AnalyseViewHolder holder, int position) {
        Analyse item = list.get(position);
        holder.tvTexte.setText(item.getTexte() != null ? item.getTexte() : "");

        boolean estSpam = item.getReponse() != null && item.getReponse().isSpam();
        int score = item.getReponse() != null ? item.getReponse().getConfiance() : 0;

        if (estSpam) {
            holder.tvType.setText("Arnaque probable");
            holder.tvType.setTextColor(Color.parseColor("#D32F2F"));
            holder.tvScore.setTextColor(Color.parseColor("#D32F2F"));
            holder.tvScore.setText(String.format(Locale.getDefault(), "%d %%", score));
            holder.imgStatus.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
            holder.imgStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFCDD2")));
        } else {
            holder.tvType.setText("Message fiable");
            holder.tvType.setTextColor(Color.parseColor("#388E3C"));
            holder.tvScore.setTextColor(Color.parseColor("#388E3C"));
            holder.tvScore.setText(String.format(Locale.getDefault(), "%d %%", score));
            holder.imgStatus.setImageResource(android.R.drawable.checkbox_on_background);
            holder.imgStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#C8E6C9")));
        }

        if (item.getHorodatage() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            holder.tvDate.setText(sdf.format(new Date(item.getHorodatage())));
        } else {
            holder.tvDate.setText("");
        }
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    public static class AnalyseViewHolder extends RecyclerView.ViewHolder {
        TextView tvTexte, tvType, tvScore, tvDate;
        ImageView imgStatus;

        public AnalyseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTexte = itemView.findViewById(R.id.tvTexte);
            tvType = itemView.findViewById(R.id.tvType);
            tvScore = itemView.findViewById(R.id.tvScore);
            tvDate = itemView.findViewById(R.id.tvDate);
            imgStatus = itemView.findViewById(R.id.imgStatus);
        }
    }
}