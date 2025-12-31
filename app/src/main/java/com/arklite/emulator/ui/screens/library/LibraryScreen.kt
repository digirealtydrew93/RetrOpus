package com.arklite.emulator.ui.screens.library

import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.arklite.emulator.R
import com.arklite.emulator.ui.components.GamePlatform
import com.arklite.emulator.ui.components.rememberLazyListState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun LibraryScreen(
    onGameSelected: (String) -> Unit,
    onSettingsClick: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberLazyListState()
    var selectedPlatform by remember { mutableStateOf<GamePlatform?>(null) }
    
    // Sample data - in a real app, this would come from a ViewModel
    val platforms = remember { GamePlatform.values().toList() }
    val games = remember { generateSampleGames() }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "My Games", 
                        style = MaterialTheme.typography.headlineSmall
                    ) 
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp),
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* TODO: Show add game dialog */ },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Game"
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Platform filter chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedPlatform == null,
                        onClick = { selectedPlatform = null },
                        label = { Text("All") },
                        leadingIcon = {
                            if (selectedPlatform == null) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                                )
                            } else {
                                null
                            }
                        }
                    )
                }
                
                items(platforms) { platform ->
                    FilterChip(
                        selected = selectedPlatform == platform,
                        onClick = { selectedPlatform = platform },
                        label = { Text(platform.displayName) },
                        leadingIcon = {
                            if (selectedPlatform == platform) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                                )
                            } else {
                                null
                            }
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = platform.color.copy(alpha = 0.2f),
                            selectedLabelColor = platform.color,
                            selectedLeadingIconColor = platform.color
                        )
                    )
                }
            }
            
            // Games grid
            val filteredGames = remember(selectedPlatform, games) {
                if (selectedPlatform == null) games
                else games.filter { it.platform == selectedPlatform }
            }
            
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                state = scrollState,
                contentPadding = PaddingValues(8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredGames, key = { it.id }) { game ->
                    GameCard(
                        game = game,
                        onClick = { onGameSelected(game.id) },
                        modifier = Modifier.animateItemPlacement()
                    )
                }
            }
        }
    }
}

@Composable
private fun GameCard(
    game: Game,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.7f),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Game cover image
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(
                        color = game.platform.color.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp)
                    )
            ) {
                // In a real app, this would be the game's cover art
                // For now, we'll use a placeholder with the first letter of the game
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = game.title.first().toString(),
                        style = MaterialTheme.typography.displayLarge,
                        color = game.platform.color.copy(alpha = 0.3f)
                    )
                }
                
                // Platform indicator
                Box(
                    modifier = Modifier
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(game.platform.color.copy(alpha = 0.9f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .align(Alignment.TopEnd)
                ) {
                    Text(
                        text = game.platform.shortName,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }
            
            // Game info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text(
                    text = game.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Text(
                    text = game.platform.displayName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// Data classes and sample data
enum class GamePlatform(
    val displayName: String,
    val shortName: String,
    val color: Color
) {
    NES("Nintendo Entertainment System", "NES", Color(0xFFE53935)),
    SNES("Super Nintendo", "SNES", Color(0xFF8E24AA)),
    GBA("Game Boy Advance", "GBA", Color(0xFF43A047)),
    GENESIS("Sega Genesis", "GEN", Color(0xFF3949AB)),
    PS1("PlayStation", "PS1", Color(0xFFF4511E))
}

data class Game(
    val id: String,
    val title: String,
    val platform: GamePlatform,
    val lastPlayed: Long = 0,
    val playTime: Long = 0
)

private fun generateSampleGames(): List<Game> {
    return listOf(
        Game("1", "Super Mario Bros.", GamePlatform.NES, 1672345600, 120),
        Game("2", "The Legend of Zelda", GamePlatform.NES, 1672259200, 360),
        Game("3", "Super Mario World", GamePlatform.SNES, 1672172800, 540),
        Game("4", "A Link to the Past", GamePlatform.SNES, 1672086400, 480),
        Game("5", "Pokémon Red", GamePlatform.GBA, 1672000000, 1200),
        Game("6", "Sonic the Hedgehog", GamePlatform.GENESIS, 1671913600, 180),
        Game("7", "Final Fantasy VII", GamePlatform.PS1, 1671827200, 2500),
        Game("8", "Chrono Trigger", GamePlatform.SNES, 1671740800, 900),
        Game("9", "Metroid Fusion", GamePlatform.GBA, 1671654400, 420),
        Game("10", "Castlevania", GamePlatform.NES, 1671568000, 300)
    )
}
