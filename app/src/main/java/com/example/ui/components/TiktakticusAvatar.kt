// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Tiktakticus

package com.example.ui.components

import android.annotation.SuppressLint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalNetMaxColors

/**
 * Circular developer avatar for Tiktakticus.
 * Automatically loads `res/drawable/tiktakticus_avatar.(webp|png|jpg)` when present,
 * falling back cleanly to a styled circular badge icon without resource conflicts.
 */
@SuppressLint("DiscouragedApi")
@Composable
fun TiktakticusAvatar(
    size: Dp,
    modifier: Modifier = Modifier,
    borderWidth: Dp = 1.2.dp
) {
    val context = LocalContext.current
    val colors = LocalNetMaxColors.current
    val avatarResId = remember(context) {
        context.resources.getIdentifier("tiktakticus_avatar", "drawable", context.packageName)
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(colors.actionBlueBg)
            .border(BorderStroke(borderWidth, colors.actionBlue.copy(alpha = 0.65f)), CircleShape)
            .testTag("tiktakticus_avatar"),
        contentAlignment = Alignment.Center
    ) {
        if (avatarResId != 0) {
            Image(
                painter = painterResource(id = avatarResId),
                contentDescription = stringResource(R.string.cd_developer_avatar),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Code,
                contentDescription = stringResource(R.string.cd_developer_avatar),
                tint = colors.actionBlue,
                modifier = Modifier.size(size * 0.56f)
            )
        }
    }
}
