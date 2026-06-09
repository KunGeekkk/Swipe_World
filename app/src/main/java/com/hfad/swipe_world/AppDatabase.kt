package com.hfad.swipe_world
import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Word::class], version = 4, exportSchema = false) // ВЕРСИЯ 4
abstract class AppDatabase : RoomDatabase() {
    abstract fun wordDao(): WordDao
}