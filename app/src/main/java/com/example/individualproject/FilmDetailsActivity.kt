package com.example.individualproject

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class FilmDetailsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_film_details)

        findViewById<TextView>(R.id.back_button).setOnClickListener {
            finish()
        }

        val poster = findViewById<ImageView>(R.id.detail_poster)
        val title = findViewById<TextView>(R.id.detail_title)
        val genre = findViewById<TextView>(R.id.detail_genre)
        val rating = findViewById<TextView>(R.id.detail_rating)
        val description = findViewById<TextView>(R.id.detail_description)
        val time = findViewById<TextView>(R.id.detail_time)
        val price = findViewById<TextView>(R.id.detail_price)
        val buyButton = findViewById<Button>(R.id.buy_ticket_button)

        val filmTitle = intent.getStringExtra("film_title") ?: "Фильм"
        val filmGenre = intent.getStringExtra("film_genre") ?: ""
        val filmRating = intent.getStringExtra("film_rating") ?: ""
        val filmDescription = intent.getStringExtra("film_description") ?: ""
        val filmTime = intent.getStringExtra("film_time") ?: ""
        val filmPrice = intent.getStringExtra("film_price") ?: ""
        val filmPoster = intent.getIntExtra(
            "film_poster",
            R.drawable.poster_placeholder
        )

        poster.setImageResource(filmPoster)
        title.text = filmTitle
        genre.text = filmGenre
        rating.text = "★ $filmRating"
        description.text = filmDescription
        time.text = "Время сеансов: $filmTime"
        price.text = filmPrice

        buyButton.setOnClickListener {

            val intent = android.content.Intent(
                this,
                PurchaseActivity::class.java
            )

            intent.putExtra("film_title", filmTitle)
            intent.putExtra("film_time", filmTime)
            intent.putExtra("film_price", filmPrice)

            startActivity(intent)
        }
    }
}
