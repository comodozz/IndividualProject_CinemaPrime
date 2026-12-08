package com.example.individualproject

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TicketAdapter :
    RecyclerView.Adapter<TicketAdapter.TicketViewHolder>() {

    private var tickets = listOf<Ticket>()

    class TicketViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {

        val film: TextView =
            view.findViewById(R.id.ticket_film)

        val session: TextView =
            view.findViewById(R.id.ticket_session)

        val seat: TextView =
            view.findViewById(R.id.ticket_seat)

        val price: TextView =
            view.findViewById(R.id.ticket_price)

        val date: TextView =
            view.findViewById(R.id.ticket_date)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TicketViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ticket, parent, false)

        return TicketViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: TicketViewHolder,
        position: Int
    ) {

        val ticket = tickets[position]

        holder.film.text = ticket.filmTitle
        holder.session.text = "Время: ${ticket.sessionTime}"
        holder.seat.text = "Место: ${ticket.seat}"
        holder.price.text = "Стоимость: ${ticket.price} ₽"
        holder.date.text =
            "Покупка №${ticket.purchaseId} · ${ticket.purchaseDate}"
    }

    override fun getItemCount(): Int {
        return tickets.size
    }

    fun updateTickets(newTickets: List<Ticket>) {
        tickets = newTickets
        notifyDataSetChanged()
    }
}
