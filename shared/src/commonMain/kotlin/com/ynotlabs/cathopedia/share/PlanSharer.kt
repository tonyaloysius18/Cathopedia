package com.ynotlabs.cathopedia.share

import androidx.compose.runtime.Composable

/** Opens the phone's own share sheet with a pilgrimage plan. */
interface PlanSharer {
    fun text(text: String)

    /** A file the other person can open in their own Cathopedia. */
    fun file(content: String)
}

internal const val PLAN_FILE_NAME = "Cathopedia-pilgrimage.json"

@Composable
expect fun rememberPlanSharer(): PlanSharer
