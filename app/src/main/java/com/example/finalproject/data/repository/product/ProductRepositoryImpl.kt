package com.example.finalproject.data.repository.product

import com.example.finalproject.data.local.datastore.SessionDataStore
import com.example.finalproject.data.remote.api.ProductApiService
import com.example.finalproject.data.remote.dto.product.ProductCreateDTO
import com.example.finalproject.data.remote.dto.product.ProductResponseDTO
import com.example.finalproject.data.remote.dto.product.ProductUpdateDTO
import com.example.finalproject.data.repository.safeApiCall
import com.example.finalproject.data.repository.safeUnitApiCall

class ProductRepositoryImpl(
    private val productApiService: ProductApiService,
    private val sessionDataStore: SessionDataStore
) : ProductRepository {

    override suspend fun getProductByUser(): Result<List<ProductResponseDTO>> {
        val idUser = sessionDataStore.getUserId() ?: return Result.failure(Exception("Sesión no iniciada"))
        return safeApiCall("Error al obtener los productos") {
            productApiService.getAllProductsByUser(idUser = idUser)
        }
    }

    override suspend fun getProductByCategory(idCategory: String): Result<List<ProductResponseDTO>> {
        val idUser = sessionDataStore.getUserId() ?: return Result.failure(Exception("Sesión no iniciada"))
        return safeApiCall("Error al obtener los productos") {
            productApiService.getProductsByCategoryAndUser(idCategory = idCategory, idUser = idUser)
        }
    }

    override suspend fun createProduct(product: ProductCreateDTO): Result<ProductResponseDTO> {
        return safeApiCall("Error al crear el producto") {
            productApiService.createProduct(product)
        }
    }

    override suspend fun updateProduct(product: ProductUpdateDTO): Result<ProductResponseDTO> {
        return safeApiCall("Error al actualizar el producto") {
            productApiService.updateProduct(product)
        }
    }

    override suspend fun deleteProduct(idProduct: String): Result<Unit> {
        return safeUnitApiCall("Error al eliminar") {
            productApiService.deleteProduct(idProduct = idProduct)
        }
    }
}