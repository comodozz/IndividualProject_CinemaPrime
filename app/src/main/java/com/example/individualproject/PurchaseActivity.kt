package com.example.individualproject

import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import android.graphics.Color
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class PurchaseActivity : AppCompatActivity() {

    private var selectedSeat = ""
    private lateinit var selectedSeatText: TextView
    private lateinit var sessionSpinner: Spinner

    private val seatButtons = mutableListOf<Button>()

    private var ticketPrice = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_purchase)

        val userId = SessionManager(this).getUserId()

        if (userId == -1) {
            startActivity(
                android.content.Intent(this, AuthActivity::class.java)
            )
            finish()
            return
        }

        findViewById<TextView>(R.id.back_button).setOnClickListener {
            finish()
        }

        val filmTitle = intent.getStringExtra("film_title") ?: "Фильм"
        val filmTime = intent.getStringExtra("film_time") ?: ""
        val filmPrice = intent.getStringExtra("film_price") ?: ""

        findViewById<TextView>(R.id.purchase_film_title).text =
            filmTitle

        selectedSeatText = findViewById(R.id.selected_seat)
        sessionSpinner = findViewById(R.id.session_spinner)

        ticketPrice = Regex("\\d+")
            .find(filmPrice)
            ?.value
            ?.toIntOrNull() ?: 450

        findViewById<TextView>(R.id.purchase_price).text =
            "Стоимость: $ticketPrice ₽"

        setupSessions(filmTime)
        createSeats()

        findViewById<com.google.android.material.button.MaterialButton>(
            R.id.confirm_purchase
        ).setOnClickListener {

            if (selectedSeat.isEmpty()) {

                Toast.makeText(
                    this,
                    "Сначала выберите место",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                val session = sessionSpinner.selectedItem.toString()

                val date = SimpleDateFormat(
                    "dd.MM.yyyy HH:mm",
                    Locale.getDefault()
                ).format(Date())

                val ticket = Ticket(
                    userId = userId,
                    filmTitle = filmTitle,
                    sessionTime = session,
                    seat = selectedSeat,
                    price = ticketPrice,
                    purchaseDate = date
                )

                lifecycleScope.launch {

                    val database = CinemaDB.getDatabase(this@PurchaseActivity)

                    database.ticketDao().insertTicket(ticket)

                    runOnUiThread {

                        MaterialAlertDialogBuilder(this@PurchaseActivity)
                            .setTitle("Покупка успешна!")
                            .setMessage(
                                "Фильм: $filmTitle\n" +
                                "Сеанс: $session\n" +
                                "Место: $selectedSeat\n" +
                                "Цена: $ticketPrice ₽"
                            )
                            .setCancelable(false)
                            .setPositiveButton("Мои билеты") { _, _ ->

                                val intent = android.content.Intent(
                                    this@PurchaseActivity,
                                    MainActivity::class.java
                                )

                                intent.putExtra("open_tickets", true)

                                intent.flags =
                                    android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                    android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP

                                startActivity(intent)
                                finish()
                            }
                            .setNegativeButton("Остаться") { _, _ ->
                                finish()
                            }
                            .show()
                    }
                }
            }
        }
    }

    private fun setupSessions(times: String) {

        val sessions = times.split(",").map { it.trim() }
            .filter { it.isNotEmpty() }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            sessions
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        sessionSpinner.adapter = adapter
    }

    private fun createSeats() {

        val container =
            findViewById<LinearLayout>(R.id.seats_container)

        val rows = 4
        val columns = 5

        for (row in 1..rows) {

            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }

            for (column in 1..columns) {

                val seatNumber = "$row-$column"

                val button = Button(this).apply {
                    text = "$row\n$column"
                    textSize = 11f
                    setTextColor(Color.WHITE)
                    setBackgroundColor(Color.rgb(65, 65, 85))

                    layoutParams = LinearLayout.LayoutParams(
                        52.dp,
                        52.dp
                    ).apply {
                        setMargins(4.dp, 4.dp, 4.dp, 4.dp)
                    }

                    setOnClickListener {
                        selectSeat(seatNumber)
                    }
                }

                seatButtons.add(button)
                rowLayout.addView(button)
            }

            container.addView(rowLayout)

        }
    }

    private fun selectSeat(seat: String) {

        selectedSeat = seat

        selectedSeatText.text = "Вы выбрали место: $seat"

        seatButtons.forEach { button ->
            button.setBackgroundColor(Color.rgb(65, 65, 85))
        }

        val index = seatButtons.indexOfFirst {
            it.text.toString().replace("\n", "-") == seat
        }

        if (index != -1) {
            seatButtons[index].setBackgroundColor(
                Color.rgb(38, 155, 104)
            )
        }
    }
    private val Int.dp: Int
        get() = (this * resources.displayMetrics.density).toInt()
}
