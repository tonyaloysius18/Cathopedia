package com.ynotlabs.cathopedia.data

object PreferenceKeys {
    const val ONBOARDING_COMPLETE = "onboarding_complete"
    /** "true" once the guided tour was finished or skipped, so it opens by itself only once. */
    const val TOUR_SEEN = "tour_seen"
    /** Epoch millis when the app last went to the background; decides whether to replay the intro. */
    const val LAST_BACKGROUNDED_AT = "last_backgrounded_at"
    const val LANGUAGE = "language"
    const val THEME_MODE = "theme_mode"
    const val NOTIFICATIONS_ENABLED = "notifications_enabled"
    /** Prayer reading font scale, applies to every prayer/Rosary text screen. */
    const val PRAYER_FONT_SCALE = "prayer_font_scale"

    /** "traditional" for the older English Apostles' Creed; anything else is the modern one, where it may be shown. */
    const val CREED_VERSION = "creed_version"

    /** Rosary guided-mode session, so an interrupted Rosary can offer to resume. */
    const val ROSARY_MYSTERY_SET = "rosary_mystery_set"
    const val ROSARY_CURRENT_INDEX = "rosary_current_index"
    const val ROSARY_SESSION_STARTED_AT = "rosary_session_started_at"
    const val ROSARY_ORGANIC_SHAPE = "rosary_organic_shape"

    /** My Rosary: the beads the user chose, and the languages they pray in. */
    const val ROSARY_DESIGN = "rosary_design"
    /** The design the user made themselves, kept while a ready-made one is in use. */
    const val ROSARY_OWN_DESIGN = "rosary_own_design"
    const val ROSARY_LANGUAGES = "rosary_languages"
}
