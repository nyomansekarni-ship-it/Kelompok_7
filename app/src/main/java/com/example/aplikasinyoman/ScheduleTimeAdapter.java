package com.example.aplikasinyoman;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ScheduleTimeAdapter extends RecyclerView.Adapter<ScheduleTimeAdapter.ViewHolder> {

    private List<String> timeList;
    private OnTimeClickListener listener;

    public interface OnTimeClickListener {
        void onTimeClick(String time);
    }

    public ScheduleTimeAdapter(List<String> timeList, OnTimeClickListener listener) {
        this.timeList = timeList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_schedule_time, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String time = timeList.get(position);
        holder.tvTime.setText(time);

        holder.itemView.setOnClickListener(v -> listener.onTimeClick(time));
    }

    @Override
    public int getItemCount() {
        return timeList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTime;

        ViewHolder(View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tvTime);
        }
    }
}