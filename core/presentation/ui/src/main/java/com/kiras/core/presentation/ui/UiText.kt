package com.kiras.core.presentation.ui

import android.content.res.Resources
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource

sealed interface UiText {

    data class DynamicString(val value: String) : UiText

    data class StringResource(
        @StringRes val id: Int,
        val args: List<Any> = emptyList()
    ) : UiText

    data class PluralResource(
        @PluralsRes val id: Int,
        val quantity: Int,
        val args: List<Any> = emptyList()
    ) : UiText

    @Composable
    fun asString(): String {
        return when (this) {
            is DynamicString -> value
            is StringResource -> stringResource(id, *args.toTypedArray())
            is PluralResource -> pluralStringResource(id, quantity, *args.toTypedArray())
        }
    }

    fun asString(resources: Resources): String {
        return when (this) {
            is DynamicString -> value
            is StringResource -> resources.getString(id, *args.toTypedArray())
            is PluralResource -> resources.getQuantityString(id, quantity, *args.toTypedArray())
        }
    }
}
