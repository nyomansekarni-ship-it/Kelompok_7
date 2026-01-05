package com.example.aplikasinyoman;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.google.android.flexbox.JustifyContent;
import androidx.recyclerview.widget.GridLayoutManager;

import java.util.List;

public class CinemaScheduleAdapter extends RecyclerView.Adapter<CinemaScheduleAdapter.ViewHolder> {

    private List<CinemaScheduleItem> cinemaList;
    private OnScheduleClickListener listener;

    public interface OnScheduleClickListener {
        void onScheduleClick(CinemaScheduleItem cinema, String time);
    }

    public CinemaScheduleAdapter(List<CinemaScheduleItem> cinemaList, OnScheduleClickListener listener) {
        this.cinemaList = cinemaList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cinema_schedule, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CinemaScheduleItem cinema = cinemaList.get(position);

        holder.tvCinemaName.setText(cinema.getCinemaName());
        holder.tvCinemaType.setText(cinema.getCinemaType());
        holder.tvScreenType.setText(cinema.getScreenType());
        holder.tvPrice.setText(cinema.getPrice());

        // Setup schedule times adapter
        ScheduleTimeAdapter timeAdapter = new ScheduleTimeAdapter(
                cinema.getSchedules(),
                time -> listener.onScheduleClick(cinema, time)
        );

        // Ganti FlexboxLayoutManager dengan GridLayoutManager
        GridLayoutManager layoutManager = new GridLayoutManager(
                holder.itemView.getContext(),
                3  // 3 kolom
        );

        holder.rvScheduleTimes.setLayoutManager(layoutManager);
        holder.rvScheduleTimes.setAdapter(timeAdapter);
    }

    @Override
    public int getItemCount() {
        return cinemaList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCinemaName, tvCinemaType, tvScreenType, tvPrice;
        RecyclerView rvScheduleTimes;

        ViewHolder(View itemView) {
            super(itemView);
            tvCinemaName = itemView.findViewById(R.id.tvCinemaName);
            tvCinemaType = itemView.findViewById(R.id.tvCinemaType);
            tvScreenType = itemView.findViewById(R.id.tvScreenType);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            rvScheduleTimes = itemView.findViewById(R.id.rvScheduleTimes);
        }
    }
}