package com.hfad.swipe_world
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// Теперь уникальность проверяется по связке "Слово + Язык"
@Entity(tableName = "word_table", indices = [Index(value = ["wordText", "language"], unique = true)])
data class Word(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val wordText: String, // Было english
    val translation: String,
    val level: Int = 0,
    val isFavorite: Boolean = false,
    val language: String // НОВОЕ ПОЛЕ: "en" для английского, "pl" для польского
)