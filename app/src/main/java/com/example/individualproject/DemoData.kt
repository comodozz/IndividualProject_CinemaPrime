package com.example.individualproject

/**
 * Учебные демо-данные. Создаются один раз при первом входе.
 */
suspend fun CinemaDB.ensureDemoData() {

    if (userDao().count() == 0) {

        userDao().insert(
            User(
                id = 1,
                login = "admin",
                email = "admin@cinema.ru",
                password = "admin123",
                nickname = "Киноман"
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
                text = "Невероятная визуальная часть и музыка. Один из лучших сеансов в этом году.",
                date = "12.05.2026"
            )
        )

        reviewDao().insert(
            Review(
                userId = 1,
                filmTitle = "Интерстеллар",
                rating = 10,
                text = "Пересматриваю каждый раз как в первый. Обязательно к просмотру на большом экране.",
                date = "28.04.2026"
            )
        )

        reviewDao().insert(
            Review(
                userId = 2,
                filmTitle = "Оппенгеймер",
                rating = 8,
                text = "Сильная драма, немного затянутая, но игра актёров на высоте.",
                date = "03.05.2026"
            )
        )

        reviewDao().insert(
            Review(
                userId = 2,
                filmTitle = "Начало",
                rating = 9,
                text = "Люблю фильмы, где нужно думать. Отличная работа Нолана.",
                date = "19.04.2026"
            )
        )
    }

    // Билеты, купленные до появления аккаунтов, отдаём первому пользователю.
    ticketDao().assignOrphanTickets(1)
}
