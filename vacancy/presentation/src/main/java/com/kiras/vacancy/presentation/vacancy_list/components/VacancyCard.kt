package com.kiras.vacancy.presentation.vacancy_list.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kiras.core.presentation.designsystem.LocalRatingColors
import com.kiras.vacancy.presentation.R
import com.kiras.vacancy.presentation.util.labelRes
import com.kiras.vacancy.presentation.vacancy_list.VacancyListAction
import com.kiras.vacancy.presentation.vacancy_list.model.VacancyRowUi

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun VacancyCard(
    vacancy: VacancyRowUi,
    onAction: (VacancyListAction) -> Unit,
    modifier: Modifier = Modifier,
    stageBarModifier: Modifier = Modifier
) {
    var isMenuExpanded by remember { mutableStateOf(false) }
    val progress = vacancy.progress
    Box(modifier = modifier) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(
                width = 1.dp,
                color = if (progress.hasOffer) LocalRatingColors.current.normal else MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier
                .clip(MaterialTheme.shapes.large)
                .combinedClickable(
                    onClick = { onAction(VacancyListAction.OnVacancyClick(vacancy.id)) },
                    onLongClick = { isMenuExpanded = true }
                )
        ) {
            Column(
                modifier = Modifier.padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = if (progress.isRejected) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primaryContainer,
                        contentColor = if (progress.isRejected) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = vacancy.companyName.take(1).uppercase(),
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = vacancy.companyName,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = listOf(vacancy.positionTitle, "${vacancy.countryFlag} ${vacancy.countryName}".trim())
                                .filter { it.isNotBlank() }
                                .joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    StatusPill(vacancy = vacancy)
                }
                StageBar(
                    progress = progress,
                    companyName = vacancy.companyName,
                    onStageToggle = { stage, isChecked -> onAction(VacancyListAction.OnStageToggle(vacancy.id, stage, isChecked)) },
                    modifier = stageBarModifier
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = listOf(vacancy.appliedDate, vacancy.salary, vacancy.sourceSite)
                            .filter { it.isNotBlank() }
                            .joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (vacancy.isRecruiterContact) {
                        Icon(
                            imageVector = Icons.Default.Handshake,
                            contentDescription = stringResource(R.string.recruiter_contact_description),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                    if (vacancy.link.isNotBlank()) {
                        IconButton(onClick = { onAction(VacancyListAction.OnLinkClick(vacancy.id)) }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = stringResource(R.string.open_link),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(onClick = { onAction(VacancyListAction.OnCvClick(vacancy.id)) }) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = stringResource(R.string.open_cv),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    FilterChip(
                        selected = progress.isRejected,
                        enabled = !progress.hasOffer,
                        onClick = { onAction(VacancyListAction.OnRejectedToggle(vacancy.id, !progress.isRejected)) },
                        label = { Text(text = stringResource(R.string.rejected)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            selectedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
        DropdownMenu(
            expanded = isMenuExpanded,
            onDismissRequest = { isMenuExpanded = false }
        ) {
            DropdownMenuItem(
                text = { Text(text = stringResource(R.string.delete)) },
                leadingIcon = { Icon(imageVector = Icons.Default.Delete, contentDescription = null) },
                onClick = {
                    isMenuExpanded = false
                    onAction(VacancyListAction.OnDeleteClick(vacancy.id))
                }
            )
        }
    }
}

@Composable
private fun StatusPill(vacancy: VacancyRowUi) {
    val progress = vacancy.progress
    val ratingColors = LocalRatingColors.current
    val (container, content) = when {
        progress.isRejected -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
        progress.hasOffer -> ratingColors.normal to MaterialTheme.colorScheme.onSurface
        else -> ratingColors.goodContainer to ratingColors.onGoodContainer
    }
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = container,
        contentColor = content
    ) {
        Text(
            text = stringResource(if (progress.isRejected) R.string.rejected else progress.currentStage.labelRes()),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}
