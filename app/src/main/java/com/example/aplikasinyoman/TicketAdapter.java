package com.example.aplikasinyoman;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TicketAdapter extends RecyclerView.Adapter<TicketAdapter.ViewHolder> {

    private List<Ticket> ticketList;

    public TicketAdapter(List<Ticket> ticketList) {
        this.ticketList = ticketList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ticket, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Ticket ticket = ticketList.get(position);

        holder.tvFilmTitle.setText(ticket.getFilmTitle());
        holder.tvCinemaName.setText(ticket.getCinemaName());
        holder.tvSchedule.setText(ticket.getScheduleDate() + " • " + ticket.getScheduleTime());
        holder.tvSeats.setText("Kursi: " + ticket.getSelectedSeats());
        holder.tvPrice.setText(ticket.getTotalPrice());

        // Format booking date
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", new Locale("id", "ID"));
        String bookingDate = sdf.format(new Date(ticket.getTimestamp()));
        holder.tvBookingDate.setText("Dipesan: " + bookingDate);
    }

    @Override
    public int getItemCount() {
        return ticketList.size();
    }

    public void updateTickets(List<Ticket> newTickets) {
        this.ticketList = newTickets;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvFilmTitle, tvCinemaName, tvSchedule, tvSeats, tvPrice, tvBookingDate;

        ViewHolder(View itemView) {
            super(itemView);
            tvFilmTitle = itemView.findViewById(R.id.tvFilmTitle);
            tvCinemaName = itemView.findViewById(R.id.tvCinemaName);
            tvSchedule = itemView.findViewById(R.id.tvSchedule);
            tvSeats = itemView.findViewById(R.id.tvSeats);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvBookingDate = itemView.findViewById(R.id.tvBookingDate);
        }
    }
}