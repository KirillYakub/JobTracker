package com.kiras.tasks.presentation.task_timer.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kiras.tasks.domain.task.TaskRating
import com.kiras.tasks.presentation.R
import com.kiras.tasks.presentation.util.containerColor
import com.kiras.tasks.presentation.util.labelRes
import com.kiras.tasks.presentation.util.onContainerColor

@Composable
fun RatingChips(
    rating: TaskRating?,
    nextRating: TaskRating?,
    nextRatingInText: String,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (rating != null && rating != TaskRating.BAD) {
            RatingChip(rating = rating, text = stringResource(R.string.timer_reached, stringResource(rating.labelRes())))
        }
        if (nextRating != null) {
            RatingChip(
                rating = nextRating,
                text = stringResource(R.string.timer_next, stringResource(nextRating.labelRes()), nextRatingInText)
            )
        }
    }
}

@Composable
private fun RatingChip(
    rating: TaskRating,
    text: String
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = rating.containerColor(),
        contentColor = rating.onContainerColor()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
