package com.ynotlabs.cathopedia.massfinder

import androidx.compose.runtime.Composable

sealed interface LocateResult {
    data class Found(val point: GeoPoint) : LocateResult
    /** The user said no (now or before); the app points them to typing a town instead. */
    data object Denied : LocateResult
    /** Location is off, or no fix came in time. */
    data object Unavailable : LocateResult
}

/**
 * One approximate position, asked for only when the user taps "Use my location". Nothing is
 * kept: the point is used for this one search and never saved.
 */
fun interface DeviceLocator {
    suspend fun locate(): LocateResult
}

@Composable
expect fun rememberDeviceLocator(): DeviceLocator
