package com.example.gitexplorer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gitexplorer.theme.GitExplorerTheme
import com.example.gitexplorer.ui.BookmarksScreen
import com.example.gitexplorer.ui.ExploreScreen
import com.example.gitexplorer.ui.ExploreViewModel
import com.example.gitexplorer.ui.RepoDetailsSheet
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GitExplorerTheme {
                val viewModel: ExploreViewModel = hiltViewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                var tab by rememberSaveable { mutableIntStateOf(0) }

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    bottomBar = {
                        Column {
                            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 0.dp
                            ) {
                                NavigationBarItem(
                                    selected = tab == 0,
                                    onClick = { tab = 0 },
                                    icon = {
                                        Icon(
                                            if (tab == 0) Icons.Rounded.TravelExplore else Icons.Outlined.TravelExplore,
                                            contentDescription = null
                                        )
                                    },
                                    label = { Text("Поиск") }
                                )
                                NavigationBarItem(
                                    selected = tab == 1,
                                    onClick = { tab = 1 },
                                    icon = {
                                        BadgedBox(
                                            badge = {
                                                if (state.bookmarks.isNotEmpty()) {
                                                    Badge { Text(state.bookmarks.size.toString()) }
                                                }
                                            }
                                        ) {
                                            Icon(
                                                if (tab == 1) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                                contentDescription = null
                                            )
                                        }
                                    },
                                    label = { Text("Закладки") }
                                )
                            }
                        }
                    }
                ) { padding ->
                    Box(modifier = Modifier.padding(padding)) {
                        when (tab) {
                            0 -> ExploreScreen(
                                state = state,
                                onQueryChange = viewModel::onQueryChange,
                                onSearch = viewModel::search,
                                onSelectLanguage = viewModel::selectLanguage,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onOpenDetails = viewModel::openDetails
                            )
                            else -> BookmarksScreen(
                                bookmarks = state.bookmarks,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onOpenDetails = viewModel::openDetails
                            )
                        }
                    }

                    state.selectedRepo?.let { repo ->
                        RepoDetailsSheet(
                            repo = repo,
                            onDismiss = viewModel::closeDetails,
                            onToggleBookmark = { viewModel.toggleBookmark(repo) }
                        )
                    }
                }
            }
        }
    }
}
