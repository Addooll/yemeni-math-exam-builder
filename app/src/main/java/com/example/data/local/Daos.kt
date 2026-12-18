package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BankQuestionDao {
    @Query("SELECT * FROM bank_questions ORDER BY isFavorite DESC, gradeNumber ASC, id DESC")
    fun observeAll(): Flow<List<BankQuestionEntity>>

    @Query("SELECT COUNT(*) FROM bank_questions")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(question: BankQuestionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(questions: List<BankQuestionEntity>)

    @Update
    suspend fun update(question: BankQuestionEntity)

    @Query("UPDATE bank_questions SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)

    @Query("DELETE FROM bank_questions WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface SavedDocumentDao {
    @Query("SELECT * FROM saved_documents ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<SavedDocumentEntity>>

    @Query("SELECT * FROM saved_documents WHERE docKind = :kind ORDER BY updatedAt DESC")
    fun observeByKind(kind: String): Flow<List<SavedDocumentEntity>>

    @Query("SELECT COUNT(*) FROM saved_documents")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(doc: SavedDocumentEntity): Long

    @Query("DELETE FROM saved_documents WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface LessonPrepDao {
    @Query("SELECT * FROM lesson_preps ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<LessonPrepEntity>>

    @Query("SELECT COUNT(*) FROM lesson_preps")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(prep: LessonPrepEntity): Long

    @Query("DELETE FROM lesson_preps WHERE id = :id")
    suspend fun deleteById(id: Long)
}
