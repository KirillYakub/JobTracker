package com.kiras.statistics.presentation.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kiras.core.presentation.designsystem.JobTrackerTheme
import com.kiras.core.presentation.designsystem.components.FilterChipOption
import com.kiras.core.presentation.designsystem.components.FilterChipRow
import com.kiras.core.presentation.designsystem.components.moko.MokoAvatar
import com.kiras.core.presentation.designsystem.components.moko.MokoMood
import com.kiras.core.presentation.ui.countryUi
import com.kiras.statistics.domain.ResponseSlice
import com.kiras.statistics.presentation.R
import com.kiras.statistics.presentation.statistics.components.ResponseLegend
import com.kiras.statistics.presentation.statistics.components.ResponsePieChart
import com.kiras.statistics.presentation.statistics.model.PieSliceUi
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun StatisticsScreenRoot(
    avatar: @Composable () -> Unit = {},
    viewModel: StatisticsViewModel = koinViewModel()
) {
    StatisticsScreen(
        state = viewModel.state,
        avatar = avatar,
        onAction = viewModel::onAction
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StatisticsScreen(
    state: StatisticsState,
    avatar: @Composable () -> Unit,
    onAction: (StatisticsAction) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.statistics)) },
                navigationIcon = avatar,
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (state.countries.isNotEmpty()) {
                FilterChipRow(
                    allLabel = stringResource(R.string.all_countries),
                    options = state.countries.map { country ->
                        FilterChipOption(
                            key = country.code,
                            label = stringResource(R.string.country_chip, country.flag, country.name)
                        )
                    },
                    selectedKeys = state.selectedCountryCodes,
                    onAllClick = { onAction(StatisticsAction.OnAllCountriesClick) },
                    onOptionClick = { code -> onAction(StatisticsAction.OnCountryFilterToggle(code)) }
                )
            }
            when {
                state.isLoading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
                state.total == 0 -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        MokoAvatar(
                            mood = MokoMood.CHEERING,
                            modifier = Modifier.width(120.dp),
                            contentDescription = stringResource(R.string.moko_description)
                        )
                        Text(
                            text = stringResource(
                                if (state.selectedCountryCodes.isEmpty()) R.string.no_statistics else R.string.no_statistics_for_filter
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                else -> BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp)
                ) {
                    if (maxWidth >= 600.dp) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(48.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ResponsePieChart(slices = state.slices, total = state.total, chartSize = 280.dp)
                            ResponseLegend(slices = state.slices, modifier = Modifier.widthIn(max = 420.dp))
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(32.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ResponsePieChart(slices = state.slices, total = state.total)
                            ResponseLegend(slices = state.slices, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StatisticsScreenPreview() {
    JobTrackerTheme {
        StatisticsScreen(
            state = StatisticsState(
                slices = listOf(
                    PieSliceUi(ResponseSlice.CV_SENT, 6, 0.4f),
                    PieSliceUi(ResponseSlice.FIRST_STAGE, 4, 0.267f),
                    PieSliceUi(ResponseSlice.SECOND_STAGE, 2, 0.133f),
                    PieSliceUi(ResponseSlice.OFFER, 1, 0.067f),
                    PieSliceUi(ResponseSlice.REJECTED, 2, 0.133f)
                ),
                total = 15,
                countries = listOf(countryUi("DE"), countryUi("NL")),
                isLoading = false
            ),
            avatar = {},
            onAction = {}
        )
    }
}
