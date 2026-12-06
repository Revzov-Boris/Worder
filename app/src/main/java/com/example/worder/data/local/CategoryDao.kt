package com.example.worder.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    // Flow is invalidated by Room on INSERT, UPDATE or DELETE, including edits in Database Inspector.
    @Query("SELECT * FROM categories WHERE language = :language ORDER BY sortOrder, id")
    fun observeCategories(language: String): Flow<List<CategoryEntity>>

    @Query("SELECT COUNT(*) FROM categories WHERE language = :language")
    suspend fun count(language: String): Int

    @Query("SELECT * FROM category_pages WHERE language = :language LIMIT 1")
    suspend fun page(language: String): CategoryPageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPage(page: CategoryPageEntity)

    @Query("UPDATE categories SET name = :name, description = :description, countOfWord = :countOfWord WHERE language = :language AND id = :id")
    suspend fun update(language: String, id: Int, name: String, description: String?, countOfWord: Int): Int

    @Query("DELETE FROM categories WHERE language = :language AND id = :id")
    suspend fun delete(language: String, id: Int): Int

    @Query("DELETE FROM categories WHERE language = :language")
    suspend fun deleteLanguage(language: String)
}
