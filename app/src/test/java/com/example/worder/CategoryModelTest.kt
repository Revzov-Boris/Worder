package com.example.worder

import com.example.worder.data.CategoryDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class CategoryModelTest {

    @Test
    fun categoryCreation_hasCorrectInitialValues() {
        val category = CategoryDto(
            id = 1,
            name = "Животные",
            description = "Названия видов животных",
            countOfWord = 20
        )

        assertEquals(1, category.id)
        assertEquals("Животные", category.name)
        assertEquals("Названия видов животных", category.description)
        assertEquals(20, category.countOfWord)
    }

    @Test
    fun categoryCopy_changesNameAndWordCount() {
        val original = CategoryDto(
            id = 1,
            name = "Животные",
            description = "Названия животных",
            countOfWord = 20
        )

        val updated = original.copy(
            name = "Домашние животные",
            countOfWord = 35
        )

        assertEquals("Домашние животные", updated.name)
        assertEquals(35, updated.countOfWord)
        assertEquals(original.id, updated.id)
        assertEquals(original.description, updated.description)
        assertNotEquals(original, updated)
    }

    @Test
    fun categoryCopy_doesNotModifyOriginal() {
        val original = CategoryDto(
            id = 1,
            name = "Животные",
            description = "Названия животных",
            countOfWord = 20
        )

        val updated = original.copy(
            name = "Дикие животные",
            countOfWord = 50
        )

        assertEquals("Животные", original.name)
        assertEquals(20, original.countOfWord)

        assertEquals("Дикие животные", updated.name)
        assertEquals(50, updated.countOfWord)
    }
}