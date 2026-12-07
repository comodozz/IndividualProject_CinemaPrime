package com.example.individualproject

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class TicketsFrag : Fragment(R.layout.fragment_tickets) {

    private lateinit var ticketAdapter: TicketAdapter

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val userId = SessionManager(requireContext()).getUserId()

        if (userId == -1) {
            return
        }

        val recyclerView =
            view.findViewById<RecyclerView>(R.id.tickets_recycler)

        val emptyText =
            view.findViewById<TextView>(R.id.empty_tickets)

        ticketAdapter = TicketAdapter()

        recyclerView.layoutManager =
            LinearLayoutManager(requireContext())

        recyclerView.adapter = ticketAdapter

        val database =
            CinemaDB.getDatabase(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {

            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {

                database.ticketDao()
                    .getTicketsForUser(userId)
                    .collect { tickets ->

                        ticketAdapter.updateTickets(tickets)

                        emptyText.visibility =
                            if (tickets.isEmpty()) View.VISIBLE
                            else View.GONE
                    }
            }
        }
    }
}
