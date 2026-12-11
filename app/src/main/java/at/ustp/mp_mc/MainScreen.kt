package at.ustp.mp_mc

import android.R.attr.theme
import android.view.Surface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.paddingFromBaseline
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults.verticalAlignment
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.BottomEnd
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.google.firebase.annotations.concurrent.Background


@Composable
fun MainScreen(vmFactory: ViewModelProvider.Factory) {
    val viewModel: MainViewModel = viewModel(factory = vmFactory)
    val favourites by viewModel.dataFavourites.collectAsStateWithLifecycle()
    val randomArt by viewModel.dataRandomArt.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    var selectedTabIndex by remember { mutableIntStateOf(1) }

    Scaffold(
        modifier = Modifier
            .navigationBarsPadding()
            .fillMaxWidth()
            .padding(horizontal = 0.dp, vertical = 20.dp),
        topBar = { AppTopBar() },
        bottomBar = {
            Surface(
                shadowElevation = 8.dp,
                color = Color.White,
                )
            {
                SecondaryTabRow (selectedTabIndex = selectedTabIndex){
                    Tab(
                        selected = selectedTabIndex == 0,
                        onClick = { selectedTabIndex = 0 },
                        text = { Text("Favorite Art") },
                        selectedContentColor = Color(0xFF7F6A18),
                        unselectedContentColor = Color.Black
                    )
                    Tab(
                        selected = selectedTabIndex == 1,
                        onClick = { selectedTabIndex = 1 },
                        text = { Text("Random Art") },
                        selectedContentColor = Color(0xFF7F6A18),
                        unselectedContentColor = Color.Black
                    )
                }
            }
        }
    ){ innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {

            when (selectedTabIndex) {

                0 -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(favourites, key = { it.id }) { favourite ->
                        ArtCard(
                            art = favourite.art,
                            isFavorite = true,
                            modifier = Modifier.padding(8.dp),
                            onFavoriteToggled = { viewModel.unFavArt(favourite.id) }
                        )
                    }
                }

                1 -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(30.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val current = randomArt

                    when {
                        loading -> CircularProgressIndicator(Modifier.padding(32.dp))

                        current != null -> {
                            val existing = favourites.firstOrNull { it.art.title == current.title }

                            ArtCard(
                                art = current,
                                isFavorite = existing != null,
                                onFavoriteToggled = {
                                    if (existing != null) viewModel.unFavArt(existing.id)
                                    else viewModel.addFavArt(current)
                                }
                            )
                        }

                        error -> Text(
                            "Couldn't load artwork. Check your connection.",
                            modifier = Modifier.padding(32.dp)
                        )
                    }

                    Spacer(Modifier.height(30.dp))

                    Button(
                        onClick = { viewModel.loadRandomArt() },
                        enabled = !loading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF003D2C),
                            contentColor = Color(0xFFEAE3C6),
                            disabledContainerColor = Color(0xFF003D2C),
                            disabledContentColor = Color.Gray
                        )
                    ) {
                        Text("Load new artwork")
                    }

                    Spacer(Modifier.height(30.dp))
                    Text("or shake to get a " +
                            "special piece of art")
                }
            }
        }
    }
}

@Composable
fun ArtCard(
    art: Art,
    isFavorite: Boolean,
    modifier: Modifier = Modifier,
    onFavoriteToggled: () -> Unit = {},
) {
    Card(modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.Black),
        border = BorderStroke(1.dp, Color.Black)) {
        Column {
            AsyncImage(
                model = art.imageUrl,
                contentDescription = art.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(500.dp)
                    .padding(20.dp)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(20.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(art.title, fontWeight = FontWeight.Bold, color = Color.White)
                    HorizontalDivider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        thickness = 1.dp,
                        color = Color.White
                    )
                    Text(art.artist, color = Color.White)
                    ArtEpochList(art.date, color = Color.White)
                }
                IconButton(onClick = onFavoriteToggled,
                    modifier = Modifier
                        .align(Alignment.Bottom)
                        .padding(end = 1.dp)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.Star,
                        contentDescription = if (isFavorite) "Unfavorite" else "Favorite",
                        tint = if (isFavorite) Color(0xFFFFC107) else Color.White,
                    )
                }
            }
        }
    }
}

@Composable
fun ArtEpochList(tags: List<ArtEpochs>, color: Color) {
    if (tags.isNotEmpty()) {
        Text(
            text = tags.joinToString(", ") { it.name },
            style = MaterialTheme.typography.labelMedium,
            color = color
        )
    }
}

@Composable
fun AppTopBar(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Image(
                painter = painterResource(R.drawable.artelier),
                contentDescription = "Logo",
                modifier = Modifier.height(36.dp)
                    .padding(horizontal = 10.dp)
            )
        }
    }
}