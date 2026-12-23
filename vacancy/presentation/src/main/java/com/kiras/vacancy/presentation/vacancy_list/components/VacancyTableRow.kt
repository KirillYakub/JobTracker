package com.kiras.vacancy.presentation.vacancy_list.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kiras.vacancy.presentation.R
import com.kiras.vacancy.presentation.vacancy_list.VacancyListAction
import com.kiras.vacancy.presentation.vacancy_list.model.VacancyRowUi
import com.kiras.vacancy.presentation.vacancy_list.model.VacancyTableColumn

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun VacancyTableRow(
    vacancy: VacancyRowUi,
    horizontalScrollState: ScrollState,
    onAction: (VacancyListAction) -> Unit,
    modifier: Modifier = Modifier
) {
    var isMenuExpanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(MaterialTheme.colorScheme.surface)
                .combinedClickable(
                    onClick = { onAction(VacancyListAction.OnVacancyClick(vacancy.id)) },
                    onLongClick = { isMenuExpanded = true }
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TableTextCell(
                text = vacancy.companyName,
                width = VacancyTableColumn.COMPANY.width,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            VerticalDivider()
            Row(
                modifier = Modifier.horizontalScroll(horizontalScrollState),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TableTextCell(
                    text = stringResource(R.string.country_chip, vacancy.countryFlag, vacancy.countryName),
                    width = VacancyTableColumn.COUNTRY.width
                )
                TableTextCell(text = vacancy.positionTitle, width = VacancyTableColumn.POSITION.width)
                TableTextCell(text = vacancy.sourceSite, width = VacancyTableColumn.SITE.width)
                TableCell(width = VacancyTableColumn.RECRUITER.width, contentAlignment = Alignment.Center) {
                    if (vacancy.isRecruiterContact) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = stringResource(R.string.recruiter_contact_description),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                TableCell(width = VacancyTableColumn.LINK.width, contentAlignment = Alignment.Center) {
                    if (vacancy.link.isNotBlank()) {
                        IconButton(onClick = { onAction(VacancyListAction.OnLinkClick(vacancy.id)) }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = stringResource(R.string.open_link),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                TableTextCell(text = vacancy.appliedDate, width = VacancyTableColumn.APPLIED.width)
                TableTextCell(text = vacancy.salary, width = VacancyTableColumn.SALARY.width)
                TableCell(width = VacancyTableColumn.CV.width, contentAlignment = Alignment.Center) {
                    IconButton(onClick = { onAction(VacancyListAction.OnCvClick(vacancy.id)) }) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = stringResource(R.string.open_cv),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                VacancyTableColumn.entries.forEach { column ->
                    val stage = column.stage ?: return@forEach
                    val stageLabel = stringResource(R.string.checkbox_description, stringResource(column.titleRes), vacancy.companyName)
                    TableCell(width = column.width, contentAlignment = Alignment.Center) {
                        Checkbox(
                            modifier = Modifier.semantics { contentDescription = stageLabel },
                            checked = vacancy.progress.isChecked(stage),
                            onCheckedChange = { isChecked ->
                                onAction(VacancyListAction.OnStageToggle(vacancy.id, stage, isChecked))
                            }
                        )
                    }
                }
                val rejectedLabel = stringResource(R.string.checkbox_description, stringResource(R.string.rejected), vacancy.companyName)
                TableCell(width = VacancyTableColumn.REJECTED.width, contentAlignment = Alignment.Center) {
                    Checkbox(
                        modifier = Modifier.semantics { contentDescription = rejectedLabel },
                        checked = vacancy.progress.isRejected,
                        enabled = !vacancy.progress.hasOffer,
                        onCheckedChange = { isRejected ->
                            onAction(VacancyListAction.OnRejectedToggle(vacancy.id, isRejected))
                        }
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
