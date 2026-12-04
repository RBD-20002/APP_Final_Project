package com.example.finalproject.data.repository.category

import com.example.finalproject.data.local.datastore.SessionDataStore
import com.example.finalproject.data.remote.api.CategoryApiService
import com.example.finalproject.data.remote.dto.category.CategoryCreateDTO
import com.example.finalproject.data.remote.dto.category.CategoryResponseDTO
import com.example.finalproject.data.remote.dto.category.CategoryUpdateDTO
import com.example.finalproject.data.repository.safeApiCall

class CategoryRepositoryImpl(
    private val categoryApiService: CategoryApiService
) : CategoryRepository {

    override suspend fun getCategories(): Result<List<CategoryResponseDTO>> {
        return safeApiCall("Error al obtener las categorías") {
            categoryApiService.getCategories()
        }
    }

    override suspend fun createCategory(catName: String, catIconKey: String): Result<CategoryResponseDTO> {
        val request = CategoryCreateDTO(catName = catName, catIconKey = catIconKey)
        return safeApiCall("Error al crear la categoría") {
            categoryApiService.createCategory(request)
        }
    }

    override suspend fun updateCategory(idCategory: String, catName: String, catIconKey: String): Result<CategoryResponseDTO> {
        val request = CategoryUpdateDTO(idCategory = idCategory, catName = catName, catIconKey = catIconKey)
        return safeApiCall("Error al actualizar la categoría") {
            categoryApiService.updateCategory(request)
        }
    }

    override suspend fun getCategoryById(idCategory: String): Result<CategoryResponseDTO> {
        return safeApiCall("Categoría no encontrada") {
            categoryApiService.getCategoryById(idCategory)
        }
    }
}