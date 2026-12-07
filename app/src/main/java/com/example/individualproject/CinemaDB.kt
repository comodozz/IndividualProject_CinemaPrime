package com.example.individualproject

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [User::class, Ticket::class, Review::class],
    version = 2,
    exportSchema = true
)
abstract class CinemaDB : RoomDatabase() {

    abstract fun userDao(): UserDao

    abstract fun ticketDao(): TicketDao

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

        fun getDatabase(context: Context): CinemaDB {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CinemaDB::class.java,
                    "cinema_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
