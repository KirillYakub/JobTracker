package com.kiras.vacancy.presentation.vacancy_list.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kiras.core.domain.stage.InterviewStage
import com.kiras.core.domain.stage.StageProgress
import com.kiras.core.presentation.designsystem.LocalRatingColors
import com.kiras.vacancy.presentation.R

@Composable
fun StageBar(
    progress: StageProgress,
    companyName: String,
    onStageToggle: (InterviewStage, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val stages = listOf(
        InterviewStage.CV_SENT to (R.string.stage_short_cv to R.string.stage_cv_sent),
        InterviewStage.FIRST_STAGE to (R.string.stage_short_first to R.string.stage_first),
        InterviewStage.SECOND_STAGE to (R.string.stage_short_second to R.string.stage_second),
        InterviewStage.FINAL_STAGE to (R.string.stage_short_final to R.string.stage_final),
        InterviewStage.OFFER to (R.string.stage_short_offer to R.string.stage_offer)
    )
    val reachedColor = when {
        progress.isRejected -> MaterialTheme.colorScheme.outline
        progress.hasOffer -> LocalRatingColors.current.normal
        else -> MaterialTheme.colorScheme.primary
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        stages.forEach { (stage, labels) ->
            val (shortLabel, fullLabel) = labels
            val isChecked = progress.isChecked(stage)
            val description = stringResource(R.string.checkbox_description, stringResource(fullLabel), companyName)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(MaterialTheme.shapes.small)
                    .toggleable(
                        value = isChecked,
                        role = Role.Checkbox,
                        onValueChange = { onStageToggle(stage, it) }
                    )
                    .semantics { contentDescription = description },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(if (isChecked) reachedColor else MaterialTheme.colorScheme.surfaceVariant)
                )
                Text(
                    text = stringResource(shortLabel),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isChecked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}
