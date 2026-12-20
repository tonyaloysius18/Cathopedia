package com.ynotlabs.cathopedia.ui.components

import androidx.compose.runtime.Composable

/** The version the user has installed, e.g. "0.1.4", as the store shows it. */
@Composable
expect fun appVersionName(): String
