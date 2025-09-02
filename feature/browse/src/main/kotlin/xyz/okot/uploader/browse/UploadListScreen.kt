@file:OptIn(ExperimentalMaterial3Api::class)

package xyz.okot.uploader.browse

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import xyz.okot.uploader.browse.components.UploadFullscreenDialog
import xyz.okot.uploader.browse.components.UploadList
import xyz.okot.uploader.domain.model.UploadModel

@Composable
fun UploadListScreenRoot(
    viewModel: UploadListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var selectedUpload: UploadModel? by remember { mutableStateOf(null) }

    UploadListScreen(
        state = state,
        onAction = { action ->
            when (action) {
                is UploadListAction.OnUploadClick -> {
                    selectedUpload = action.upload
                }
                else -> Unit
            }
            viewModel.onAction(action)
        }
    )

    selectedUpload?.let { upload ->
        UploadFullscreenDialog(
            upload = upload,
            onDismiss = { selectedUpload = null },
            onDelete = {
                selectedUpload = null
                viewModel.onAction(UploadListAction.OnUploadDelete(upload))
            }
        )
    }
}

@Composable
fun UploadListScreen(
    state: UploadListState,
    onAction: (UploadListAction) -> Unit,
) {
    val context = LocalContext.current
    val photoPicker =
        rememberLauncherForActivityResult(PickMultipleVisualMedia()) { uris ->
            uris.forEach {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        it,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
            }
            onAction(UploadListAction.OnUploadSelected(uris.map { it.toString() }))
        }

    val pagerState = rememberPagerState { 2 }
    val pendingUploadsListState = rememberLazyListState()
    val completedUploadsListState = rememberLazyListState()

    LaunchedEffect(state.pendingUploads) {
        pagerState.animateScrollToPage(0)
        pendingUploadsListState.animateScrollToItem(0)
    }

    LaunchedEffect(state.selectedTabIndex) {
        pagerState.animateScrollToPage(state.selectedTabIndex)
    }

    LaunchedEffect(pagerState.currentPage) {
        onAction(UploadListAction.OnTabSelected(pagerState.currentPage))
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.title_browse)) })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                photoPicker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
            }) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Photos"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TabRow(
                selectedTabIndex = state.selectedTabIndex,
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .widthIn(max = 700.dp)
                    .fillMaxWidth(),
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier
                            .tabIndicatorOffset(tabPositions[state.selectedTabIndex])
                    )
                }
            ) {
                Tab(
                    selected = state.selectedTabIndex == 0,
                    onClick = {
                        onAction(UploadListAction.OnTabSelected(0))
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = stringResource(R.string.pending),
                        modifier = Modifier
                            .padding(vertical = 12.dp)
                    )
                }
                Tab(
                    selected = state.selectedTabIndex == 1,
                    onClick = {
                        onAction(UploadListAction.OnTabSelected(1))
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = stringResource(R.string.uploaded),
                        modifier = Modifier
                            .padding(vertical = 12.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { pageIndex ->
                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    when (pageIndex) {
                        0 -> {
                            if (state.pendingUploads.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.no_photos_selected),
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.headlineSmall,
                                )
                            } else {
                                UploadList(
                                    uploads = state.pendingUploads,
                                    onUploadClick = {
                                        onAction(UploadListAction.OnUploadClick(it))
                                    },
                                    modifier = Modifier.fillMaxSize(),
                                    scrollState = pendingUploadsListState
                                )
                            }
                        }

                        1 -> {
                            if (state.completedUploads.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.no_photos_uploaded),
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            } else {
                                UploadList(
                                    uploads = state.completedUploads,
                                    onUploadClick = {
                                        onAction(UploadListAction.OnUploadClick(it))
                                    },
                                    modifier = Modifier.fillMaxSize(),
                                    scrollState = completedUploadsListState
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}