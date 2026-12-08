package com.example.individualproject

suspend fun CinemaDB.ensureDemoData() {

    if (userDao().count() == 0) {

        userDao().insert(
            User(
                id = 1,
                login = "admin",
                email = "admin@cinema.ru",
                password = "admin123",
                nickname = "админ"
            )
        )

        userDao().insert(
            User(
                id = 2,
                login = "anna",
                email = "anna@cinema.ru",
                password = "anna123",
                nickname = "Анна"
            )
        )
    }

    if (reviewDao().count() == 0) {

        reviewDao().insert(
            Review(
                userId = 1,
                filmTitle = "Дюна: Часть вторая",
                rating = 9,
                text = "Круто фильм",
                date = "12.05.2026"
            )
        )

        reviewDao().insert(
            Review(
                userId = 1,
                filmTitle = "Интерстеллар",
                rating = 10,
                text = "ТОп",
                date = "28.04.2026"
            )
        )

        reviewDao().insert(
            Review(
                userId = 2,
                filmTitle = "Оппенгеймер",
                rating = 8,
                text = "Пересмотрю",
                date = "03.05.2026"
            )
        )

        reviewDao().insert(
            Review(
                userId = 2,
                filmTitle = "Начало",
                rating = 9,
                text = "имба",
                date = "19.04.2026"
            )
        )
    }


    ticketDao().assignOrphanTickets(1)
}
