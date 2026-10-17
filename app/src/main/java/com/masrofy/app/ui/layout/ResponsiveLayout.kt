package com.masrofy.app.ui.layout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val ExpandedBreakpoint = 840.dp
private val TwoPaneBreakpoint = 760.dp

@Composable
internal fun ResponsiveContent(
    modifier: Modifier = Modifier,
    paddingValues: PaddingValues = PaddingValues(),
    maxContentWidth: Dp = 920.dp,
    horizontalPadding: Dp = 16.dp,
    verticalPadding: Dp = 16.dp,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val layoutDirection = androidx.compose.ui.platform.LocalLayoutDirection.current
        val comfortableHorizontalPadding = if (maxWidth >= ExpandedBreakpoint) {
            maxOf(horizontalPadding, 28.dp)
        } else {
            horizontalPadding
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = maxContentWidth)
                .padding(
                    start = comfortableHorizontalPadding + paddingValues.calculateStartPadding(layoutDirection),
                    top = verticalPadding + paddingValues.calculateTopPadding(),
                    end = comfortableHorizontalPadding + paddingValues.calculateEndPadding(layoutDirection),
                    bottom = verticalPadding + paddingValues.calculateBottomPadding(),
                )
                .then(modifier),
            verticalArrangement = verticalArrangement,
            content = content,
        )
    }
}

@Composable
internal fun ResponsiveLazyColumn(
    modifier: Modifier = Modifier,
    paddingValues: PaddingValues = PaddingValues(),
    maxContentWidth: Dp = 1040.dp,
    horizontalPadding: Dp = 16.dp,
    verticalPadding: Dp = 16.dp,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(16.dp),
    state: LazyListState = rememberLazyListState(),
    content: LazyListScope.() -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val layoutDirection = androidx.compose.ui.platform.LocalLayoutDirection.current
        val comfortableHorizontalPadding = if (maxWidth >= ExpandedBreakpoint) {
            maxOf(horizontalPadding, 28.dp)
        } else {
            horizontalPadding
        }
        LazyColumn(
            modifier = modifier
                .fillMaxWidth()
                .widthIn(max = maxContentWidth),
            state = state,
            contentPadding = PaddingValues(
                start = comfortableHorizontalPadding + paddingValues.calculateStartPadding(layoutDirection),
                top = verticalPadding + paddingValues.calculateTopPadding(),
                end = comfortableHorizontalPadding + paddingValues.calculateEndPadding(layoutDirection),
                bottom = verticalPadding + paddingValues.calculateBottomPadding(),
            ),
            verticalArrangement = verticalArrangement,
            content = content,
        )
    }
}

@Composable
internal fun ResponsiveTwoPane(
    modifier: Modifier = Modifier,
    breakpoint: Dp = TwoPaneBreakpoint,
    gap: Dp = 16.dp,
    first: @Composable () -> Unit,
    second: @Composable () -> Unit,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        if (maxWidth >= breakpoint) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap),
                verticalAlignment = Alignment.Top,
            ) {
                Box(Modifier.weight(1f)) { first() }
                Box(Modifier.weight(1f)) { second() }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(gap),
            ) {
                first()
                second()
            }
        }
    }
}
