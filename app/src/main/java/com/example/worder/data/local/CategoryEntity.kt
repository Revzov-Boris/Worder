package com.example.worder.data.local

import androidx.room.Entity
import com.example.worder.data.CategoryDto

/** The ID is only unique inside a language; language + ID is the Room primary key. */
@Entity(tableName = "categories", primaryKeys = ["language", "id"])
data class CategoryEntity(
    val language: String,
    val id: Int,
    val name: String,
    val description: String?,
    val countOfWord: Int,
    val sortOrder: Int
) {
    fun toDto() = CategoryDto(id, name, description, countOfWord)
}

@Entity(tableName = "category_pages", primaryKeys = ["language"])
data class CategoryPageEntity(
    val language: String,
    val nextPage: Int,
    val hasMore: Boolean
)
