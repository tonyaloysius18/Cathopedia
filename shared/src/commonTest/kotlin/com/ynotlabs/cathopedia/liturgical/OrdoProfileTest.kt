package com.ynotlabs.cathopedia.liturgical

import kotlin.test.Test
import kotlin.test.assertEquals

class OrdoProfileTest {
    @Test
    fun tamilReadersDefaultToIndia() {
        assertEquals(OrdoProfile.INDIA, OrdoProfile.fromPreference(null, "ta"))
    }

    @Test
    fun otherReadersDefaultToGeneral() {
        listOf("en", "fr", "it", "de", "es", "pt", "nl", "pl").forEach {
            assertEquals(OrdoProfile.GENERAL, OrdoProfile.fromPreference(null, it))
        }
    }

    @Test
    fun aChosenCalendarAlwaysWins() {
        assertEquals(OrdoProfile.GENERAL, OrdoProfile.fromPreference("GENERAL", "ta"))
        assertEquals(OrdoProfile.US, OrdoProfile.fromPreference("US", "ta"))
        assertEquals(OrdoProfile.INDIA, OrdoProfile.fromPreference("INDIA", "en"))
        assertEquals(OrdoProfile.INDIA, OrdoProfile.fromPreference("bogus", "ta"))
    }
}
