package com.recensepro.mobile.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.recensepro.mobile.R;
import com.recensepro.mobile.model.Localisation;
import com.recensepro.mobile.model.Personne;

import java.util.ArrayList;
import java.util.List;

public class PersonneAdapter extends RecyclerView.Adapter<PersonneAdapter.ViewHolder> {

    public interface OnClickListener {
        void onClick(Personne personne);
    }

    private final List<Personne> personnes = new ArrayList<>();
    private final OnClickListener listener;

    public PersonneAdapter(OnClickListener listener) {
        this.listener = listener;
    }

    public void setPersonnes(List<Personne> data) {
        personnes.clear();
        personnes.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_personne, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Personne p = personnes.get(position);
        h.tvNom.setText(p.getNomComplet());
        h.tvInfos.setText("CNI " + p.getNumeroCni() + " • " + p.getAge() + " ans • " + p.getSexe());
        Localisation l = p.getLocalisation();
        h.tvLieu.setText(l == null ? "" : l.getQuartier() + ", " + l.getArrondissement()
                + " (" + l.getRegion() + ")");
        h.itemView.setOnClickListener(v -> listener.onClick(p));
    }

    @Override
    public int getItemCount() {
        return personnes.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNom, tvInfos, tvLieu;

        ViewHolder(View v) {
            super(v);
            tvNom = v.findViewById(R.id.tvNom);
            tvInfos = v.findViewById(R.id.tvInfos);
            tvLieu = v.findViewById(R.id.tvLieu);
        }
    }
}
