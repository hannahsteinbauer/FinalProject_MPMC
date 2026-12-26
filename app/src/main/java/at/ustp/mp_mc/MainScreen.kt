package at.ustp.mp_mc

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage

private val Gold = Color(0xFF7F6A18)
private val DarkGreen = Color(0xFF003D2C)
private val Cream = Color(0xFFEAE3C6)

@Composable
fun MainScreen(vmFactory: ViewModelProvider.Factory) {
    val viewModel: MainViewModel = viewModel(factory = vmFactory)
    val folders by viewModel.folders.collectAsStateWithLifecycle()
    val randomArt by viewModel.dataRandomArt.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    var selectedTabIndex by remember { mutableIntStateOf(1) }
    var openedFolder by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    // artwork that should go into a folder that is created right now
    var pendingArt by remember { mutableStateOf<Art?>(null) }
    var renamingFolder by remember { mutableStateOf<String?>(null) }

    ShakeEffect(enabled = selectedTabIndex == 1) { if (!loading) viewModel.loadRandomArt() }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                showFolderTools = selectedTabIndex == 0,
                openedFolderName = if (selectedTabIndex == 0) openedFolder else null,
                searchQuery = searchQuery,
                onSearchChange = { searchQuery = it },
                onNewFolder = {
                    pendingArt = null
                    showNewFolderDialog = true
                },
                onRenameFolder = { folderName -> renamingFolder = folderName },
                onDeleteFolder = { folderName ->
                    viewModel.deleteFolder(folderName)
                    if (openedFolder == folderName) openedFolder = null
                }
            )
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp, color = Color.White) {
                SecondaryTabRow(selectedTabIndex = selectedTabIndex) {
                    Tab(
                        selected = selectedTabIndex == 0,
                        onClick = { selectedTabIndex = 0 },
                        text = { Text("Folders") },
                        selectedContentColor = Gold,
                        unselectedContentColor = Color.Black
                    )
                    Tab(
                        selected = selectedTabIndex == 1,
                        onClick = { selectedTabIndex = 1 },
                        text = { Text("Random Art") },
                        selectedContentColor = Gold,
                        unselectedContentColor = Color.Black
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            when (selectedTabIndex) {

                0 -> FoldersTab(
                    folders = folders,
                    query = searchQuery,
                    openedFolder = openedFolder,
                    onOpen = { openedFolder = it; searchQuery = "" },
                    onBack = { openedFolder = null; searchQuery = "" },
                    onRemoveArt = { folder, art -> viewModel.removeFromFolder(folder, art) }
                )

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

                        current != null -> ArtCard(
                            art = current,
                            action = {
                                AddToFolderButton(
                                    folders = folders,
                                    isSaved = folders.any { f -> f.items.any { it.title == current.title } },
                                    onPick = { viewModel.addToFolder(it, current) },
                                    onNewFolder = { pendingArt = current; showNewFolderDialog = true }
                                )
                            }
                        )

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
                            containerColor = DarkGreen,
                            contentColor = Cream,
                            disabledContainerColor = DarkGreen,
                            disabledContentColor = Color.Gray
                        )
                    ) {
                        Text("Load new artwork")
                    }

                    Spacer(Modifier.height(30.dp))
                    Text("or shake to get a special piece of art")
                }
            }
        }
    }

    if (showNewFolderDialog) {
        FolderNameDialog(
            title = "New folder",
            confirmLabel = "Create",
            existingNames = folders.map { it.name },
            onDismiss = { showNewFolderDialog = false; pendingArt = null },
            onConfirm = { name ->
                val art = pendingArt   // remember it before the dialog closes
                if (art != null) viewModel.createFolderWith(name, art)
                else viewModel.createFolder(name)
            }
        )
    }

    renamingFolder?.let { oldName ->
        FolderNameDialog(
            title = "Rename folder",
            confirmLabel = "Save",
            initialName = oldName,
            // the folder itself is not a duplicate, so changing only upper/lower case works
            existingNames = folders.map { it.name }.filter { it != oldName },
            onDismiss = { renamingFolder = null },
            onConfirm = { newName ->
                viewModel.renameFolder(oldName, newName)
                if (openedFolder == oldName) openedFolder = newName   // opened folder stays open
            }
        )
    }
}

@Composable
fun AppTopBar(
    showFolderTools: Boolean,
    openedFolderName: String?,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onNewFolder: () -> Unit,
    onRenameFolder: (String) -> Unit,
    onDeleteFolder: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .padding(horizontal = 16.dp)
                .padding(top = 35.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            Image(
                painter = painterResource(R.drawable.artelier),
                contentDescription = "Logo",
                modifier = Modifier
                    .padding(top = 15.dp)
                    .height(36.dp)
                    .padding(horizontal = 10.dp)
            )

            if (showFolderTools) {
                if (openedFolderName == null) {
                    SearchField(
                        query = searchQuery,
                        onChange = onSearchChange,
                        modifier = Modifier
                            .padding(top = 15.dp)
                            .weight(1f)
                    )
                    IconButton(
                        onClick = onNewFolder,
                        modifier = Modifier.padding(top = 15.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "New folder", tint = Gold)
                    }
                } else {
                    IconButton(
                        onClick = { onRenameFolder(openedFolderName) },
                        modifier = Modifier
                            .padding(top = 15.dp)
                            .padding(start = 130.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Rename folder", tint = Gold)
                    }
                    IconButton(
                        onClick = { onDeleteFolder(openedFolderName) },
                        modifier = Modifier.padding(top = 15.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete folder", tint = Gold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(40.dp)
            .clip(CircleShape)
            .background(Color(0xFFF1EEE3))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Default.Search,
            contentDescription = null,
            tint = Color.Gray,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))

        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text("Search", color = Color.Gray, fontSize = 16.sp)
            }
            BasicTextField(
                value = query,
                onValueChange = onChange,
                singleLine = true,
                textStyle = TextStyle(color = Color.Black, fontSize = 16.sp),
                cursorBrush = SolidColor(Gold),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (query.isNotEmpty()) {
            Icon(
                Icons.Default.Close,
                contentDescription = "Clear search",
                tint = Color.Gray,
                modifier = Modifier
                    .size(20.dp)
                    .clickable { onChange("") }
            )
        }
    }
}

@Composable
fun FoldersTab(
    folders: List<ArtFolder>,
    query: String,
    openedFolder: String?,
    onOpen: (String) -> Unit,
    onBack: () -> Unit,
    onRemoveArt: (String, Art) -> Unit,
) {
    val opened = folders.firstOrNull { it.name == openedFolder }

    // back gesture closes the folder first instead of the app
    BackHandler(enabled = opened != null) { onBack() }

    if (opened == null) {
        // ---- overview of all folders (filtered by the search text)
        val visible = folders.filter { it.name.contains(query.trim(), ignoreCase = true) }

        Column(Modifier.fillMaxSize().padding(16.dp)) {
            when {
                folders.isEmpty() ->
                    Text("No folders yet. Tap + to create one, then add artworks from the Random Art tab.")
                visible.isEmpty() ->
                    Text("No folders match \"$query\".")
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(visible, key = { it.name }) { folder ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpen(folder.name) },
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F2E4))
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(folder.name, fontWeight = FontWeight.Bold)
                            Text("${folder.items.size} artworks")
                        }
                    }
                }
            }
        }
    } else {
        // ---- content of one folder (filtered by title / artist)
        val q = query.trim()
        val visible = opened.items.filter {
            q.isEmpty() ||
                    it.title.contains(q, ignoreCase = true) ||
                    it.artist.contains(q, ignoreCase = true)
        }

        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) { Text("← Back", color = Gold) }
                Text(opened.name, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            }

            when {
                opened.items.isEmpty() ->
                    Text("This folder is empty.", modifier = Modifier.padding(16.dp))
                visible.isEmpty() ->
                    Text("No artworks match \"$query\".", modifier = Modifier.padding(16.dp))
            }

            LazyColumn(
                contentPadding = PaddingValues(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(visible, key = { it.title }) { art ->
                    ArtCard(
                        art = art,
                        action = {
                            IconButton(onClick = { onRemoveArt(opened.name, art) }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Remove from folder",
                                    tint = Color.White
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun FolderNameDialog(
    title: String,
    confirmLabel: String,
    existingNames: List<String>,
    initialName: String = "",
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    val clean = name.trim()
    val duplicate = existingNames.any { it.equals(clean, ignoreCase = true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                singleLine = true,
                isError = duplicate,
                supportingText = {
                    if (duplicate) Text("A folder with this name already exists")
                }
            )
        },
        confirmButton = {
            TextButton(
                enabled = clean.isNotEmpty() && !duplicate,
                onClick = { onConfirm(clean); onDismiss() }
            ) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ArtCard(
    art: Art,
    modifier: Modifier = Modifier,
    action: @Composable () -> Unit = {},
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.Black),
        border = BorderStroke(1.dp, Color.Black)
    ) {
        Column {
            AsyncImage(
                model = art.imageUrl,
                contentDescription = art.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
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
                action()
            }
        }
    }
}

@Composable
fun AddToFolderButton(
    folders: List<ArtFolder>,
    isSaved: Boolean,
    onPick: (String) -> Unit,
    onNewFolder: () -> Unit
) {
    var open by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { open = true }) {
            Icon(
                imageVector = if (isSaved) Icons.Default.Check else Icons.Default.Add,
                contentDescription = "Add to folder",
                tint = if (isSaved) Color(0xFFFFC107) else Color.White
            )
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            folders.forEach { folder ->
                DropdownMenuItem(
                    text = { Text(folder.name) },
                    onClick = { onPick(folder.name); open = false }
                )
            }
            if (folders.isNotEmpty()) HorizontalDivider()
            DropdownMenuItem(
                text = { Text("+ New folder…") },
                onClick = { open = false; onNewFolder() }
            )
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
