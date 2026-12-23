package com.kiras.vacancy.presentation.vacancy_edit.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.kiras.core.domain.stage.InterviewStage
import com.kiras.core.domain.stage.StageProgress
import com.kiras.vacancy.presentation.R
import com.kiras.vacancy.presentation.util.labelRes

@Composable
fun StageProgressSection(
    progress: StageProgress,
    onStageToggle: (InterviewStage, Boolean) -> Unit,
    onRejectedToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.progress),
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        InterviewStage.entries
            .filter { it != InterviewStage.NOT_SENT }
            .forEach { stage ->
                CheckboxRow(
                    label = stringResource(stage.labelRes()),
                    isChecked = progress.isChecked(stage),
                    isEnabled = true,
                    onCheckedChange = { onStageToggle(stage, it) }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        CheckboxRow(
            label = stringResource(R.string.rejected),
            isChecked = progress.isRejected,
            isEnabled = !progress.hasOffer,
            onCheckedChange = onRejectedToggle
        )
    }
}

@Composable
private fun CheckboxRow(
    label: String,
    isChecked: Boolean,
    isEnabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = isChecked,
                enabled = isEnabled,
                role = Role.Checkbox,
                onValueChange = onCheckedChange
            )
    ) {
        Checkbox(checked = isChecked, enabled = isEnabled, onCheckedChange = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (isEnabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
