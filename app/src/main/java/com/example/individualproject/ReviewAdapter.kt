package com.example.individualproject

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ReviewAdapter(
    private var reviews: List<Review>
) : RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder>() {

    class ReviewViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val filmTitle: TextView =
            itemView.findViewById(R.id.review_film_title)

        val rating: TextView =
            itemView.findViewById(R.id.review_rating)

        val text: TextView =
            itemView.findViewById(R.id.review_text)

        val date: TextView =
            itemView.findViewById(R.id.review_date)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ReviewViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_review, parent, false)

        return ReviewViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ReviewViewHolder,
        position: Int
    ) {
        val review = reviews[position]

        holder.filmTitle.text = review.filmTitle
        holder.rating.text = "★ ${review.rating}/10"
        holder.text.text = review.text
        holder.date.text = review.date
    }

    override fun getItemCount(): Int {
        return reviews.size
    }

    fun updateReviews(newReviews: List<Review>) {
        reviews = newReviews
        notifyDataSetChanged()
    }
}
