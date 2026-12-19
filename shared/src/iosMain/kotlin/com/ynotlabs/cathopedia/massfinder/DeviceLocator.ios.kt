package com.ynotlabs.cathopedia.massfinder

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull
import platform.CoreLocation.CLLocation
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.CoreLocation.kCLAuthorizationStatusDenied
import platform.CoreLocation.kCLAuthorizationStatusNotDetermined
import platform.CoreLocation.kCLAuthorizationStatusRestricted
import platform.CoreLocation.kCLLocationAccuracyHundredMeters
import platform.Foundation.NSError
import platform.darwin.NSObject

@Composable
actual fun rememberDeviceLocator(): DeviceLocator = remember { IosDeviceLocator() }

private class IosDeviceLocator : DeviceLocator {
    // Held for the whole search: CoreLocation drops a manager (and its delegate) nobody keeps.
    private var manager: CLLocationManager? = null
    private var delegate: Delegate? = null

    @OptIn(ExperimentalForeignApi::class)
    override suspend fun locate(): LocateResult {
        val result = CompletableDeferred<LocateResult>()
        val delegate = Delegate(result)
        val manager = CLLocationManager().apply {
            this.delegate = delegate
            desiredAccuracy = kCLLocationAccuracyHundredMeters
        }
        this.manager = manager
        this.delegate = delegate
        when (manager.authorizationStatus) {
            kCLAuthorizationStatusDenied, kCLAuthorizationStatusRestricted -> return LocateResult.Denied.also { release() }
            kCLAuthorizationStatusNotDetermined -> manager.requestWhenInUseAuthorization()
            else -> manager.requestLocation()
        }
        // The permission question waits on the user, so allow time to read it.
        return (withTimeoutOrNull(60_000) { result.await() } ?: LocateResult.Unavailable).also { release() }
    }

    private fun release() {
        manager?.delegate = null
        manager = null
        delegate = null
    }

    private class Delegate(val result: CompletableDeferred<LocateResult>) : NSObject(), CLLocationManagerDelegateProtocol {
        override fun locationManagerDidChangeAuthorization(manager: CLLocationManager) {
            when (manager.authorizationStatus) {
                kCLAuthorizationStatusAuthorizedWhenInUse, kCLAuthorizationStatusAuthorizedAlways -> manager.requestLocation()
                kCLAuthorizationStatusDenied, kCLAuthorizationStatusRestricted -> result.complete(LocateResult.Denied)
                else -> Unit
            }
        }

        @OptIn(ExperimentalForeignApi::class)
        override fun locationManager(manager: CLLocationManager, didUpdateLocations: List<*>) {
            val location = didUpdateLocations.lastOrNull() as? CLLocation ?: return
            location.coordinate.useContents { result.complete(LocateResult.Found(GeoPoint(latitude, longitude))) }
        }

        override fun locationManager(manager: CLLocationManager, didFailWithError: NSError) {
            result.complete(LocateResult.Unavailable)
        }
    }
}
