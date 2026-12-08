package com.example.individualproject

import android.database.sqlite.SQLiteConstraintException
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.room.withTransaction
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PurchaseActivity : AppCompatActivity() {

    private lateinit var filmTitle: String
    private lateinit var selectedSeatText: TextView
    private lateinit var purchasePriceText: TextView
    private lateinit var sessionSpinner: Spinner

    private var ticketPrice = 0

    /** Места, выбранные в текущей покупке. */
    private val selectedSeats = linkedSetOf<String>()

    /** Места, уже проданные на выбранный фильм и сеанс. */
    private var takenSeats: Set<String> = emptySet()

    private val seatButtons = linkedMapOf<String, Button>()

    /** Текущая загрузка занятых мест, чтобы не применялись устаревшие ответы. */
    private var seatsLoadJob: Job? = null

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

        filmTitle = intent.getStringExtra("film_title") ?: "Фильм"
        val filmTime = intent.getStringExtra("film_time") ?: ""
        val filmPrice = intent.getStringExtra("film_price") ?: ""

        findViewById<TextView>(R.id.purchase_film_title).text = filmTitle

        selectedSeatText = findViewById(R.id.selected_seat)
        purchasePriceText = findViewById(R.id.purchase_price)
        sessionSpinner = findViewById(R.id.session_spinner)

        ticketPrice = Regex("\\d+")
            .find(filmPrice)
            ?.value
            ?.toIntOrNull() ?: 450

        setupSessions(filmTime)
        createSeats()
        updateSelectionUi()

        sessionSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: android.view.View?,
                    position: Int,
                    id: Long
                ) {
                    val session = parent
                        ?.getItemAtPosition(position)
                        ?.toString()

                    if (!session.isNullOrEmpty()) {
                        loadTakenSeats(session)
                    }
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) = Unit
            }

        val initialSession = sessionSpinner.selectedItem?.toString()

        if (!initialSession.isNullOrEmpty()) {
            loadTakenSeats(initialSession)
        }

        findViewById<MaterialButton>(R.id.confirm_purchase)
            .setOnClickListener {
                confirmPurchase(userId)
            }
    }

    override fun onResume() {
        super.onResume()

        if (!::sessionSpinner.isInitialized) {
            return
        }

        // Пока экран был в фоне, места мог купить другой пользователь.
        val session = sessionSpinner.selectedItem?.toString()

        if (!session.isNullOrEmpty()) {
            loadTakenSeats(session)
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
                        toggleSeat(seatNumber)
                    }
                }

                seatButtons[seatNumber] = button
                rowLayout.addView(button)
            }

            container.addView(rowLayout)
        }
    }

    /** Загружает занятые места для выбранного сеанса. */
    private fun loadTakenSeats(session: String) {

        seatsLoadJob?.cancel()

        seatsLoadJob = lifecycleScope.launch {

            val database = CinemaDB.getDatabase(this@PurchaseActivity)

            val taken = database.ticketDao()
                .getTakenSeats(filmTitle, session)

            // Пока запрос выполнялся, пользователь мог сменить сеанс.
            val currentSession = sessionSpinner.selectedItem?.toString()

            if (currentSession != null && currentSession != session) {
                return@launch
            }

            takenSeats = taken.toSet()
            selectedSeats.clear()

            seatButtons.keys.forEach { renderSeat(it) }
            updateSelectionUi()
        }
    }

    private fun toggleSeat(seat: String) {

        if (takenSeats.contains(seat)) {
            Toast.makeText(
                this,
                "Место $seat уже продано",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (!selectedSeats.add(seat)) {
            selectedSeats.remove(seat)
        }

        renderSeat(seat)
        updateSelectionUi()
    }

    private fun renderSeat(seat: String) {

        val button = seatButtons[seat] ?: return

        when {
            takenSeats.contains(seat) -> {
                button.isEnabled = false
                button.alpha = 0.55f
                button.setBackgroundColor(Color.rgb(130, 55, 65))
            }

            selectedSeats.contains(seat) -> {
                button.isEnabled = true
                button.alpha = 1f
                button.setBackgroundColor(Color.rgb(38, 155, 104))
            }

            else -> {
                button.isEnabled = true
                button.alpha = 1f
                button.setBackgroundColor(Color.rgb(65, 65, 85))
            }
        }
    }

    private fun updateSelectionUi() {

        val count = selectedSeats.size

        selectedSeatText.text = if (count == 0) {
            "Места не выбраны"
        } else {
            "Выбрано мест: $count — " +
                selectedSeats.joinToString(", ")
        }

        purchasePriceText.text = if (count == 0) {
            "Цена билета: $ticketPrice ₽"
        } else {
            "Итого: ${ticketPrice * count} ₽ · " +
                "$count ${ticketsWord(count)}"
        }
    }

    private fun ticketsWord(count: Int): String {

        val mod100 = count % 100
        val mod10 = count % 10

        return when {
            mod100 in 11..14 -> "билетов"
            mod10 == 1 -> "билет"
            mod10 in 2..4 -> "билета"
            else -> "билетов"
        }
    }

    private fun confirmPurchase(userId: Int) {

        val session = sessionSpinner.selectedItem?.toString().orEmpty()
        val seats = selectedSeats.toList()

        if (session.isEmpty()) {
            Toast.makeText(
                this,
                "Выберите сеанс",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (seats.isEmpty()) {
            Toast.makeText(
                this,
                "Сначала выберите хотя бы одно место",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val date = SimpleDateFormat(
            "dd.MM.yyyy HH:mm",
            Locale.getDefault()
        ).format(Date())

        lifecycleScope.launch {

            val database = CinemaDB.getDatabase(this@PurchaseActivity)

            try {

                // Одна транзакция: либо создаётся покупка и все её билеты,
                // либо не создаётся ничего.
                val purchaseId = database.withTransaction {

                    // Повторная проверка уже внутри транзакции:
                    // место мог купить другой пользователь, пока мы выбирали.
                    val alreadyTaken = seats.firstOrNull { seat ->
                        database.ticketDao()
                            .isSeatTaken(filmTitle, session, seat)
                    }

                    if (alreadyTaken != null) {
                        throw SeatAlreadyTakenException(alreadyTaken)
                    }

                    val newPurchaseId = database.purchaseDao()
                        .insertPurchase(
                            Purchase(
                                userId = userId,
                                filmTitle = filmTitle,
                                sessionTime = session,
                                purchaseDate = date,
                                totalPrice = ticketPrice * seats.size
                            )
                        )
                        .toInt()

                    database.ticketDao().insertTickets(
                        seats.map { seat ->
                            Ticket(
                                userId = userId,
                                purchaseId = newPurchaseId,
                                filmTitle = filmTitle,
                                sessionTime = session,
                                seat = seat,
                                price = ticketPrice,
                                purchaseDate = date
                            )
                        }
                    )

                    newPurchaseId
                }

                showSuccess(purchaseId, session, seats, date)

            } catch (e: SeatAlreadyTakenException) {

                Toast.makeText(
                    this@PurchaseActivity,
                    "Место ${e.seat} уже продано. Выберите другое.",
                    Toast.LENGTH_LONG
                ).show()

                loadTakenSeats(session)

            } catch (e: SQLiteConstraintException) {

                // Страховка на случай гонки: уникальный индекс
                // не даст продать одно место дважды.
                Toast.makeText(
                    this@PurchaseActivity,
                    "Одно из выбранных мест уже продано. Выберите другие.",
                    Toast.LENGTH_LONG
                ).show()

                loadTakenSeats(session)
            }
        }
    }

    private fun showSuccess(
        purchaseId: Int,
        session: String,
        seats: List<String>,
        date: String
    ) {

        MaterialAlertDialogBuilder(this)
            .setTitle("Покупка успешна!")
            .setMessage(
                "Покупка №$purchaseId\n" +
                "Фильм: $filmTitle\n" +
                "Сеанс: $session\n" +
                "Места: ${seats.joinToString(", ")}\n" +
                "Билетов: ${seats.size}\n" +
                "Сумма: ${ticketPrice * seats.size} ₽\n" +
                "Дата: $date"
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
            .setNegativeButton("Купить ещё") { _, _ ->
                loadTakenSeats(session)
            }
            .show()
    }

    private val Int.dp: Int
        get() = (this * resources.displayMetrics.density).toInt()
}

private class SeatAlreadyTakenException(val seat: String) :
    Exception("Место $seat уже продано")
