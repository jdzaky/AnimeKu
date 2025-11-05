package com.example.animeku

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.util.*

class DatabaseHelper private constructor(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "animeku.db"
        private const val DATABASE_VERSION = 2

        const val TABLE_RECENTLY_WATCHED = "recently_watched"
        const val COLUMN_ID = "id"
        const val COLUMN_USER_ID = "user_id"
        const val COLUMN_ANIME_ID = "anime_id"
        const val COLUMN_EPISODE_ID = "episode_id"
        const val COLUMN_ANIME_TITLE = "anime_title"
        const val COLUMN_EPISODE_TITLE = "episode_title"
        const val COLUMN_THUMBNAIL = "thumbnail"
        const val COLUMN_TIMESTAMP = "timestamp"

        const val TABLE_USER_ANIME = "user_anime"
        const val COLUMN_TITLE = "title"
        const val COLUMN_POSTER = "poster"
        const val COLUMN_STATUS = "status"
        const val COLUMN_USER_RATING = "user_rating"
        const val COLUMN_MAL_RATING = "mal_rating"
        const val COLUMN_DATE_ADDED = "date_added"

        @Volatile
        private var instance: DatabaseHelper? = null

        fun getInstance(context: Context): DatabaseHelper {
            return instance ?: synchronized(this) {
                instance ?: DatabaseHelper(context.applicationContext).also { instance = it }
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        // User table
        db.execSQL("""
            CREATE TABLE users (
                id TEXT PRIMARY KEY,
                username TEXT UNIQUE NOT NULL,
                email TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL
            )
        """)

        // User Anime (Watchlist) table with both ratings
        db.execSQL("""
            CREATE TABLE user_anime (
                id TEXT PRIMARY KEY,
                user_id TEXT NOT NULL,
                anime_id TEXT NOT NULL,
                title TEXT NOT NULL,
                poster TEXT,
                status TEXT NOT NULL,
                user_rating INTEGER,
                mal_rating REAL,
                date_added INTEGER NOT NULL,
                FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
                UNIQUE (user_id, anime_id)
            )
        """)

        // Buat tabel recently_watched
        db.execSQL("""
        CREATE TABLE $TABLE_RECENTLY_WATCHED (
            $COLUMN_ID TEXT PRIMARY KEY,
            $COLUMN_USER_ID TEXT NOT NULL,
            $COLUMN_ANIME_ID TEXT NOT NULL,
            $COLUMN_EPISODE_ID TEXT NOT NULL,
            $COLUMN_EPISODE_TITLE TEXT,
            $COLUMN_ANIME_TITLE TEXT,
            $COLUMN_THUMBNAIL TEXT,
            $COLUMN_TIMESTAMP INTEGER
        )
    """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_RECENTLY_WATCHED")
        db.execSQL("DROP TABLE IF EXISTS user_anime")
        db.execSQL("DROP TABLE IF EXISTS users")
        onCreate(db)
    }

    // User methods
    fun insertUser(user: User): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("id", user.id)
            put("username", user.username)
            put("email", user.email)
            put("password", user.password)
        }
        return db.insert("users", null, values)
    }

    fun getUserRating(userId: String, animeId: String): Int {
        val db = this.readableDatabase
        val cursor = db.query(
            "user_anime",
            arrayOf("user_rating"),
            "user_id = ? AND anime_id = ?",
            arrayOf(userId, animeId),
            null, null, null
        )

        val rating = if (cursor.moveToFirst() && !cursor.isNull(0)) {
            cursor.getInt(0)
        } else {
            0
        }
        cursor.close()
        return rating
    }


    fun getUserByUsername(username: String): User? {
        val db = this.readableDatabase
        val cursor = db.query(
            "users",
            arrayOf("id", "username", "email", "password"),
            "username = ?",
            arrayOf(username),
            null, null, null
        )

        return if (cursor.moveToFirst()) {
            val user = User(
                id = cursor.getString(0),
                username = cursor.getString(1),
                email = cursor.getString(2),
                password = cursor.getString(3)
            )
            cursor.close()
            user
        } else {
            cursor.close()
            null
        }
    }

    fun getUserByEmail(email: String): User? {
        val db = this.readableDatabase
        val cursor = db.query(
            "users",
            arrayOf("id", "username", "email", "password"),
            "email = ?",
            arrayOf(email),
            null, null, null
        )

        return if (cursor.moveToFirst()) {
            val user = User(
                id = cursor.getString(0),
                username = cursor.getString(1),
                email = cursor.getString(2),
                password = cursor.getString(3)
            )
            cursor.close()
            user
        } else {
            cursor.close()
            null
        }
    }

    fun addToRecentlyWatched(recentlyWatched: RecentlyWatchedEpisode): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_ID, recentlyWatched.id ?: UUID.randomUUID().toString())
            put(COLUMN_USER_ID, recentlyWatched.userId)
            put(COLUMN_ANIME_ID, recentlyWatched.animeId)
            put(COLUMN_EPISODE_ID, recentlyWatched.episodeId)
            put(COLUMN_ANIME_TITLE, recentlyWatched.animeTitle)
            put(COLUMN_EPISODE_TITLE, recentlyWatched.episodeTitle)
            put(COLUMN_THUMBNAIL, recentlyWatched.thumbnailUrl)
            put(COLUMN_TIMESTAMP, recentlyWatched.watchedAt ?: System.currentTimeMillis())
        }

        // Cek apakah episode sudah ada di recently watched
        val cursor = db.query(
            TABLE_RECENTLY_WATCHED,
            arrayOf(COLUMN_ID),
            "$COLUMN_USER_ID = ? AND $COLUMN_ANIME_ID = ? AND $COLUMN_EPISODE_ID = ?",
            arrayOf(recentlyWatched.userId, recentlyWatched.animeId, recentlyWatched.episodeId),
            null, null, null
        )

        val result: Long

        if (cursor.moveToFirst()) {
            // Update jika sudah ada
            val id = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ID))
            result = db.update(
                TABLE_RECENTLY_WATCHED,
                values,
                "$COLUMN_ID = ?",
                arrayOf(id)
            ).toLong()
        } else {
            // Insert jika belum ada
            result = db.insertWithOnConflict(
                TABLE_RECENTLY_WATCHED,
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE
            )
        }

        cursor.close()
        return result
    }

    // Tambahkan metode untuk mendapatkan recently watched episodes
    fun getRecentlyWatchedEpisodes(userId: String, limit: Int = 10): List<RecentlyWatchedEpisode> {
        val recentlyWatched = mutableListOf<RecentlyWatchedEpisode>()
        val db = readableDatabase

        val cursor = db.query(
            TABLE_RECENTLY_WATCHED,
            null,
            "$COLUMN_USER_ID = ?",
            arrayOf(userId),
            null,
            null,
            "$COLUMN_TIMESTAMP DESC",
            limit.toString()
        )

        while (cursor.moveToNext()) {
            val recentEpisode = RecentlyWatchedEpisode(
                id = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                userId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                animeId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ANIME_ID)),
                episodeId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EPISODE_ID)),
                animeTitle = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ANIME_TITLE)),
                episodeTitle = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EPISODE_TITLE)),
                thumbnailUrl = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_THUMBNAIL)),
                watchedAt = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP))
            )
            recentlyWatched.add(recentEpisode)
        }

        cursor.close()
        return recentlyWatched
    }

    // Mendapatkan anime dengan status tertentu
    fun getUserAnimeByStatus(userId: String, status: String): List<UserAnime> {
        val userAnimes = mutableListOf<UserAnime>()
        val db = readableDatabase

        val selection = "$COLUMN_USER_ID = ? AND $COLUMN_STATUS = ?"
        val selectionArgs = arrayOf(userId, status)

        val cursor = db.query(
            TABLE_USER_ANIME,
            null,
            selection,
            selectionArgs,
            null,
            null,
            null
        )

        while (cursor.moveToNext()) {
            val id = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ID))
            val animeId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ANIME_ID))
            val title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE))
            val poster = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_POSTER))
            val animeStatus = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS))
            val userRating = if (cursor.isNull(cursor.getColumnIndexOrThrow(COLUMN_USER_RATING))) {
                null
            } else {
                cursor.getFloat(cursor.getColumnIndexOrThrow(COLUMN_USER_RATING))
            }
            val malRating = if (cursor.isNull(cursor.getColumnIndexOrThrow(COLUMN_MAL_RATING))) {
                null
            } else {
                cursor.getFloat(cursor.getColumnIndexOrThrow(COLUMN_MAL_RATING))
            }

            val userAnime = UserAnime(
                id = id,
                userId = userId,
                animeId = animeId,
                title = title,
                poster = poster,
                status = animeStatus,
                userRating = userRating,
                malRating = malRating
            )
            userAnimes.add(userAnime)
        }

        cursor.close()
        return userAnimes
    }


    fun getUserById(userId: String): User? {
        val db = this.readableDatabase
        val cursor = db.query(
            "users",
            arrayOf("id", "username", "email", "password"),
            "id = ?",
            arrayOf(userId),
            null, null, null
        )

        return if (cursor.moveToFirst()) {
            val user = User(
                id = cursor.getString(0),
                username = cursor.getString(1),
                email = cursor.getString(2),
                password = cursor.getString(3)
            )
            cursor.close()
            user
        } else {
            cursor.close()
            null
        }
    }

    fun updateUser(user: User): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("username", user.username)
            put("email", user.email)
            put("password", user.password)
        }
        return db.update("users", values, "id = ?", arrayOf(user.id))
    }

    // Watchlist methods with support for both ratings
    fun addAnimeToWatchlist(userAnime: UserAnime): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("id", userAnime.id)
            put("user_id", userAnime.userId)
            put("anime_id", userAnime.animeId)
            put("title", userAnime.title)
            put("poster", userAnime.poster)
            put("status", userAnime.status)
            put("user_rating", userAnime.userRating)
            put("mal_rating", userAnime.malRating)
            put("date_added", userAnime.dateAdded)
        }
        return db.insert("user_anime", null, values)
    }

    fun addAnimeToCompleted(userAnime: UserAnime): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("id", userAnime.id)
            put("user_id", userAnime.userId)
            put("anime_id", userAnime.animeId)
            put("title", userAnime.title)
            put("poster", userAnime.poster)
            put("status", "completed")
            put("user_rating", userAnime.userRating)
            put("mal_rating", userAnime.malRating)
            put("date_added", userAnime.dateAdded ?: System.currentTimeMillis())
        }

        // Cek apakah anime sudah ada di watchlist untuk user tersebut
        val cursor = db.query(
            TABLE_USER_ANIME,
            arrayOf("id"),
            "$COLUMN_USER_ID = ? AND $COLUMN_ANIME_ID = ?",
            arrayOf(userAnime.userId, userAnime.animeId),
            null, null, null
        )

        val result: Long

        if (cursor.count > 0) {
            // Jika anime sudah ada, update statusnya menjadi completed
            result = db.update(
                TABLE_USER_ANIME,
                values,
                "$COLUMN_USER_ID = ? AND $COLUMN_ANIME_ID = ?",
                arrayOf(userAnime.userId, userAnime.animeId)
            ).toLong()
        } else {
            // Jika anime belum ada, tambahkan sebagai baru
            result = db.insert(TABLE_USER_ANIME, null, values)
        }

        cursor.close()
        return result
    }


    fun getUserAnime(userId: String): List<UserAnime> {
        val animeList = mutableListOf<UserAnime>()
        val db = this.readableDatabase

        val cursor = db.query(
            "user_anime",
            arrayOf("id", "user_id", "anime_id", "title", "poster", "status", "user_rating", "mal_rating", "date_added"),
            "user_id = ?",
            arrayOf(userId),
            null, null, "date_added DESC"
        )

        if (cursor.moveToFirst()) {
            do {
                val anime = UserAnime(
                    id = cursor.getString(0),
                    userId = cursor.getString(1),
                    animeId = cursor.getString(2),
                    title = cursor.getString(3),
                    poster = cursor.getString(4),
                    status = cursor.getString(5),
                    userRating = if (cursor.isNull(6)) null else cursor.getFloat(6),
                    malRating = if (cursor.isNull(7)) null else cursor.getFloat(7),
                    dateAdded = cursor.getLong(8)
                )
                animeList.add(anime)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return animeList
    }

    fun removeAnimeFromWatchlist(userId: String, animeId: String): Int {
        val db = this.writableDatabase
        return db.delete(
            "user_anime",
            "user_id = ? AND anime_id = ?",
            arrayOf(userId, animeId)
        )
    }

    fun updateAnimeStatus(userId: String, animeId: String, status: String): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("status", status)
        }
        return db.update(
            "user_anime",
            values,
            "user_id = ? AND anime_id = ?",
            arrayOf(userId, animeId)
        )
    }

    fun updateAnimeUserRating(userId: String, animeId: String, rating: Int): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("user_rating", rating)
        }
        return db.update(
            "user_anime",
            values,
            "user_id = ? AND anime_id = ?",
            arrayOf(userId, animeId)
        )
    }

    fun updateAnimeMalRating(userId: String, animeId: String, malRating: Float): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("mal_rating", malRating)
        }
        return db.update(
            "user_anime",
            values,
            "user_id = ? AND anime_id = ?",
            arrayOf(userId, animeId)
        )
    }

    fun isAnimeInWatchlist(userId: String, animeId: String): Boolean {
        val db = this.readableDatabase
        val cursor = db.query(
            "user_anime",
            arrayOf("id"),
            "user_id = ? AND anime_id = ?",
            arrayOf(userId, animeId),
            null, null, null
        )
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }
}
