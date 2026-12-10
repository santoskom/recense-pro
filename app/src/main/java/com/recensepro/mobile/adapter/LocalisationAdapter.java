package com.recensepro.mobile.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.recensepro.mobile.R;
import com.recensepro.mobile.model.Localisation;

import java.util.ArrayList;
import java.util.List;

public class LocalisationAdapter extends RecyclerView.Adapter<LocalisationAdapter.ViewHolder> {

    // L'écran est prévenu quand on appuie longuement sur une ligne
    public interface OnLongClickListener {
        void onLongClick(Localisation localisation);
    }

    private final List<Localisation> localisations = new ArrayList<>();
    private final OnLongClickListener listener;

    public LocalisationAdapter(OnLongClickListener listener) {
        this.listener = listener;
    }

    public void setLocalisations(List<Localisation> data) {
        localisations.clear();
        localisations.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_localisation, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Localisation l = localisations.get(position);
        h.tvTitre.setText(l.getQuartier() + " — " + l.getArrondissement());
        h.tvDetail.setText(l.getDepartement() + ", " + l.getRegion()
                + " • id " + l.getLocalisationId());
        h.itemView.setOnLongClickListener(v -> {
            listener.onLongClick(l);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return localisations.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvTitre, tvDetail;

        ViewHolder(View v) {
            super(v);
            tvTitre = v.findViewById(R.id.tvTitre);
            tvDetail = v.findViewById(R.id.tvDetail);
        }
    }
}
