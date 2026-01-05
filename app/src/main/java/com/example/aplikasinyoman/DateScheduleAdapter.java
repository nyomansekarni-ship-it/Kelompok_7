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

public class DateScheduleAdapter extends RecyclerView.Adapter<DateScheduleAdapter.ViewHolder> {

    private List<String> dateList;
    private String selectedDate;
    private OnDateClickListener listener;

    public interface OnDateClickListener {
        void onDateClick(String date);
    }

    public DateScheduleAdapter(List<String> dateList, String selectedDate, OnDateClickListener listener) {
        this.dateList = dateList;
        this.selectedDate = selectedDate;
        this.listener = listener;
    }

    public void setSelectedDate(String date) {
        this.selectedDate = date;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_date_schedule, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String date = dateList.get(position);
        String[] parts = date.split(" ");

        holder.tvDate.setText(parts[0]);
        holder.tvDay.setText(parts[1]);

        boolean isSelected = date.equals(selectedDate);

        if (isSelected) {
            holder.itemView.setBackgroundResource(R.drawable.bg_date_selected);
            holder.tvDate.setTextColor(Color.WHITE);
            holder.tvDay.setTextColor(Color.WHITE);
        } else {
            holder.itemView.setBackgroundResource(R.drawable.bg_date_unselected);
            holder.tvDate.setTextColor(Color.BLACK);
            holder.tvDay.setTextColor(Color.GRAY);
        }

        holder.itemView.setOnClickListener(v -> listener.onDateClick(date));
    }

    @Override
    public int getItemCount() {
        return dateList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvDay;

        ViewHolder(View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvDay = itemView.findViewById(R.id.tvDay);
        }
    }
}