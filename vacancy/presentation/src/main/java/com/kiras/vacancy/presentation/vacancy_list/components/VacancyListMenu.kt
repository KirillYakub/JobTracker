package com.kiras.vacancy.presentation.vacancy_list.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.kiras.vacancy.presentation.R

@Composable
fun VacancyListMenu(
    isExpanded: Boolean,
    isExcelExportEnabled: Boolean,
    onMenuClick: () -> Unit,
    onDismiss: () -> Unit,
    onExportExcelClick: () -> Unit,
    onExportBackupClick: () -> Unit,
    onImportBackupClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        IconButton(onClick = onMenuClick) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = stringResource(R.string.more_options)
            )
        }
        DropdownMenu(
            expanded = isExpanded,
            onDismissRequest = onDismiss
        ) {
            DropdownMenuItem(
                text = { Text(text = stringResource(R.string.export_to_excel)) },
                onClick = onExportExcelClick,
                enabled = isExcelExportEnabled,
                leadingIcon = { Icon(imageVector = Icons.Default.FileDownload, contentDescription = null) }
            )
            DropdownMenuItem(
                text = { Text(text = stringResource(R.string.export_backup)) },
                onClick = onExportBackupClick,
                leadingIcon = { Icon(imageVector = Icons.Default.Backup, contentDescription = null) }
            )
            DropdownMenuItem(
                text = { Text(text = stringResource(R.string.import_backup)) },
                onClick = onImportBackupClick,
                leadingIcon = { Icon(imageVector = Icons.Default.Restore, contentDescription = null) }
            )
        }
    }
}
