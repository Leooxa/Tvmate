@file:OptIn(ExperimentalFoundationApi::class)

package com.tvmate.app

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

/** Lists inside [content] follow the focus with [spec] (the experimental API is kept to this file). */
@Composable
internal fun ProvideScrollSpec(spec: BringIntoViewSpec, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalBringIntoViewSpec provides spec, content = content)
}
