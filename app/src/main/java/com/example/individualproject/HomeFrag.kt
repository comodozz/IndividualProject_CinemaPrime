package com.example.individualproject

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.AdapterView
import android.text.Editable
import android.text.TextWatcher
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HomeFragment : Fragment(R.layout.fragment_home) {

    private lateinit var filmAdapter: FilmAdapter
    private lateinit var searchInput: EditText
    private lateinit var genreSpinner: Spinner

    private var selectedGenre = "Все"

    private val movies = listOf(
        Films(
            "Интерстеллар",
            "Фантастика",
            "8.7",
            "Путешествие за пределы Земли",
            "12:30, 16:00, 19:30",
            "от 450 ₽",
            R.drawable.poster_interstellar
        ),
        Films(
            "Дюна: Часть вторая",
            "Фантастика",
            "8.5",
            "Продолжение истории Пола Атрейдеса",
            "13:00, 17:00, 20:30",
            "от 500 ₽",
            R.drawable.poster_dune
        ),
        Films(
            "Начало",
            "Боевик",
            "8.8",
            "История о проникновении в сны",
            "11:00, 15:30, 19:00",
            "от 400 ₽",
            R.drawable.poster_inception
        ),
        Films(
            "Оппенгеймер",
            "Драма",
            "8.3",
            "История создания атомной бомбы",
            "12:00, 16:30, 21:00",
            "от 450 ₽",
            R.drawable.poster_open
        )
    )

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView =
            view.findViewById<RecyclerView>(R.id.movies_recycler)

        searchInput =
            view.findViewById(R.id.search_movie)

        genreSpinner =
            view.findViewById(R.id.genre_spinner)

        filmAdapter = FilmAdapter(movies) { film ->

            val intent = android.content.Intent(
                requireContext(),
                FilmDetailsActivity::class.java
            )

            intent.putExtra("film_title", film.title)
            intent.putExtra("film_genre", film.genre)
            intent.putExtra("film_rating", film.rating)
            intent.putExtra("film_description", film.description)
            intent.putExtra("film_time", film.showTime)
            intent.putExtra("film_price", film.price)
            intent.putExtra("film_poster", film.poster)

            startActivity(intent)
        }

        recyclerView.adapter = filmAdapter

        recyclerView.layoutManager =
            LinearLayoutManager(requireContext())

        recyclerView.adapter = filmAdapter

        setupGenreFilter()
        setupSearch()
    }

    private fun setupGenreFilter() {

        val genres = listOf(
            "Все",
            "Фантастика",
            "Боевик",
            "Драма"
        )

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            genres
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        genreSpinner.adapter = adapter

        genreSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    selectedGenre = genres[position]
                    filterMovies()
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {}
            }
    }

    private fun setupSearch() {

        searchInput.addTextChangedListener(
            object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    filterMovies()
                }

                override fun afterTextChanged(
                    s: Editable?
                ) {}
            }
        )
    }

    private fun filterMovies() {

        val query = searchInput.text.toString()

        val filteredMovies = movies.filter { movie ->

            val matchesName =
                movie.title.contains(query, ignoreCase = true)

            val matchesGenre =
                selectedGenre == "Все" ||
                        movie.genre == selectedGenre

            matchesName && matchesGenre
        }

        filmAdapter.updateFilms(filteredMovies)
    }
}
