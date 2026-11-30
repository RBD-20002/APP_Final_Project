package com.example.finalproject.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.example.finalproject.R
import com.example.finalproject.ui.theme.GlassStyles

@Composable
fun Search(
    textFieldState: TextFieldState,
    onSearch: (String) -> Unit,
    searchResults: List<String>,
    modifier: Modifier = Modifier,
    placeholderText: String = stringResource(R.string.search_placeholder),
    onQueryChange: ((String) -> Unit)? = null,
    isExpanded: Boolean = false,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onResultClick: ((String) -> Unit)? = null
) {
    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current
    var showSuggestions by rememberSaveable { mutableStateOf(isExpanded) }
    var textFieldSize by remember { mutableStateOf(IntSize.Zero) }
    val query = textFieldState.text.toString()

    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = query,
            onValueChange = { newText ->
                textFieldState.edit { replace(0, length, newText) }
                showSuggestions = newText.isNotBlank()
                onExpandedChange?.invoke(showSuggestions)
                onQueryChange?.invoke(newText)
            },
            placeholder = {
                Text(
                    text = placeholderText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = {
                    showSuggestions = false
                    onExpandedChange?.invoke(false)
                    onSearch(query)
                    focusManager.clearFocus()
                }
            ),
            trailingIcon = {
                Row {
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                textFieldState.edit { replace(0, length, "") }
                                showSuggestions = false
                                onExpandedChange?.invoke(false)
                                onQueryChange?.invoke("")
                                onSearch("")
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "LIMPIAR",
                                tint = Color(0xFF94A3B8)
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            showSuggestions = false
                            onExpandedChange?.invoke(false)
                            onSearch(query)
                            focusManager.clearFocus()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "BUSCAR",
                            tint = Color(0xFFCBD5E1)
                        )
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = GlassStyles.SearchFocused,
                unfocusedContainerColor = GlassStyles.SearchUnfocused,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedPlaceholderColor = Color(0xFFCBD5E1),
                unfocusedPlaceholderColor = Color(0xFF94A3B8),
                focusedBorderColor = Color(0xFF2EE6D6),
                unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
                cursorColor = Color(0xFF2EE6D6)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coordinates ->
                    textFieldSize = coordinates.size
                }
                .onFocusChanged { focusState ->
                    if (!focusState.isFocused) {
                        showSuggestions = false
                        onExpandedChange?.invoke(false)
                    }
                }
        )

        if (showSuggestions && query.isNotBlank() && searchResults.isNotEmpty() && textFieldSize.width > 0) {
            val yOffset = textFieldSize.height + with(density) { 4.dp.roundToPx() }
            val popupWidth = with(density) { textFieldSize.width.toDp() }

            Popup(
                alignment = Alignment.TopStart,
                offset = IntOffset(x = 0, y = yOffset),
                onDismissRequest = {
                    showSuggestions = false
                    onExpandedChange?.invoke(false)
                },
                properties = PopupProperties(focusable = false)
            ) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xE61E293B)),
                    modifier = Modifier
                        .width(popupWidth)
                        .heightIn(max = 200.dp)
                ) {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        searchResults.forEachIndexed { index, result ->
                            Text(
                                text = result,
                                color = Color.White,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        textFieldState.edit { replace(0, length, result) }
                                        showSuggestions = false
                                        onExpandedChange?.invoke(false)
                                        onResultClick?.invoke(result) ?: onSearch(result)
                                        focusManager.clearFocus()
                                    }
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            )
                            if (index < searchResults.lastIndex) {
                                HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                            }
                        }
                    }
                }
            }
        }
    }
}