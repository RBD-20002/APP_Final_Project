package com.example.finalproject.page.product.detail

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject.R
import com.example.finalproject.component.ButtomDelete
import com.example.finalproject.component.CamImageSelector
import com.example.finalproject.component.CustomInputField
import com.example.finalproject.component.DeleteConfirmDialog
import com.example.finalproject.component.ProductFieldSection
import com.example.finalproject.model.Product
import com.example.finalproject.ui.theme.GlassStyles
import kotlinx.serialization.json.JsonPrimitive

@Composable
fun ProductDetailScreen(
    uiState: ProductDetailUiState,
    onEvent: (ProductDetailUiEvent) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(24.dp)

    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) {
            onNavigateBack()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = 12.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage,
                    color = Color(0xFFFF6B6B),
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }

            uiState.product?.let { product ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CamImageSelector(
                        selectImageUri = product.imageUrl?.takeIf { it.isNotBlank() }?.let { Uri.parse(it) },
                        defaultCategoryIcon = Icons.Default.Image,
                        onImageSelected = {},
                        isReadOnly = true
                    )

                    Text(
                        text = product.proName.uppercase(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        letterSpacing = 1.sp,
                        color = Color.White
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(cardShape)
                            .background(GlassStyles.Background)
                            .border(width = 1.dp, brush = GlassStyles.Border, shape = cardShape)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            ProductFieldSection(
                                name = product.proName,
                                onNameChange = {},
                                quantity = product.proAmount.toString(),
                                onQuantityChange = {},
                                price = product.proPrice.toString(),
                                onPriceChange = {},
                                location = product.proMarketName,
                                onLocationChange = {},
                                readOnly = true
                            )

                            val validStatus = product.proStatus?.takeIf {
                                it.isNotBlank() && !it.equals("NINGUNO", ignoreCase = true)
                            }
                            if (validStatus != null) {
                                CustomInputField(
                                    value = validStatus.uppercase(),
                                    onValueChange = {},
                                    placeholder = "",
                                    label = stringResource(id = R.string.attr_type_status),
                                    readOnly = true
                                )
                            }

                            product.dynamicAttributes
                                .filterKeys { !it.equals("ESTADO", ignoreCase = true) }
                                .forEach { (key, value) ->
                                    CustomInputField(
                                        value = (value as? JsonPrimitive)?.content ?: value.toString(),
                                        onValueChange = {},
                                        placeholder = "",
                                        label = key,
                                        readOnly = true
                                    )
                                }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val editShape = RoundedCornerShape(16.dp)
                                val cyanGlow = Color(0xFF2EE6D6)

                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .shadow(
                                            elevation = 12.dp,
                                            shape = editShape,
                                            ambientColor = cyanGlow,
                                            spotColor = cyanGlow
                                        )
                                        .clip(editShape)
                                        .background(Color(0xE6151C28))
                                        .border(1.8.dp, cyanGlow, editShape)
                                        .clickable { onNavigateToEdit(product) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "EDITAR PRODUCTO",
                                        tint = Color.White
                                    )
                                }

                                Spacer(modifier = Modifier.size(16.dp))

                                ButtomDelete(
                                    onClick = { onEvent(ProductDetailUiEvent.OnShowDeleteDialog) }
                                )
                            }
                        }
                    }
                }
            } ?: run {
                if (!uiState.isLoading && uiState.errorMessage == null) {
                    Text(
                        text = stringResource(id = R.string.detail_error_not_in_list),
                        color = Color(0xFFCBD5E1),
                        modifier = Modifier.padding(top = 40.dp)
                    )
                }
            }
        }

        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = Color(0xFF2EE6D6)
            )
        }

        if (uiState.showDeleteDialog) {
            DeleteConfirmDialog(
                onConfirm = { onEvent(ProductDetailUiEvent.OnConfirmDelete) },
                onDismiss = { onEvent(ProductDetailUiEvent.OnDismissDeleteDialog) },
                title = stringResource(id = R.string.dialog_delete_title),
                description = stringResource(
                    id = R.string.detail_delete_confirm_desc,
                    uiState.product?.proName ?: ""
                )
            )
        }
    }
}