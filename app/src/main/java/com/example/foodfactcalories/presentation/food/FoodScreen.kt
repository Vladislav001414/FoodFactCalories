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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    onRecipes: () -> Unit,
    onSelectTab: (FoodTab) -> Unit,
    onRetry: () -> Unit

) {


    var query by remember { mutableStateOf("") }
    val filters = listOf(FoodTab.API, FoodTab.SCANNED)
    val selectedTab = (uiState as? FoodScreenUiState.Success)?.selectedTab ?: FoodTab.API
    //val filtered = foodList.filter { it.name.contains(query, ignoreCase = true) }
    ScreenColumn {
        Spacer(Modifier.height(22.dp))
        PageTitle("Food library", "Find products or add something new")
        Spacer(Modifier.height(18.dp))
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.search_food)) },
            leadingIcon = { Icon(painterResource(R.drawable.round_search_24), null) },
            shape = RoundedCornerShape(18.dp),
            singleLine = true
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            filters.forEach { filter ->
                FilterChip(
                    selected = selectedTab == filter,
                    onClick = {
                        onSelectTab(filter)
                    },
                    label = { Text(filter.tabName) }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onScan,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    painterResource(R.drawable.round_qr_code_scanner_24),
                    null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp)); Text(stringResource(R.string.scan_barcode))
            }
            OutlinedButton(onClick = onRecipes, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                Icon(
                    painterResource(R.drawable.round_restaurant_24),
                    null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp)); Text(stringResource(R.string.recipes))
            }
        }
        Spacer(Modifier.height(18.dp))
        SectionTitle(
            title = when (selectedTab) {
                FoodTab.SCANNED -> "Scanned products"
                else -> "Suggested for you"
            }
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
                    CircularProgressIndicator()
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
                        text = uiState.message,
                        color = MaterialTheme.colorScheme.error,
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onRetry) {
                        Text("Retry")
                    }
                }
            }

            is FoodScreenUiState.Success -> {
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
                    contentDescription = "Add",
                )
            }
        }
    }
}
