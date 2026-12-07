
package com.example.individualproject

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class FilmAdapter(
    private var films: List<Films>,
    private val onFilmClick: (Films) -> Unit
) : RecyclerView.Adapter<FilmAdapter.FilmViewHolder>() {

    class FilmViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val poster: ImageView =
            itemView.findViewById(R.id.movie_poster)

        val title: TextView =
            itemView.findViewById(R.id.movie_title)

        val genre: TextView =
            itemView.findViewById(R.id.movie_genre)

        val rating: TextView =
            itemView.findViewById(R.id.movie_rating)

        val time: TextView =
            itemView.findViewById(R.id.movie_time)

        val price: TextView =
            itemView.findViewById(R.id.movie_price)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): FilmViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_film, parent, false)

        return FilmViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: FilmViewHolder,
        position: Int
    ) {
        val film = films[position]

        holder.poster.setImageResource(film.poster)
        holder.title.text = film.title
        holder.genre.text = film.genre
        holder.rating.text = "★ ${film.rating}"
        holder.time.text = "Сеансы: ${film.showTime}"
        holder.price.text = film.price

        holder.itemView.setOnClickListener {
            onFilmClick(film)
        }
    }

    override fun getItemCount(): Int {
        return films.size
    }

    fun updateFilms(newFilms: List<Films>) {
        films = newFilms
        notifyDataSetChanged()
    }
}
