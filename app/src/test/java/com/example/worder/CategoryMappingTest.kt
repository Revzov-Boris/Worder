package com.example.worder

import com.example.worder.data.CategoryDto
import com.example.worder.data.toEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class CategoryMappingTest {

    @Test
    fun dtoToEntity_correctConversion() {
        val dto = CategoryDto(
            id = 1,
            name = "Животные",
            description = "Названия животных",
            countOfWord = 20
        )

        val entity = dto.toEntity("Английский", 0)

        assertEquals(1, entity.id)
        assertEquals("Животные", entity.name)
        assertEquals("Названия животных", entity.description)
        assertEquals(20, entity.countOfWord)
        assertEquals("Английский", entity.language)
        assertEquals(0, entity.sortOrder)
    }

    @Test
    fun entityToDto_correctConversion() {
        val entity = CategoryDto(
            id = 2,
            name = "Еда",
            description = "Продукты питания",
            countOfWord = 35
        ).toEntity("Немецкий", 1)

        val dto = entity.toDto()

        assertEquals(2, dto.id)
        assertEquals("Еда", dto.name)
        assertEquals("Продукты питания", dto.description)
        assertEquals(35, dto.countOfWord)
    }

    @Test
    fun dtoToEntityToDto_preservesData() {
        val original = CategoryDto(
            id = 3,
            name = "Путешествия",
            description = null,
            countOfWord = 15
        )

        val restored = original
            .toEntity("Английский", 2)
            .toDto()

        assertEquals(original, restored)
    }
}