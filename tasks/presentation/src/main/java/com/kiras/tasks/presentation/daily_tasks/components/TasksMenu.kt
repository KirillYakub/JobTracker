package com.kiras.tasks.presentation.daily_tasks.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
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
import com.kiras.tasks.presentation.R

@Composable
fun TasksMenu(
    isExpanded: Boolean,
    onMenuClick: () -> Unit,
    onDismiss: () -> Unit,
    onExportClick: () -> Unit,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        IconButton(onClick = onMenuClick) {
            Icon(imageVector = Icons.Default.MoreVert, contentDescription = stringResource(R.string.more_options))
        }
        DropdownMenu(expanded = isExpanded, onDismissRequest = onDismiss) {
            DropdownMenuItem(
                text = { Text(text = stringResource(R.string.export_tasks)) },
                onClick = onExportClick,
                leadingIcon = { Icon(imageVector = Icons.Default.Backup, contentDescription = null) }
            )
            DropdownMenuItem(
                text = { Text(text = stringResource(R.string.import_tasks)) },
                onClick = onImportClick,
                leadingIcon = { Icon(imageVector = Icons.Default.Restore, contentDescription = null) }
            )
        }
    }
}
