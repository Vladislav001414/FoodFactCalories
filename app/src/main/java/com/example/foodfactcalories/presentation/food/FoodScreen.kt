package com.example.foodfactcalories.presentation.food

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.foodfactcalories.R
import com.example.foodfactcalories.domain.model.FoodKey
import com.example.foodfactcalories.presentation.components.PageTitle
import com.example.foodfactcalories.presentation.components.ScreenColumn
import com.example.foodfactcalories.presentation.components.SectionTitle

@Composable
fun FoodScreen(
    uiState: FoodScreenUiState,
    onOpenFood: (key: FoodKey, imageUrl: String) -> Unit,
    onScan: () -> Unit,
    onSearch: (query: String) -> Unit,
    onWebSearch: (query: String) -> Unit,
    onSelectTab: (FoodTab) -> Unit,
    onRetry: () -> Unit
) {
    val query = (uiState as? FoodScreenUiState.Success)?.searchQuery ?: ""
    val filters = listOf(FoodTab.API, FoodTab.SCANNED)
    val selectedTab = (uiState as? FoodScreenUiState.Success)?.selectedTab ?: FoodTab.API
    val isSearchingOnline = (uiState as? FoodScreenUiState.Success)?.isSearchingOnline ?: false

    ScreenColumn {
        Spacer(Modifier.height(22.dp))
        PageTitle(
            title = stringResource(R.string.food_library_title),
            subtitle = stringResource(R.string.food_library_subtitle)
        )
        Spacer(Modifier.height(18.dp))

        OutlinedTextField(
            value = query,
            onValueChange = {
                onSearch(it)
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.search_food)) },
            leadingIcon = {
                Icon(
                    painter = painterResource(R.drawable.round_search_24),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            shape = RoundedCornerShape(18.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            )
        )

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            filters.forEach { filter ->
                FilterChip(
                    selected = selectedTab == filter,
                    onClick = { onSelectTab(filter) },
                    label = { Text(stringResource(filter.tabNameResId)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onScan,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    painter = painterResource(R.drawable.round_qr_code_scanner_24),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.scan_barcode),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            OutlinedButton(
                onClick = { onWebSearch(query.trim()) },
                enabled = query.isNotBlank() && !isSearchingOnline,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.round_search_24),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.search_online),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        SectionTitle(
            title = stringResource(selectedTab.tabNameResId)
        )

        Spacer(Modifier.height(8.dp))

        when (uiState) {
            is FoodScreenUiState.IsLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }

            is FoodScreenUiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = stringResource(uiState.error.messageRes),
                        color = MaterialTheme.colorScheme.error,
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onRetry) {
                        Text(stringResource(R.string.action_retry))
                    }
                }
            }

            is FoodScreenUiState.Success -> {

                when {
                    uiState.isSearchingOnline -> {
                        Box(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator()
                                Spacer(Modifier.height(8.dp))
                                Text(stringResource(R.string.searching_online), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    uiState.currentList.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            val emptyText = if (uiState.searchQuery.isBlank()) {
                                stringResource(R.string.no_products_yet)
                            } else {
                                stringResource(R.string.nothing_found_for, uiState.searchQuery)
                            }
                            Text(emptyText, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 20.dp),
                        ) {
                            items(
                                items = uiState.currentList,
                                key = { item ->
                                    when (val k = item.key) {
                                        is FoodKey.ApiKey -> "api_${k.id}"
                                        is FoodKey.ScannedKey -> "scanned_${k.barcode}"
                                    }
                                },
                            ) { item ->
                                FoodProductCard(
                                    name = item.name,
                                    imageUrl = item.image,
                                    onClick = { onOpenFood(item.key, item.image) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FoodProductCard(
    name: String,
    imageUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = name,
                    contentScale = ContentScale.Fit,
                    placeholder = painterResource(R.drawable.round_restaurant_24),
                    error = painterResource(R.drawable.round_restaurant_24),
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
            ) {
                Text(
                    text = name,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onClick) {
                Icon(
                    painter = painterResource(R.drawable.round_add_24),
                    contentDescription = stringResource(R.string.add_action),
                )
            }
        }
    }
}
