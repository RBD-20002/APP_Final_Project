package com.example.finalproject.page.product.detail

sealed interface ProductDetailUiEvent {
    data class LoadProduct(val idProduct: String, val idUser: String): ProductDetailUiEvent
    data object OnShowDeleteDialog: ProductDetailUiEvent
    data object OnDismissDeleteDialog: ProductDetailUiEvent
    data object OnConfirmDelete: ProductDetailUiEvent
}