package com.hfad.swipe_world
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {

    @Query("SELECT * FROM word_table")
    fun getAllWords(): Flow<List<Word>>

    @Query("UPDATE word_table SET level = :newLevel WHERE id = :wordId")
    suspend fun updateWordLevel(wordId: Int, newLevel: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWords(words: List<Word>)

    @Query("UPDATE word_table SET isFavorite = :isFavorite WHERE id = :wordId")
    suspend fun updateFavorite(wordId: Int, isFavorite: Boolean)
}
