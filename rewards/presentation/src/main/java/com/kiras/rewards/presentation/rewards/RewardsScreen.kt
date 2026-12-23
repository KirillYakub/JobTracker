package com.kiras.rewards.presentation.rewards

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kiras.core.presentation.designsystem.JobTrackerTheme
import com.kiras.core.presentation.designsystem.components.moko.MokoAvatar
import com.kiras.core.presentation.designsystem.components.moko.MokoMood
import com.kiras.core.presentation.ui.ObserveAsEvents
import com.kiras.rewards.domain.RewardClaim
import com.kiras.rewards.domain.RewardProgressCalculator
import com.kiras.rewards.domain.RewardRule
import com.kiras.rewards.presentation.R
import com.kiras.rewards.presentation.rewards.components.AddRewardDialog
import com.kiras.rewards.presentation.rewards.components.RewardCard
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import java.time.Instant

@Composable
fun RewardsScreenRoot(
    avatar: @Composable () -> Unit = {},
    viewModel: RewardsViewModel = koinViewModel()
) {
    val resources = LocalResources.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is RewardsEvent.ShowError -> scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(event.message.asString(resources))
            }
        }
    }

    RewardsScreen(
        state = viewModel.state,
        snackbarHostState = snackbarHostState,
        avatar = avatar,
        onAction = viewModel::onAction
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RewardsScreen(
    state: RewardsState,
    snackbarHostState: SnackbarHostState,
    avatar: @Composable () -> Unit,
    onAction: (RewardsAction) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.rewards)) },
                navigationIcon = avatar,
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onAction(RewardsAction.OnAddRewardClick) },
                icon = { Icon(imageVector = Icons.Default.Add, contentDescription = null) },
                text = { Text(text = stringResource(R.string.add_reward)) },
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        when {
            state.isLoading -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            state.rewards.isEmpty() -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MokoAvatar(
                        mood = MokoMood.EXCITED,
                        modifier = Modifier.width(120.dp),
                        contentDescription = stringResource(R.string.moko_description)
                    )
                    Text(
                        text = stringResource(R.string.no_rewards),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
            else -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                item {
                    Text(
                        text = pluralStringResource(R.plurals.vacancies_added, state.vacancyCount, state.vacancyCount),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(items = state.rewards, key = { it.rule.id }) { progress ->
                    RewardCard(
                        progress = progress,
                        onMilestoneClick = { milestone -> onAction(RewardsAction.OnMilestoneClick(progress.rule.id, milestone)) },
                        onDeleteClick = { onAction(RewardsAction.OnDeleteRewardClick(progress.rule.id)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    if (state.isAddDialogVisible) {
        AddRewardDialog(
            title = state.newRewardTitle,
            interval = state.newRewardInterval,
            canAdd = state.canAddReward,
            onTitleChange = { onAction(RewardsAction.OnRewardTitleChange(it)) },
            onIntervalChange = { onAction(RewardsAction.OnRewardIntervalChange(it)) },
            onConfirm = { onAction(RewardsAction.OnAddRewardConfirm) },
            onDismiss = { onAction(RewardsAction.OnAddRewardDismiss) }
        )
    }
    state.pendingClaim?.let { claim ->
        AlertDialog(
            onDismissRequest = { onAction(RewardsAction.OnClaimDismiss) },
            title = { Text(text = stringResource(R.string.claim_reward_title)) },
            text = { Text(text = stringResource(R.string.claim_reward_text, claim.title, claim.milestone)) },
            confirmButton = {
                TextButton(onClick = { onAction(RewardsAction.OnClaimConfirm) }) {
                    Text(text = stringResource(R.string.claim_reward_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { onAction(RewardsAction.OnClaimDismiss) }) {
                    Text(text = stringResource(R.string.cancel))
                }
            }
        )
    }
    state.rewardToDelete?.let { rule ->
        AlertDialog(
            onDismissRequest = { onAction(RewardsAction.OnDeleteRewardDismiss) },
            title = { Text(text = stringResource(R.string.delete_reward_title)) },
            text = { Text(text = stringResource(R.string.delete_reward_text, rule.title)) },
            confirmButton = {
                TextButton(onClick = { onAction(RewardsAction.OnDeleteRewardConfirm) }) {
                    Text(text = stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { onAction(RewardsAction.OnDeleteRewardDismiss) }) {
                    Text(text = stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RewardsScreenPreview() {
    val chocolate = RewardRule(id = "1", title = "Chocolate", everyVacancies = 5, createdAt = Instant.EPOCH)
    JobTrackerTheme {
        RewardsScreen(
            state = RewardsState(
                rewards = listOf(
                    RewardProgressCalculator.calculate(
                        rule = chocolate,
                        vacancyCount = 12,
                        claims = listOf(RewardClaim(ruleId = "1", milestone = 5, claimedAt = Instant.EPOCH))
                    )
                ),
                vacancyCount = 12,
                isLoading = false
            ),
            snackbarHostState = remember { SnackbarHostState() },
            avatar = {},
            onAction = {}
        )
    }
}
