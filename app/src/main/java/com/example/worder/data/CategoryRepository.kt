package com.example.worder.data

import android.content.Context
import androidx.room.withTransaction
import com.example.worder.data.local.CategoryEntity
import com.example.worder.data.local.CategoryPageEntity
import com.example.worder.data.local.WorderDatabase
import com.example.worder.service.CategoryApiClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** API -> Room. The UI observes Room only, never a separately held copy of network data. */
class CategoryRepository(context: Context) {
    private val database = WorderDatabase.get(context)
    private val dao = database.categoryDao()

    fun observe(language: String): Flow<List<CategoryDto>> =
        dao.observeCategories(language).map { rows -> rows.map { it.toDto() } }

    suspend fun hasCachedData(language: String) = dao.count(language) > 0
    suspend fun pagination(language: String) = dao.page(language)

    /** Force a fresh first page; preserve old cache if the network request fails. */
    suspend fun refresh(language: String, pageSize: Int = 3) {
        val response = CategoryApiClient.categoryApi.getCategories(language.lowercase(), 0, pageSize)
        database.withTransaction {
            dao.deleteLanguage(language)
            dao.upsert(response.content.mapIndexed { index, dto -> dto.toEntity(language, index) })
            dao.upsertPage(CategoryPageEntity(language, 1, !response.last && response.totalPages > 1))
        }
    }

    /** Fetch and persist next page as one transaction. */
    suspend fun loadMore(language: String, pageSize: Int = 3) {
        val pagination = dao.page(language) ?: return
        if (!pagination.hasMore) return
        val response = CategoryApiClient.categoryApi.getCategories(language.lowercase(), pagination.nextPage, pageSize)
        database.withTransaction {
            val startOrder = dao.count(language)
            dao.upsert(response.content.mapIndexed { index, dto -> dto.toEntity(language, startOrder + index) })
            dao.upsertPage(CategoryPageEntity(language, pagination.nextPage + 1, !response.last && pagination.nextPage + 1 < response.totalPages))
        }
    }

    // CRUD methods, also useful for demonstrating edits through UI/tests/Database Inspector.
    suspend fun insert(language: String, category: CategoryDto) = dao.upsert(listOf(category.toEntity(language, dao.count(language))))
    suspend fun update(language: String, category: CategoryDto) =
        dao.update(language, category.id, category.name, category.description, category.countOfWord)
    suspend fun delete(language: String, id: Int) = dao.delete(language, id)

    private fun CategoryDto.toEntity(lang: String, order: Int) =
        CategoryEntity(lang, id, name, description, countOfWord, order)
}
