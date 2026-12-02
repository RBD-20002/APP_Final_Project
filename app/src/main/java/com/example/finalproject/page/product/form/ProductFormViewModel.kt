package com.example.finalproject.page.product.form

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalproject.R
import com.example.finalproject.component.AttributeType
import com.example.finalproject.data.local.datastore.SessionDataStore
import com.example.finalproject.data.remote.dto.product.ProductCreateDTO
import com.example.finalproject.data.remote.dto.product.ProductUpdateDTO
import com.example.finalproject.data.repository.product.ProductRepository
import com.example.finalproject.model.DynamicAttributeItem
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
class ProductFormViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val sessionDataStore: SessionDataStore,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductFormUiState())
    val uiState: StateFlow<ProductFormUiState> = _uiState.asStateFlow()

    fun onEvent(event: ProductFormUiEvent) {
        when (event) {
            is ProductFormUiEvent.InitForm -> {
                if (event.idProduct != null) {
                    viewModelScope.launch {
                        _uiState.update {
                            it.copy(
                                isLoading = true,
                                productId = event.idProduct,
                                idCategory = event.idCategory,
                                idUser = event.idUser
                            )
                        }
                        val result = productRepository.getProductByUser()

                        result.onSuccess { list ->
                            val p = list.find { it.idProduct == event.idProduct }
                            if (p != null) {
                                val attributes = p.dynamicAttributes
                                    .filterKeys { !it.equals("ESTADO", ignoreCase = true) }
                                    .map { (key, value) ->
                                        val strVal = (value as? JsonPrimitive)?.content ?: value.toString()
                                        val type = if (strVal.matches(Regex("""\d{1,2}/\d{1,2}/\d{4}"""))) {
                                            AttributeType.DATE
                                        } else {
                                            AttributeType.TEXT
                                        }
                                        DynamicAttributeItem(key = key, value = strVal, type = type)
                                    }.toMutableList()

                                normalizeStatus(p.proStatus)?.let { validStatus ->
                                    attributes.add(
                                        DynamicAttributeItem(
                                            key = "ESTADO",
                                            value = validStatus,
                                            type = AttributeType.STATUS
                                        )
                                    )
                                }

                                _uiState.update {
                                    it.copy(
                                        name = p.proName,
                                        amount = p.proAmount.toString(),
                                        price = p.proPrice.toString(),
                                        marketName = p.proMarketName,
                                        imageUrl = p.imageUrl,
                                        dynamicAttributes = attributes,
                                        isLoading = false
                                    )
                                }
                            } else {
                                _uiState.update {
                                    it.copy(
                                        isLoading = false,
                                        errorMessage = context.getString(R.string.error_product_not_found)
                                    )
                                }
                            }
                        }
                        result.onFailure { e ->
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    errorMessage = e.localizedMessage
                                        ?: context.getString(R.string.error_load_product)
                                )
                            }
                        }
                    }
                } else {
                    viewModelScope.launch {
                        val currentUserId = sessionDataStore.getUserId() ?: ""
                        _uiState.update {
                            it.copy(
                                idCategory = event.idCategory,
                                idUser = if (event.idUser.isBlank()) currentUserId else event.idUser
                            )
                        }
                    }
                }
            }
            is ProductFormUiEvent.OnNameChanged -> {
                _uiState.update { it.copy(name = event.name, errorMessage = null) }
            }
            is ProductFormUiEvent.OnAmountChanged -> {
                if (event.amount.isEmpty() || event.amount.all { it.isDigit() }) {
                    _uiState.update { it.copy(amount = event.amount, errorMessage = null) }
                }
            }
            is ProductFormUiEvent.OnPriceChanged -> {
                if (event.price.isEmpty() || event.price.matches(Regex("""^\d*\.?\d*$"""))) {
                    _uiState.update { it.copy(price = event.price, errorMessage = null) }
                }
            }
            is ProductFormUiEvent.OnMarketNameChanged -> {
                _uiState.update { it.copy(marketName = event.marketName, errorMessage = null) }
            }
            is ProductFormUiEvent.OnAddAttribute -> {
                val current = _uiState.value.dynamicAttributes.toMutableList()

                if ((event.type == AttributeType.DATE || event.type == AttributeType.STATUS) && current.any { it.type == event.type }) {
                    _uiState.update {
                        it.copy(
                            errorMessage = context.getString(R.string.error_duplicate_attribute_type),
                            isTitleDialogOpen = false,
                            isAttributeDialogOpen = false,
                            selectedAttributeTypeForDialog = null
                        )
                    }
                } else {
                    val initialValue = if (event.type == AttributeType.STATUS) "NINGUNO" else ""
                    current.add(DynamicAttributeItem(key = event.key, value = initialValue, type = event.type))
                    _uiState.update {
                        it.copy(
                            dynamicAttributes = current,
                            isTitleDialogOpen = false,
                            isAttributeDialogOpen = false,
                            selectedAttributeTypeForDialog = null,
                            errorMessage = null
                        )
                    }
                }
            }
            is ProductFormUiEvent.OnUpdateAttributeValue -> {
                val current = _uiState.value.dynamicAttributes.toMutableList()
                if (event.index in current.indices) {
                    current[event.index] = current[event.index].copy(value = event.value)
                    _uiState.update { it.copy(dynamicAttributes = current) }
                }
            }
            is ProductFormUiEvent.OnRemoveAttribute -> {
                val current = _uiState.value.dynamicAttributes.toMutableList()
                if (event.index in current.indices) {
                    current.removeAt(event.index)
                    _uiState.update { it.copy(dynamicAttributes = current) }
                }
            }
            ProductFormUiEvent.OnSaveClick -> {
                saveProduct()
            }
            ProductFormUiEvent.OnOpenAttributeDialog -> {
                _uiState.update { it.copy(isAttributeDialogOpen = true) }
            }
            ProductFormUiEvent.OnDismissAttributeDialog -> {
                _uiState.update { it.copy(isAttributeDialogOpen = false) }
            }
            is ProductFormUiEvent.OnOpenTitleDialog -> {
                _uiState.update {
                    it.copy(
                        isTitleDialogOpen = true,
                        selectedAttributeTypeForDialog = event.type
                    )
                }
            }
            ProductFormUiEvent.OnDismissTitleDialog -> {
                _uiState.update {
                    it.copy(
                        isTitleDialogOpen = false,
                        selectedAttributeTypeForDialog = null
                    )
                }
            }
            is ProductFormUiEvent.OnImageChanged -> {
                _uiState.update { it.copy(imageUrl = event.imageUrl) }
            }
        }
    }

    private fun saveProduct() {
        val state = _uiState.value
        val name = state.name.trim()
        val amount = state.amount.toIntOrNull()
        val price = state.price.toDoubleOrNull()
        val marketName = state.marketName.trim()

        if (state.idCategory.isBlank() || state.idUser.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = context.getString(R.string.error_missing_category_or_user))
            }
            return
        }

        if (name.isBlank() || amount == null || price == null || marketName.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = context.getString(R.string.error_invalid_product_fields))
            }
            return
        }

        val statusItem = state.dynamicAttributes.find { it.type == AttributeType.STATUS }
        val finalStatus = normalizeStatus(statusItem?.value) ?: "NINGUNO"

        val dynamicMap = state.dynamicAttributes
            .filter { it.key.isNotBlank() && it.type != AttributeType.STATUS }
            .associate { it.key to JsonPrimitive(it.value) }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            if (state.isEditing) {
                val updateDTO = ProductUpdateDTO(
                    idProduct = state.productId!!,
                    proName = name,
                    proAmount = amount,
                    proPrice = price,
                    proMarketName = marketName,
                    proStatus = finalStatus,
                    imageUrl = state.imageUrl ?: "",
                    idCategory = state.idCategory,
                    idUser = state.idUser,
                    dynamicAttributes = dynamicMap
                )

                val result = productRepository.updateProduct(updateDTO)

                result.onSuccess {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                }
                result.onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.localizedMessage
                                ?: context.getString(R.string.error_update_product)
                        )
                    }
                }
            } else {
                val createDTO = ProductCreateDTO(
                    proName = name,
                    proAmount = amount,
                    proPrice = price,
                    proMarketName = marketName,
                    proStatus = finalStatus,
                    imageUrl = state.imageUrl ?: "",
                    idCategory = state.idCategory,
                    idUser = state.idUser,
                    dynamicAttributes = dynamicMap
                )

                val result = productRepository.createProduct(createDTO)

                result.onSuccess {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                }
                result.onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.localizedMessage
                                ?: context.getString(R.string.error_create_product)
                        )
                    }
                }
            }
        }
    }

    private fun normalizeStatus(raw: String?): String? = when (raw?.trim()?.uppercase()) {
        "GUARDADO" -> "GUARDADO"
        "PRESTADO", "PRESTADA" -> "PRESTADO"
        else -> null
    }
}