package com.example.cryptomonitor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cryptomonitor.ui.theme.CryptoMonitorTheme
import com.example.cryptomonitor.model.Coin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CryptoMonitorTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colors.background) {
                    val vm: MainViewModel = viewModel(
                        factory = viewModelFactory {
                            initializer {
                                MainViewModel(application = application)
                            }
                        }
                    )
                    val uiState by vm.uiState.collectAsState()
                    val coins by vm.filteredCoins.collectAsState()
                    val selected by vm.selectedCoin.collectAsState()
                    CryptoApp(uiState = uiState, coins = coins, onRefresh = { vm.refresh() }, onSelect = { coin -> vm.selectCoin(coin) }, onToggleFavorite = { vm.toggleFavorite(it) }, onQueryChange = { vm.setQuery(it) }, onToggleFavFilter = { vm.setShowFavoritesOnly(it) }, selected = selected)
                }
            }
        }
    }
}

@Composable
fun CryptoApp(uiState: UiState, coins: List<Coin>, onRefresh: ()->Unit, onSelect: (Coin)->Unit, onToggleFavorite: (Coin)->Unit, onQueryChange: (String)->Unit, onToggleFavFilter: (Boolean)->Unit, selected: Coin?) {
    Scaffold(topBar = { TopAppBar(title = { Text("Crypto Monitor (Compose)") }) }) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (uiState.isLoading) {
                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                }
            } else {
                Column {
                    Row(modifier = Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        OutlinedTextField(value = uiState.query, onValueChange = { onQueryChange(it) }, modifier = Modifier.weight(1f), label = { Text("Pesquisar") })
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = onRefresh) { Text("Atualizar") }
                    }
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                        var favOnly = uiState.showFavoritesOnly
                        // Use a simple Switch bound to the UI state via callback
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Text(text = "Somente favoritos")
                            Switch(checked = favOnly, onCheckedChange = { onToggleFavFilter(it) })
                        }
                    }
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(coins) { coin ->
                            Card(modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                                .clickable { onSelect(coin) }, elevation = 4.dp) {
                                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = coin.name, fontWeight = FontWeight.Bold)
                                        Text(text = coin.symbol.uppercase())
                                    }
                                    Column {
                                        Text(text = "$${coin.current_price}")
                                        Text(text = "Cap: $${coin.market_cap}")
                                    }
                                    IconButton(onClick = { onToggleFavorite(coin) }) {
                                        if (coin.isFavorite) Icon(Icons.Filled.Favorite, contentDescription = "Favorito") else Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Não favorito")
                                    }
                                }
                            }
                        }
                    }
                    if (selected != null) {
                        Surface(modifier = Modifier.fillMaxWidth().padding(16.dp), elevation = 8.dp) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(text = selected.name, style = MaterialTheme.typography.h6, fontWeight = FontWeight.Bold)
                                Text(text = "Symbol: ${selected.symbol.uppercase()}")
                                Text(text = "Price: $${selected.current_price}")
                                Text(text = "Market Cap: $${selected.market_cap}")
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(onClick = { /* no-op in sample */ }) {
                                    Text("Fechar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}