package com.example.finalproject.page.product.list

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalproject.R
import com.example.finalproject.data.local.datastore.SessionDataStore
import com.example.finalproject.data.remote.dto.product.ProductUpdateDTO
import com.example.finalproject.data.repository.product.ProductRepository
import com.example.finalproject.domain.usecase.CsvImportUseCase
import com.example.finalproject.domain.usecase.PdfExportUseCase
import com.example.finalproject.model.Product
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonPrimitive
import javax.inject.Inject

@HiltViewModel
class ProductListViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val pdfExportUseCase: PdfExportUseCase,
    private val csvImportUseCase: CsvImportUseCase,
    private val sessionDataStore: SessionDataStore,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductListUiState())
    val uiState: StateFlow<ProductListUiState> = _uiState.asStateFlow()

    fun onEvent(event: ProductListUiEvent) {
        when (event) {
            is ProductListUiEvent.LoadProducts -> {
                loadProductsByCategory(event.idUser, event.idCategory, event.catName)
            }
            is ProductListUiEvent.OnSearchQueryChanged -> {
                updateSearchQuery(event.query)
            }
            is ProductListUiEvent.OnSearchSubmitted -> {
                executeSearch(event.query)
            }
            is ProductListUiEvent.OnIncreaseQuantity -> {
                updateProductQuantity(event.product, event.product.proAmount + 1)
            }
            is ProductListUiEvent.OnDecreaseQuantity -> {
                if (event.product.proAmount > 0) {
                    updateProductQuantity(event.product, event.product.proAmount - 1)
                }
            }
            is ProductListUiEvent.OnExportPdfClick -> {
                exportPdf(event.uri)
            }
            is ProductListUiEvent.OnImportCsvClick -> {
                importCsv(event.uri)
            }
        }
    }

    private fun loadProductsByCategory(
        idUser: String,
        idCategory: String,
        catName: String,
        initialError: String? = null
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = initialError,
                    idCategory = idCategory,
                    catName = catName
                )
            }

            val result = productRepository.getProductByUser()

            result.onSuccess { productListDTO ->
                val categoryProductsDTO = productListDTO.filter { it.idCategory == idCategory }
                val mappedProducts = categoryProductsDTO.map { dto ->
                    Product(
                        idProduct = dto.idProduct,
                        proName = dto.proName,
                        proAmount = dto.proAmount,
                        proPrice = dto.proPrice,
                        proMarketName = dto.proMarketName,
                        proStatus = dto.proStatus,
                        imageUrl = dto.imageUrl,
                        idUser = dto.idUser,
                        dynamicAttributes = dto.dynamicAttributes.mapValues { (_, value) ->
                            (value as? JsonPrimitive)?.content ?: value.toString()
                        },
                        idCategory = dto.idCategory
                    )
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        products = mappedProducts,
                        filteredProducts = mappedProducts
                    )
                }
            }

            result.onFailure { e ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage
                            ?: context.getString(R.string.error_load_category_products)
                    )
                }
            }
        }
    }

    private fun updateSearchQuery(query: String) {
        _uiState.update { currentState ->
            val filtered = if (query.isBlank()) {
                currentState.products
            } else {
                currentState.products.filter { product ->
                    product.proName.contains(query, ignoreCase = true) ||
                            product.proMarketName.contains(query, ignoreCase = true) ||
                            product.dynamicAttributes.values.any { it.toString().contains(query, ignoreCase = true) }
                }
            }
            val suggestions = if (query.isBlank()) {
                emptyList()
            } else {
                currentState.products
                    .map { it.proName }
                    .filter { it.contains(query, ignoreCase = true) }
                    .distinct()
                    .take(5)
            }

            currentState.copy(
                searchQuery = query,
                filteredProducts = filtered,
                searchSuggestions = suggestions
            )
        }
    }

    private fun executeSearch(query: String) {
        updateSearchQuery(query)
    }

    private fun updateProductQuantity(product: Product, newAmount: Int) {
        if (newAmount < 0 || product.proAmount == newAmount) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val updateDTO = ProductUpdateDTO(
                idProduct = product.idProduct,
                proName = product.proName,
                proAmount = newAmount,
                proPrice = product.proPrice,
                proMarketName = product.proMarketName,
                proStatus = product.proStatus?.ifBlank { "NINGUNO" } ?: "NINGUNO",
                imageUrl = product.imageUrl ?: "",
                idCategory = product.idCategory,
                idUser = product.idUser,
                dynamicAttributes = product.dynamicAttributes.mapValues { (_, value) ->
                    JsonPrimitive(value)
                }
            )
            val result = productRepository.updateProduct(updateDTO)

            result.onSuccess {
                _uiState.update { currentState ->
                    val updatedProducts = currentState.products.map {
                        if (it.idProduct == product.idProduct) it.copy(proAmount = newAmount) else it
                    }
                    val updatedFiltered = currentState.filteredProducts.map {
                        if (it.idProduct == product.idProduct) it.copy(proAmount = newAmount) else it
                    }
                    currentState.copy(
                        isLoading = false,
                        products = updatedProducts,
                        filteredProducts = updatedFiltered
                    )
                }
            }

            result.onFailure { e ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage
                            ?: context.getString(R.string.error_update_quantity)
                    )
                }
            }
        }
    }

    private fun exportPdf(uri: Uri) {
        val currentProducts = _uiState.value.filteredProducts
        if (currentProducts.isEmpty()) {
            _uiState.update {
                it.copy(errorMessage = context.getString(R.string.error_no_products_to_export))
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = pdfExportUseCase(uri, currentProducts)

            result.onSuccess {
                _uiState.update { it.copy(isLoading = false) }
            }

            result.onFailure { e ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = context.getString(
                            R.string.error_export_pdf_format,
                            e.message ?: ""
                        )
                    )
                }
            }
        }
    }

    private fun importCsv(uri: Uri) {
        val state = _uiState.value
        val idCategory = state.idCategory

        viewModelScope.launch {
            val idUser = sessionDataStore.getUserId()
            if (idUser.isNullOrBlank()) {
                _uiState.update {
                    it.copy(errorMessage = context.getString(R.string.error_session_not_started))
                }
                return@launch
            }

            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val parseResult = csvImportUseCase(uri, idCategory, idUser)

            parseResult.onSuccess { parsedProducts ->
                if (parsedProducts.isEmpty()) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = context.getString(R.string.error_csv_empty)
                        )
                    }
                    return@onSuccess
                }

                var createdCount = 0
                var failedCount = 0

                for (dto in parsedProducts) {
                    val createResult = productRepository.createProduct(dto)
                    if (createResult.isSuccess) {
                        createdCount++
                    } else {
                        failedCount++
                    }
                }

                val errorMsg = if (failedCount > 0) {
                    context.getString(
                        R.string.error_csv_partial_import_format,
                        createdCount,
                        parsedProducts.size
                    )
                } else {
                    null
                }

                if (createdCount > 0) {
                    loadProductsByCategory(idUser, idCategory, state.catName, initialError = errorMsg)
                } else {
                    _uiState.update { it.copy(isLoading = false, errorMessage = errorMsg) }
                }
            }

            parseResult.onFailure { e ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message
                            ?: context.getString(R.string.error_read_file)
                    )
                }
            }
        }
    }
}