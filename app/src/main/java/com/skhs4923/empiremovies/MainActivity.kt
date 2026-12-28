package com.skhs4923.empiremovies

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.skhs4923.empiremovies.data.model.MovieItem
import com.skhs4923.empiremovies.player.MoviePlayerScreen
import com.skhs4923.empiremovies.ui.MainViewModel
import com.skhs4923.empiremovies.ui.theme.EmpireAmber
import com.skhs4923.empiremovies.ui.theme.EmpireBg
import com.skhs4923.empiremovies.ui.theme.EmpireElevated
import com.skhs4923.empiremovies.ui.theme.EmpireEmerald
import com.skhs4923.empiremovies.ui.theme.EmpireMoviesTheme
import com.skhs4923.empiremovies.ui.theme.EmpireSurface

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EmpireMoviesTheme {
                EmpireMoviesRoot()
            }
        }
    }
}

@Composable
private fun EmpireMoviesRoot(vm: MainViewModel = viewModel()) {
    val activePlayer by vm.activePlayer.collectAsState()
    val sections by vm.sections.collectAsState()
    val loading by vm.loading.collectAsState()
    val searchResults by vm.searchResults.collectAsState()
    val update by vm.availableUpdate.collectAsState()
    val error by vm.error.collectAsState()
    val context = LocalContext.current

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    if (activePlayer != null) {
        val details = activePlayer!!
        MoviePlayerScreen(
            details = details,
            resumePositionSec = vm.resumePositionFor(details.item.id),
            onProgressSave = { pos, dur -> vm.saveProgress(details.item, pos, dur) },
            onBack = { vm.closePlayer() },
        )
        return
    }

    Scaffold(
        containerColor = EmpireBg,
        bottomBar = {
            NavigationBar(containerColor = EmpireSurface) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Explore, contentDescription = null) },
                    label = { Text("Discover") },
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Search, contentDescription = null) },
                    label = { Text("Search") },
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Bookmark, contentDescription = null) },
                    label = { Text("Library") },
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { Text("Settings") },
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(EmpireBg)
        ) {
            if (update != null) {
                val rel = update!!
                Surface(
                    color = EmpireAmber.copy(alpha = 0.16f),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Update ${rel.tagName} available", color = Color(0xFFFDE68A), style = MaterialTheme.typography.labelLarge)
                        TextButton(onClick = {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(rel.apkDownloadUrl)))
                        }) {
                            Text("Download APK", color = EmpireAmber)
                        }
                    }
                }
            }

            if (error != null) {
                Text(
                    text = error ?: "",
                    color = Color(0xFFFCA5A5),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            when (selectedTab) {
                0 -> {
                    val hero = sections.firstOrNull()?.items?.firstOrNull()
                    if (loading && sections.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = EmpireAmber)
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(20.dp),
                        ) {
                            if (hero != null) {
                                item {
                                    HeroSpotlight(movie = hero, onPlay = { vm.openAndPlay(hero) })
                                }
                            }
                            items(sections, key = { it.id }) { section ->
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Column(Modifier.padding(horizontal = 16.dp)) {
                                        Text(
                                            section.title,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                        )
                                        Text(
                                            section.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFA1A1AA),
                                        )
                                    }
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        items(section.items, key = { it.id }) { movie ->
                                            PosterCard(movie = movie, onClick = { vm.openAndPlay(movie) })
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = {
                                searchQuery = it
                                vm.search(it)
                            },
                            placeholder = { Text("Search Internet Archive classics...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(searchResults, key = { it.id }) { movie ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = EmpireSurface),
                                    modifier = Modifier.fillMaxWidth().clickable { vm.openAndPlay(movie) },
                                ) {
                                    Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                        AsyncImage(
                                            model = movie.posterUrl,
                                            contentDescription = movie.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.width(56.dp).aspectRatio(2f / 3f).clip(RoundedCornerShape(8.dp)).background(EmpireElevated),
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(movie.title, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("${movie.year ?: ""} · ${movie.availability.label}", color = EmpireEmerald, style = MaterialTheme.typography.labelSmall)
                                            Text(movie.overview, color = Color(0xFFA1A1AA), maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            "Sign in with Firebase Google Sign-In after adding google-services.json & keystore SHA-1 to sync Watchlist, Collections, and Continue Watching with the Web app.",
                            color = Color(0xFFA1A1AA),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }

                3 -> {
                    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Empire Movies", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})", color = Color(0xFFA1A1AA))
                        Text("Package: ${BuildConfig.APPLICATION_ID}", color = Color(0xFFA1A1AA), style = MaterialTheme.typography.bodySmall)
                        Text("All streams come from legitimate public-domain & Creative Commons sources (Internet Archive, Blender Open Movies). Zero DRM bypass.", color = Color(0xFF71717A), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroSpotlight(movie: MovieItem, onPlay: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .background(EmpireSurface)
    ) {
        AsyncImage(
            model = movie.posterUrl,
            contentDescription = movie.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, EmpireBg.copy(alpha = 0.85f), EmpireBg)
                    )
                )
        )
        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                "WATCH FREE SPOTLIGHT",
                color = EmpireEmerald,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(movie.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text(movie.overview, color = Color(0xFFD4D4D8), maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
            Button(
                onClick = onPlay,
                colors = ButtonDefaults.buttonColors(containerColor = EmpireAmber, contentColor = Color(0xFF0B0B10)),
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Play Free Now", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun PosterCard(movie: MovieItem, onClick: () -> Unit) {
    Column(
        modifier = Modifier.width(136.dp).clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(12.dp))
                .background(EmpireElevated)
        ) {
            AsyncImage(
                model = movie.posterUrl,
                contentDescription = movie.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Surface(
                color = EmpireEmerald.copy(alpha = 0.85f),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.align(Alignment.TopStart).padding(6.dp),
            ) {
                Text(
                    "FREE",
                    color = Color(0xFF052E16),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
        }
        Text(
            movie.title,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            movie.year?.toString() ?: "Classic",
            color = Color(0xFFA1A1AA),
            style = MaterialTheme.typography.labelSmall,
        )
    }
}
