package com.example.aplikasinyoman;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class BioskopAdapter extends RecyclerView.Adapter<BioskopAdapter.BioskopViewHolder> {

    private List<BioskopItem> bioskopList;
    private OnBioskopClickListener listener;

    public interface OnBioskopClickListener {
        void onBioskopClick(BioskopItem bioskop);
    }

    public BioskopAdapter(List<BioskopItem> bioskopList, OnBioskopClickListener listener) {
        this.bioskopList = bioskopList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BioskopViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_bioskop, parent, false);
        return new BioskopViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BioskopViewHolder holder, int position) {
        BioskopItem item = bioskopList.get(position);
        holder.tvBioskopName.setText(item.getName());
        holder.tvBioskopAddress.setText(item.getAddress());

        holder.itemView.setOnClickListener(v -> listener.onBioskopClick(item));
    }

    public void updateData(List<BioskopItem> newList) {
        this.bioskopList = newList;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return bioskopList.size();
    }

    static class BioskopViewHolder extends RecyclerView.ViewHolder {
        TextView tvBioskopName, tvBioskopAddress;

        public BioskopViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBioskopName = itemView.findViewById(R.id.tvBioskopName);
            tvBioskopAddress = itemView.findViewById(R.id.tvBioskopAddress);
        }
    }
}