package com.catering.asparagus.app.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.catering.asparagus.app.R
import com.catering.asparagus.app.domain.models.MenuDocumentItem
import com.catering.asparagus.app.ui.components.ExportBottomSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuDocumentsScreen(
    onBack: () -> Unit,
    viewModel: MenuDocumentsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var selectedDocument by remember { mutableStateOf<MenuDocumentItem?>(null) }
    val menuDocumentEmailSubject = stringResource(R.string.profile_menu_document_email_subject)

    LaunchedEffect(Unit) {
        viewModel.loadInitial()
    }

    if (selectedDocument != null) {
        ExportBottomSheet(
            onDismiss = { selectedDocument = null },
            onEmailClick = {
                selectedDocument?.let { document ->
                    context.sendDocumentByEmail(
                        documentUrl = apiFileDownloadUrl(document.fileUrl),
                        subject = menuDocumentEmailSubject
                    )
                }
                selectedDocument = null
            },
            onDownloadClick = {
                selectedDocument?.let { document ->
                    context.downloadDocument(apiFileDownloadUrl(document.fileUrl))
                }
                selectedDocument = null
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.profile_menu_title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(40.dp)
                            .background(Color.White, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.common_back),
                            tint = Color.Black
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (viewModel.isLoading && viewModel.documents.isEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else if (viewModel.documents.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.profile_documents_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(
                    items = viewModel.documents,
                    key = { it.id }
                ) { document ->
                    MenuDocumentCard(
                        document = document,
                        onExportClick = { selectedDocument = document }
                    )
                }
            }

            if (viewModel.hasMore) {
                item {
                    Button(
                        onClick = viewModel::loadNextPage,
                        enabled = !viewModel.isLoadingMore,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (viewModel.isLoadingMore) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp))
                        } else {
                            Text(stringResource(R.string.profile_documents_load_more))
                        }
                    }
                }
            }

            viewModel.errorMessage?.let { error ->
                item {
                    Text(
                        text = error.asString(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuDocumentCard(
    modifier: Modifier = Modifier,
    document: MenuDocumentItem,
    onExportClick: () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            androidx.compose.foundation.layout.Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.profile_menu_document_number, document.id),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(
                        R.string.profile_document_period_format,
                        document.dateStart,
                        document.dateEnd
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onExportClick) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_export),
                    contentDescription = stringResource(R.string.profile_export),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
