package com.example.individualproject

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [User::class, Ticket::class, Purchase::class, Review::class],
    version = 3,
    exportSchema = true
)
abstract class CinemaDB : RoomDatabase() {

    abstract fun userDao(): UserDao

    abstract fun ticketDao(): TicketDao

    abstract fun purchaseDao(): PurchaseDao

    abstract fun reviewDao(): ReviewDao

    companion object {

        @Volatile
        private var INSTANCE: CinemaDB? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `users` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`login` TEXT NOT NULL, " +
                    "`email` TEXT NOT NULL, " +
                    "`password` TEXT NOT NULL, " +
                    "`nickname` TEXT NOT NULL)"
                )

                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_users_login` " +
                    "ON `users` (`login`)"
                )

                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_users_email` " +
                    "ON `users` (`email`)"
                )

                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `reviews` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`userId` INTEGER NOT NULL, " +
                    "`filmTitle` TEXT NOT NULL, " +
                    "`rating` INTEGER NOT NULL, " +
                    "`text` TEXT NOT NULL, " +
                    "`date` TEXT NOT NULL)"
                )

                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_reviews_userId` " +
                    "ON `reviews` (`userId`)"
                )

                db.execSQL(
                    "ALTER TABLE `tickets` " +
                    "ADD COLUMN `userId` INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        /**
         * 2 -> 3: появляется покупка, которая может содержать несколько билетов,
         * и уникальный индекс «фильм + сеанс + место».
         */
        private val MIGRATION_2_3 = object : Migration(2, 3) {

            override fun migrate(db: SupportSQLiteDatabase) {

                // Старая версия разрешала продавать одно место много раз.
                // Перед созданием уникального индекса оставляем по одному
                // билету на каждое место (самый первый).
                db.execSQL(
                    "DELETE FROM `tickets` WHERE `id` NOT IN (" +
                    "SELECT MIN(`id`) FROM `tickets` " +
                    "GROUP BY `filmTitle`, `sessionTime`, `seat`)"
                )

                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `purchases` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`userId` INTEGER NOT NULL, " +
                    "`filmTitle` TEXT NOT NULL, " +
                    "`sessionTime` TEXT NOT NULL, " +
                    "`purchaseDate` TEXT NOT NULL, " +
                    "`totalPrice` INTEGER NOT NULL)"
                )

                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_purchases_userId` " +
                    "ON `purchases` (`userId`)"
                )

                // Каждый старый билет становится отдельной покупкой.
                // id покупки совпадает с id билета, чтобы связать их одним UPDATE.
                db.execSQL(
                    "INSERT INTO `purchases` " +
                    "(`id`, `userId`, `filmTitle`, `sessionTime`, " +
                    "`purchaseDate`, `totalPrice`) " +
                    "SELECT `id`, `userId`, `filmTitle`, `sessionTime`, " +
                    "`purchaseDate`, `price` FROM `tickets`"
                )

                db.execSQL(
                    "ALTER TABLE `tickets` " +
                    "ADD COLUMN `purchaseId` INTEGER NOT NULL DEFAULT 0"
                )

                db.execSQL(
                    "UPDATE `tickets` SET `purchaseId` = `id`"
                )

                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_tickets_userId` " +
                    "ON `tickets` (`userId`)"
                )

                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_tickets_purchaseId` " +
                    "ON `tickets` (`purchaseId`)"
                )

                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS " +
                    "`index_tickets_filmTitle_sessionTime_seat` " +
                    "ON `tickets` (`filmTitle`, `sessionTime`, `seat`)"
                )
            }
        }

        fun getDatabase(context: Context): CinemaDB {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CinemaDB::class.java,
                    "cinema_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
