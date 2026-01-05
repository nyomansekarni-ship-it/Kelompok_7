package com.example.aplikasinyoman;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.flexbox.FlexboxLayout;

import java.util.List;

public class FilmScheduleAdapter extends RecyclerView.Adapter<FilmScheduleAdapter.ViewHolder> {

    private List<FilmScheduleItem> filmList;
    private OnScheduleClickListener listener;

    public interface OnScheduleClickListener {
        void onScheduleClick(FilmScheduleItem film, String time);
        void onFilmClick(FilmScheduleItem film);
    }

    public FilmScheduleAdapter(List<FilmScheduleItem> filmList, OnScheduleClickListener listener) {
        this.filmList = filmList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_film_schdule, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FilmScheduleItem film = filmList.get(position);

        holder.ivPoster.setImageResource(film.getPosterResId());
        holder.tvTitle.setText(film.getTitle());
        holder.tvGenre.setText(film.getGenre());
        holder.tvDuration.setText(film.getDuration());
        holder.tvDirector.setText(film.getDirector());
        holder.tvRating.setText(film.getRating());
        holder.tvFormat.setText(film.getFormat());
        holder.tvPrice.setText(film.getPrice());

        // Click listener pada poster atau title untuk navigasi ke detail
        View.OnClickListener filmClickListener = v -> listener.onFilmClick(film);
        holder.ivPoster.setOnClickListener(filmClickListener);
        holder.tvTitle.setOnClickListener(filmClickListener);

        // Clear previous schedule buttons
        holder.flexboxSchedule.removeAllViews();

        // Add schedule time buttons to FlexboxLayout
        for (String time : film.getSchedules()) {
            TextView tvTime = (TextView) LayoutInflater.from(holder.itemView.getContext())
                    .inflate(R.layout.item_schedule_time, holder.flexboxSchedule, false);
            tvTime.setText(time);
            tvTime.setOnClickListener(v -> listener.onScheduleClick(film, time));
            holder.flexboxSchedule.addView(tvTime);
        }
    }

    @Override
    public int getItemCount() {
        return filmList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPoster;
        TextView tvTitle, tvGenre, tvDuration, tvDirector, tvRating, tvFormat, tvPrice;
        FlexboxLayout flexboxSchedule;

        ViewHolder(View itemView) {
            super(itemView);
            ivPoster = itemView.findViewById(R.id.ivPoster);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvGenre = itemView.findViewById(R.id.tvGenre);
            tvDuration = itemView.findViewById(R.id.tvDuration);
            tvDirector = itemView.findViewById(R.id.tvDirector);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvFormat = itemView.findViewById(R.id.tvFormat);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            flexboxSchedule = itemView.findViewById(R.id.flexboxSchedule);
        }
    }
}