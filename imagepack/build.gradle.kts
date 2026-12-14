plugins {
    alias(libs.plugins.androidAssetPack)
}

// Google Play install-time asset pack holding the Compose drawables (see androidApp/build.gradle.kts).
assetPack {
    packName.set("imagepack")
    dynamicDelivery {
        deliveryType.set("install-time")
    }
}

// Copies the images to the path Compose resources reads them from inside the app's assets.
val syncImages by tasks.registering(Sync::class) {
    from(rootProject.layout.projectDirectory.dir("shared/src/commonMain/composeResources/drawable"))
    into(layout.projectDirectory.dir("src/main/assets/composeResources/com.ynotlabs.cathopedia.resources/drawable"))
}

tasks.configureEach {
    if (name != syncImages.name) dependsOn(syncImages)
}
