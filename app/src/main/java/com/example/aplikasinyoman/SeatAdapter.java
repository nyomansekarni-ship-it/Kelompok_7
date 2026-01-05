package com.example.aplikasinyoman;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class SeatAdapter extends RecyclerView.Adapter<SeatAdapter.ViewHolder> {

    private List<SeatItem> seatList;
    private OnSeatClickListener listener;

    public interface OnSeatClickListener {
        void onSeatClick(SeatItem seat);
    }

    public SeatAdapter(List<SeatItem> seatList, OnSeatClickListener listener) {
        this.seatList = seatList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_seat, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SeatItem seat = seatList.get(position);
        holder.tvSeat.setText(seat.getSeatNumber());

        // Set color based on status
        switch (seat.getStatus()) {
            case AVAILABLE:
                holder.tvSeat.setBackgroundResource(R.drawable.bg_seat_available);
                holder.tvSeat.setTextColor(Color.WHITE);
                break;
            case SELECTED:
                holder.tvSeat.setBackgroundResource(R.drawable.bg_seat_selected);
                holder.tvSeat.setTextColor(Color.WHITE);
                break;
            case UNAVAILABLE:
                holder.tvSeat.setBackgroundResource(R.drawable.bg_seat_unavailable);
                holder.tvSeat.setTextColor(Color.GRAY);
                break;
        }

        holder.itemView.setOnClickListener(v -> listener.onSeatClick(seat));
    }

    @Override
    public int getItemCount() {
        return seatList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvSeat;

        ViewHolder(View itemView) {
            super(itemView);
            tvSeat = itemView.findViewById(R.id.tvSeat);
        }
    }
}