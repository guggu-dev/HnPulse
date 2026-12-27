package com.aquila.hnpulse.ui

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aquila.hnpulse.data.Story
import com.aquila.hnpulse.util.hostOf
import com.aquila.hnpulse.util.timeAgo

private fun meta(s: Story) =
    listOfNotNull(hostOf(s.url), "${s.score} pts", s.by, timeAgo(s.time)).joinToString(" · ")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: HomeViewModel, onOpen: (Int) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("HN Pulse") },
                actions = { IconButton(onClick = vm::refresh) { Icon(Icons.Filled.Refresh, "Refresh") } },
            )
        },
    ) { pad ->
        Column(Modifier.padding(pad)) {
            OutlinedTextField(
                value = s.query,
                onValueChange = vm::onQuery,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                singleLine = true,
                placeholder = { Text("Search titles") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                trailingIcon = {
                    if (s.query.isNotEmpty()) {
                        IconButton(onClick = { vm.onQuery("") }) { Icon(Icons.Filled.Close, "Clear search") }
                    }
                },
            )
            FilterChip(
                selected = s.savedOnly,
                onClick = vm::toggleSavedOnly,
                label = { Text("Saved (${s.bookmarks.size})") },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            if (s.loading && s.visible.isNotEmpty()) LinearProgressIndicator(Modifier.fillMaxWidth())
            when {
                s.loading && s.visible.isEmpty() ->
                    Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
                s.error != null && s.visible.isEmpty() ->
                    MessageState(s.error ?: "", "Retry", vm::refresh)
                s.visible.isEmpty() ->
                    MessageState(if (s.savedOnly) "No saved stories yet." else "No matches.", null, {})
                else -> LazyColumn(Modifier.fillMaxSize()) {
                    items(s.visible, key = { it.id }) { story ->
                        StoryRow(
                            story = story,
                            saved = story.id in s.bookmarks,
                            onClick = { onOpen(story.id) },
                            onToggle = { vm.toggleBookmark(story.id) },
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageState(text: String, action: String?, onAction: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text, style = MaterialTheme.typography.bodyLarge)
        if (action != null) {
            Spacer(Modifier.height(12.dp))
            Button(onClick = onAction) { Text(action) }
        }
    }
}

@Composable
private fun StoryRow(story: Story, saved: Boolean, onClick: () -> Unit, onToggle: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(story.title, style = MaterialTheme.typography.titleMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Text(meta(story), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = onToggle) {
            Icon(
                imageVector = if (saved) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = if (saved) "Remove bookmark" else "Bookmark",
                tint = if (saved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(vm: HomeViewModel, id: Int, onBack: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val story = vm.story(id)
    val uri = LocalUriHandler.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Story") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
            )
        },
    ) { pad ->
        if (story == null) {
            Box(Modifier.padding(pad).fillMaxSize(), Alignment.Center) { Text("Story not available. Go back and refresh.") }
        } else {
            val saved = id in s.bookmarks
            Column(Modifier.padding(pad).padding(16.dp)) {
                Text(story.title, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(8.dp))
                Text(meta(story), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${story.descendants} comments", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(24.dp))
                story.url?.let { Button(onClick = { uri.openUri(it) }, modifier = Modifier.fillMaxWidth()) { Text("Open article") } }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { vm.toggleBookmark(id) }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (saved) "Remove bookmark" else "Save for later")
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { uri.openUri("https://news.ycombinator.com/item?id=$id") },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Open discussion") }
            }
        }
    }
}
